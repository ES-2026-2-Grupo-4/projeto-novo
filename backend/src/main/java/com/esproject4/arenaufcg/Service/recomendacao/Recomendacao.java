package com.esproject4.arenaufcg.Service.recomendacao;

import java.util.List;
import java.util.UUID;

import com.esproject4.arenaufcg.Model.TipoSeguimento;

// Resultado do motor de recomendação (T16): o alvo, os pontos somados e os motivos que o usuário vê.
public record Recomendacao(
        TipoSeguimento tipo,
        UUID alvoId,
        String alvoNome,
        int pontuacao,
        List<String> motivos) {

    public Recomendacao {
        motivos = motivos == null ? List.of() : List.copyOf(motivos);
    }
}
