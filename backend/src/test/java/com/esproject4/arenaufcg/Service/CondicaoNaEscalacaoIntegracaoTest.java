package com.esproject4.arenaufcg.Service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import com.esproject4.arenaufcg.DTO.AtletaEscaladoRequestDTO;
import com.esproject4.arenaufcg.DTO.AtletaElegivelDTO;
import com.esproject4.arenaufcg.Exception.RegraNegocioException;
import com.esproject4.arenaufcg.Model.Atleta;
import com.esproject4.arenaufcg.Model.Campeonato;
import com.esproject4.arenaufcg.Model.AtletaElenco;
import com.esproject4.arenaufcg.Model.FormatoDisputa;
import com.esproject4.arenaufcg.Model.Inscricao;
import com.esproject4.arenaufcg.Model.Modalidade;
import com.esproject4.arenaufcg.Model.Partida;
import com.esproject4.arenaufcg.Model.Posicao;
import com.esproject4.arenaufcg.Model.Suspensao;
import com.esproject4.arenaufcg.Model.Time;
import com.esproject4.arenaufcg.Repository.AtletaElencoRepository;
import com.esproject4.arenaufcg.Repository.AtletaRepository;
import com.esproject4.arenaufcg.Repository.EscalacaoRepository;
import com.esproject4.arenaufcg.Repository.InscricaoRepository;
import com.esproject4.arenaufcg.Repository.PartidaRepository;
import com.esproject4.arenaufcg.Repository.SuspensaoRepository;

// Passo 4 (QA T15): integração real entre a condição do atleta (T15) e a escalação (T08).
// Usa a CondicaoAtletaService REAL (não mockada) dentro do EscalacaoAtletasService, com banco H2.
// Prova o contrato ConsultaCondicaoAtleta: atleta suspenso recebe 422 ATLETA_INAPTO ao ser
// escalado e não aparece na lista de elegíveis. NÃO toca nos testes da T08.
@DataJpaTest
class CondicaoNaEscalacaoIntegracaoTest {

    private static final OffsetDateTime AGORA = OffsetDateTime.of(2026, 12, 3, 19, 0, 0, 0, ZoneOffset.UTC);

    @Autowired
    private TestEntityManager em;

    @Autowired
    private AtletaRepository atletaRepository;
    @Autowired
    private PartidaRepository partidaRepository;
    @Autowired
    private SuspensaoRepository suspensaoRepository;
    @Autowired
    private EscalacaoRepository escalacaoRepository;
    @Autowired
    private InscricaoRepository inscricaoRepository;
    @Autowired
    private AtletaElencoRepository atletaElencoRepository;

    private EscalacaoAtletasService escalacaoService;

    private UUID dirigenteId;
    private Campeonato campeonato;
    private Time time;
    private Partida partida;
    private Inscricao inscricao;
    private Atleta suspenso;
    private Atleta apto;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(AGORA.toInstant(), ZoneOffset.UTC);
        CondicaoAtletaService condicao =
                new CondicaoAtletaService(atletaRepository, partidaRepository, suspensaoRepository);
        escalacaoService = new EscalacaoAtletasService(partidaRepository, escalacaoRepository,
                inscricaoRepository, atletaElencoRepository, new PermissaoPartida(), condicao, clock);

        dirigenteId = UUID.randomUUID();
        time = em.persist(new Time("Computação FC", "CCFC", Modalidade.FUTSAL, dirigenteId));
        Time adversario = em.persist(new Time("Engenharia FC", "ENFC", Modalidade.FUTSAL, UUID.randomUUID()));

        campeonato = em.persist(new Campeonato("Copa UFCG de Futsal 2026", null, Modalidade.FUTSAL,
                FormatoDisputa.PONTOS_CORRIDOS, null, 8,
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 12), UUID.randomUUID()));

        // Partida 2 dias à frente de AGORA: escalação ainda aberta.
        partida = em.persist(new Partida(campeonato, time, adversario, AGORA.plusDays(2), null));

        suspenso = em.persist(new Atleta(time, "Atleta Suspenso", null, LocalDate.of(2003, 5, 10), Posicao.ALA));
        apto = em.persist(new Atleta(time, "Atleta Apto", null, LocalDate.of(2002, 3, 1), Posicao.ALA));

        // Inscrição APROVADA do time no campeonato, com os dois atletas no elenco.
        inscricao = new Inscricao(campeonato, time);
        inscricao.aprovar(campeonato.getOrganizadorId());
        em.persist(inscricao);
        em.persist(new AtletaElenco(inscricao, suspenso, 7, Posicao.ALA));
        em.persist(new AtletaElenco(inscricao, apto, 9, Posicao.ALA));

        // Suspensão de 1 partida que começa antes da partida-alvo: vigente nela (nenhuma
        // partida do time acontece entre o início e a partida, então resta 1 a cumprir).
        em.persist(Suspensao.punicao(campeonato.getId(), suspenso.getId(), null, 1,
                "Agressão ao árbitro.", AGORA, campeonato.getOrganizadorId()));

        em.flush();
    }

    @Test
    void atletaSuspensoRecebe422AoSerEscalado() {
        RegraNegocioException ex = assertThrows(RegraNegocioException.class,
                () -> escalacaoService.adicionarOuAlterarAtleta(partida.getId(), time.getId(),
                        suspenso.getId(), new AtletaEscaladoRequestDTO(true, "ALA"), dirigenteId));

        assertEquals(422, ex.getStatus().value());
        assertEquals("ATLETA_INAPTO", ex.getCodigo());
    }

    @Test
    void atletaSuspensoNaoApareceNosElegiveisMasAptoSim() {
        List<AtletaElegivelDTO> elegiveis =
                escalacaoService.listarElegiveis(partida.getId(), time.getId(), dirigenteId);

        assertFalse(elegiveis.stream().anyMatch(e -> e.atletaId().equals(suspenso.getId())),
                "atleta suspenso não deveria estar entre os elegíveis");
        assertTrue(elegiveis.stream().anyMatch(e -> e.atletaId().equals(apto.getId())),
                "atleta apto deveria estar entre os elegíveis");
    }

    @Test
    void atletaAptoDoMesmoElencoEhEscaladoNormalmente() {
        var escalacao = escalacaoService.adicionarOuAlterarAtleta(partida.getId(), time.getId(),
                apto.getId(), new AtletaEscaladoRequestDTO(true, "ALA"), dirigenteId);

        assertTrue(escalacao.buscarAtleta(apto.getId()).isPresent());
    }
}
