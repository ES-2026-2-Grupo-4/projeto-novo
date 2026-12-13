package com.esproject4.arenaufcg.Service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import com.esproject4.arenaufcg.DTO.PunicaoRequestDTO;
import com.esproject4.arenaufcg.DTO.SuspensaoResponseDTO;
import com.esproject4.arenaufcg.Event.AtletaSuspensoEvent;
import com.esproject4.arenaufcg.Exception.RegraNegocioException;
import com.esproject4.arenaufcg.Model.Atleta;
import com.esproject4.arenaufcg.Model.AtletaElenco;
import com.esproject4.arenaufcg.Model.Campeonato;
import com.esproject4.arenaufcg.Model.FormatoDisputa;
import com.esproject4.arenaufcg.Model.Inscricao;
import com.esproject4.arenaufcg.Model.Modalidade;
import com.esproject4.arenaufcg.Model.Partida;
import com.esproject4.arenaufcg.Model.Posicao;
import com.esproject4.arenaufcg.Model.Suspensao;
import com.esproject4.arenaufcg.Model.Time;
import com.esproject4.arenaufcg.Model.TipoSuspensao;
import com.esproject4.arenaufcg.Repository.AtletaRepository;
import com.esproject4.arenaufcg.Repository.CampeonatoRepository;
import com.esproject4.arenaufcg.Repository.PartidaRepository;
import com.esproject4.arenaufcg.Repository.SuspensaoRepository;
import com.esproject4.arenaufcg.Repository.TimeRepository;

// T15 - UC15: punições do organizador, lista de suspensões ativas e revogação.
@DataJpaTest
class SuspensaoServiceTest {

    private static final OffsetDateTime AGORA = OffsetDateTime.of(2026, 12, 6, 12, 0, 0, 0, ZoneOffset.UTC);

    @Autowired
    private TestEntityManager em;

    @Autowired
    private SuspensaoRepository suspensaoRepository;

    @Autowired
    private CampeonatoRepository campeonatoRepository;

    @Autowired
    private AtletaRepository atletaRepository;

    @Autowired
    private TimeRepository timeRepository;

    @Autowired
    private PartidaRepository partidaRepository;

    private SuspensaoService service;

    // T13: guarda os eventos que o serviço publicou.
    private final List<Object> eventos = new ArrayList<>();

    private UUID organizadorId;
    private Campeonato campeonato;
    private Time time;
    private Time adversario;
    private Atleta atleta;

    @BeforeEach
    void setUp() {
        CondicaoAtletaService condicao = new CondicaoAtletaService(atletaRepository, partidaRepository,
                suspensaoRepository);
        service = new SuspensaoService(suspensaoRepository, campeonatoRepository, atletaRepository, timeRepository,
                condicao, Clock.fixed(AGORA.toInstant(), ZoneOffset.UTC), eventos::add);

        organizadorId = UUID.randomUUID();
        campeonato = novoCampeonato("Copa UFCG de Futsal 2026");
        time = em.persist(new Time("Computação FC", "CCFC", Modalidade.FUTSAL, UUID.randomUUID()));
        adversario = em.persist(new Time("Engenharia FC", "ENFC", Modalidade.FUTSAL, UUID.randomUUID()));
        atleta = em.persist(new Atleta(time, "Pedro Silva", null, LocalDate.of(2003, 5, 10), Posicao.ALA));

        Inscricao inscricao = new Inscricao(campeonato, time);
        inscricao.aprovar(organizadorId);
        em.persist(inscricao);
        em.persist(new AtletaElenco(inscricao, atleta, 10, Posicao.ALA));
        em.flush();
    }

    private Campeonato novoCampeonato(String nome) {
        Campeonato novo = new Campeonato(nome, null, Modalidade.FUTSAL, FormatoDisputa.PONTOS_CORRIDOS, null, 8,
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 12), organizadorId);
        novo.definirFaixaNumeros(1, 99);
        return em.persist(novo);
    }

    private static PunicaoRequestDTO punicaoDoAtleta(UUID atletaId, int partidas) {
        return new PunicaoRequestDTO(atletaId, null, partidas, "Agressão ao árbitro.");
    }

    private static void assertRegra(int status, String codigo, Executable acao) {
        RegraNegocioException ex = assertThrows(RegraNegocioException.class, acao);
        assertEquals(status, ex.getStatus().value());
        assertEquals(codigo, ex.getCodigo());
    }

    @Test
    void deveAplicarPunicaoPeloOrganizador() {
        SuspensaoResponseDTO resposta = service.aplicarPunicao(campeonato.getId(),
                punicaoDoAtleta(atleta.getId(), 2), organizadorId);

        assertEquals(TipoSuspensao.PUNICAO, resposta.tipo());
        assertEquals(2, resposta.partidas());
        assertEquals(2, resposta.partidasRestantes());
        assertEquals(atleta.getId(), resposta.atletaId());
        assertEquals(AGORA, resposta.inicio());
        Suspensao salva = suspensaoRepository.findById(resposta.id()).orElseThrow();
        assertEquals(organizadorId, salva.getCriadoPor());
        assertEquals(List.of(new AtletaSuspensoEvent(atleta.getId(), campeonato.getId(), 2)), eventos);
    }

    @Test
    void deveLancarExcecaoQuandoUsuarioNaoForOrganizador() {
        UUID outroUsuario = UUID.randomUUID();
        assertRegra(403, "ACESSO_NEGADO", () -> service.aplicarPunicao(campeonato.getId(),
                punicaoDoAtleta(atleta.getId(), 1), outroUsuario));

        SuspensaoResponseDTO aplicada = service.aplicarPunicao(campeonato.getId(),
                punicaoDoAtleta(atleta.getId(), 1), organizadorId);
        assertRegra(403, "ACESSO_NEGADO", () -> service.revogar(aplicada.id(), outroUsuario));
    }

    @Test
    void deveLancarExcecaoQuandoPunicaoNaoTiverUmAlvo() {
        assertRegra(422, "ALVO_INVALIDO", () -> service.aplicarPunicao(campeonato.getId(),
                new PunicaoRequestDTO(null, null, 1, "Sem alvo."), organizadorId));
        assertRegra(422, "ALVO_INVALIDO", () -> service.aplicarPunicao(campeonato.getId(),
                new PunicaoRequestDTO(atleta.getId(), time.getId(), 1, "Dois alvos."), organizadorId));
        assertTrue(eventos.isEmpty());
    }

    @Test
    void deveRevogarSuspensao() {
        SuspensaoResponseDTO aplicada = service.aplicarPunicao(campeonato.getId(),
                punicaoDoAtleta(atleta.getId(), 1), organizadorId);

        service.revogar(aplicada.id(), organizadorId);
        em.flush();

        Suspensao noBanco = suspensaoRepository.findById(aplicada.id()).orElseThrow();
        assertFalse(noBanco.isAtiva());
        assertRegra(404, "NAO_ENCONTRADO", () -> service.revogar(aplicada.id(), organizadorId));
    }

    @Test
    void deveListarApenasSuspensoesAtivasDoCampeonato() {
        // ativa e não cumprida: aparece
        SuspensaoResponseDTO ativa = service.aplicarPunicao(campeonato.getId(),
                punicaoDoAtleta(atleta.getId(), 1), organizadorId);
        // revogada: não aparece
        SuspensaoResponseDTO revogada = service.aplicarPunicao(campeonato.getId(),
                punicaoDoAtleta(atleta.getId(), 1), organizadorId);
        service.revogar(revogada.id(), organizadorId);
        // cumprida: o time jogou depois do início
        em.persist(Suspensao.punicao(campeonato.getId(), atleta.getId(), null, 1, "Antiga.",
                AGORA.minusDays(3), organizadorId));
        em.persist(new Partida(campeonato, time, adversario, AGORA.minusDays(1), null));
        // de outro campeonato: não aparece
        Campeonato outro = novoCampeonato("Copa Calouros 2026");
        em.persist(Suspensao.punicao(outro.getId(), atleta.getId(), null, 1, "Outro campeonato.",
                AGORA, organizadorId));
        em.flush();

        List<SuspensaoResponseDTO> lista = service.listarAtivas(campeonato.getId(), organizadorId);

        assertEquals(1, lista.size());
        assertEquals(ativa.id(), lista.get(0).id());
        assertEquals(1, lista.get(0).partidasRestantes());
    }
}
