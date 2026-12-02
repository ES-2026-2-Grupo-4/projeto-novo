package com.esproject4.arenaufcg.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

// O número da camisa não vem aqui: é copiado do elenco da inscrição (T06).
public record AtletaEscaladoRequestDTO(@NotNull Boolean titular, @NotBlank String posicaoNaPartida) {}
