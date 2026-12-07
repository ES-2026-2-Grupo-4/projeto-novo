package com.esproject4.arenaufcg.DTO;

import java.time.OffsetDateTime;
import java.util.UUID;

import com.esproject4.arenaufcg.Model.FasePartida;
import com.esproject4.arenaufcg.Model.Partida;
import com.esproject4.arenaufcg.Model.StatusPartida;
import com.esproject4.arenaufcg.Model.Time;

// Resposta de todos os endpoints de partida da T07.
public record PartidaResponseDTO(
        UUID id,
        UUID campeonatoId,
        FasePartida fase,
        Integer rodada,
        String grupo,
        Integer posicaoNaChave,
        TimeResumo mandante,
        TimeResumo visitante,
        OffsetDateTime dataHora,
        UUID localId,
        UUID arbitroId,
        StatusPartida status,
        UUID vencedorId) {

    public record TimeResumo(UUID id, String nome, String sigla) {
        public static TimeResumo de(Time time) {
            return new TimeResumo(time.getId(), time.getNome(), time.getSigla());
        }
    }

    public static PartidaResponseDTO de(Partida p) {
        return new PartidaResponseDTO(
                p.getId(),
                p.getCampeonato().getId(),
                p.getFase(),
                p.getRodada(),
                p.getGrupo(),
                p.getPosicaoNaChave(),
                TimeResumo.de(p.getMandante()),
                TimeResumo.de(p.getVisitante()),
                p.getDataHora(),
                p.getLocalId(),
                p.getArbitroId(),
                p.getStatus(),
                p.getVencedorId());
    }
}
