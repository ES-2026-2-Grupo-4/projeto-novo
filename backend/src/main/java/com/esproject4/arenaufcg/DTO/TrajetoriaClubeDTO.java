package com.esproject4.arenaufcg.DTO;

import java.time.OffsetDateTime;
import java.util.UUID;

import com.esproject4.arenaufcg.Model.AthleteTeamHistory;
import com.esproject4.arenaufcg.Model.StatusHistoricoAtleta;

public record TrajetoriaClubeDTO(
        UUID timeId,
        String timeNome,
        UUID campeonatoId,
        String campeonatoNome,
        OffsetDateTime dataEntrada,
        OffsetDateTime dataSaida,
        StatusHistoricoAtleta status,
        int titulosConquistados) {

    public static TrajetoriaClubeDTO de(AthleteTeamHistory passagem) {

        UUID campeonatoId = null;
        String campeonatoNome = null;

        if (passagem.getCampeonato() != null) {
            campeonatoId = passagem.getCampeonato().getId();
            campeonatoNome = passagem.getCampeonato().getNome();
        }

        return new TrajetoriaClubeDTO(
                passagem.getTime().getId(),
                passagem.getTime().getNome(),
                campeonatoId,
                campeonatoNome,
                passagem.getJoinedAt(),
                passagem.getLeftAt(),
                passagem.getStatus(),
                passagem.getTitlesWon());
    }
}