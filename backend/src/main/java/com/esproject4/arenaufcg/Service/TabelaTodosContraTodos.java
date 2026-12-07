package com.esproject4.arenaufcg.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class TabelaTodosContraTodos {

    private TabelaTodosContraTodos() {}

    public record Confronto<T>(T mandante, T visitante) {}

    public static <T> List<List<Confronto<T>>> gerar(List<T> times) {
        if (times.size() < 2) {
            return List.of();
        }
        List<T> circulo = new ArrayList<>(times);
        if (circulo.size() % 2 != 0) {
            circulo.add(null);
        }
        int n = circulo.size();
        List<List<Confronto<T>>> rodadas = new ArrayList<>();
        for (int rodada = 1; rodada < n; rodada++) {
            List<Confronto<T>> jogos = new ArrayList<>();
            for (int i = 0; i < n / 2; i++) {
                T primeiro = circulo.get(i);
                T ultimo = circulo.get(n - 1 - i);
                if (primeiro != null && ultimo != null) {
                    jogos.add(rodada % 2 == 1 ? new Confronto<>(ultimo, primeiro)
                                              : new Confronto<>(primeiro, ultimo));
                }
            }
            rodadas.add(List.copyOf(jogos));
            Collections.rotate(circulo.subList(1, n), 1);
        }
        return List.copyOf(rodadas);
    }
}
