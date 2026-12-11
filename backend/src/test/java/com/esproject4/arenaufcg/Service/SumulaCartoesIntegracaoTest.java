package com.esproject4.arenaufcg.Service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import com.esproject4.arenaufcg.DTO.*;
import com.esproject4.arenaufcg.Exception.RegraNegocioException;
import com.esproject4.arenaufcg.Model.*;
import com.esproject4.arenaufcg.Repository.*;

@DataJpaTest
@Import({
    SumulaService.class,
    CartaoService.class,
    EstatisticaPartidaService.class,
    ClassificacaoService.class
})
class SumulaCartoesIntegracaoTest {

    @Autowired
    private TestEntityManager em;

    @Autowired
    private SumulaService sumulaService;

    @Autowired
    private CartaoRecebidoRepository cartaoRepository;

    @Autowired
    private SuspensaoRepository suspensaoRepository;

    @Autowired
    private SumulaRepository sumulaRepository;

    @Autowired
    private PartidaRepository partidaRepository;

    @MockitoBean
    private AuthService authService;

    private static final String TOKEN = "Bearer token-teste";

    private UUID arbitroId;
    private Campeonato campeonato;
    private Time mandante;
    private Time visitante;
    private Atleta atleta;

    @BeforeEach
    void configurar() {
        arbitroId = UUID.randomUUID();

        mandante = em.persist(new Time(
                "Computacao FC",
                "CCFC",
                Modalidade.FUTSAL,
                UUID.randomUUID()));

        visitante = em.persist(new Time(
                "Engenharia FC",
                "ENFC",
                Modalidade.FUTSAL,
                UUID.randomUUID()));

        campeonato = em.persist(new Campeonato(
                "Copa UFCG",
                null,
                Modalidade.FUTSAL,
                FormatoDisputa.PONTOS_CORRIDOS,
                null,
                8,
                LocalDate.now().minusDays(10),
                LocalDate.now().plusDays(10),
                UUID.randomUUID()));

        atleta = em.persist(new Atleta(
                mandante,
                "Atleta Teste",
                null,
                LocalDate.of(2003, 5, 10),
                Posicao.ALA));

        Inscricao inscricao = new Inscricao(campeonato, mandante);

        inscricao.aprovar(campeonato.getOrganizadorId());

        em.persist(inscricao);

        em.persist(new AtletaElenco(
                inscricao, atleta, 10, Posicao.ALA));

        Inscricao inscricaoVisitante =
                new Inscricao(campeonato, visitante);

        inscricaoVisitante.aprovar(
                campeonato.getOrganizadorId());

        em.persist(inscricaoVisitante);

        when(authService.getSessionUser(TOKEN))
                .thenReturn(new UserResponseDTO(
                        arbitroId,
                        "Arbitro Teste",
                        "arbitro@teste.com",
                        UserRole.ARBITRO,
                        true,
                        OffsetDateTime.now()));

        em.flush();
    }

    @Test
    void deveRegistrarCartaoVermelhoEGerarSuspensaoAoEncerrarSumula() {

        Partida partida = criarPartida(
                OffsetDateTime.now().minusHours(2));

        registrarRascunho(
                partida, TipoEventoPartida.CARTAO_VERMELHO);

        // O rascunho ainda não gera punições.
        assertEquals(0, contarCartoes(TipoCartao.VERMELHO));
        assertTrue(buscarSuspensoes().isEmpty());

        sumulaService.finalizar(partida.getId(), TOKEN);

        em.flush();
        em.clear();

        assertEquals(1, contarCartoes(TipoCartao.VERMELHO));

        List<Suspensao> suspensoes = buscarSuspensoes();

        assertEquals(1, suspensoes.size());

        Suspensao suspensao = suspensoes.get(0);

        assertEquals(atleta.getId(), suspensao.getAtletaId());
        assertEquals(partida.getId(), suspensao.getPartidaOrigemId());
        assertEquals(TipoSuspensao.CARTAO_VERMELHO, suspensao.getTipo());
        assertEquals(1, suspensao.getPartidas());
        assertTrue(suspensao.isAtiva());

        Sumula sumula = sumulaRepository
                .findByPartidaId(partida.getId())
                .orElseThrow();

        assertEquals(StatusSumula.ENCERRADA, sumula.getStatus());

        Partida partidaEncerrada = partidaRepository
                .findById(partida.getId())
                .orElseThrow();

        assertEquals(StatusPartida.FINALIZADA,
                partidaEncerrada.getStatus());

        RegraNegocioException ex = assertThrows(
                RegraNegocioException.class,
                () -> sumulaService.finalizar(
                        partida.getId(), TOKEN));

        assertEquals("SUMULA_JA_ENCERRADA", ex.getCodigo());

        // O segundo encerramento não duplica cartões ou suspensões.
        assertEquals(1, contarCartoes(TipoCartao.VERMELHO));
        assertEquals(1, buscarSuspensoes().size());
    }

    @Test
    void deveGerarSuspensaoAposTresCartoesAmarelos() {

        OffsetDateTime agora = OffsetDateTime.now();

        Partida primeira = criarPartida(agora.minusDays(3));
        Partida segunda = criarPartida(agora.minusDays(2));
        Partida terceira = criarPartida(agora.minusDays(1));

        registrarRascunho(
                primeira, TipoEventoPartida.CARTAO_AMARELO);

        sumulaService.finalizar(primeira.getId(), TOKEN);

        assertEquals(1, contarCartoes(TipoCartao.AMARELO));
        assertTrue(buscarSuspensoes().isEmpty());

        registrarRascunho(
                segunda, TipoEventoPartida.CARTAO_AMARELO);

        sumulaService.finalizar(segunda.getId(), TOKEN);

        assertEquals(2, contarCartoes(TipoCartao.AMARELO));
        assertTrue(buscarSuspensoes().isEmpty());

        registrarRascunho(
                terceira, TipoEventoPartida.CARTAO_AMARELO);

        sumulaService.finalizar(terceira.getId(), TOKEN);

        em.flush();
        em.clear();

        assertEquals(3, contarCartoes(TipoCartao.AMARELO));

        List<Suspensao> suspensoes = buscarSuspensoes();

        assertEquals(1, suspensoes.size());

        Suspensao suspensao = suspensoes.get(0);

        assertEquals(atleta.getId(), suspensao.getAtletaId());
        assertEquals(terceira.getId(), suspensao.getPartidaOrigemId());
        assertEquals(TipoSuspensao.ACUMULO_AMARELOS, suspensao.getTipo());
        assertEquals(1, suspensao.getPartidas());
        assertTrue(suspensao.isAtiva());
    }

    private Partida criarPartida(OffsetDateTime dataHora) {

        Partida partida = new Partida(
                campeonato, mandante, visitante,
                dataHora, null);

        partida.definirArbitro(arbitroId);

        em.persist(partida);

        Escalacao escalacao = new Escalacao(partida, mandante);

        escalacao.adicionarOuAlterarAtleta(
                atleta.getId(),
                10,
                "ALA",
                true,
                dataHora.minusHours(1));

        em.persist(escalacao);
        em.flush();

        return partida;
    }

    private void registrarRascunho(
            Partida partida,
            TipoEventoPartida tipo) {

        EventoPartidaDTO evento = new EventoPartidaDTO(
                tipo,
                15,
                1,
                1,
                mandante.getId(),
                atleta.getId(),
                null,
                null);

        RegistrarSumulaRequestDTO request =
                new RegistrarSumulaRequestDTO(
                        0, 0, List.of(), null, List.of(evento));

        sumulaService.salvarRascunho(
                partida.getId(), request, TOKEN);
    }

    private long contarCartoes(TipoCartao tipo) {
        return cartaoRepository
                .countByCampeonatoIdAndAtletaIdAndTipo(
                        campeonato.getId(), atleta.getId(), tipo);
    }

    private List<Suspensao> buscarSuspensoes() {
        return suspensaoRepository
                .findByCampeonatoIdAndAtivaTrueOrderByCriadoEmDesc(
                        campeonato.getId());
    }
}