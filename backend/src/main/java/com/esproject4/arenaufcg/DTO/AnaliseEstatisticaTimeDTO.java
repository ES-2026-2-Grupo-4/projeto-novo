package com.esproject4.arenaufcg.DTO;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import com.esproject4.arenaufcg.Model.Modalidade;

public record AnaliseEstatisticaTimeDTO(
        UUID campeonatoId,
        String campeonatoNome,
        UUID timeId,
        String timeNome,
        Modalidade modalidade,
        int jogos,
        Map<String, Number> metricas) {

    public AnaliseEstatisticaTimeDTO {
        metricas = Collections.unmodifiableMap(
                new LinkedHashMap<>(metricas));
    }
}