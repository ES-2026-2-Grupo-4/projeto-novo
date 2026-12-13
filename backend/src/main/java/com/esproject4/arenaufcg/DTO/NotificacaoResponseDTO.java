package com.esproject4.arenaufcg.DTO;

import java.time.OffsetDateTime;
import java.util.UUID;

import com.esproject4.arenaufcg.Model.Notificacao;
import com.esproject4.arenaufcg.Model.TipoNotificacao;
import com.esproject4.arenaufcg.Model.TipoSeguimento;

// Resposta da caixa de notificações (T13). "referencia" diz ao front para onde levar.
public record NotificacaoResponseDTO(
        UUID id,
        TipoNotificacao tipo,
        String titulo,
        String mensagem,
        Referencia referencia,
        UUID partidaId,
        boolean lida,
        OffsetDateTime lidaEm,
        OffsetDateTime criadaEm) {

    public record Referencia(TipoSeguimento tipo, UUID id) {
    }

    public static NotificacaoResponseDTO de(Notificacao n) {
        return new NotificacaoResponseDTO(
                n.getId(),
                n.getTipo(),
                n.getTitulo(),
                n.getMensagem(),
                new Referencia(n.getReferenciaTipo(), n.getReferenciaId()),
                n.getPartidaId(),
                n.isLida(),
                n.getLidaEm(),
                n.getCriadaEm());
    }
}
