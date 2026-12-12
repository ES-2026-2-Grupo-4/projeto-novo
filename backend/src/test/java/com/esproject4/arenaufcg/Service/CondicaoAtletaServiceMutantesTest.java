package com.esproject4.arenaufcg.Service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verifyNoInteractions;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.esproject4.arenaufcg.Model.Suspensao;
import com.esproject4.arenaufcg.Repository.AtletaRepository;
import com.esproject4.arenaufcg.Repository.PartidaRepository;
import com.esproject4.arenaufcg.Repository.SuspensaoRepository;

// Mata CondicaoAtletaService:98: suspensão que ainda não começou deveria devolver todas as partidas, não 0.
@ExtendWith(MockitoExtension.class)
class CondicaoAtletaServiceMutantesTest {

    private static final OffsetDateTime AGORA = OffsetDateTime.of(2026, 12, 12, 10, 0, 0, 0, ZoneOffset.ofHours(-3));

    @Mock private AtletaRepository atletaRepository;
    @Mock private PartidaRepository partidaRepository;
    @Mock private SuspensaoRepository suspensaoRepository;

    @InjectMocks private CondicaoAtletaService service;

    @Test
    void suspensaoQueAindaNaoComecouTemTodasAsPartidasRestantes() {
        Suspensao suspensao = Suspensao.punicao(UUID.randomUUID(), null, UUID.randomUUID(), 3,
                "Briga generalizada", AGORA, UUID.randomUUID());

        int restantes = service.partidasRestantes(suspensao, AGORA);

        assertEquals(3, restantes);
        verifyNoInteractions(partidaRepository);
    }
}
