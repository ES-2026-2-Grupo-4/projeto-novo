package com.esproject4.arenaufcg.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.esproject4.arenaufcg.Model.Notificacao;
import com.esproject4.arenaufcg.Model.TipoNotificacao;
import com.esproject4.arenaufcg.Model.TipoSeguimento;
import com.esproject4.arenaufcg.Repository.NotificacaoRepository;

// ÚNICO lugar que grava notificação (T13). Recebe os destinatários já sem repetição (Set)
// e cria uma notificação para cada um, salvando todas de uma vez.
@Component
public class GeradorNotificacoes {

    private final NotificacaoRepository notificacaoRepository;

    public GeradorNotificacoes(NotificacaoRepository notificacaoRepository) {
        this.notificacaoRepository = notificacaoRepository;
    }

    // Devolve quantas notificações foram criadas (0 se não há destinatários).
    @Transactional
    public int notificar(Set<UUID> destinatarios, TipoNotificacao tipo, String titulo, String mensagem,
                         TipoSeguimento referenciaTipo, UUID referenciaId, UUID partidaId) {
        if (destinatarios == null || destinatarios.isEmpty()) {
            return 0;
        }
        List<Notificacao> notificacoes = new ArrayList<>();
        for (UUID usuarioId : destinatarios) {
            if (usuarioId != null) {
                notificacoes.add(Notificacao.para(usuarioId, tipo, titulo, mensagem,
                        referenciaTipo, referenciaId, partidaId));
            }
        }
        notificacaoRepository.saveAll(notificacoes);
        return notificacoes.size();
    }
}
