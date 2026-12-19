package com.esproject4.arenaufcg.Service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.esproject4.arenaufcg.Model.*;
import com.esproject4.arenaufcg.Repository.*;

@ExtendWith(MockitoExtension.class)
class ClassificacaoServiceTest {

    @Mock
    private ClassificacaoTimeRepository classificacaoRepository;

    @Mock
    private CampeonatoRepository campeonatoRepository;

    @Mock
    private SumulaRepository sumulaRepository;

    @Mock
    private PartidaRepository partidaRepository;

    @Mock
    private InscricaoRepository inscricaoRepository;

    @Mock
    private TimeRepository timeRepository;

    @InjectMocks
    private ClassificacaoService service;

    @Test
    void deveIsolarClassificacaoPorGrupoNoFormatoFaseDeGrupos() {

        UUID campeonatoId = UUID.randomUUID();

        Campeonato campeonato = mock(Campeonato.class);

        when(campeonato.getFormato())
                .thenReturn(FormatoDisputa.FASE_DE_GRUPOS);

        when(campeonato.getModalidade())
                .thenReturn(Modalidade.FUTSAL);

        when(campeonatoRepository.findByIdAndAtivoTrue(campeonatoId))
                .thenReturn(Optional.of(campeonato));

        ClassificacaoTime timeA1 = ClassificacaoTime.nova(
                campeonatoId, UUID.randomUUID(), "A");

        ClassificacaoTime timeA2 = ClassificacaoTime.nova(
                campeonatoId, UUID.randomUUID(), "A");

        ClassificacaoTime timeB1 = ClassificacaoTime.nova(
                campeonatoId, UUID.randomUUID(), "B");

        ClassificacaoTime timeB2 = ClassificacaoTime.nova(
                campeonatoId, UUID.randomUUID(), "B");

        when(classificacaoRepository.findByCampeonatoId(campeonatoId))
                .thenReturn(List.of(timeA1, timeA2, timeB1, timeB2));

        Sumula partidaA = criarSumula(
                campeonatoId,
                timeA1.getTimeId(),
                timeA2.getTimeId(),
                3, 1);

        Sumula partidaB = criarSumula(
                campeonatoId,
                timeB1.getTimeId(),
                timeB2.getTimeId(),
                2, 0);

        when(sumulaRepository.findByCampeonatoIdAndStatus(
                campeonatoId, StatusSumula.ENCERRADA))
                .thenReturn(List.of(partidaA, partidaB));

        service.recalcular(campeonatoId);

        assertEquals(3, timeA1.getPontos());
        assertEquals(0, timeA2.getPontos());

        assertEquals(3, timeB1.getPontos());
        assertEquals(0, timeB2.getPontos());

        Sumula novaPartidaA = criarSumula(
                campeonatoId,
                timeA1.getTimeId(),
                timeA2.getTimeId(),
                2, 0);

        when(sumulaRepository.findByCampeonatoIdAndStatus(
                campeonatoId, StatusSumula.ENCERRADA))
                .thenReturn(List.of(partidaA, partidaB, novaPartidaA));

        service.recalcular(campeonatoId);

        // Grupo A: classificação atualizada
        assertEquals(6, timeA1.getPontos());
        assertEquals(2, timeA1.getJogos());
        assertEquals(2, timeA1.getVitorias());

        assertEquals(0, timeA2.getPontos());
        assertEquals(2, timeA2.getDerrotas());

        // Grupo B: classificação preservada
        assertEquals(3, timeB1.getPontos());
        assertEquals(1, timeB1.getJogos());
        assertEquals(1, timeB1.getVitorias());
        assertEquals(2, timeB1.getSaldoGols());

        assertEquals(0, timeB2.getPontos());
        assertEquals(1, timeB2.getJogos());
        assertEquals(1, timeB2.getDerrotas());
        assertEquals(-2, timeB2.getSaldoGols());

        assertEquals("A", timeA1.getGrupo());
        assertEquals("B", timeB1.getGrupo());
    }

    private Sumula criarSumula(
            UUID campeonatoId,
            UUID mandanteId,
            UUID visitanteId,
            int placarCasa,
            int placarVisitante) {

        UUID partidaId = UUID.randomUUID();

        Time mandante = mock(Time.class);
        Time visitante = mock(Time.class);

        when(mandante.getId()).thenReturn(mandanteId);
        when(visitante.getId()).thenReturn(visitanteId);

        Partida partida = mock(Partida.class);

        when(partida.getMandante()).thenReturn(mandante);
        when(partida.getVisitante()).thenReturn(visitante);

        when(partidaRepository.findById(partidaId))
                .thenReturn(Optional.of(partida));

        Sumula sumula = Sumula.abrir(
                partidaId, campeonatoId, UUID.randomUUID());

        sumula.vincularPartida(mandanteId, visitanteId);

        sumula.registrarOuAtualizarDados(
                placarCasa, placarVisitante, List.of(), null);

        sumula.encerrar(
                OffsetDateTime.now(),
                new RegraFutebolFutsal());

        return sumula;
    }
}