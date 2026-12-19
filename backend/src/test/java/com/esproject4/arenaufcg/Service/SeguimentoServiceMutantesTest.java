package com.esproject4.arenaufcg.Service;

import org.springframework.test.util.ReflectionTestUtils;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import com.esproject4.arenaufcg.DTO.SeguimentoResponseDTO;
import com.esproject4.arenaufcg.Exception.RegraNegocioException;
import com.esproject4.arenaufcg.Model.Campeonato;
import com.esproject4.arenaufcg.Model.Modalidade;
import com.esproject4.arenaufcg.Model.Seguimento;
import com.esproject4.arenaufcg.Model.StatusCampeonato;
import com.esproject4.arenaufcg.Model.Time;
import com.esproject4.arenaufcg.Model.TipoSeguimento;
import com.esproject4.arenaufcg.Repository.AtletaRepository;
import com.esproject4.arenaufcg.Repository.CampeonatoRepository;
import com.esproject4.arenaufcg.Repository.SeguimentoRepository;
import com.esproject4.arenaufcg.Repository.TimeRepository;

// Mata SeguimentoService:144 (nome do alvo vazio) e :153 (filtro de RASCUNHO trocado por "sempre true").
@ExtendWith(MockitoExtension.class)
class SeguimentoServiceMutantesTest {

    @Mock private SeguimentoRepository seguimentoRepository;
    @Mock private TimeRepository timeRepository;
    @Mock private CampeonatoRepository campeonatoRepository;
    @Mock private AtletaRepository atletaRepository;

    @InjectMocks private SeguimentoService service;

    private final UUID usuarioId = UUID.randomUUID();
    private final UUID alvoId = UUID.randomUUID();

    @Test
    void respostaDeveTrazerONomeDoAlvoSeguido() {
        Time time = new Time("Leões da UFCG", "LEO", Modalidade.FUTSAL, UUID.randomUUID());
        when(timeRepository.findById(alvoId)).thenReturn(Optional.of(time));
        when(seguimentoRepository.existsByUsuarioIdAndTipoAndAlvoId(usuarioId, TipoSeguimento.TIME, alvoId))
                .thenReturn(false);
        when(seguimentoRepository.saveAndFlush(any(Seguimento.class))).thenAnswer(inv -> inv.getArgument(0));

        SeguimentoResponseDTO resposta = service.seguir(TipoSeguimento.TIME, alvoId, usuarioId);

        assertThat(resposta.alvoNome()).isEqualTo("Leões da UFCG");
        assertThat(resposta.tipo()).isEqualTo(TipoSeguimento.TIME);
        assertThat(resposta.alvoId()).isEqualTo(alvoId);
    }

    // O teste antigo de RASCUNHO passava mesmo sem o filtro: o mock devolvia nome nulo e o
    // Optional ficava vazio pelo motivo errado. Aqui o campeonato tem nome, então só o filtro barra.
    @Test
    void campeonatoEmRascunhoComNomeNaoPodeSerSeguido() {
        Campeonato rascunho = Mockito.mock(Campeonato.class);
        when(rascunho.getStatus()).thenReturn(StatusCampeonato.RASCUNHO);
        lenient().when(rascunho.getNome()).thenReturn("Copa em preparação");
        when(campeonatoRepository.findByIdAndAtivoTrue(alvoId)).thenReturn(Optional.of(rascunho));

        assertThatThrownBy(() -> service.seguir(TipoSeguimento.CAMPEONATO, alvoId, usuarioId))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessage("Campeonato não encontrado.");

        verify(seguimentoRepository, never()).saveAndFlush(any());
    }

    // Rodada 2: mata Time:90 (isAtivo sempre true): time desativado não pode ser seguido.
    @Test
    void timeDesativadoNaoPodeSerSeguido() {
        Time time = new Time("Leões da UFCG", "LEO", Modalidade.FUTSAL, UUID.randomUUID());
        ReflectionTestUtils.setField(time, "ativo", false);
        when(timeRepository.findById(alvoId)).thenReturn(Optional.of(time));

        assertThatThrownBy(() -> service.seguir(TipoSeguimento.TIME, alvoId, usuarioId))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessage("Time não encontrado.");

        verify(seguimentoRepository, never()).saveAndFlush(any());
    }
}
