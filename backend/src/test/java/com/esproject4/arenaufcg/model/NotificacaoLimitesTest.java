package com.esproject4.arenaufcg.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.esproject4.arenaufcg.Exception.RegraNegocioException;
import com.esproject4.arenaufcg.Model.Notificacao;
import com.esproject4.arenaufcg.Model.TipoNotificacao;
import com.esproject4.arenaufcg.Model.TipoSeguimento;

// Mata Notificacao:96 (limite da mensagem) e os getters getMensagem e getPartidaId.
class NotificacaoLimitesTest {

    private final UUID usuarioId = UUID.randomUUID();
    private final UUID campeonatoId = UUID.randomUUID();

    private Notificacao comMensagem(String mensagem, UUID partidaId) {
        return Notificacao.para(usuarioId, TipoNotificacao.PARTIDA_ALTERADA, "Partida remarcada", mensagem,
                TipoSeguimento.CAMPEONATO, campeonatoId, partidaId);
    }

    @Test
    void mensagemComExatamenteOTamanhoMaximoEAceita() {
        String mensagem = "x".repeat(Notificacao.MAX_MENSAGEM);
        UUID partidaId = UUID.randomUUID();

        Notificacao n = comMensagem(mensagem, partidaId);

        assertEquals(mensagem, n.getMensagem());
        assertEquals(partidaId, n.getPartidaId());
    }

    @Test
    void mensagemUmCaractereAcimaDoMaximoERecusada() {
        String mensagem = "x".repeat(Notificacao.MAX_MENSAGEM + 1);

        RegraNegocioException ex = assertThrows(RegraNegocioException.class, () -> comMensagem(mensagem, null));

        assertEquals("DADOS_INVALIDOS", ex.getCodigo());
    }
}
