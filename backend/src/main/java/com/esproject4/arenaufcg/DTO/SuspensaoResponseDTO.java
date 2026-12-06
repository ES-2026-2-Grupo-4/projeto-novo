package com.esproject4.arenaufcg.DTO;

import java.time.OffsetDateTime;
import java.util.UUID;

import com.esproject4.arenaufcg.Model.Suspensao;
import com.esproject4.arenaufcg.Model.TipoSuspensao;

public record SuspensaoResponseDTO(UUID id, UUID campeonatoId, UUID atletaId, UUID timeId, TipoSuspensao tipo,
                                   int partidas, int partidasRestantes, String motivo, OffsetDateTime inicio,
                                   boolean ativa, OffsetDateTime criadoEm) {

    public static SuspensaoResponseDTO de(Suspensao suspensao, int partidasRestantes) {
        return new SuspensaoResponseDTO(suspensao.getId(), suspensao.getCampeonatoId(), suspensao.getAtletaId(),
                suspensao.getTimeId(), suspensao.getTipo(), suspensao.getPartidas(), partidasRestantes,
                suspensao.getMotivo(), suspensao.getInicio(), suspensao.isAtiva(), suspensao.getCriadoEm());
    }
}
