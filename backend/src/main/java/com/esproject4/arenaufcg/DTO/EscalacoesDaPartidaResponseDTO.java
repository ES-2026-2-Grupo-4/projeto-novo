package com.esproject4.arenaufcg.DTO;

import java.util.UUID;

// Resposta do GET /api/v1/matches/{matchId}/lineups (HU-17): as duas escalações da partida.
// mandante ou visitante vêm null quando o time ainda não montou a escalação.
public record EscalacoesDaPartidaResponseDTO(
        UUID partidaId,
        boolean fechada,
        EscalacaoResponseDTO mandante,
        EscalacaoResponseDTO visitante) {
}
