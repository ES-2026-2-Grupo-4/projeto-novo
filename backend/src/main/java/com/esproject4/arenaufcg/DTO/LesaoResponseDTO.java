package com.esproject4.arenaufcg.DTO;

import java.util.UUID;

import com.esproject4.arenaufcg.Model.Atleta;

public record LesaoResponseDTO(UUID atletaId, boolean lesionado) {

    public static LesaoResponseDTO de(Atleta atleta) {
        return new LesaoResponseDTO(atleta.getId(), atleta.isLesionado());
    }
}
