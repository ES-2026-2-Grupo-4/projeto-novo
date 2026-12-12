package com.esproject4.arenaufcg.DTO;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import com.esproject4.arenaufcg.Model.Modalidade;

public record AnaliseEstatisticaAtletaDTO(
        UUID campeonatoId,
        String campeonatoNome,
        UUID atletaId,
        String atletaNome,
        Modalidade modalidade,
        int jogos,
        Map<String, Number> metricas) {

    public AnaliseEstatisticaAtletaDTO {
        metricas = Collections.unmodifiableMap(
                new LinkedHashMap<>(metricas));
    }
}