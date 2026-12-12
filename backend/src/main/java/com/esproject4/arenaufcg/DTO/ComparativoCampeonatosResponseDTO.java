package com.esproject4.arenaufcg.DTO;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.esproject4.arenaufcg.Model.Modalidade;

public record ComparativoCampeonatosResponseDTO(
        String targetType,
        UUID targetId,
        String nome,
        Modalidade modalidade,
        List<DesempenhoCampeonatoDTO> campeonatos) {

    public ComparativoCampeonatosResponseDTO {
        campeonatos = List.copyOf(campeonatos);
    }

    public record DesempenhoCampeonatoDTO(
            UUID campeonatoId,
            String campeonatoNome,
            int jogos,
            Map<String, Number> metricas) {

        public DesempenhoCampeonatoDTO {
            metricas = Collections.unmodifiableMap(
                    new LinkedHashMap<>(metricas));
        }
    }
}