package com.esproject4.arenaufcg.Service;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Random;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.esproject4.arenaufcg.Exception.RegraNegocioException;
import com.esproject4.arenaufcg.Model.Campeonato;
import com.esproject4.arenaufcg.Model.FasePartida;
import com.esproject4.arenaufcg.Model.Inscricao;
import com.esproject4.arenaufcg.Model.Sorteio;
import com.esproject4.arenaufcg.Model.TipoSorteio;
import com.esproject4.arenaufcg.Model.Partida;
import com.esproject4.arenaufcg.Model.StatusInscricao;
import com.esproject4.arenaufcg.Model.Time;
import com.esproject4.arenaufcg.Repository.CampeonatoRepository;
import com.esproject4.arenaufcg.Repository.InscricaoRepository;
import com.esproject4.arenaufcg.Repository.PartidaRepository;
import com.esproject4.arenaufcg.Repository.SorteioRepository;

// Geração das partidas do campeonato (T07).
// BASE (Claudio): gerar(...) com todas as verificações e a escolha do formato.
// Os métodos de cada formato ficam VAZIOS para os colegas preencherem (cada um só o seu).
// Dentro deles, usem os campos partidaRepository, sorteioRepository e consultaClassificacao.
@Service
public class GeracaoPartidasService {

    private final CampeonatoRepository campeonatoRepository;
    private final InscricaoRepository inscricaoRepository;
    private final PartidaRepository partidaRepository;
    private final SorteioRepository sorteioRepository;
    private final ConsultaClassificacao consultaClassificacao;
    private final SecureRandom aleatorio = new SecureRandom();

    public GeracaoPartidasService(CampeonatoRepository campeonatoRepository,
                                  InscricaoRepository inscricaoRepository,
                                  PartidaRepository partidaRepository,
                                  SorteioRepository sorteioRepository,
                                  ConsultaClassificacao consultaClassificacao) {
        this.campeonatoRepository = campeonatoRepository;
        this.inscricaoRepository = inscricaoRepository;
        this.partidaRepository = partidaRepository;
        this.sorteioRepository = sorteioRepository;
        this.consultaClassificacao = consultaClassificacao;
    }

    // =====================================================================
    // BASE (Claudio)
    // =====================================================================

    @Transactional
    public List<Partida> gerar(UUID campeonatoId, List<UUID> cabecasDeChave, UUID usuarioId) {
        Campeonato campeonato = buscarCampeonato(campeonatoId);

        // 1) Só o organizador do campeonato.
        if (!campeonato.pertenceA(usuarioId)) {
            throw new RegraNegocioException(HttpStatus.FORBIDDEN, "ACESSO_NEGADO",
                    "Só o organizador do campeonato pode gerar as partidas.");
        }

        // 2) Não gera duas vezes.
        if (partidaRepository.existsByCampeonatoId(campeonatoId)) {
            throw new RegraNegocioException(HttpStatus.CONFLICT, "PARTIDAS_JA_GERADAS",
                    "As partidas deste campeonato já foram geradas.");
        }

        // 3) Passa o campeonato para EM_ANDAMENTO. Fora de INSCRICOES_ENCERRADAS,
        //    o próprio Campeonato lança 409 TRANSICAO_INVALIDA (T04).
        campeonato.iniciar();

        // 4) Times com inscrição APROVADA.
        List<Time> times = inscricaoRepository
                .findAllByCampeonatoIdAndStatus(campeonatoId, StatusInscricao.APROVADA).stream()
                .map(Inscricao::getTime)
                .toList();
        if (times.size() < 2) {
            throw new RegraNegocioException(HttpStatus.UNPROCESSABLE_CONTENT, "TIMES_INSUFICIENTES",
                    "São necessários pelo menos 2 times aprovados para gerar as partidas.");
        }

        // 5) Cabeças de chave: todas aprovadas e sem repetição (a quantidade é conferida por formato).
        List<UUID> cabecas = cabecasDeChave == null ? List.of() : cabecasDeChave;
        validarCabecas(cabecas, times);

        // 6) Semente do sorteio (fica salva no Sorteio, para auditoria).
        long semente = novaSemente();

        // 7) Cada formato tem o seu gerador.
        switch (campeonato.getFormato()) {
            case PONTOS_CORRIDOS -> gerarPontosCorridos(campeonato, times, semente);
            case FASE_DE_GRUPOS -> sortearGrupos(campeonato, times, cabecas, semente);
            case MATA_MATA -> gerarMataMata(campeonato, times, cabecas, semente);
        }

        campeonatoRepository.save(campeonato);
        return partidaRepository.findByCampeonatoIdOrderByRodadaAscPosicaoNaChaveAsc(campeonatoId);
    }

    private void validarCabecas(List<UUID> cabecas, List<Time> times) {
        Set<UUID> aprovados = new HashSet<>();
        times.forEach(t -> aprovados.add(t.getId()));
        Set<UUID> vistas = new HashSet<>();
        for (UUID id : cabecas) {
            if (id == null || !aprovados.contains(id) || !vistas.add(id)) {
                throw new RegraNegocioException(HttpStatus.UNPROCESSABLE_CONTENT, "CABECAS_INVALIDAS",
                        "Cada cabeça de chave precisa ser um time aprovado no campeonato, sem repetição.");
            }
        }
    }

    Campeonato buscarCampeonato(UUID campeonatoId) {
        return campeonatoRepository.findById(campeonatoId)
                .filter(Campeonato::isAtivo)
                .orElseThrow(() -> new RegraNegocioException(HttpStatus.NOT_FOUND, "NAO_ENCONTRADO",
                        "Campeonato não encontrado."));
    }

    long novaSemente() {
        return aleatorio.nextLong();
    }

    // =====================================================================
    // Pontos corridos e fase de grupos (t07/liga).
    // =====================================================================

    public void gerarPontosCorridos(Campeonato campeonato, List<Time> times, long semente) {
        List<Time> ordem = embaralhar(times, semente);
        salvarSorteio(campeonato, TipoSorteio.TABELA, semente, ordem);
        salvarRodadas(campeonato, ordem, FasePartida.PONTOS_CORRIDOS, null);
    }

    public void sortearGrupos(Campeonato campeonato, List<Time> times, List<UUID> cabecasDeChave, long semente) {
        Integer quantidade = campeonato.getQuantidadeGrupos();
        if (quantidade == null || !Set.of(2, 4, 8).contains(quantidade) || times.size() < 2 * quantidade) {
            throw new RegraNegocioException(HttpStatus.UNPROCESSABLE_CONTENT, "CONFIGURACAO_INVALIDA",
                    "São necessários 2, 4 ou 8 grupos com pelo menos dois times em cada um.");
        }
        if (cabecasDeChave == null || cabecasDeChave.size() != quantidade) {
            throw new RegraNegocioException(HttpStatus.UNPROCESSABLE_CONTENT, "CABECAS_INVALIDAS",
                    "Informe uma cabeça de chave por grupo.");
        }

        Map<UUID, Time> restantes = new HashMap<>();
        times.forEach(time -> restantes.put(time.getId(), time));
        List<Time> ordem = new ArrayList<>();
        for (UUID id : cabecasDeChave) {
            Time cabeca = restantes.remove(id);
            if (cabeca == null) {
                throw new RegraNegocioException(HttpStatus.UNPROCESSABLE_CONTENT, "CABECAS_INVALIDAS",
                        "Cada cabeça deve ser um time aprovado distinto.");
            }
            ordem.add(cabeca);
        }
        ordem.addAll(embaralhar(restantes.values(), semente));
        // A ordem salva é a de distribuição: A, B, ..., A, B, ...; primeiro vêm as cabeças.
        salvarSorteio(campeonato, TipoSorteio.GRUPOS, semente, ordem);
        for (int g = 0; g < quantidade; g++) {
            List<Time> grupo = new ArrayList<>();
            for (int i = g; i < ordem.size(); i += quantidade) {
                grupo.add(ordem.get(i));
            }
            salvarRodadas(campeonato, grupo, FasePartida.GRUPOS, String.valueOf((char) ('A' + g)));
        }
    }

    private List<Time> embaralhar(Collection<Time> times, long semente) {
        List<Time> ordem = new ArrayList<>(times);
        // A consulta de inscrições não promete uma ordem. Fixá-la torna o sorteio reproduzível.
        ordem.sort(Comparator.comparing(Time::getId));
        Collections.shuffle(ordem, new Random(semente));
        return ordem;
    }

    private void salvarSorteio(Campeonato campeonato, TipoSorteio tipo, long semente, List<Time> ordem) {
        List<UUID> ids = ordem.stream().map(Time::getId).toList();
        sorteioRepository.save(new Sorteio(campeonato, tipo, semente, ids));
    }

    private void salvarRodadas(Campeonato campeonato, List<Time> times, FasePartida fase, String grupo) {
        int rodada = 1;
        for (var confrontos : TabelaTodosContraTodos.gerar(times)) {
            for (var jogo : confrontos) {
                partidaRepository.save(new Partida(campeonato, jogo.mandante(), jogo.visitante(),
                        fase, rodada, grupo, null));
            }
            rodada++;
        }
    }

    // =====================================================================
    // t07/mata-mata (João Victor): apagar o throw e escrever a regra.
    // =====================================================================

    // 1ª rodada do mata-mata com cabeças de chave e folgas. Salvar um Sorteio CHAVEAMENTO.
    public void gerarMataMata(Campeonato campeonato, List<Time> times, List<UUID> cabecasDeChave, long semente) {
        throw new UnsupportedOperationException("t07/mata-mata: João Victor");
    }

    // Próxima rodada do mata-mata (ou a 1ª, depois da fase de grupos), final e 3º lugar.
    // Use consultaClassificacao.classificadosDoGrupo(...) para os classificados dos grupos.
    @Transactional
    public List<Partida> gerarProximaFase(UUID campeonatoId, UUID usuarioId) {
        throw new UnsupportedOperationException("t07/mata-mata: João Victor");
    }
}
