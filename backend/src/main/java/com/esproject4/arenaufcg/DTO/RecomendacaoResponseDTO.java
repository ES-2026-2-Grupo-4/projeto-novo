package com.esproject4.arenaufcg.DTO;

import java.util.List;
import java.util.UUID;

import com.esproject4.arenaufcg.Model.TipoSeguimento;
import com.esproject4.arenaufcg.Service.recomendacao.Recomendacao;

// Uma recomendação devolvida pelo GET /api/v1/recommendations (T16, HU-22).
public record RecomendacaoResponseDTO(
        TipoSeguimento tipo,
        UUID alvoId,
        String alvoNome,
        int pontuacao,
        List<String> motivos) {

    public static RecomendacaoResponseDTO de(Recomendacao recomendacao) {
        return new RecomendacaoResponseDTO(
                recomendacao.tipo(),
                recomendacao.alvoId(),
                recomendacao.alvoNome(),
                recomendacao.pontuacao(),
                recomendacao.motivos());
    }
}
