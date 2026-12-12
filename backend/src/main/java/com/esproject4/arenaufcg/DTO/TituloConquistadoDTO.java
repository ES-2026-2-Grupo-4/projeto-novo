package com.esproject4.arenaufcg.DTO;

import java.util.UUID;

import com.esproject4.arenaufcg.Model.Modalidade;

public record TituloConquistadoDTO(
        UUID campeonatoId,
        String campeonatoNome,
        UUID timeId,
        String timeNome,
        Modalidade modalidade) {
}