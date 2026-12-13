package com.esproject4.arenaufcg.DTO;

import java.util.List;
import java.util.UUID;

import com.esproject4.arenaufcg.Model.EstatisticaAtletaPartida;
import com.esproject4.arenaufcg.Model.EstatisticaTimePartida;
import com.esproject4.arenaufcg.Model.OrigemEstatistica;

public record EstatisticasPartidaResponseDTO(
        UUID partidaId,
        List<Individual> individuais,
        List<Coletiva> coletivas
) {

    public record Individual(
            UUID timeId,
            UUID atletaId,
            int golsOuPontos,
            int assistencias,
            int faltas,
            int defesas,
            int bloqueios,
            int desarmes,
            int cartoesAmarelos,
            int cartoesVermelhos,
            OrigemEstatistica origem
    ) {
        public static Individual from(EstatisticaAtletaPartida e) {
            return new Individual(
                    e.getTimeId(),
                    e.getAtletaId(),
                    e.getGolsOuPontos(),
                    e.getAssistencias(),
                    e.getFaltas(),
                    e.getDefesas(),
                    e.getBloqueios(),
                    e.getDesarmes(),
                    e.getCartoesAmarelos(),
                    e.getCartoesVermelhos(),
                    e.getOrigem());
        }
    }

    public record Coletiva(
            UUID timeId,
            int golsOuPontos,
            int assistencias,
            int faltas,
            int defesas,
            int bloqueios,
            int desarmes,
            int cartoesAmarelos,
            int cartoesVermelhos,
            Integer posseBola,
            Integer finalizacoes,
            Integer finalizacoesNoGol,
            Integer escanteios,
            Integer impedimentos
    ) {
        public static Coletiva from(EstatisticaTimePartida e) {
            return new Coletiva(
                    e.getTimeId(),
                    e.getGolsOuPontos(),
                    e.getAssistencias(),
                    e.getFaltas(),
                    e.getDefesas(),
                    e.getBloqueios(),
                    e.getDesarmes(),
                    e.getCartoesAmarelos(),
                    e.getCartoesVermelhos(),
                    e.getPosseBola(),
                    e.getFinalizacoes(),
                    e.getFinalizacoesNoGol(),
                    e.getEscanteios(),
                    e.getImpedimentos());
        }
    }
}