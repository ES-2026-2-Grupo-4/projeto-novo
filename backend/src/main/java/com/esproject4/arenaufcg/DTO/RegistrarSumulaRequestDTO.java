package com.esproject4.arenaufcg.DTO;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import com.esproject4.arenaufcg.Model.Parcial;

public record RegistrarSumulaRequestDTO(

        @NotNull
        @Min(0)
        @Max(32767)
        Integer golsMandante,

        @NotNull
        @Min(0)
        @Max(32767)
        Integer golsVisitante,

        List<@NotNull Parcial> parciais,

        @Size(max = 1000)
        String observacoes,

        @NotNull
        @Valid
        List<@NotNull EventoPartidaDTO> eventos
) {
    public RegistrarSumulaRequestDTO {
        if (parciais != null) {
            parciais = Collections.unmodifiableList(
                    new ArrayList<>(parciais));
        }

        if (eventos != null) {
            eventos = Collections.unmodifiableList(
                    new ArrayList<>(eventos));
        }
    }
}