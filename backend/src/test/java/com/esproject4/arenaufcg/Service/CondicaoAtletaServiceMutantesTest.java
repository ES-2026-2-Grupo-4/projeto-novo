package com.esproject4.arenaufcg.Service;

import static org.mockito.Mockito.when;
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

    // Rodada 2: mata CondicaoAtletaService:98: suspensão em andamento devolve as partidas que faltam, não 0.
    @Test
    void suspensaoEmAndamentoDescontaAsPartidasJaDisputadas() {
        UUID campeonatoId = UUID.randomUUID();
        UUID timeId = UUID.randomUUID();
        OffsetDateTime inicio = AGORA.minusDays(7);
        Suspensao suspensao = Suspensao.punicao(campeonatoId, null, timeId, 3,
                "Briga generalizada", inicio, UUID.randomUUID());
        when(partidaRepository.contarDisputadasDoTimeEntre(campeonatoId, timeId, inicio, AGORA)).thenReturn(1L);

        int restantes = service.partidasRestantes(suspensao, AGORA);

        assertEquals(2, restantes);
    }
}
