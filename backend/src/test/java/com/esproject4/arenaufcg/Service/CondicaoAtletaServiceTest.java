package com.esproject4.arenaufcg.Service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import com.esproject4.arenaufcg.DTO.CondicaoAtletaResponseDTO;
import com.esproject4.arenaufcg.Model.Atleta;
import com.esproject4.arenaufcg.Model.Campeonato;
import com.esproject4.arenaufcg.Model.CondicaoAtleta;
import com.esproject4.arenaufcg.Model.FormatoDisputa;
import com.esproject4.arenaufcg.Model.Modalidade;
import com.esproject4.arenaufcg.Model.Partida;
import com.esproject4.arenaufcg.Model.Posicao;
import com.esproject4.arenaufcg.Model.Suspensao;
import com.esproject4.arenaufcg.Model.Time;
import com.esproject4.arenaufcg.Model.TipoSuspensao;
import com.esproject4.arenaufcg.Repository.AtletaRepository;
import com.esproject4.arenaufcg.Repository.PartidaRepository;
import com.esproject4.arenaufcg.Repository.SuspensaoRepository;

// Testes da condição do atleta (T15 - UC15) com banco H2: as contagens de partidas são consultas JPQL.
@DataJpaTest
class CondicaoAtletaServiceTest {

    private static final OffsetDateTime RODADA_1 = OffsetDateTime.of(2026, 12, 3, 19, 0, 0, 0, ZoneOffset.UTC);

    @Autowired
    private TestEntityManager em;

    @Autowired
    private AtletaRepository atletaRepository;

    @Autowired
    private PartidaRepository partidaRepository;

    @Autowired
    private SuspensaoRepository suspensaoRepository;

    private CondicaoAtletaService service;

    private Campeonato campeonato;
    private Time time;
    private Time adversario;
    private Atleta atleta;

    @BeforeEach
    void setUp() {
        service = new CondicaoAtletaService(atletaRepository, partidaRepository, suspensaoRepository);
        campeonato = novoCampeonato("Copa UFCG de Futsal 2026");
        time = em.persist(new Time("Computação FC", "CCFC", Modalidade.FUTSAL, UUID.randomUUID()));
        adversario = em.persist(new Time("Engenharia FC", "ENFC", Modalidade.FUTSAL, UUID.randomUUID()));
        atleta = em.persist(new Atleta(time, "Pedro Silva", null, LocalDate.of(2003, 5, 10), Posicao.ALA));
    }

    private Campeonato novoCampeonato(String nome) {
        return em.persist(new Campeonato(nome, null, Modalidade.FUTSAL, FormatoDisputa.PONTOS_CORRIDOS, null, 8,
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 12), UUID.randomUUID()));
    }

    // Partida do time na rodada n do campeonato (uma por dia a partir de RODADA_1).
    private Partida rodada(Campeonato doCampeonato, int n) {
        return em.persist(new Partida(doCampeonato, time, adversario, RODADA_1.plusDays(n - 1L), null));
    }

    private CondicaoAtletaResponseDTO condicao(Partida partida) {
        em.flush();
        return service.calcular(atleta, partida);
    }

    @Test
    void deveConsiderarAtletaAptoSemSuspensaoNemLesao() {
        Partida partida = rodada(campeonato, 1);

        CondicaoAtletaResponseDTO resposta = condicao(partida);

        assertEquals(CondicaoAtleta.APTO, resposta.condicao());
        assertNull(resposta.suspensaoId());
        assertNull(resposta.partidasRestantes());
        assertTrue(service.estaApto(atleta.getId(), partida.getId()));
    }

    @Test
    void deveLiberarAtletaDepoisDeCumprirASuspensao() {
        Partida origem = rodada(campeonato, 1);
        Partida segunda = rodada(campeonato, 2);
        Partida terceira = rodada(campeonato, 3);
        Partida quarta = rodada(campeonato, 4);
        Suspensao suspensao = em.persist(Suspensao.punicao(campeonato.getId(), atleta.getId(), null, 2,
                "Agressão ao árbitro.", origem.getDataHora(), campeonato.getOrganizadorId()));

        assertEquals(CondicaoAtleta.APTO, condicao(origem).condicao());

        CondicaoAtletaResponseDTO naSegunda = condicao(segunda);
        assertEquals(CondicaoAtleta.SUSPENSO, naSegunda.condicao());
        assertEquals(suspensao.getId(), naSegunda.suspensaoId());
        assertEquals(2, naSegunda.partidasRestantes());

        assertEquals(1, condicao(terceira).partidasRestantes());
        assertEquals(CondicaoAtleta.APTO, condicao(quarta).condicao());
        assertTrue(service.estaApto(atleta.getId(), quarta.getId()));
        assertFalse(service.estaApto(atleta.getId(), terceira.getId()));
    }

    @Test
    void naoDeveValerSuspensaoEmOutroCampeonato() {
        Campeonato outro = novoCampeonato("Copa Calouros 2026");
        Partida origem = rodada(campeonato, 1);
        Partida noOutro = rodada(outro, 2);
        em.persist(Suspensao.porCartao(origem, atleta.getId(), TipoSuspensao.CARTAO_VERMELHO));

        assertEquals(CondicaoAtleta.APTO, condicao(noOutro).condicao());
    }

    @Test
    void deveConsiderarLesionadoInapto() {
        Partida partida = rodada(campeonato, 1);
        atleta.marcarLesao(true);

        CondicaoAtletaResponseDTO resposta = condicao(partida);

        assertEquals(CondicaoAtleta.LESIONADO, resposta.condicao());
        assertFalse(service.estaApto(atleta.getId(), partida.getId()));
    }

    @Test
    void deveConsiderarAtletaDeTimeSuspensoInapto() {
        Partida origem = rodada(campeonato, 1);
        Partida seguinte = rodada(campeonato, 2);
        Suspensao doTime = em.persist(Suspensao.punicao(campeonato.getId(), null, time.getId(), 1,
                "W.O. na rodada anterior.", origem.getDataHora(), campeonato.getOrganizadorId()));

        CondicaoAtletaResponseDTO resposta = condicao(seguinte);

        assertEquals(CondicaoAtleta.SUSPENSO, resposta.condicao());
        assertEquals(doTime.getId(), resposta.suspensaoId());
    }
}
