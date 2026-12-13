package com.esproject4.arenaufcg.Service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;

class ChaveamentoTest {

    @Test
    void deveCalcularOrdemDasPosicoesParaOito() {
        assertEquals(List.of(1, 2), Chaveamento.ordemDasPosicoes(2));
        assertEquals(List.of(1, 4, 2, 3), Chaveamento.ordemDasPosicoes(4));
        assertEquals(List.of(1, 8, 4, 5, 2, 7, 3, 6), Chaveamento.ordemDasPosicoes(8));
    }

    @Test
    void deveCruzarPrimeiraCabecaComAUltima() {
        for (int tamanho : new int[] {2, 4, 8, 16, 32}) {
            List<Integer> ordem = Chaveamento.ordemDasPosicoes(tamanho);
            assertEquals(1, ordem.get(0));
            assertEquals(tamanho, ordem.get(1));
        }
    }

    @Test
    void deveRecusarTamanhoQueNaoEPotenciaDeDois() {
        assertThrows(IllegalArgumentException.class, () -> Chaveamento.ordemDasPosicoes(6));
        assertThrows(IllegalArgumentException.class, () -> Chaveamento.ordemDasPosicoes(1));
    }
}