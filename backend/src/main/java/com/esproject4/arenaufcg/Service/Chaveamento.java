package com.esproject4.arenaufcg.Service;

import java.util.ArrayList;
import java.util.List;

// Classe pura (sem Spring, sem banco) do chaveamento do mata-mata (T07).
public final class Chaveamento {

    private Chaveamento() {}

    // Diz em que posição da chave cada cabeça fica.
    // Retorna uma lista de "forças" (1 = melhor cabeça). Cada par seguido
    // (índices 0-1, 2-3, ...) é um confronto da 1ª rodada, e a 1ª e a 2ª
    // cabeças só se encontram na final.
    //
    // Começa com [1, 2] e, a cada dobra, troca cada número s por (s, novoTamanho + 1 - s):
    //   2 -> [1, 2]
    //   4 -> [1, 4, 2, 3]
    //   8 -> [1, 8, 4, 5, 2, 7, 3, 6]
    public static List<Integer> ordemDasPosicoes(int tamanho) {
        if (tamanho < 2 || (tamanho & (tamanho - 1)) != 0) {
            throw new IllegalArgumentException("O tamanho da chave deve ser uma potência de 2 (>= 2).");
        }
        List<Integer> ordem = List.of(1, 2);
        int atual = 2;
        while (atual < tamanho) {
            atual *= 2;
            List<Integer> proxima = new ArrayList<>(atual);
            for (int s : ordem) {
                proxima.add(s);
                proxima.add(atual + 1 - s);
            }
            ordem = proxima;
        }
        return List.copyOf(ordem);
    }
}