package com.esproject4.arenaufcg.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;

import com.esproject4.arenaufcg.Exception.RegraNegocioException;
import com.esproject4.arenaufcg.Model.Atleta;
import com.esproject4.arenaufcg.Model.AtletaElenco;
import com.esproject4.arenaufcg.Model.Campeonato;
import com.esproject4.arenaufcg.Model.FormatoDisputa;
import com.esproject4.arenaufcg.Model.Inscricao;
import com.esproject4.arenaufcg.Model.Modalidade;
import com.esproject4.arenaufcg.Model.Posicao;
import com.esproject4.arenaufcg.Model.Time;

// Mata AtletaElenco:80: atualizar sem validar o número e a posição.
class AtletaElencoTest {

    private AtletaElenco entrada;

    @BeforeEach
    void setUp() {
        Campeonato campeonato = new Campeonato("Copa UFCG", null, Modalidade.FUTSAL, FormatoDisputa.PONTOS_CORRIDOS,
                null, 4, LocalDate.of(2026, 12, 20), LocalDate.of(2027, 1, 20), UUID.randomUUID());
        Time time = new Time("Computação FC", "CCFC", Modalidade.FUTSAL, UUID.randomUUID());
        ReflectionTestUtils.setField(time, "id", UUID.randomUUID());
        Atleta atleta = new Atleta(time, "Pedro Silva", null, null, Posicao.ALA);
        entrada = new AtletaElenco(new Inscricao(campeonato, time), atleta, 10, Posicao.ALA);
    }

    @Test
    void atualizarDeveTrocarNumeroEPosicao() {
        entrada.atualizar(7, Posicao.PIVO);

        assertEquals(7, entrada.getNumero());
        assertEquals(Posicao.PIVO, entrada.getPosicao());
    }

    @Test
    void atualizarDeveRecusarNumeroForaDaFaixaDoCampeonato() {
        // A faixa padrão do campeonato é de 1 a 99.
        RegraNegocioException ex = assertThrows(RegraNegocioException.class, () -> entrada.atualizar(0, Posicao.ALA));

        assertEquals(HttpStatus.UNPROCESSABLE_CONTENT, ex.getStatus());
        assertEquals("NUMERO_FORA_DA_FAIXA", ex.getCodigo());
        assertEquals(10, entrada.getNumero());
    }

    @Test
    void atualizarDeveRecusarPosicaoDeOutraModalidade() {
        RegraNegocioException ex = assertThrows(RegraNegocioException.class,
                () -> entrada.atualizar(10, Posicao.LEVANTADOR));

        assertEquals("POSICAO_INVALIDA", ex.getCodigo());
        assertEquals(Posicao.ALA, entrada.getPosicao());
    }
}
