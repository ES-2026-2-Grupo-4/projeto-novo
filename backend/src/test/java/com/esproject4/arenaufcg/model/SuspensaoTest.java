package com.esproject4.arenaufcg.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.esproject4.arenaufcg.Exception.RegraNegocioException;
import com.esproject4.arenaufcg.Model.Suspensao;

// Mata Suspensao:99 (limite do motivo) e os getters getTimeId e getMotivo.
class SuspensaoTest {

    private static final OffsetDateTime AGORA = OffsetDateTime.of(2026, 12, 12, 10, 0, 0, 0, ZoneOffset.ofHours(-3));
    private final UUID campeonatoId = UUID.randomUUID();
    private final UUID organizadorId = UUID.randomUUID();

    @Test
    void punicaoDeTimeGuardaTimeEMotivo() {
        UUID timeId = UUID.randomUUID();

        Suspensao suspensao = Suspensao.punicao(campeonatoId, null, timeId, 2, "W.O. na rodada 3", AGORA, organizadorId);

        assertEquals(timeId, suspensao.getTimeId());
        assertNull(suspensao.getAtletaId());
        assertEquals("W.O. na rodada 3", suspensao.getMotivo());
        assertEquals(2, suspensao.getPartidas());
    }

    @Test
    void motivoComExatamenteOTamanhoMaximoEAceito() {
        String motivo = "m".repeat(Suspensao.TAMANHO_MAX_MOTIVO);

        Suspensao suspensao = Suspensao.punicao(campeonatoId, UUID.randomUUID(), null, 1, motivo, AGORA, organizadorId);

        assertEquals(motivo, suspensao.getMotivo());
    }

    @Test
    void motivoUmCaractereAcimaDoMaximoERecusado() {
        String motivo = "m".repeat(Suspensao.TAMANHO_MAX_MOTIVO + 1);

        RegraNegocioException ex = assertThrows(RegraNegocioException.class,
                () -> Suspensao.punicao(campeonatoId, UUID.randomUUID(), null, 1, motivo, AGORA, organizadorId));

        assertEquals("DADOS_INVALIDOS", ex.getCodigo());
    }
}
