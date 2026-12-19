package com.esproject4.arenaufcg.Service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;

import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.esproject4.arenaufcg.Exception.RegraNegocioException;
import com.esproject4.arenaufcg.Model.Modalidade;
import com.esproject4.arenaufcg.Model.TipoSeguimento;
import com.esproject4.arenaufcg.Repository.DispensaRecomendacaoRepository;
import com.esproject4.arenaufcg.Service.recomendacao.Candidato;
import com.esproject4.arenaufcg.Service.recomendacao.Ligacao;
import com.esproject4.arenaufcg.Service.recomendacao.MotorRecomendacao;
import com.esproject4.arenaufcg.Service.recomendacao.Recomendacao;

import org.springframework.dao.DataIntegrityViolationException;

import com.esproject4.arenaufcg.Model.DispensaRecomendacao;
import com.esproject4.arenaufcg.Model.Time;
import com.esproject4.arenaufcg.Repository.AtletaRepository;
import com.esproject4.arenaufcg.Repository.CampeonatoRepository;
import com.esproject4.arenaufcg.Repository.TimeRepository;

// T16 (João Victor F. Martins): recomenda campeonatos, times e atletas e deixa dispensar (UC13).
// As recomendações são calculadas na hora de cada consulta.
@Service
public class RecomendacaoService {

    static final int LIMITE_PADRAO = 10;
    static final int LIMITE_MINIMO = 1;
    static final int LIMITE_MAXIMO = 50;
    static final String MOTIVO_POPULAR = "Popular na Arena";

    private final DispensaRecomendacaoRepository dispensaRepository;
    private final ConsultaSeguidores consultaSeguidores;
    private final TimeRepository timeRepository;
    private final CampeonatoRepository campeonatoRepository;
    private final AtletaRepository atletaRepository;

    public RecomendacaoService(DispensaRecomendacaoRepository dispensaRepository,
                               ConsultaSeguidores consultaSeguidores,
                               TimeRepository timeRepository,
                               CampeonatoRepository campeonatoRepository,
                               AtletaRepository atletaRepository) {
        this.dispensaRepository = dispensaRepository;
        this.consultaSeguidores = consultaSeguidores;
        this.timeRepository = timeRepository;
        this.campeonatoRepository = campeonatoRepository;
        this.atletaRepository = atletaRepository;
    }

    // HU-22: recomendações para o usuário. type (opcional) filtra por TIME, CAMPEONATO ou ATLETA.
    @Transactional(readOnly = true)
    public List<Recomendacao> recomendar(UUID usuarioId, String type, Integer limit) {
        TipoSeguimento tipo = lerTipo(type);
        int limite = lerLimite(limit);

        // O que o usuário segue: sempre pela ConsultaSeguidores, nunca lendo a tabela follows.
        Map<TipoSeguimento, List<UUID>> seguidosPorTipo = new EnumMap<>(TipoSeguimento.class);
        Set<UUID> excluidos = new HashSet<>();
        for (TipoSeguimento t : TipoSeguimento.values()) {
            List<UUID> ids = consultaSeguidores.seguidosPor(usuarioId, t);
            seguidosPorTipo.put(t, ids);
            excluidos.addAll(ids);
        }

        // O que ele dispensou.
        Set<UUID> dispensados = new HashSet<>();
        for (TipoSeguimento t : TipoSeguimento.values()) {
            dispensados.addAll(dispensaRepository.findAlvoIdsDispensados(usuarioId, t));
        }
        excluidos.addAll(dispensados);

        // Nome e modalidade do que ele segue (alvo removido ou inativo já sai aqui).
        List<Candidato> seguidos = new ArrayList<>();
        seguidos.addAll(buscar(seguidosPorTipo.get(TipoSeguimento.CAMPEONATO),
                dispensaRepository::campeonatosAtivosPorIds));
        seguidos.addAll(buscar(seguidosPorTipo.get(TipoSeguimento.TIME),
                dispensaRepository::timesAtivosPorIds));
        seguidos.addAll(buscar(seguidosPorTipo.get(TipoSeguimento.ATLETA),
                dispensaRepository::atletasAtivosPorIds));

        List<Recomendacao> recomendacoes = seguidos.isEmpty()
                ? List.of()
                : pontuar(seguidos, dispensados).stream()
                        .filter(r -> tipo == null || r.tipo() == tipo)
                        .limit(limite)
                        .toList();

        // Sem nenhum candidato com pontos (ou sem seguir nada): os mais seguidos da plataforma.
        if (recomendacoes.isEmpty()) {
            return populares(tipo, limite, excluidos);
        }
        return recomendacoes;
    }

    // HU-23: o usuário dispensa uma recomendação e o alvo não volta para ele.
    // De propósito sem @Transactional: se o clique duplo estourar a restrição UNIQUE, a exceção
    // precisa ser tratada aqui sem deixar uma transação marcada para desfazer (daria erro no commit).
    public void dispensar(UUID usuarioId, TipoSeguimento tipo, UUID alvoId) {
        exigirAlvo(tipo, alvoId);

        // Já dispensado: não faz nada, sem erro.
        if (dispensaRepository.existsByUsuarioIdAndTipoAndAlvoId(usuarioId, tipo, alvoId)) {
            return;
        }

        try {
            dispensaRepository.saveAndFlush(DispensaRecomendacao.de(usuarioId, tipo, alvoId));
        } catch (DataIntegrityViolationException e) {
            // Dois cliques ao mesmo tempo: o outro pedido gravou primeiro. Já está dispensado.
        }
    }

    // Alvo inexistente ou inativo: 404.
    private void exigirAlvo(TipoSeguimento tipo, UUID alvoId) {
        boolean existe = switch (tipo) {
            case TIME -> timeRepository.findById(alvoId).filter(Time::isAtivo).isPresent();
            case ATLETA -> atletaRepository.findByIdAndAtivoTrue(alvoId).isPresent();
            case CAMPEONATO -> campeonatoRepository.findByIdAndAtivoTrue(alvoId).isPresent();
        };
        if (!existe) {
            throw new RegraNegocioException(HttpStatus.NOT_FOUND, "NAO_ENCONTRADO", "Alvo não encontrado.");
        }
    }

    // Monta os candidatos e as ligações a partir do que o usuário segue e chama o motor.
    private List<Recomendacao> pontuar(List<Candidato> seguidos, Set<UUID> dispensados) {
        Set<UUID> campeonatosSeguidos = idsDoTipo(seguidos, TipoSeguimento.CAMPEONATO);
        Set<UUID> timesSeguidos = idsDoTipo(seguidos, TipoSeguimento.TIME);
        Set<UUID> atletasSeguidos = idsDoTipo(seguidos, TipoSeguimento.ATLETA);

        Set<Modalidade> modalidades = new HashSet<>();
        for (Candidato seguido : seguidos) {
            if (seguido.modalidade() != null) {
                modalidades.add(seguido.modalidade());
            }
        }

        // atleta -> time, dos atletas que o usuário segue.
        List<Ligacao> elencos = new ArrayList<>(ligar(atletasSeguidos, dispensaRepository::timesDosAtletas));
        Set<UUID> timesDosAtletasSeguidos = destinos(elencos);

        // Times que "puxam" campeonatos: os seguidos e os times dos atletas seguidos.
        Set<UUID> timesDeOrigem = new LinkedHashSet<>(timesSeguidos);
        timesDeOrigem.addAll(timesDosAtletasSeguidos);

        List<Ligacao> daOrigem = ligar(timesDeOrigem, dispensaRepository::campeonatosComTimes);
        List<Ligacao> dosCampeonatos = ligar(campeonatosSeguidos, dispensaRepository::timesDosCampeonatos);

        // Todas as inscrições no sentido time -> campeonato, que é o que o motor espera.
        Set<Ligacao> inscricoes = new LinkedHashSet<>(daOrigem);
        for (Ligacao ligacao : dosCampeonatos) {
            inscricoes.add(new Ligacao(ligacao.destinoId(), ligacao.origemId()));
        }

        // Candidatos: campeonatos e times ligados ao que ele segue, mais os da mesma modalidade.
        Set<UUID> campeonatosCandidatos = destinos(daOrigem);
        Set<UUID> timesCandidatos = new LinkedHashSet<>(timesDosAtletasSeguidos);
        timesCandidatos.addAll(destinos(dosCampeonatos));

        List<Candidato> candidatos = new ArrayList<>();
        candidatos.addAll(buscar(campeonatosCandidatos, dispensaRepository::campeonatosVisiveisPorIds));
        candidatos.addAll(buscar(timesCandidatos, dispensaRepository::timesAtivosPorIds));
        if (!modalidades.isEmpty()) {
            candidatos.addAll(dispensaRepository.campeonatosVisiveisPorModalidade(modalidades));
            candidatos.addAll(dispensaRepository.timesAtivosPorModalidade(modalidades));
        }

        // Atletas candidatos: os dos times seguidos e os dos times candidatos.
        Set<UUID> timesComAtletas = new LinkedHashSet<>(timesSeguidos);
        for (Candidato candidato : candidatos) {
            if (candidato.tipo() == TipoSeguimento.TIME) {
                timesComAtletas.add(candidato.alvoId());
            }
        }
        List<Ligacao> membros = ligar(timesComAtletas, dispensaRepository::atletasAtivosDosTimes); // time -> atleta
        for (Ligacao membro : membros) {
            elencos.add(new Ligacao(membro.destinoId(), membro.origemId()));                       // atleta -> time
        }
        candidatos.addAll(buscar(destinos(membros), dispensaRepository::atletasAtivosPorIds));

        return MotorRecomendacao.recomendar(seguidos, dispensados, candidatos, List.copyOf(inscricoes), elencos);
    }

    // "Popular na Arena": os mais seguidos, sem o que já segue nem o que dispensou.
    private List<Recomendacao> populares(TipoSeguimento tipo, int limite, Set<UUID> excluidos) {
        PageRequest pagina = PageRequest.of(0, limite + excluidos.size()); // folga para os que serão cortados

        List<Candidato> populares = new ArrayList<>();
        if (tipo == null || tipo == TipoSeguimento.CAMPEONATO) {
            populares.addAll(dispensaRepository.campeonatosMaisSeguidos(pagina));
        }
        if (tipo == null || tipo == TipoSeguimento.TIME) {
            populares.addAll(dispensaRepository.timesMaisSeguidos(pagina));
        }
        if (tipo == null || tipo == TipoSeguimento.ATLETA) {
            populares.addAll(dispensaRepository.atletasMaisSeguidos(pagina));
        }

        return populares.stream()
                .filter(c -> !excluidos.contains(c.alvoId()))
                .sorted(Comparator.comparingLong(Candidato::seguidores).reversed()
                        .thenComparing(Candidato::alvoNome, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
                .limit(limite)
                .map(c -> new Recomendacao(c.tipo(), c.alvoId(), c.alvoNome(), 0, List.of(MOTIVO_POPULAR)))
                .toList();
    }

    // ---------- Validação ----------

    private static TipoSeguimento lerTipo(String type) {
        if (type == null || type.isBlank()) {
            return null;
        }
        try {
            return TipoSeguimento.valueOf(type.trim());
        } catch (IllegalArgumentException e) {
            throw dadosInvalidos("O tipo deve ser TIME, CAMPEONATO ou ATLETA.");
        }
    }

    private static int lerLimite(Integer limit) {
        if (limit == null) {
            return LIMITE_PADRAO;
        }
        if (limit < LIMITE_MINIMO || limit > LIMITE_MAXIMO) {
            throw dadosInvalidos("O limite deve estar entre " + LIMITE_MINIMO + " e " + LIMITE_MAXIMO + ".");
        }
        return limit;
    }

    private static RegraNegocioException dadosInvalidos(String mensagem) {
        return new RegraNegocioException(HttpStatus.BAD_REQUEST, "DADOS_INVALIDOS", mensagem);
    }

    // ---------- Auxiliares ----------

    // Chama a consulta só se houver ids (evita "in ()" vazio no banco).
    private static List<Candidato> buscar(Collection<UUID> ids,
                                          Function<Collection<UUID>, List<Candidato>> consulta) {
        return ids.isEmpty() ? List.of() : consulta.apply(ids);
    }

    private static List<Ligacao> ligar(Collection<UUID> ids,
                                       Function<Collection<UUID>, List<Ligacao>> consulta) {
        return ids.isEmpty() ? List.of() : consulta.apply(ids);
    }

    private static Set<UUID> idsDoTipo(List<Candidato> candidatos, TipoSeguimento tipo) {
        Set<UUID> ids = new LinkedHashSet<>();
        for (Candidato candidato : candidatos) {
            if (candidato.tipo() == tipo) {
                ids.add(candidato.alvoId());
            }
        }
        return ids;
    }

    private static Set<UUID> destinos(Collection<Ligacao> ligacoes) {
        Set<UUID> ids = new LinkedHashSet<>();
        for (Ligacao ligacao : ligacoes) {
            ids.add(ligacao.destinoId());
        }
        return ids;
    }
}