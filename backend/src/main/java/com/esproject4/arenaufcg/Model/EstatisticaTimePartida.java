package com.esproject4.arenaufcg.Model;
import lombok.Getter;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Estatística coletiva do time na partida. Não tem tabela: é calculada a partir das estatísticas dos atletas. */
@Getter
public class EstatisticaTimePartida {

    private final UUID partidaId;
    private final UUID timeId;
    private int golsOuPontos;
    private int assistencias;
    private int faltas;
    private int defesas;
    private int bloqueios;
    private int desarmes;
    private int cartoesAmarelos;
    private int cartoesVermelhos;

    private EstatisticaTimePartida(UUID partidaId, UUID timeId) {
        this.partidaId = partidaId;
        this.timeId = timeId;
    }

    public static List<EstatisticaTimePartida> consolidar(UUID partidaId, Collection<EstatisticaAtletaPartida> atletas) {
        Map<UUID, EstatisticaTimePartida> porTime = new LinkedHashMap<>();
        for (EstatisticaAtletaPartida a : atletas) {
            porTime.computeIfAbsent(a.getTimeId(), id -> new EstatisticaTimePartida(partidaId, id)).somar(a);
        }
        return List.copyOf(porTime.values());
    }

    private void somar(EstatisticaAtletaPartida a) {
        golsOuPontos += a.getGolsOuPontos();
        assistencias += a.getAssistencias();
        faltas += a.getFaltas();
        defesas += a.getDefesas();
        bloqueios += a.getBloqueios();
        desarmes += a.getDesarmes();
        cartoesAmarelos += a.getCartoesAmarelos();
        cartoesVermelhos += a.getCartoesVermelhos();
    }
}
