package com.esproject4.arenaufcg.DTO;

import java.time.LocalDate;
import java.util.UUID;

import com.esproject4.arenaufcg.Model.AtletaElenco;
import com.esproject4.arenaufcg.Model.Posicao;

// Atleta do elenco aprovado que pode ser escalado. SEM CPF e SEM data de nascimento (só a idade).
public record AtletaElegivelDTO(UUID atletaId, String nome, Integer idade, int numero, Posicao posicao) {

    public static AtletaElegivelDTO de(AtletaElenco entrada) {
        return new AtletaElegivelDTO(
                entrada.getAtleta().getId(),
                entrada.getAtleta().getNome(),
                AtletaEscaladoDTO.calcularIdade(entrada.getAtleta().getDataNascimento(), LocalDate.now()),
                entrada.getNumero(),
                entrada.getPosicao());
    }
}
