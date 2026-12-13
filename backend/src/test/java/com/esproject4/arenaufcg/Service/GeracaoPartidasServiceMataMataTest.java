package com.esproject4.arenaufcg.Service;

import static org.junit.jupiter.api.Assertions.assertThrows;

import org.springframework.http.HttpStatus;

import com.esproject4.arenaufcg.Exception.RegraNegocioException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import com.esproject4.arenaufcg.Model.Campeonato;
import com.esproject4.arenaufcg.Model.FasePartida;
import com.esproject4.arenaufcg.Model.FormatoDisputa;
import com.esproject4.arenaufcg.Model.Inscricao;
import com.esproject4.arenaufcg.Model.Modalidade;
import com.esproject4.arenaufcg.Model.Partida;
import com.esproject4.arenaufcg.Model.Sorteio;
import com.esproject4.arenaufcg.Model.StatusInscricao;
import com.esproject4.arenaufcg.Model.StatusPartida;
import com.esproject4.arenaufcg.Model.Time;
import com.esproject4.arenaufcg.Model.TipoSorteio;
import com.esproject4.arenaufcg.Repository.CampeonatoRepository;
import com.esproject4.arenaufcg.Repository.InscricaoRepository;
import com.esproject4.arenaufcg.Repository.PartidaRepository;
import com.esproject4.arenaufcg.Repository.SorteioRepository;

// Testes do mata-mata e do chaveamento (T07, João Victor), sem banco e sem Spring.
class GeracaoPartidasServiceMataMataTest {

    private final UUID organizadorId = UUID.randomUUID();

    // "Banco" em memória.
    private final List<Partida> partidas = new ArrayList<>();
    private final List<Sorteio> sorteios = new ArrayList<>();
    private final List<Inscricao> inscricoes = new ArrayList<>();

    private final CampeonatoRepository campeonatoRepository = mock(CampeonatoRepository.class);
    private final InscricaoRepository inscricaoRepository = mock(InscricaoRepository.class);
    private final PartidaRepository partidaRepository = mock(PartidaRepository.class);
    private final SorteioRepository sorteioRepository = mock(SorteioRepository.class);
    private final ConsultaClassificacao consultaClassificacao = mock(ConsultaClassificacao.class);

    private GeracaoPartidasService service;
    private Campeonato campeonato;

    @BeforeEach
    void preparar() {
        service = new GeracaoPartidasService(campeonatoRepository, inscricaoRepository,
                partidaRepository, sorteioRepository, consultaClassificacao);
        campeonato = criarCampeonato(FormatoDisputa.MATA_MATA, null);

        when(campeonatoRepository.findById(any())).thenAnswer(inv -> Optional.of(campeonato));

        when(partidaRepository.save(any(Partida.class))).thenAnswer(inv -> {
            Partida partida = inv.getArgument(0);
            partidas.add(partida);
            return partida;
        });
        when(partidaRepository.findByCampeonatoIdOrderByRodadaAscPosicaoNaChaveAsc(any()))
                .thenAnswer(inv -> partidas.stream()
                        .sorted(Comparator.comparing(Partida::getRodada)
                                .thenComparing(Partida::getPosicaoNaChave,
                                        Comparator.nullsFirst(Comparator.<Integer>naturalOrder())))
                        .toList());
        when(partidaRepository.findByCampeonatoIdAndFase(any(), any(FasePartida.class)))
                .thenAnswer(inv -> partidas.stream()
                        .filter(p -> p.getFase() == inv.getArgument(1))
                        .toList());

        when(sorteioRepository.save(any(Sorteio.class))).thenAnswer(inv -> {
            Sorteio sorteio = inv.getArgument(0);
            sorteios.add(sorteio);
            return sorteio;
        });
        when(sorteioRepository.findByCampeonatoIdAndTipo(any(), any(TipoSorteio.class)))
                .thenAnswer(inv -> sorteios.stream()
                        .filter(s -> s.getTipo() == inv.getArgument(1))
                        .toList());

        when(inscricaoRepository.findAllByCampeonatoIdAndStatus(any(), eq(StatusInscricao.APROVADA)))
                .thenAnswer(inv -> List.copyOf(inscricoes));
    }

    // ------------------------------------------------------------------
    // Testes
    // ------------------------------------------------------------------

    @Test
    void deveDarFolgaAsMelhoresCabecasComSeisTimes() {
        List<Time> times = criarTimes(6);
        Time cabeca1 = times.get(0);
        Time cabeca2 = times.get(1);

        service.gerarMataMata(campeonato, times, List.of(cabeca1.getId(), cabeca2.getId()), 42L);

        // 6 times -> chave de 8 -> 2 folgas e só 2 partidas na rodada 1.
        assertEquals(2, partidas.size());
        assertTrue(partidas.stream()
                .allMatch(p -> p.getRodada() == 1 && p.getFase() == FasePartida.MATA_MATA));
        // As duas cabeças ficaram de folga: não jogam na rodada 1.
        assertTrue(partidas.stream()
                .noneMatch(p -> p.participa(cabeca1.getId()) || p.participa(cabeca2.getId())));

        // O sorteio guarda a chave inteira (com as folgas) e a semente.
        assertEquals(1, sorteios.size());
        Sorteio sorteio = sorteios.get(0);
        assertEquals(TipoSorteio.CHAVEAMENTO, sorteio.getTipo());
        assertEquals(Long.valueOf(42L), sorteio.getSemente());
        List<UUID> chave = sorteio.getOrdem();
        assertEquals(8, chave.size());
        assertEquals(cabeca1.getId(), chave.get(0));
        assertNull(chave.get(1));
        assertEquals(cabeca2.getId(), chave.get(4));
        assertNull(chave.get(5));
    }

    @Test
    void deveGerarAMesmaChaveComAMesmaSemente() {
        List<Time> times = criarTimes(8);
        List<UUID> cabecas = List.of(times.get(0).getId());

        service.gerarMataMata(campeonato, times, cabecas, 123L);
        List<UUID> chaveDaPrimeira = sorteios.get(0).getOrdem();
        List<String> confrontosDaPrimeira = confrontos();

        // Segunda geração: mesma semente, mas os times entram em outra ordem.
        partidas.clear();
        sorteios.clear();
        List<Time> invertidos = new ArrayList<>(times);
        Collections.reverse(invertidos);
        service.gerarMataMata(campeonato, invertidos, cabecas, 123L);

        assertEquals(chaveDaPrimeira, sorteios.get(0).getOrdem());
        assertEquals(confrontosDaPrimeira, confrontos());
    }

    @Test
    void deveRecusarProximaFaseComPartidaEmAberto() {
        List<Time> times = criarTimes(4);
        service.gerarMataMata(campeonato, times, List.of(), 7L);

        // Só uma das duas partidas da rodada 1 termina; a outra segue em aberto.
        Partida primeira = partidaDa(1, 1);
        primeira.finalizar(primeira.getMandante().getId());

        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> service.gerarProximaFase(campeonato.getId(), organizadorId));

        assertEquals("FASE_NAO_CONCLUIDA", erro.getCodigo());
        assertEquals(HttpStatus.CONFLICT, erro.getStatus());
        // Nada foi criado.
        assertEquals(2, partidas.size());
    }

    @Test
    void deveAvancarVencedoresEFolgas() {
        List<Time> times = criarTimes(6);
        Time cabeca1 = times.get(0);
        Time cabeca2 = times.get(1);
        service.gerarMataMata(campeonato, times, List.of(cabeca1.getId(), cabeca2.getId()), 42L);

        // Rodada 1: duas partidas (posições 2 e 4); o mandante vence as duas.
        UUID vencedorDaPosicao2 = partidaDa(1, 2).getMandante().getId();
        UUID vencedorDaPosicao4 = partidaDa(1, 4).getMandante().getId();
        finalizarPendentes();

        List<Partida> novas = service.gerarProximaFase(campeonato.getId(), organizadorId);

        // Rodada 2 (semifinais): 1ª cabeça (folga) x vencedor da posição 2,
        // 2ª cabeça (folga) x vencedor da posição 4.
        assertEquals(2, novas.size());
        assertTrue(novas.stream().allMatch(p -> p.getRodada() == 2 && p.getFase() == FasePartida.MATA_MATA));

        Partida primeiraSemifinal = novas.get(0);
        assertEquals(1, primeiraSemifinal.getPosicaoNaChave());
        assertEquals(cabeca1.getId(), primeiraSemifinal.getMandante().getId());
        assertEquals(vencedorDaPosicao2, primeiraSemifinal.getVisitante().getId());

        Partida segundaSemifinal = novas.get(1);
        assertEquals(2, segundaSemifinal.getPosicaoNaChave());
        assertEquals(cabeca2.getId(), segundaSemifinal.getMandante().getId());
        assertEquals(vencedorDaPosicao4, segundaSemifinal.getVisitante().getId());

        // 2 da rodada 1 + 2 da rodada 2.
        assertEquals(4, partidas.size());
    }
        @Test
    void deveCriarFinalETerceiroLugarDepoisDaSemifinal() {
        // 4 times: a rodada 1 já é a semifinal (posições 1 e 2).
        List<Time> times = criarTimes(4);
        service.gerarMataMata(campeonato, times, List.of(), 7L);

        Partida semifinal1 = partidaDa(1, 1);
        Partida semifinal2 = partidaDa(1, 2);
        UUID vencedor1 = semifinal1.getMandante().getId();
        UUID perdedor1 = semifinal1.getVisitante().getId();
        UUID vencedor2 = semifinal2.getMandante().getId();
        UUID perdedor2 = semifinal2.getVisitante().getId();
        finalizarPendentes();

        List<Partida> novas = service.gerarProximaFase(campeonato.getId(), organizadorId);

        assertEquals(2, novas.size());
        Partida decisao = novas.stream()
                .filter(p -> p.getFase() == FasePartida.FINAL).findFirst().orElseThrow();
        Partida terceiroLugar = novas.stream()
                .filter(p -> p.getFase() == FasePartida.TERCEIRO_LUGAR).findFirst().orElseThrow();

        // Final: os dois vencedores. 3º lugar: os dois perdedores.
        assertEquals(2, decisao.getRodada());
        assertTrue(decisao.participa(vencedor1) && decisao.participa(vencedor2));
        assertEquals(2, terceiroLugar.getRodada());
        assertTrue(terceiroLugar.participa(perdedor1) && terceiroLugar.participa(perdedor2));

        // As duas nascem agendadas e sem vencedor.
        assertEquals(StatusPartida.AGENDADA, decisao.getStatus());
        assertEquals(StatusPartida.AGENDADA, terceiroLugar.getStatus());
        assertNull(decisao.getVencedorId());
    }

    // Extra: com 3 times a semifinal tem folga, só existe 1 perdedor e não há disputa de 3º lugar.
    @Test
    void deveCriarSoAFinalComTresTimes() {
        List<Time> times = criarTimes(3);
        Time cabeca = times.get(0);
        service.gerarMataMata(campeonato, times, List.of(cabeca.getId()), 7L);

        // Chave de 4: a cabeça tem folga e só a posição 2 tem partida.
        assertEquals(1, partidas.size());
        UUID vencedor = partidaDa(1, 2).getMandante().getId();
        finalizarPendentes();

        List<Partida> novas = service.gerarProximaFase(campeonato.getId(), organizadorId);

        assertEquals(1, novas.size());
        Partida decisao = novas.get(0);
        assertEquals(FasePartida.FINAL, decisao.getFase());
        assertTrue(decisao.participa(cabeca.getId()) && decisao.participa(vencedor));
    }

        @Test
    void deveCruzarPrimeiroDeUmGrupoComSegundoDeOutro() {
        campeonato = criarCampeonato(FormatoDisputa.FASE_DE_GRUPOS, 4);
        List<Time> times = criarTimes(8);

        // Um jogo por grupo, já finalizado. Grupo g = times (2g) e (2g+1).
        // Índices: A1=0, A2=1, B1=2, B2=3, C1=4, C2=5, D1=6, D2=7.
        for (int g = 0; g < 4; g++) {
            String grupo = String.valueOf((char) ('A' + g));
            partidas.add(new Partida(campeonato, times.get(2 * g), times.get(2 * g + 1),
                    FasePartida.GRUPOS, 1, grupo, null));
            when(consultaClassificacao.classificadosDoGrupo(any(), eq(grupo), eq(2)))
                    .thenReturn(List.of(times.get(2 * g).getId(), times.get(2 * g + 1).getId()));
        }
        finalizarPendentes();

        List<Partida> novas = service.gerarProximaFase(campeonato.getId(), organizadorId);

        // 1ºA x 2ºB, 1ºC x 2ºD, depois 1ºB x 2ºA, 1ºD x 2ºC.
        int[][] esperado = {{0, 3}, {4, 7}, {2, 1}, {6, 5}};
        assertEquals(4, novas.size());
        for (int i = 0; i < esperado.length; i++) {
            Partida partida = novas.get(i);
            assertEquals(FasePartida.MATA_MATA, partida.getFase());
            assertEquals(1, partida.getRodada());
            assertEquals(i + 1, partida.getPosicaoNaChave());
            assertEquals(times.get(esperado[i][0]).getId(), partida.getMandante().getId());
            assertEquals(times.get(esperado[i][1]).getId(), partida.getVisitante().getId());
        }

        // Não houve sorteio de fato: o CHAVEAMENTO é salvo com semente nula.
        Sorteio chaveamento = sorteios.get(0);
        assertEquals(TipoSorteio.CHAVEAMENTO, chaveamento.getTipo());
        assertNull(chaveamento.getSemente());
        assertEquals(8, chaveamento.getOrdem().size());
    }

    // Extra: com um jogo de grupo em aberto, não dá para montar o mata-mata.
    @Test
    void deveRecusarMataMataDosGruposComPartidaEmAberto() {
        campeonato = criarCampeonato(FormatoDisputa.FASE_DE_GRUPOS, 2);
        List<Time> times = criarTimes(4);
        partidas.add(new Partida(campeonato, times.get(0), times.get(1), FasePartida.GRUPOS, 1, "A", null));
        partidas.add(new Partida(campeonato, times.get(2), times.get(3), FasePartida.GRUPOS, 1, "B", null));
        partidas.get(0).finalizar(times.get(0).getId()); // o grupo B segue em aberto

        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> service.gerarProximaFase(campeonato.getId(), organizadorId));

        assertEquals("FASE_NAO_CONCLUIDA", erro.getCodigo());
        assertEquals(2, partidas.size());
    }

    @Test
    void deveRecusarProximaFaseDepoisDaFinal() {
        List<Time> times = criarTimes(4);
        service.gerarMataMata(campeonato, times, List.of(), 7L);

        finalizarPendentes();                                     // semifinais
        service.gerarProximaFase(campeonato.getId(), organizadorId); // cria final e 3º lugar
        finalizarPendentes();                                     // final e 3º lugar

        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> service.gerarProximaFase(campeonato.getId(), organizadorId));

        assertEquals("CAMPEONATO_CONCLUIDO", erro.getCodigo());
        assertEquals(HttpStatus.CONFLICT, erro.getStatus());
        // 2 semifinais + final + 3º lugar; nada novo foi criado.
        assertEquals(4, partidas.size());
    }

    // ------------------------------------------------------------------
    // Auxiliares
    // ------------------------------------------------------------------

    private Campeonato criarCampeonato(FormatoDisputa formato, Integer grupos) {
        Campeonato c = new Campeonato("Copa Arena", null, Modalidade.FUTSAL, formato, grupos, 64,
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 30), organizadorId);
        ReflectionTestUtils.setField(c, "id", UUID.randomUUID());
        return c;
    }

    // Cria n times com id, e registra a inscrição aprovada de cada um.
    private List<Time> criarTimes(int quantidade) {
        List<Time> times = new ArrayList<>();
        for (int i = 1; i <= quantidade; i++) {
            Time time = new Time("Time " + i, "T" + i, Modalidade.FUTSAL, UUID.randomUUID());
            ReflectionTestUtils.setField(time, "id", UUID.randomUUID());
            times.add(time);

            Inscricao inscricao = mock(Inscricao.class);
            when(inscricao.getTime()).thenReturn(time);
            inscricoes.add(inscricao);
        }
        return times;
    }

    // Confrontos salvos, como "idMandante-idVisitante", na ordem da chave.
    private List<String> confrontos() {
        return partidas.stream()
                .sorted(Comparator.comparing(Partida::getPosicaoNaChave))
                .map(p -> p.getMandante().getId() + "-" + p.getVisitante().getId())
                .toList();
    }

    // Finaliza toda partida ainda aberta, dando a vitória ao mandante.
    private void finalizarPendentes() {
        partidas.stream()
                .filter(p -> p.getStatus() != StatusPartida.FINALIZADA)
                .forEach(p -> p.finalizar(p.getMandante().getId()));
    }

    // A partida de uma rodada e posição da chave.
    private Partida partidaDa(int rodada, int posicao) {
        return partidas.stream()
                .filter(p -> p.getRodada() == rodada && p.getPosicaoNaChave() != null
                        && p.getPosicaoNaChave() == posicao)
                .findFirst()
                .orElseThrow();
    }
}