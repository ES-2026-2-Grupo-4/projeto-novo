package com.esproject4.arenaufcg.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TabelaTodosContraTodosTest {
    @Test
    void deveGerarTodosContraTodosComNumeroParDeTimes() {
        var rodadas = TabelaTodosContraTodos.gerar(List.of("A", "B", "C", "D"));
        assertEquals(3, rodadas.size());
        for (var rodada : rodadas) {
            assertEquals(2, rodada.size());
            assertEquals(4, participantes(rodada).size());
        }
        assertEquals("A", rodadas.get(0).get(0).visitante());
        assertEquals("A", rodadas.get(1).get(0).mandante());
        assertEquals("A", rodadas.get(2).get(0).visitante());
    }

    @Test
    void deveDarFolgaComNumeroImparDeTimes() {
        var times = List.of("A", "B", "C", "D", "E");
        var rodadas = TabelaTodosContraTodos.gerar(times);
        assertEquals(5, rodadas.size());
        Set<String> folgas = new HashSet<>();
        for (var rodada : rodadas) {
            assertEquals(2, rodada.size());
            Set<String> jogando = participantes(rodada);
            assertEquals(4, jogando.size());
            String folga = times.stream().filter(t -> !jogando.contains(t)).findFirst().orElseThrow();
            assertTrue(folgas.add(folga));
        }
        assertEquals(Set.copyOf(times), folgas);
    }

    @Test
    void naoDeveRepetirConfronto() {
        var times = List.of("A", "B", "C", "D", "E");
        Set<Set<String>> pares = new HashSet<>();
        for (var rodada : TabelaTodosContraTodos.gerar(times)) {
            for (var jogo : rodada) {
                assertTrue(pares.add(Set.of(jogo.mandante(), jogo.visitante())));
            }
        }
        assertEquals(10, pares.size());
    }

    private Set<String> participantes(List<TabelaTodosContraTodos.Confronto<String>> rodada) {
        Set<String> times = new HashSet<>();
        for (var jogo : rodada) {
            times.add(jogo.mandante());
            times.add(jogo.visitante());
        }
        return times;
    }
}
