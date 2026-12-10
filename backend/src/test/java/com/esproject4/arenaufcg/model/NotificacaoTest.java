package com.esproject4.arenaufcg.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import com.esproject4.arenaufcg.Exception.RegraNegocioException;
import com.esproject4.arenaufcg.Model.Notificacao;
import com.esproject4.arenaufcg.Model.TipoNotificacao;
import com.esproject4.arenaufcg.Model.TipoSeguimento;

// Testes da entidade Notificacao (base da T13).
class NotificacaoTest {

    private static final OffsetDateTime AGORA = OffsetDateTime.of(2026, 12, 10, 15, 0, 0, 0, ZoneOffset.ofHours(-3));
    private final UUID usuarioId = UUID.randomUUID();
    private final UUID campeonatoId = UUID.randomUUID();

    @Test
    void deveCriarNotificacaoNaoLida() {
        Notificacao n = Notificacao.para(usuarioId, TipoNotificacao.INSCRICOES_ABERTAS, "  Inscrições abertas  ",
                "As inscrições da Copa Arena estão abertas.", TipoSeguimento.CAMPEONATO, campeonatoId, null);

        assertFalse(n.isLida());
        assertNull(n.getLidaEm());
        assertEquals("Inscrições abertas", n.getTitulo());
        assertEquals(TipoSeguimento.CAMPEONATO, n.getReferenciaTipo());
        assertTrue(n.pertenceA(usuarioId));
        assertFalse(n.pertenceA(UUID.randomUUID()));
    }

    @Test
    void deveMarcarComoLidaUmaVezSo() {
        Notificacao n = notificacao();

        n.marcarComoLida(AGORA);
        n.marcarComoLida(AGORA.plusHours(5));

        assertTrue(n.isLida());
        assertEquals(AGORA, n.getLidaEm());
    }

    @Test
    void deveRecusarSemDestinatario() {
        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> Notificacao.para(null, TipoNotificacao.AVISO, "Título", "Texto",
                        TipoSeguimento.CAMPEONATO, campeonatoId, null));
        assertEquals(HttpStatus.BAD_REQUEST, erro.getStatus());
        assertEquals("DADOS_INVALIDOS", erro.getCodigo());
    }

    @Test
    void deveRecusarTituloEmBranco() {
        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> Notificacao.para(usuarioId, TipoNotificacao.AVISO, "   ", "Texto",
                        TipoSeguimento.CAMPEONATO, campeonatoId, null));
        assertEquals("DADOS_INVALIDOS", erro.getCodigo());
    }

    @Test
    void deveAceitarTituloNoLimiteERecusarAcima() {
        String limite = "a".repeat(Notificacao.MAX_TITULO);
        Notificacao n = Notificacao.para(usuarioId, TipoNotificacao.AVISO, limite, "Texto",
                TipoSeguimento.CAMPEONATO, campeonatoId, null);
        assertEquals(Notificacao.MAX_TITULO, n.getTitulo().length());

        assertThrows(RegraNegocioException.class,
                () -> Notificacao.para(usuarioId, TipoNotificacao.AVISO, limite + "a", "Texto",
                        TipoSeguimento.CAMPEONATO, campeonatoId, null));
    }

    @Test
    void deveRecusarMensagemAcimaDoLimite() {
        assertThrows(RegraNegocioException.class,
                () -> Notificacao.para(usuarioId, TipoNotificacao.AVISO, "Título", "m".repeat(Notificacao.MAX_MENSAGEM + 1),
                        TipoSeguimento.CAMPEONATO, campeonatoId, null));
    }

    private Notificacao notificacao() {
        return Notificacao.para(usuarioId, TipoNotificacao.PARTIDA_ALTERADA, "Partida remarcada",
                "Computação FC x Engenharia EC agora em 12/12 às 19h00.", TipoSeguimento.TIME, UUID.randomUUID(),
                UUID.randomUUID());
    }
}
