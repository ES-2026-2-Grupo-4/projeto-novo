package com.esproject4.arenaufcg.DTO;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import com.esproject4.arenaufcg.Model.Modalidade;
import com.esproject4.arenaufcg.Model.TeamChampionshipHistory;

public record HistoricoTimeResponseDTO(
        UUID timeId,
        int totalCampeonatos,
        int totalTitulos,
        List<CampanhaDTO> campeonatos,
        List<TituloConquistadoDTO> titulos) {

    public HistoricoTimeResponseDTO {
        campeonatos = List.copyOf(campeonatos);
        titulos = List.copyOf(titulos);
    }

    public static HistoricoTimeResponseDTO de(
            UUID timeId,
            List<TeamChampionshipHistory> historico) {

        List<CampanhaDTO> campanhas = historico.stream()
                .map(CampanhaDTO::de)
                .toList();

        List<TituloConquistadoDTO> titulos = historico.stream()
                .filter(TeamChampionshipHistory::isChampion)
                .map(h -> new TituloConquistadoDTO(
                        h.getCampeonato().getId(),
                        h.getCampeonato().getNome(),
                        h.getTime().getId(),
                        h.getTime().getNome(),
                        h.getModalidade()))
                .toList();

        return new HistoricoTimeResponseDTO(
                timeId,
                campanhas.size(),
                titulos.size(),
                campanhas,
                titulos);
    }

    public record CampanhaDTO(
            UUID campeonatoId,
            String campeonatoNome,
            Modalidade modalidade,
            Integer posicaoFinal,
            boolean campeao,
            int jogos,
            int vitorias,
            int empates,
            int derrotas,
            int golsOuPontosPro,
            int golsOuPontosContra,
            int pontos,
            OffsetDateTime registradoEm) {

        public static CampanhaDTO de(TeamChampionshipHistory h) {
            return new CampanhaDTO(
                    h.getCampeonato().getId(),
                    h.getCampeonato().getNome(),
                    h.getModalidade(),
                    h.getFinalPosition(),
                    h.isChampion(),
                    h.getMatchesPlayed(),
                    h.getWins(),
                    h.getDraws(),
                    h.getLosses(),
                    h.getScored(),
                    h.getConceded(),
                    h.getPoints(),
                    h.getRecordedAt());
        }
    }
}