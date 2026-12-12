package com.esproject4.arenaufcg.Service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import com.esproject4.arenaufcg.Exception.RegraNegocioException;
import com.esproject4.arenaufcg.Model.Campeonato;
import com.esproject4.arenaufcg.Model.FormatoDisputa;
import com.esproject4.arenaufcg.Model.Inscricao;
import com.esproject4.arenaufcg.Model.Modalidade;
import com.esproject4.arenaufcg.Model.StatusInscricao;
import com.esproject4.arenaufcg.Model.Time;
import com.esproject4.arenaufcg.Repository.CampeonatoRepository;
import com.esproject4.arenaufcg.Repository.InscricaoRepository;
import com.esproject4.arenaufcg.Repository.TimeRepository;

// Mata InscricaoDirigenteService:90 e :104: cancelar e listar sem conferir se o usuário é o dirigente do time.
@ExtendWith(MockitoExtension.class)
class InscricaoDirigenteServiceMutantesTest {

    @Mock private InscricaoRepository inscricaoRepository;
    @Mock private CampeonatoRepository campeonatoRepository;
    @Mock private TimeRepository timeRepository;

    @InjectMocks private InscricaoDirigenteService service;

    private final UUID dirigenteId = UUID.randomUUID();
    private final UUID outroDirigenteId = UUID.randomUUID();
    private Time time;

    @BeforeEach
    void setUp() {
        time = new Time("Computação FC", "CCFC", Modalidade.FUTSAL, dirigenteId);
    }

    @Test
    void dirigenteDeOutroTimeNaoPodeCancelarAInscricao() {
        Campeonato campeonato = new Campeonato("Copa UFCG", null, Modalidade.FUTSAL, FormatoDisputa.PONTOS_CORRIDOS,
                null, 4, LocalDate.of(2026, 12, 20), LocalDate.of(2027, 1, 20), UUID.randomUUID());
        Inscricao inscricao = new Inscricao(campeonato, time);
        UUID inscricaoId = UUID.randomUUID();
        when(inscricaoRepository.findById(inscricaoId)).thenReturn(Optional.of(inscricao));

        RegraNegocioException ex = assertThrows(RegraNegocioException.class,
                () -> service.cancelar(inscricaoId, outroDirigenteId));

        assertEquals(HttpStatus.FORBIDDEN, ex.getStatus());
        assertEquals("ACESSO_NEGADO", ex.getCodigo());
        assertEquals(StatusInscricao.PENDENTE, inscricao.getStatus());
        verify(inscricaoRepository, never()).save(any());
    }

    @Test
    void dirigenteDeOutroTimeNaoPodeListarAsInscricoes() {
        UUID timeId = UUID.randomUUID();
        when(timeRepository.findById(timeId)).thenReturn(Optional.of(time));

        RegraNegocioException ex = assertThrows(RegraNegocioException.class,
                () -> service.listar(timeId, outroDirigenteId));

        assertEquals(HttpStatus.FORBIDDEN, ex.getStatus());
        assertEquals("ACESSO_NEGADO", ex.getCodigo());
        verify(inscricaoRepository, never()).findByTimeIdOrderBySolicitadaEmDesc(any());
    }
}
