package com.esproject4.arenaufcg.Service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.esproject4.arenaufcg.DTO.SeguimentoResponseDTO;
import com.esproject4.arenaufcg.DTO.SituacaoSeguimentoDTO;
import com.esproject4.arenaufcg.Exception.RegraNegocioException;
import com.esproject4.arenaufcg.Model.Atleta;
import com.esproject4.arenaufcg.Model.Campeonato;
import com.esproject4.arenaufcg.Model.Seguimento;
import com.esproject4.arenaufcg.Model.StatusCampeonato;
import com.esproject4.arenaufcg.Model.Time;
import com.esproject4.arenaufcg.Model.TipoSeguimento;
import com.esproject4.arenaufcg.Repository.AtletaRepository;
import com.esproject4.arenaufcg.Repository.CampeonatoRepository;
import com.esproject4.arenaufcg.Repository.SeguimentoRepository;
import com.esproject4.arenaufcg.Repository.TimeRepository;

// T12: HU-18, HU-19 e HU-20 (seguir, deixar de seguir e situação do botão "Seguir").
@ExtendWith(MockitoExtension.class)
class SeguimentoServiceTest {

    @Mock private SeguimentoRepository seguimentoRepository;
    @Mock private TimeRepository timeRepository;
    @Mock private CampeonatoRepository campeonatoRepository;
    @Mock private AtletaRepository atletaRepository;

    @InjectMocks private SeguimentoService service;

    private final UUID usuarioId = UUID.randomUUID();
    private final UUID alvoId = UUID.randomUUID();

    // ---------- HU-18: seguir time ----------

    @Test
    @DisplayName("HU-18: deve seguir um time ativo")
    void deveSeguirTime() {
        Time time = timeAtivo("Leões da UFCG");
        when(timeRepository.findById(alvoId)).thenReturn(Optional.of(time));
        when(seguimentoRepository.existsByUsuarioIdAndTipoAndAlvoId(usuarioId, TipoSeguimento.TIME, alvoId))
                .thenReturn(false);
        when(seguimentoRepository.saveAndFlush(any(Seguimento.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        SeguimentoResponseDTO resposta = service.seguir(TipoSeguimento.TIME, alvoId, usuarioId);

        assertThat(resposta).isNotNull();
        verify(seguimentoRepository).saveAndFlush(any(Seguimento.class));
    }

    // ---------- HU-19: seguir campeonato e atleta ----------

    @Test
    @DisplayName("HU-19: deve seguir um campeonato fora de rascunho")
    void deveSeguirCampeonato() {
        Campeonato campeonato = org.mockito.Mockito.mock(Campeonato.class);
        when(campeonato.getStatus()).thenReturn(statusDiferenteDeRascunho());
        when(campeonato.getNome()).thenReturn("Copa Arena");
        when(campeonatoRepository.findByIdAndAtivoTrue(alvoId)).thenReturn(Optional.of(campeonato));
        when(seguimentoRepository.existsByUsuarioIdAndTipoAndAlvoId(usuarioId, TipoSeguimento.CAMPEONATO, alvoId))
                .thenReturn(false);
        when(seguimentoRepository.saveAndFlush(any(Seguimento.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        SeguimentoResponseDTO resposta = service.seguir(TipoSeguimento.CAMPEONATO, alvoId, usuarioId);

        assertThat(resposta).isNotNull();
        verify(seguimentoRepository).saveAndFlush(any(Seguimento.class));
    }

    @Test
    @DisplayName("HU-19: deve seguir um atleta ativo")
    void deveSeguirAtleta() {
        Atleta atleta = org.mockito.Mockito.mock(Atleta.class);
        when(atleta.getNome()).thenReturn("Maria Souza");
        when(atletaRepository.findByIdAndAtivoTrue(alvoId)).thenReturn(Optional.of(atleta));
        when(seguimentoRepository.existsByUsuarioIdAndTipoAndAlvoId(usuarioId, TipoSeguimento.ATLETA, alvoId))
                .thenReturn(false);
        when(seguimentoRepository.saveAndFlush(any(Seguimento.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        SeguimentoResponseDTO resposta = service.seguir(TipoSeguimento.ATLETA, alvoId, usuarioId);

        assertThat(resposta).isNotNull();
        verify(seguimentoRepository).saveAndFlush(any(Seguimento.class));
    }

    // ---------- Regras de erro ao seguir ----------

    @Test
    @DisplayName("Deve lançar JA_SEGUE (409) quando o usuário já segue o alvo")
    void deveLancarExcecaoQuandoJaSegue() {
        Time time = timeAtivo("Leões da UFCG");
        when(timeRepository.findById(alvoId)).thenReturn(Optional.of(time));
        when(seguimentoRepository.existsByUsuarioIdAndTipoAndAlvoId(usuarioId, TipoSeguimento.TIME, alvoId))
                .thenReturn(true);

        assertThatThrownBy(() -> service.seguir(TipoSeguimento.TIME, alvoId, usuarioId))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessage("Você já segue este item.");

        verify(seguimentoRepository, never()).saveAndFlush(any());
    }

    @Test
    @DisplayName("Deve lançar NAO_ENCONTRADO (404) quando o alvo não existe")
    void deveLancarExcecaoQuandoAlvoNaoExistir() {
        when(timeRepository.findById(alvoId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.seguir(TipoSeguimento.TIME, alvoId, usuarioId))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessage("Time não encontrado.");

        verify(seguimentoRepository, never()).saveAndFlush(any());
    }

    @Test
    @DisplayName("Não deve seguir campeonato em RASCUNHO")
    void naoDeveSeguirCampeonatoEmRascunho() {
        Campeonato rascunho = org.mockito.Mockito.mock(Campeonato.class);
        when(rascunho.getStatus()).thenReturn(StatusCampeonato.RASCUNHO);
        when(campeonatoRepository.findByIdAndAtivoTrue(alvoId)).thenReturn(Optional.of(rascunho));

        assertThatThrownBy(() -> service.seguir(TipoSeguimento.CAMPEONATO, alvoId, usuarioId))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessage("Campeonato não encontrado.");

        verify(seguimentoRepository, never()).saveAndFlush(any());
    }

    // ---------- HU-20: deixar de seguir e situação ----------

    @Test
    @DisplayName("HU-20: deve deixar de seguir apagando o registro")
    void deveDeixarDeSeguir() {
        Seguimento seguimento = Seguimento.de(usuarioId, TipoSeguimento.TIME, alvoId);
        when(seguimentoRepository.findByUsuarioIdAndTipoAndAlvoId(usuarioId, TipoSeguimento.TIME, alvoId))
                .thenReturn(Optional.of(seguimento));

        service.deixarDeSeguir(TipoSeguimento.TIME, alvoId, usuarioId);

        verify(seguimentoRepository).delete(seguimento);
    }

    @Test
    @DisplayName("Deve lançar NAO_ENCONTRADO (404) ao deixar de seguir alvo que não segue")
    void deveLancarExcecaoAoDeixarDeSeguirAlvoNaoSeguido() {
        when(seguimentoRepository.findByUsuarioIdAndTipoAndAlvoId(usuarioId, TipoSeguimento.TIME, alvoId))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.deixarDeSeguir(TipoSeguimento.TIME, alvoId, usuarioId))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessage("Você não segue este item.");

        verify(seguimentoRepository, never()).delete(any(Seguimento.class));
    }

    @Test
    @DisplayName("HU-20: deve informar se segue e o total de seguidores")
    void deveInformarSituacaoComTotalDeSeguidores() {
        Time time = timeAtivo("Leões da UFCG");
        when(timeRepository.findById(alvoId)).thenReturn(Optional.of(time));
        when(seguimentoRepository.existsByUsuarioIdAndTipoAndAlvoId(usuarioId, TipoSeguimento.TIME, alvoId))
                .thenReturn(true);
        when(seguimentoRepository.countByTipoAndAlvoId(TipoSeguimento.TIME, alvoId)).thenReturn(42L);

        SituacaoSeguimentoDTO situacao = service.situacao(TipoSeguimento.TIME, alvoId, usuarioId);

        assertThat(situacao.seguindo()).isTrue();
        assertThat(situacao.seguidores()).isEqualTo(42L);
    }

    // ---------- Auxiliares ----------

    private Time timeAtivo(String nome) {
        Time time = org.mockito.Mockito.mock(Time.class);
        when(time.isAtivo()).thenReturn(true);
        when(time.getNome()).thenReturn(nome);
        return time;
    }

    // Qualquer status que não seja RASCUNHO serve para o campeonato poder ser seguido.
    private StatusCampeonato statusDiferenteDeRascunho() {
        return Arrays.stream(StatusCampeonato.values())
                .filter(s -> s != StatusCampeonato.RASCUNHO)
                .findFirst()
                .orElseThrow();
    }
}