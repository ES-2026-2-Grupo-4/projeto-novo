package com.esproject4.arenaufcg.DTO;

import jakarta.validation.constraints.NotNull;

public record LesaoRequestDTO(@NotNull(message = "Informe se o atleta está lesionado.") Boolean lesionado) {
}
