package com.esproject4.arenaufcg.Service;

import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Component;

import com.esproject4.arenaufcg.Model.Partida;
import com.esproject4.arenaufcg.Model.StatusPartida;
import com.esproject4.arenaufcg.Model.Time;
import com.esproject4.arenaufcg.Repository.PartidaRepository;

/**
 * TEMPORÁRIA: ordena os times do grupo só pelo número de vitórias nas partidas FINALIZADAS
 * (empate em vitórias: ordem alfabética do nome). A T09 troca por uma classificação real.
 */
@Component
public class ConsultaClassificacaoTemporaria implements ConsultaClassificacao {

    private final PartidaRepository partidaRepository;

    public ConsultaClassificacaoTemporaria(PartidaRepository partidaRepository) {
        this.partidaRepository = partidaRepository;
    }

    @Override
    public List<UUID> classificadosDoGrupo(UUID campeonatoId, String grupo, int quantidade) {
        Map<UUID, Time> times = new LinkedHashMap<>();
        Map<UUID, Integer> vitorias = new HashMap<>();

        for (Partida p : partidaRepository.findByCampeonatoIdAndGrupo(campeonatoId, grupo)) {
            times.put(p.getMandante().getId(), p.getMandante());
            times.put(p.getVisitante().getId(), p.getVisitante());
            if (p.getStatus() == StatusPartida.FINALIZADA && p.getVencedorId() != null) {
                vitorias.merge(p.getVencedorId(), 1, Integer::sum);
            }
        }

        return times.values().stream()
                .sorted(Comparator.comparingInt((Time t) -> vitorias.getOrDefault(t.getId(), 0)).reversed()
                        .thenComparing(Time::getNome))
                .limit(quantidade)
                .map(Time::getId)
                .toList();
    }
}
