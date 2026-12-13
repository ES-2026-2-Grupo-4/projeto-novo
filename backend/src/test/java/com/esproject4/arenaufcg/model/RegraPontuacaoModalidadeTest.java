package com.esproject4.arenaufcg.model;

import static org.junit.jupiter.api.Assertions.*;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.esproject4.arenaufcg.Exception.RegraNegocioException;
import com.esproject4.arenaufcg.Model.ClassificacaoTime;
import com.esproject4.arenaufcg.Model.RegraBasquete;
import com.esproject4.arenaufcg.Model.RegraFutebolFutsal;
import com.esproject4.arenaufcg.Model.RegraPontuacaoModalidade;
import com.esproject4.arenaufcg.Model.RegraVolei;
import com.esproject4.arenaufcg.Model.StatusSumula;
import com.esproject4.arenaufcg.Model.Sumula;

class RegraPontuacaoModalidadeTest {

    @Test
    void deveCalcularPontuacaoFutebolEFutsalCorretamente() {
        RegraPontuacaoModalidade regra = new RegraFutebolFutsal();

        assertEquals(3, regra.pontos(2, 1));
        assertEquals(1, regra.pontos(1, 1));
        assertEquals(0, regra.pontos(0, 2));

        ClassificacaoTime classificacao = ClassificacaoTime.nova(
                UUID.randomUUID(), UUID.randomUUID(), null);

        classificacao.aplicarResultado(3, 1, regra);
        classificacao.aplicarResultado(1, 1, regra);
        classificacao.aplicarResultado(0, 2, regra);

        assertEquals(4, classificacao.getPontos());
        assertEquals(3, classificacao.getJogos());
        assertEquals(1, classificacao.getVitorias());
        assertEquals(1, classificacao.getEmpates());
        assertEquals(1, classificacao.getDerrotas());
        assertEquals(4, classificacao.getGolsPro());
        assertEquals(4, classificacao.getGolsContra());
        assertEquals(0, classificacao.getSaldoGols());
    }

    @Test
    void deveCalcularPontuacaoVoleiConformePlacarDeSets() {
        RegraPontuacaoModalidade regra = new RegraVolei();

        assertEquals(3, regra.pontos(3, 0));
        assertEquals(0, regra.pontos(0, 3));

        assertEquals(3, regra.pontos(3, 1));
        assertEquals(0, regra.pontos(1, 3));

        assertEquals(2, regra.pontos(3, 2));
        assertEquals(1, regra.pontos(2, 3));

        assertFalse(regra.permiteEmpate());

        assertThrows(RegraNegocioException.class,
                () -> regra.validarPlacarFinal(2, 2));

        assertThrows(RegraNegocioException.class,
                () -> regra.validarPlacarFinal(4, 1));
    }

    @Test
    void deveCalcularPontuacaoBasqueteSemEmpate() {
        RegraPontuacaoModalidade regra = new RegraBasquete();

        assertEquals(2, regra.pontos(80, 70));
        assertEquals(1, regra.pontos(70, 80));
        assertEquals(0, regra.pontos(0, 20, true));

        assertFalse(regra.permiteEmpate());

        Sumula sumula = Sumula.abrir(
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID());

        sumula.registrarOuAtualizarDados(
                70, 70, List.of(), null);

        RegraNegocioException ex = assertThrows(
            RegraNegocioException.class,
            () -> sumula.encerrar(OffsetDateTime.now(), regra));
            assertEquals(422, ex.getStatus().value());
            assertEquals("PLACAR_INVALIDO_MODALIDADE", ex.getCodigo());

        assertEquals(StatusSumula.RASCUNHO, sumula.getStatus());
    }

    @Test
    void deveOrdenarTabelaDeClassificacaoPelosCriteriosDeDesempate() {
        RegraPontuacaoModalidade regra = new RegraFutebolFutsal();

        UUID campeonatoId = UUID.randomUUID();

        ClassificacaoTime timeA = ClassificacaoTime.nova(
                campeonatoId, UUID.randomUUID(), null);

        ClassificacaoTime timeB = ClassificacaoTime.nova(
                campeonatoId, UUID.randomUUID(), null);

        ClassificacaoTime timeC = ClassificacaoTime.nova(
                campeonatoId, UUID.randomUUID(), null);

        ClassificacaoTime timeD = ClassificacaoTime.nova(
                campeonatoId, UUID.randomUUID(), null);

        ClassificacaoTime timeE = ClassificacaoTime.nova(
                campeonatoId, UUID.randomUUID(), null);

        timeA.aplicarResultado(1, 0, regra);
        timeA.aplicarResultado(1, 0, regra);

        timeB.aplicarResultado(2, 0, regra);
        timeB.aplicarResultado(2, 0, regra);

        timeC.aplicarResultado(4, 2, regra);
        timeC.aplicarResultado(3, 1, regra);

        timeD.aplicarResultado(10, 0, regra);
        timeD.aplicarResultado(0, 0, regra);
        timeD.aplicarResultado(0, 0, regra);
        timeD.aplicarResultado(0, 0, regra);

        timeE.aplicarResultado(1, 0, regra);

        List<ClassificacaoTime> ordenados =
                List.of(timeD, timeB, timeE, timeA, timeC)
                        .stream()
                        .sorted(regra.criterioDesempate())
                        .toList();

        assertEquals(
                List.of(timeC, timeB, timeA, timeD, timeE),
                ordenados);
    }
}