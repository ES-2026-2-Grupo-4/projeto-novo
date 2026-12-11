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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.esproject4.arenaufcg.Controller.SumulaController;
import com.esproject4.arenaufcg.Controller.ClassificacaoController;
import com.esproject4.arenaufcg.Controller.EstatisticaPartidaController;
import com.esproject4.arenaufcg.Controller.GlobalExceptionHandler;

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

    @Autowired
    private EstatisticaPartidaService estatisticaService;

    @Autowired
    private ClassificacaoService classificacaoService;

    private MockMvc mockMvc;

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

        mockMvc = MockMvcBuilders.standaloneSetup(
            new SumulaController(sumulaService),
            new EstatisticaPartidaController(estatisticaService),
            new ClassificacaoController(classificacaoService))
            .setControllerAdvice(new GlobalExceptionHandler())
            .build();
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

    @Test
    void deveExecutarFluxoCompletoDosEndpointsDaT09() throws Exception {

        Partida partida = criarPartida(
                OffsetDateTime.now().minusHours(2));

        String url = "/api/v1/matches/" + partida.getId();

        String jsonSumula = """
                {
                    "golsMandante": 1,
                    "golsVisitante": 0,
                    "parciais": [],
                    "observacoes": "Partida sem ocorrencias",
                    "eventos": [
                        {
                            "tipo": "GOL",
                            "minuto": 15,
                            "periodo": 1,
                            "valor": 1,
                            "equipeId": "%s",
                            "jogadorId": "%s"
                        }
                    ]
                }
                """.formatted(mandante.getId(), atleta.getId());

        // 1. Cadastrar súmula em rascunho.
        mockMvc.perform(post(url + "/scoresheet")
                .header("Authorization", TOKEN)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonSumula))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.partidaId")
                        .value(partida.getId().toString()))
                .andExpect(jsonPath("$.status").value("RASCUNHO"))
                .andExpect(jsonPath("$.golsMandante").value(1))
                .andExpect(jsonPath("$.golsVisitante").value(0))
                .andExpect(jsonPath("$.eventos.length()").value(1));

        // 2. Consultar súmula em rascunho como árbitro.
        mockMvc.perform(get(url + "/scoresheet")
                .header("Authorization", TOKEN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RASCUNHO"));

        // 3. Encerrar súmula.
        mockMvc.perform(post(url + "/scoresheet/finalize")
                .header("Authorization", TOKEN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ENCERRADA"))
                .andExpect(jsonPath("$.encerradaEm").isNotEmpty());

        // Consultar publicamente a súmula encerrada.
        mockMvc.perform(get(url + "/scoresheet"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ENCERRADA"));

        // 4. Atualizar estatísticas coletivas.
        String jsonEstatisticas = """
                {
                    "timeId": "%s",
                    "posseBola": 60,
                    "finalizacoes": 10,
                    "finalizacoesNoGol": 5,
                    "escanteios": 3
                }
                """.formatted(mandante.getId());

        mockMvc.perform(put(url + "/statistics")
                .header("Authorization", TOKEN)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonEstatisticas))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.posseBola").value(60))
                .andExpect(jsonPath("$.finalizacoes").value(10))
                .andExpect(jsonPath("$.finalizacoesNoGol").value(5));

        // 5. Consultar publicamente as estatísticas.
        mockMvc.perform(get(url + "/statistics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.partidaId")
                        .value(partida.getId().toString()))
                .andExpect(jsonPath("$.individuais.length()").value(1))
                .andExpect(jsonPath("$.individuais[0].golsOuPontos")
                        .value(1))
                .andExpect(jsonPath("$.coletivas.length()").value(2));

        // 6. Consultar publicamente a classificação.
        mockMvc.perform(get("/api/v1/championships/"
                + campeonato.getId() + "/standings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].posicao").value(1))
                .andExpect(jsonPath("$[0].equipeId")
                        .value(mandante.getId().toString()))
                .andExpect(jsonPath("$[0].pontos").value(3))
                .andExpect(jsonPath("$[1].pontos").value(0));

        // Impedir alterações após o encerramento.
        mockMvc.perform(post(url + "/scoresheet")
                .header("Authorization", TOKEN)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonSumula))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo")
                        .value("SUMULA_JA_ENCERRADA"));
    }

    @Test
    void deveRetornar403ParaUsuarioNaoAutorizado() throws Exception {

        Partida partida = criarPartida(
                OffsetDateTime.now().minusHours(2));

        when(authService.getSessionUser(TOKEN))
                .thenReturn(new UserResponseDTO(
                        UUID.randomUUID(),
                        "Dirigente Teste",
                        "dirigente@teste.com",
                        UserRole.DIRIGENTE,
                        true,
                        OffsetDateTime.now()));

        mockMvc.perform(post("/api/v1/matches/"
                + partida.getId() + "/scoresheet")
                .header("Authorization", TOKEN)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "golsMandante": 1,
                            "golsVisitante": 0,
                            "eventos": []
                        }
                        """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo")
                        .value("ACESSO_NEGADO"));
    }

    @Test
    void deveRetornar422ParaEventoIncompativel() throws Exception {

        Partida partida = criarPartida(
                OffsetDateTime.now().minusHours(2));

        mockMvc.perform(post("/api/v1/matches/"
                + partida.getId() + "/scoresheet")
                .header("Authorization", TOKEN)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "golsMandante": 1,
                            "golsVisitante": 0,
                            "eventos": [
                                {
                                    "tipo": "BLOQUEIO",
                                    "minuto": 15,
                                    "periodo": 1,
                                    "valor": 1,
                                    "equipeId": "%s",
                                    "jogadorId": "%s"
                                }
                            ]
                        }
                        """.formatted(mandante.getId(), atleta.getId())))
                .andExpect(status().is(422))
                .andExpect(jsonPath("$.codigo")
                        .value("EVENTO_INCOMPATIVEL_MODALIDADE"));
    }

    @Test
    void deveRetornar422ParaAtletaNaoRelacionado() throws Exception {

        Partida partida = criarPartida(
                OffsetDateTime.now().minusHours(2));

        mockMvc.perform(post("/api/v1/matches/"
                + partida.getId() + "/scoresheet")
                .header("Authorization", TOKEN)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "golsMandante": 1,
                            "golsVisitante": 0,
                            "eventos": [
                                {
                                    "tipo": "GOL",
                                    "minuto": 15,
                                    "periodo": 1,
                                    "valor": 1,
                                    "equipeId": "%s",
                                    "jogadorId": "%s"
                                }
                            ]
                        }
                        """.formatted(
                                mandante.getId(),
                                UUID.randomUUID())))
                .andExpect(status().is(422))
                .andExpect(jsonPath("$.codigo")
                        .value("ATLETA_NAO_RELACIONADO"));
    }

    @Test
    void deveRetornar422ParaMetricaInvalida() throws Exception {

        Partida partida = criarPartida(
                OffsetDateTime.now().minusHours(2));

        mockMvc.perform(put("/api/v1/matches/"
                + partida.getId() + "/statistics")
                .header("Authorization", TOKEN)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "timeId": "%s",
                            "impedimentos": 5
                        }
                        """.formatted(mandante.getId())))
                .andExpect(status().is(422))
                .andExpect(jsonPath("$.codigo")
                        .value("METRICA_INVALIDA_MODALIDADE"));
    }

    @Test
    void deveRetornar422ParaFormatoSemTabela() throws Exception {

        Campeonato mataMata = em.persist(new Campeonato(
                "Copa Eliminatoria",
                null,
                Modalidade.FUTSAL,
                FormatoDisputa.MATA_MATA,
                null,
                8,
                LocalDate.now().minusDays(10),
                LocalDate.now().plusDays(10),
                UUID.randomUUID()));

        em.flush();

        mockMvc.perform(get("/api/v1/championships/"
                + mataMata.getId() + "/standings"))
                .andExpect(status().is(422))
                .andExpect(jsonPath("$.codigo")
                        .value("FORMATO_SEM_TABELA"));
    }

    @Test
    void deveRetornar422ParaPlacarInvalidoNoBasquete() throws Exception {

        Campeonato campeonatoBasquete = em.persist(new Campeonato(
                "Copa Basquete",
                null,
                Modalidade.BASQUETE,
                FormatoDisputa.PONTOS_CORRIDOS,
                null,
                8,
                LocalDate.now().minusDays(10),
                LocalDate.now().plusDays(10),
                UUID.randomUUID()));

        Time timeA = em.persist(new Time(
                "Basquete A", "BSA",
                Modalidade.BASQUETE, UUID.randomUUID()));

        Time timeB = em.persist(new Time(
                "Basquete B", "BSB",
                Modalidade.BASQUETE, UUID.randomUUID()));

        Partida partida = new Partida(
                campeonatoBasquete,
                timeA,
                timeB,
                OffsetDateTime.now().minusHours(2),
                null);

        partida.definirArbitro(arbitroId);

        em.persist(partida);
        em.flush();

        String url = "/api/v1/matches/" + partida.getId()
                + "/scoresheet";

        mockMvc.perform(post(url)
                .header("Authorization", TOKEN)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "golsMandante": 70,
                            "golsVisitante": 70,
                            "eventos": []
                        }
                        """))
                .andExpect(status().isOk());

        mockMvc.perform(post(url + "/finalize")
                .header("Authorization", TOKEN))
                .andExpect(status().is(422))
                .andExpect(jsonPath("$.codigo")
                        .value("PLACAR_INVALIDO_MODALIDADE"));
    }

    @Test
    void deveAtualizarEstatisticasIndividuaisPorHttp() throws Exception {

        Partida partida = criarPartida(
                OffsetDateTime.now().minusHours(2));

        String url = "/api/v1/matches/" + partida.getId()
                + "/statistics";

        String json = """
                {
                    "timeId": "%s",
                    "atletaId": "%s",
                    "golsOuPontos": 0,
                    "assistencias": 2,
                    "faltas": 1,
                    "defesas": 3,
                    "bloqueios": 0,
                    "desarmes": 4,
                    "cartoesAmarelos": 0,
                    "cartoesVermelhos": 0
                }
                """.formatted(mandante.getId(), atleta.getId());

        mockMvc.perform(put(url)
                .param("tipo", "individual")
                .header("Authorization", TOKEN)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.atletaId")
                        .value(atleta.getId().toString()))
                .andExpect(jsonPath("$.assistencias").value(2))
                .andExpect(jsonPath("$.faltas").value(1))
                .andExpect(jsonPath("$.defesas").value(3))
                .andExpect(jsonPath("$.desarmes").value(4))
                .andExpect(jsonPath("$.origem").value("MANUAL"));

        em.flush();
        em.clear();

        mockMvc.perform(get(url))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.individuais.length()").value(1))
                .andExpect(jsonPath("$.individuais[0].assistencias").value(2))
                .andExpect(jsonPath("$.individuais[0].defesas").value(3))
                .andExpect(jsonPath("$.individuais[0].origem")
                        .value("MANUAL"))
                .andExpect(jsonPath("$.coletivas.length()").value(2));
    }
}