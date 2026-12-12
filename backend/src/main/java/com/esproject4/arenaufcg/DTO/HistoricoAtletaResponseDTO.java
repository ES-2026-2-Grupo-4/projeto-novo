package com.esproject4.arenaufcg.DTO;

import java.util.List;
import java.util.UUID;

import com.esproject4.arenaufcg.Model.AthleteTeamHistory;

public record HistoricoAtletaResponseDTO(
        UUID atletaId,
        int totalTimes,
        int totalCampeonatos,
        int totalTitulos,
        List<TrajetoriaClubeDTO> trajetoria,
        List<TituloConquistadoDTO> titulos) {

    public HistoricoAtletaResponseDTO {
        trajetoria = List.copyOf(trajetoria);
        titulos = List.copyOf(titulos);
    }

    public static HistoricoAtletaResponseDTO de(
            UUID atletaId,
            List<AthleteTeamHistory> historico) {

        int totalTimes = (int) historico.stream()
                .map(h -> h.getTime().getId())
                .distinct()
                .count();

        int totalCampeonatos = (int) historico.stream()
                .filter(h -> h.getCampeonato() != null)
                .map(h -> h.getCampeonato().getId())
                .distinct()
                .count();

        int totalTitulos = historico.stream()
                .mapToInt(AthleteTeamHistory::getTitlesWon)
                .sum();

        List<TrajetoriaClubeDTO> trajetoria = historico.stream()
                .map(TrajetoriaClubeDTO::de)
                .toList();

        List<TituloConquistadoDTO> titulos = historico.stream()
                .filter(h -> h.getTitlesWon() > 0)
                .filter(h -> h.getCampeonato() != null)
                .map(h -> new TituloConquistadoDTO(
                        h.getCampeonato().getId(),
                        h.getCampeonato().getNome(),
                        h.getTime().getId(),
                        h.getTime().getNome(),
                        h.getCampeonato().getModalidade()))
                .distinct()
                .toList();

        return new HistoricoAtletaResponseDTO(
                atletaId,
                totalTimes,
                totalCampeonatos,
                totalTitulos,
                trajetoria,
                titulos);
    }
}