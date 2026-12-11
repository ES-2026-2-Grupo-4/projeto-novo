package com.esproject4.arenaufcg.DTO;

import java.time.OffsetDateTime;
import java.util.UUID;

import com.esproject4.arenaufcg.Model.Seguimento;
import com.esproject4.arenaufcg.Model.TipoSeguimento;

// Um seguimento devolvido pelo POST /follow e pela lista "O que eu sigo" (T12).
public record SeguimentoResponseDTO(
        UUID id,
        TipoSeguimento tipo,
        UUID alvoId,
        String alvoNome,
        OffsetDateTime seguidoEm) {

    // alvoNome = nome do time, do campeonato ou do atleta.
    public static SeguimentoResponseDTO de(Seguimento seguimento, String alvoNome) {
        return new SeguimentoResponseDTO(
                seguimento.getId(),
                seguimento.getTipo(),
                seguimento.getAlvoId(),
                alvoNome,
                seguimento.getSeguidoEm());
    }
}