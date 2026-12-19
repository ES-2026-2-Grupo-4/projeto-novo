package com.esproject4.arenaufcg.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;

import com.esproject4.arenaufcg.Exception.RegraNegocioException;
import com.esproject4.arenaufcg.Model.Campeonato;
import com.esproject4.arenaufcg.Model.FormatoDisputa;
import com.esproject4.arenaufcg.Model.Modalidade;
import com.esproject4.arenaufcg.Model.Partida;
import com.esproject4.arenaufcg.Model.StatusPartida;
import com.esproject4.arenaufcg.Model.Time;

// Regras da entidade Partida. Mata Partida:77 (times diferentes pelo id) e :102 (árbitro só com partida agendada).
class PartidaTest {

    private static final OffsetDateTime HORARIO = OffsetDateTime.of(2026, 12, 20, 19, 0, 0, 0, ZoneOffset.ofHours(-3));

    private Campeonato campeonato;
    private Time mandante;
    private Time visitante;

    @BeforeEach
    void setUp() {
        campeonato = new Campeonato("Copa UFCG", null, Modalidade.FUTSAL, FormatoDisputa.PONTOS_CORRIDOS,
                null, 4, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31), UUID.randomUUID());
        mandante = timeComId("Computação FC", UUID.randomUUID());
        visitante = timeComId("Engenharia FC", UUID.randomUUID());
    }

    private static Time timeComId(String nome, UUID id) {
        Time time = new Time(nome, nome.substring(0, 3).toUpperCase(), Modalidade.FUTSAL, UUID.randomUUID());
        ReflectionTestUtils.setField(time, "id", id);
        return time;
    }

    @Test
    void doisObjetosDoMesmoTimeNaoPodemSeEnfrentar() {
        // Mesmo id, objetos diferentes (o mesmo time carregado duas vezes).
        Time copiaDoMandante = timeComId("Computação FC", mandante.getId());

        RegraNegocioException ex = assertThrows(RegraNegocioException.class,
                () -> new Partida(campeonato, mandante, copiaDoMandante, HORARIO, null));

        assertEquals("DADOS_INVALIDOS", ex.getCodigo());
    }

    @Test
    void arbitroPodeSerDefinidoComPartidaAgendada() {
        Partida partida = new Partida(campeonato, mandante, visitante, HORARIO, null);
        UUID arbitroId = UUID.randomUUID();

        partida.definirArbitro(arbitroId);

        assertEquals(arbitroId, partida.getArbitroId());
    }

    @Test
    void arbitroNaoPodeSerDefinidoDepoisQueAPartidaSaiuDeAgendada() {
        Partida partida = new Partida(campeonato, mandante, visitante, HORARIO, null);
        ReflectionTestUtils.setField(partida, "status", StatusPartida.FINALIZADA);

        RegraNegocioException ex = assertThrows(RegraNegocioException.class,
                () -> partida.definirArbitro(UUID.randomUUID()));

        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        assertEquals("PARTIDA_NAO_EDITAVEL", ex.getCodigo());
    }
}
