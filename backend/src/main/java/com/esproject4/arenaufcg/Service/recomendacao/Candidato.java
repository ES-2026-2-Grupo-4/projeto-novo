package com.esproject4.arenaufcg.Service.recomendacao;

import java.util.UUID;

import com.esproject4.arenaufcg.Model.Modalidade;
import com.esproject4.arenaufcg.Model.TipoSeguimento;

// Um campeonato, time ou atleta como o motor de recomendação o enxerga (T16).
// Também serve para o que o usuário já segue: o motor usa o nome nos motivos e a modalidade na pontuação.
public record Candidato(
        TipoSeguimento tipo,
        UUID alvoId,
        String alvoNome,
        Modalidade modalidade,
        long seguidores) {
}
