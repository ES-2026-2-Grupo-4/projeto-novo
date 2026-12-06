package com.esproject4.arenaufcg.Service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import com.esproject4.arenaufcg.Model.Atleta;
import com.esproject4.arenaufcg.Model.Modalidade;
import com.esproject4.arenaufcg.Model.Posicao;
import com.esproject4.arenaufcg.Model.Time;
import com.esproject4.arenaufcg.Repository.AtletaElencoRepository;
import com.esproject4.arenaufcg.Repository.AtletaRepository;
import com.esproject4.arenaufcg.Repository.TimeRepository;

// T15 - UC15: lesão do atleta, marcada pelo dirigente do time.
@ExtendWith(MockitoExtension.class)
class LesaoAtletaTest {

    @Mock
    private AtletaRepository atletaRepository;

    @Mock
    private TimeRepository timeRepository;

    @Mock
    private AtletaElencoRepository elencoRepository;

    @InjectMocks
    private AtletaService atletaService;

    @Test
    void deveMarcarEDesmarcarLesaoPeloDirigente() {
        UUID dirigenteId = UUID.randomUUID();
        Time time = new Time("Computação FC", "CCFC", Modalidade.FUTSAL, dirigenteId);
        ReflectionTestUtils.setField(time, "id", UUID.randomUUID());
        Atleta atleta = new Atleta(time, "Pedro Silva", null, LocalDate.of(2003, 5, 10), Posicao.FIXO);
        ReflectionTestUtils.setField(atleta, "id", UUID.randomUUID());
        when(atletaRepository.findByIdAndAtivoTrue(atleta.getId())).thenReturn(Optional.of(atleta));
        when(timeRepository.findById(time.getId())).thenReturn(Optional.of(time));

        assertTrue(atletaService.marcarLesao(atleta.getId(), true, dirigenteId).lesionado());
        assertTrue(atleta.isLesionado());

        RegraNegocioException ex = assertThrows(RegraNegocioException.class,
                () -> atletaService.marcarLesao(atleta.getId(), false, UUID.randomUUID()));
        assertEquals("ACESSO_NEGADO", ex.getCodigo());
        assertTrue(atleta.isLesionado());

        assertFalse(atletaService.marcarLesao(atleta.getId(), false, dirigenteId).lesionado());
        assertFalse(atleta.isLesionado());
    }
}
