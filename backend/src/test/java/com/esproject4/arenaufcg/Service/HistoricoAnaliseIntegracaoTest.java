package com.esproject4.arenaufcg.Service;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.time.Clock;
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
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.esproject4.arenaufcg.Controller.AnaliseEstatisticaController;
import com.esproject4.arenaufcg.Controller.HistoricoController;
import com.esproject4.arenaufcg.Controller.GlobalExceptionHandler;

import com.esproject4.arenaufcg.DTO.*;
import com.esproject4.arenaufcg.Model.*;

@DataJpaTest
@Import({
    HistoricoService.class,
    AnaliseEstatisticaService.class,
    SumulaService.class,
    EstatisticaPartidaService.class,
    ClassificacaoService.class,
    CartaoService.class
})
class HistoricoAnaliseIntegracaoTest {

    @Autowired
    private TestEntityManager em;

    @Autowired
    private HistoricoService historicoService;

    @Autowired
    private AnaliseEstatisticaService analiseService;

    @Autowired
    private SumulaService sumulaService;

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private Clock clock;

    private static final String TOKEN = "Bearer token-teste";

    private UUID arbitroId;
    private Campeonato campeonato;
    private Time mandante;
    private Time visitante;
    private Atleta atleta;
    private Local local;

    private MockMvc mockMvc;

    @BeforeEach
    void configurar() {

        arbitroId = UUID.randomUUID();

        local = em.persist(new Local(
                "Ginasio Teste",
                "Campus UFCG",
                TipoLocal.GINASIO));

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

        atleta = em.persist(new Atleta(
                mandante,
                "Atleta Teste",
                null,
                LocalDate.of(2003, 5, 10),
                Posicao.ALA));

        campeonato = criarCampeonato("Copa UFCG");

        when(authService.getSessionUser(TOKEN))
                .thenReturn(new UserResponseDTO(
                        arbitroId,
                        "Arbitro Teste",
                        "arbitro@teste.com",
                        UserRole.ARBITRO,
                        true,
                        OffsetDateTime.now()));

        mockMvc = MockMvcBuilders.standaloneSetup(
                new HistoricoController(historicoService),
                new AnaliseEstatisticaController(analiseService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        em.flush();
    }

    @Test
    void deveConsultarHistoricosVazios() throws Exception {

        mockMvc.perform(get("/api/v1/teams/"
                + mandante.getId() + "/history"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalCampeonatos").value(0))
                .andExpect(jsonPath("$.totalTitulos").value(0));

        mockMvc.perform(get("/api/v1/athletes/"
                + atleta.getId() + "/history"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalTimes").value(0))
                .andExpect(jsonPath("$.totalTitulos").value(0));
    }

    @Test
    void deveGerarAnaliseEstatisticaTime() throws Exception {

        finalizarPartida(campeonato, true);

        em.flush();
        em.clear();

        mockMvc.perform(get("/api/v1/championships/"
                + campeonato.getId()
                + "/analytics/teams/"
                + mandante.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.jogos").value(1))
                .andExpect(jsonPath("$.modalidade").value("FUTSAL"))
                .andExpect(jsonPath("$.metricas.aproveitamento").value(100.0))
                .andExpect(jsonPath("$.metricas.mediaGolsPro").value(1.0))
                .andExpect(jsonPath("$.metricas.mediaGolsContra").value(0.0))
                .andExpect(jsonPath("$.metricas.saldoGols").value(1));
    }

    @Test
    void deveGerarAnaliseEstatisticaAtleta() throws Exception {

        finalizarPartida(campeonato, true);

        em.flush();
        em.clear();

        mockMvc.perform(get("/api/v1/championships/"
                + campeonato.getId()
                + "/analytics/athletes/"
                + atleta.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.jogos").value(1))
                .andExpect(jsonPath("$.modalidade").value("FUTSAL"))
                .andExpect(jsonPath("$.metricas.gols").value(1))
                .andExpect(jsonPath("$.metricas.assistencias").value(0))
                .andExpect(jsonPath("$.metricas.mediaGols").value(1.0));
    }

    @Test
    void deveCompararDesempenhoEntreCampeonatos() throws Exception {

        finalizarPartida(campeonato, true);

        campeonato.finalizar();

        Campeonato segundaEdicao =
                criarCampeonato("Copa UFCG Segunda Edicao");

        finalizarPartida(segundaEdicao, false);

        em.flush();
        em.clear();

        String ids = campeonato.getId()
                + "," + segundaEdicao.getId();

        mockMvc.perform(get("/api/v1/analytics/compare")
                .param("targetType", "TEAM")
                .param("targetId", mandante.getId().toString())
                .param("championshipIds", ids))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.targetType").value("TEAM"))
                .andExpect(jsonPath("$.campeonatos.length()").value(2))
                .andExpect(jsonPath(
                        "$.campeonatos[0].metricas.mediaGolsPro").value(1.0))
                .andExpect(jsonPath(
                        "$.campeonatos[1].metricas.mediaGolsPro").value(0.0));

        mockMvc.perform(get("/api/v1/analytics/compare")
                .param("targetType", "ATHLETE")
                .param("targetId", atleta.getId().toString())
                .param("championshipIds", ids))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.targetType").value("ATHLETE"))
                .andExpect(jsonPath("$.campeonatos.length()").value(2))
                .andExpect(jsonPath(
                        "$.campeonatos[0].metricas.gols").value(1))
                .andExpect(jsonPath(
                        "$.campeonatos[1].metricas.gols").value(0));
    }

    @Test
    void deveRejeitarComparacaoEntreModalidadesDiferentes()
            throws Exception {

        Campeonato basquete = em.persist(new Campeonato(
                "Copa Basquete",
                null,
                Modalidade.BASQUETE,
                FormatoDisputa.PONTOS_CORRIDOS,
                null,
                8,
                LocalDate.now().minusDays(10),
                LocalDate.now().plusDays(10),
                UUID.randomUUID()));

        em.flush();

        mockMvc.perform(get("/api/v1/analytics/compare")
                .param("targetType", "TEAM")
                .param("targetId", mandante.getId().toString())
                .param("championshipIds",
                        campeonato.getId() + "," + basquete.getId()))
                .andExpect(status().is(422))
                .andExpect(jsonPath("$.codigo")
                        .value("MODALIDADES_INCOMPATIVEIS_COMPARACAO"));
    }

    @Test
    void deveRejeitarAnaliseComDadosInsuficientes()
            throws Exception {

        mockMvc.perform(get("/api/v1/championships/"
                + campeonato.getId()
                + "/analytics/teams/"
                + mandante.getId()))
                .andExpect(status().is(422))
                .andExpect(jsonPath("$.codigo")
                        .value("DADOS_INSUFICIENTES_ANALISE"));
    }

    @Test
    void deveConsolidarHistoricoETitulosSemDuplicidade()
            throws Exception {

        historicoService.registrarPassagemAtleta(
                atleta,
                mandante,
                campeonato,
                OffsetDateTime.now().minusDays(5));

        finalizarPartida(campeonato, true);

        campeonato.finalizar();

        em.flush();

        UUID campeonatoId = campeonato.getId();

        historicoService.consolidarHistoricoCampeonato(campeonatoId);

        em.flush();
        em.clear();

        // Repetir a consolidação não deve duplicar campanhas ou títulos.
        historicoService.consolidarHistoricoCampeonato(campeonatoId);

        em.flush();
        em.clear();

        mockMvc.perform(get("/api/v1/teams/"
                + mandante.getId() + "/history"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalCampeonatos").value(1))
                .andExpect(jsonPath("$.totalTitulos").value(1))
                .andExpect(jsonPath("$.campeonatos.length()").value(1));

        mockMvc.perform(get("/api/v1/teams/"
                + visitante.getId() + "/history"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalCampeonatos").value(1))
                .andExpect(jsonPath("$.totalTitulos").value(0));

        mockMvc.perform(get("/api/v1/athletes/"
                + atleta.getId() + "/history"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalTitulos").value(1))
                .andExpect(jsonPath("$.titulos.length()").value(1));
    }

    private Campeonato criarCampeonato(String nome) {

        Campeonato novo = new Campeonato(
                nome,
                null,
                Modalidade.FUTSAL,
                FormatoDisputa.PONTOS_CORRIDOS,
                null,
                8,
                LocalDate.now().minusDays(10),
                LocalDate.now().plusDays(10),
                UUID.randomUUID());

        novo.definirLocais(List.of(local));
        novo.abrirInscricoes();

        em.persist(novo);

        Inscricao inscricaoMandante =
                new Inscricao(novo, mandante);

        novo.reservarVaga();
        inscricaoMandante.aprovar(novo.getOrganizadorId());

        em.persist(inscricaoMandante);

        Inscricao inscricaoVisitante =
                new Inscricao(novo, visitante);

        novo.reservarVaga();
        inscricaoVisitante.aprovar(novo.getOrganizadorId());

        em.persist(inscricaoVisitante);

        em.persist(new AtletaElenco(
                inscricaoMandante,
                atleta,
                10,
                Posicao.ALA));

        novo.encerrarInscricoes();
        novo.iniciar();

        em.flush();

        return novo;
    }

    private void finalizarPartida(
            Campeonato campeonato,
            boolean marcarGol) {

        OffsetDateTime dataHora =
                OffsetDateTime.now().minusHours(2);

        Partida partida = new Partida(
                campeonato,
                mandante,
                visitante,
                dataHora,
                local.getId());

        partida.definirArbitro(arbitroId);

        em.persist(partida);

        Escalacao escalacao = new Escalacao(
                partida, mandante);

        escalacao.adicionarOuAlterarAtleta(
                atleta.getId(),
                10,
                "ALA",
                true,
                dataHora.minusHours(1));

        em.persist(escalacao);

        em.flush();

        int gols = 0;
        List<EventoPartidaDTO> eventos = List.of();

        if (marcarGol) {

            gols = 1;

            EventoPartidaDTO evento = new EventoPartidaDTO(
                    TipoEventoPartida.GOL,
                    15,
                    1,
                    1,
                    mandante.getId(),
                    atleta.getId(),
                    null,
                    null);

            eventos = List.of(evento);
        }

        RegistrarSumulaRequestDTO request =
                new RegistrarSumulaRequestDTO(
                        gols,
                        0,
                        List.of(),
                        null,
                        eventos);

        sumulaService.salvarRascunho(
                partida.getId(), request, TOKEN);

        sumulaService.finalizar(
                partida.getId(), TOKEN);

        em.flush();
    }
}