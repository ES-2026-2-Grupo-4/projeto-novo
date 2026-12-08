package com.esproject4.arenaufcg.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;

import com.esproject4.arenaufcg.Exception.RegraNegocioException;
import com.esproject4.arenaufcg.Model.Campeonato;
import com.esproject4.arenaufcg.Model.FasePartida;
import com.esproject4.arenaufcg.Model.FormatoDisputa;
import com.esproject4.arenaufcg.Model.Modalidade;
import com.esproject4.arenaufcg.Model.Partida;
import com.esproject4.arenaufcg.Model.StatusPartida;
import com.esproject4.arenaufcg.Model.Time;

// Testes da Partida estendida na T07 (base do Claudio).
class PartidaTest {

    private Campeonato campeonato;
    private Time mandante;
    private Time visitante;

    @BeforeEach
    void setUp() {
        campeonato = new Campeonato("Copa Teste", null, Modalidade.FUTSAL, FormatoDisputa.MATA_MATA,
                null, 8, LocalDate.now().plusDays(10), LocalDate.now().plusDays(40), UUID.randomUUID());
        mandante = time("Computação FC", "CCFC");
        visitante = time("Engenharia EC", "ENG");
    }

    @Test
    void deveNascerAgendadaESemDataQuandoGerada() {
        Partida p = new Partida(campeonato, mandante, visitante, FasePartida.MATA_MATA, 1, null, 3);

        assertEquals(StatusPartida.AGENDADA, p.getStatus());
        assertNull(p.getDataHora());
        assertEquals(FasePartida.MATA_MATA, p.getFase());
        assertEquals(Integer.valueOf(1), p.getRodada());
        assertEquals(Integer.valueOf(3), p.getPosicaoNaChave());
    }

    @Test
    void deveConsiderarPartidaSemDataComoNaoIniciada() {
        Partida p = new Partida(campeonato, mandante, visitante, FasePartida.PONTOS_CORRIDOS, 1, null, null);

        assertFalse(p.jaComecou(OffsetDateTime.now()));
    }

    @Test
    void deveFinalizarComVencedorDaPartida() {
        Partida p = new Partida(campeonato, mandante, visitante, FasePartida.MATA_MATA, 1, null, 1);

        p.finalizar(visitante.getId());

        assertEquals(StatusPartida.FINALIZADA, p.getStatus());
        assertEquals(visitante.getId(), p.getVencedorId());
        assertEquals(mandante.getId(), p.getPerdedorId());
        assertTrue(p.jaComecou(OffsetDateTime.now()));
    }

    @Test
    void devePermitirEmpateNosPontosCorridos() {
        Partida p = new Partida(campeonato, mandante, visitante, FasePartida.PONTOS_CORRIDOS, 2, null, null);

        p.finalizar(null);

        assertEquals(StatusPartida.FINALIZADA, p.getStatus());
        assertNull(p.getVencedorId());
        assertNull(p.getPerdedorId());
    }

    @Test
    void deveRecusarEmpateNoMataMata() {
        Partida p = new Partida(campeonato, mandante, visitante, FasePartida.FINAL, 3, null, 1);

        RegraNegocioException erro = assertThrows(RegraNegocioException.class, () -> p.finalizar(null));
        assertEquals(HttpStatus.BAD_REQUEST, erro.getStatus());
        assertEquals("DADOS_INVALIDOS", erro.getCodigo());
    }

    @Test
    void deveRecusarVencedorQueNaoJogaAPartida() {
        Partida p = new Partida(campeonato, mandante, visitante, FasePartida.GRUPOS, 1, "A", null);

        RegraNegocioException erro = assertThrows(RegraNegocioException.class, () -> p.finalizar(UUID.randomUUID()));
        assertEquals("DADOS_INVALIDOS", erro.getCodigo());
    }

    @Test
    void deveRecusarFinalizarDuasVezes() {
        Partida p = new Partida(campeonato, mandante, visitante, FasePartida.GRUPOS, 1, "A", null);
        p.finalizar(mandante.getId());

        RegraNegocioException erro = assertThrows(RegraNegocioException.class, () -> p.finalizar(mandante.getId()));
        assertEquals(HttpStatus.CONFLICT, erro.getStatus());
        assertEquals("PARTIDA_NAO_EDITAVEL", erro.getCodigo());
    }

    @Test
    void deveRecusarMandanteIgualAoVisitante() {
        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> new Partida(campeonato, mandante, mandante, FasePartida.MATA_MATA, 1, null, 1));
        assertEquals("DADOS_INVALIDOS", erro.getCodigo());
    }

    private static Time time(String nome, String sigla) {
        Time t = new Time(nome, sigla, Modalidade.FUTSAL, UUID.randomUUID());
        ReflectionTestUtils.setField(t, "id", UUID.randomUUID());
        return t;
    }
}
