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
import com.esproject4.arenaufcg.Model.StatusPartida;
import com.esproject4.arenaufcg.Model.FormatoDisputa;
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
        List<UUID> cabecas = cabecasDeChave == null ? List.of() : cabecasDeChave;

        // 1) Ordem de força: cabeças na ordem enviada, depois os demais embaralhados pela semente.
        Map<UUID, Time> restantes = new HashMap<>();
        times.forEach(time -> restantes.put(time.getId(), time));
        List<Time> forca = new ArrayList<>();
        for (UUID id : cabecas) {
            Time cabeca = restantes.remove(id);
            if (cabeca == null) {
                throw new RegraNegocioException(HttpStatus.UNPROCESSABLE_CONTENT, "CABECAS_INVALIDAS",
                        "Cada cabeça de chave precisa ser um time aprovado no campeonato, sem repetição.");
            }
            forca.add(cabeca);
        }
        forca.addAll(embaralhar(restantes.values(), semente));

        // 2) Tamanho da chave: menor potência de 2 maior ou igual ao número de times.
        int tamanho = 2;
        while (tamanho < times.size()) {
            tamanho *= 2;
        }

        // 3) Encaixa cada time pela ordem das posições. Força acima do número de
        //    times = posição vazia (null), ou seja, folga das melhores cabeças.
        List<Integer> ordemDasPosicoes = Chaveamento.ordemDasPosicoes(tamanho);
        List<Time> chave = new ArrayList<>();
        for (int posicao : ordemDasPosicoes) {
            chave.add(posicao <= forca.size() ? forca.get(posicao - 1) : null);
        }

        // 4) Salva o sorteio com a chave inteira (os null viram folga) e a semente.
        List<UUID> idsDaChave = new ArrayList<>();
        for (Time time : chave) {
            idsDaChave.add(time == null ? null : time.getId());
        }
        sorteioRepository.save(new Sorteio(campeonato, TipoSorteio.CHAVEAMENTO, semente, idsDaChave));

        // 5) Só cria as partidas da rodada 1 que têm dois times. Com 2 times, a única partida já é a FINAL.
        FasePartida fase = tamanho == 2 ? FasePartida.FINAL : FasePartida.MATA_MATA;
        for (int i = 0; i < tamanho; i += 2) {
            Time a = chave.get(i);
            Time b = chave.get(i + 1);
            if (a != null && b != null) {
                partidaRepository.save(new Partida(campeonato, a, b, fase, 1, null, i / 2 + 1));
            }
        }
    }

    // Próxima rodada do mata-mata (ou a 1ª, depois da fase de grupos), final e 3º lugar.
    // Use consultaClassificacao.classificadosDoGrupo(...) para os classificados dos grupos.
    @Transactional
    public List<Partida> gerarProximaFase(UUID campeonatoId, UUID usuarioId) {
        Campeonato campeonato = buscarCampeonato(campeonatoId);

        // 1) Só o organizador.
        if (!campeonato.pertenceA(usuarioId)) {
            throw new RegraNegocioException(HttpStatus.FORBIDDEN, "ACESSO_NEGADO",
                    "Só o organizador do campeonato pode avançar de fase.");
        }

        List<Partida> mataMata = partidaRepository
                .findByCampeonatoIdOrderByRodadaAscPosicaoNaChaveAsc(campeonatoId).stream()
                .filter(Partida::ehMataMata)
                .toList();

        if (mataMata.isEmpty()) {
            // Fase de grupos acabou: monta a 1ª rodada do mata-mata com os classificados.
            if (campeonato.getFormato() == FormatoDisputa.FASE_DE_GRUPOS) {
                return gerarMataMataDosGrupos(campeonato);
            }
            throw new RegraNegocioException(HttpStatus.CONFLICT, "TRANSICAO_INVALIDA",
                    "Este campeonato não tem mata-mata para avançar.");
        }

        int ultimaRodada = mataMata.stream().mapToInt(Partida::getRodada).max().orElse(1);
        List<Partida> daRodada = mataMata.stream()
                .filter(p -> p.getRodada() == ultimaRodada)
                .toList();

        // 2) Toda partida da última rodada precisa estar finalizada, com vencedor.
        boolean emAberto = daRodada.stream()
                .anyMatch(p -> p.getStatus() != StatusPartida.FINALIZADA || p.getVencedorId() == null);
        if (emAberto) {
            throw new RegraNegocioException(HttpStatus.CONFLICT, "FASE_NAO_CONCLUIDA",
                    "Ainda há partidas da fase atual sem resultado.");
        }

        // 6) Se a final já existe (e já terminou), não há próxima fase.
        if (mataMata.stream().anyMatch(p -> p.getFase() == FasePartida.FINAL)) {
            throw new RegraNegocioException(HttpStatus.CONFLICT, "CAMPEONATO_CONCLUIDO",
                    "O campeonato já tem a final disputada.");
        }

        // A chave inteira salva no sorteio (com os null das folgas).
        List<UUID> chave = sorteioRepository
                .findByCampeonatoIdAndTipo(campeonatoId, TipoSorteio.CHAVEAMENTO).stream()
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Chaveamento não encontrado."))
                .getOrdem();

        // Times por id (os que jogaram e os aprovados, para achar quem teve folga).
        Map<UUID, Time> timesPorId = new HashMap<>();
        inscricaoRepository.findAllByCampeonatoIdAndStatus(campeonatoId, StatusInscricao.APROVADA)
                .forEach(i -> timesPorId.put(i.getTime().getId(), i.getTime()));
        mataMata.forEach(p -> {
            timesPorId.put(p.getMandante().getId(), p.getMandante());
            timesPorId.put(p.getVisitante().getId(), p.getVisitante());
        });

        // 3) Vencedor (e perdedor) de cada posição da rodada que terminou.
        //    Posições da rodada r = tamanho da chave / 2^r.
        int posicoes = chave.size() >> ultimaRodada;
        Map<Integer, Partida> porPosicao = new HashMap<>();
        daRodada.forEach(p -> porPosicao.put(p.getPosicaoNaChave(), p));

        List<Time> vencedores = new ArrayList<>();
        List<Time> perdedores = new ArrayList<>();
        for (int posicao = 1; posicao <= posicoes; posicao++) {
            Partida partida = porPosicao.get(posicao);
            if (partida != null) {
                vencedores.add(timesPorId.get(partida.getVencedorId()));
                perdedores.add(timesPorId.get(partida.getPerdedorId()));
            } else if (ultimaRodada == 1) {
                // Folga: o time que está nessa posição da chave avança direto.
                UUID a = chave.get(2 * (posicao - 1));
                UUID b = chave.get(2 * (posicao - 1) + 1);
                vencedores.add(timesPorId.get(a != null ? a : b));
                perdedores.add(null);
            } else {
                throw new IllegalStateException("Posição " + posicao + " sem partida na rodada " + ultimaRodada);
            }
        }

        // 4) e 5) Monta a rodada seguinte.
        int proxima = ultimaRodada + 1;
        List<Partida> novas = new ArrayList<>();
        if (posicoes == 2) {
            // A rodada que terminou era a semifinal: FINAL e disputa de 3º lugar.
            novas.add(partidaRepository.save(new Partida(campeonato, vencedores.get(0), vencedores.get(1),
                    FasePartida.FINAL, proxima, null, 1)));
            if (perdedores.get(0) != null && perdedores.get(1) != null) {
                novas.add(partidaRepository.save(new Partida(campeonato, perdedores.get(0), perdedores.get(1),
                        FasePartida.TERCEIRO_LUGAR, proxima, null, 2)));
            }
        } else {
            // Pares (1 e 2, 3 e 4, ...) viram a rodada seguinte.
            for (int i = 0; i < posicoes; i += 2) {
                novas.add(partidaRepository.save(new Partida(campeonato, vencedores.get(i), vencedores.get(i + 1),
                        FasePartida.MATA_MATA, proxima, null, i / 2 + 1)));
            }
        }
        return novas;
    }

        // Passo 7: 1ºA x 2ºB, 1ºC x 2ºD, ..., depois 1ºB x 2ºA, 1ºD x 2ºC, ...
    private List<Partida> gerarMataMataDosGrupos(Campeonato campeonato) {
        UUID campeonatoId = campeonato.getId();
        List<Partida> daFaseDeGrupos = partidaRepository.findByCampeonatoIdAndFase(campeonatoId, FasePartida.GRUPOS);
        if (daFaseDeGrupos.isEmpty()) {
            throw new RegraNegocioException(HttpStatus.CONFLICT, "TRANSICAO_INVALIDA",
                    "A fase de grupos ainda não foi gerada.");
        }
        // Todas as partidas dos grupos precisam estar finalizadas.
        if (daFaseDeGrupos.stream().anyMatch(p -> p.getStatus() != StatusPartida.FINALIZADA)) {
            throw new RegraNegocioException(HttpStatus.CONFLICT, "FASE_NAO_CONCLUIDA",
                    "Ainda há partidas da fase de grupos sem resultado.");
        }

        Integer quantidade = campeonato.getQuantidadeGrupos();
        if (quantidade == null || quantidade < 2) {
            throw new RegraNegocioException(HttpStatus.UNPROCESSABLE_CONTENT, "CONFIGURACAO_INVALIDA",
                    "O campeonato não tem grupos configurados.");
        }

        Map<UUID, Time> timesPorId = new HashMap<>();
        daFaseDeGrupos.forEach(p -> {
            timesPorId.put(p.getMandante().getId(), p.getMandante());
            timesPorId.put(p.getVisitante().getId(), p.getVisitante());
        });

        // 1º e 2º colocados de cada grupo (A, B, C...).
        List<UUID> primeiros = new ArrayList<>();
        List<UUID> segundos = new ArrayList<>();
        for (int g = 0; g < quantidade; g++) {
            String grupo = String.valueOf((char) ('A' + g));
            List<UUID> classificados = consultaClassificacao.classificadosDoGrupo(campeonatoId, grupo, 2);
            if (classificados.size() < 2) {
                throw new RegraNegocioException(HttpStatus.UNPROCESSABLE_CONTENT, "CONFIGURACAO_INVALIDA",
                        "O grupo " + grupo + " não tem dois classificados.");
            }
            primeiros.add(classificados.get(0));
            segundos.add(classificados.get(1));
        }

        // Cruzamento: primeiro os grupos de índice par (A, C, ...), depois os ímpares (B, D, ...).
        // O 2º vem do grupo vizinho: g ^ 1 troca 0<->1, 2<->3, ...
        List<UUID> chave = new ArrayList<>();
        for (int inicio = 0; inicio < 2; inicio++) {
            for (int g = inicio; g < quantidade; g += 2) {
                chave.add(primeiros.get(g));
                chave.add(segundos.get(g ^ 1));
            }
        }

        // Não houve sorteio de fato: semente nula.
        sorteioRepository.save(new Sorteio(campeonato, TipoSorteio.CHAVEAMENTO, null, chave));

        List<Partida> novas = new ArrayList<>();
        for (int i = 0; i < chave.size(); i += 2) {
            novas.add(partidaRepository.save(new Partida(campeonato,
                    timesPorId.get(chave.get(i)), timesPorId.get(chave.get(i + 1)),
                    FasePartida.MATA_MATA, 1, null, i / 2 + 1)));
        }
        return novas;
    }
}
