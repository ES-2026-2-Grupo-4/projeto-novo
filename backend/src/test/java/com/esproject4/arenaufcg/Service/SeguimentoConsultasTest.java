package com.esproject4.arenaufcg.Service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.esproject4.arenaufcg.DTO.SeguimentoResponseDTO;
import com.esproject4.arenaufcg.Exception.RegraNegocioException;
import com.esproject4.arenaufcg.Model.Seguimento;
import com.esproject4.arenaufcg.Model.Time;
import com.esproject4.arenaufcg.Model.TipoSeguimento;
import com.esproject4.arenaufcg.Repository.AtletaRepository;
import com.esproject4.arenaufcg.Repository.CampeonatoRepository;
import com.esproject4.arenaufcg.Repository.SeguimentoRepository;
import com.esproject4.arenaufcg.Repository.TimeRepository;

// T12: HU-21 ("O que eu sigo") e contrato ConsultaSeguidores (T13 e T16).
@ExtendWith(MockitoExtension.class)
class SeguimentoConsultasTest {

    @Mock private SeguimentoRepository seguimentoRepository;
    @Mock private TimeRepository timeRepository;
    @Mock private CampeonatoRepository campeonatoRepository;
    @Mock private AtletaRepository atletaRepository;

    @InjectMocks private SeguimentoService service;

    private final UUID usuarioId = UUID.randomUUID();

    // ---------- HU-21 ----------

    @Test
    @DisplayName("HU-21: deve listar do mais recente para o mais antigo")
    void deveListarSeguidosDoMaisRecenteParaOMaisAntigo() {
        UUID recenteId = UUID.randomUUID();
        UUID antigoId = UUID.randomUUID();
        Time recente = timeAtivo("Time Recente");
        Time antigo = timeAtivo("Time Antigo");

        // O repositório já devolve ordenado (OrderBySeguidoEmDesc); o service não pode embaralhar.
        when(seguimentoRepository.findByUsuarioIdOrderBySeguidoEmDesc(usuarioId)).thenReturn(List.of(
                Seguimento.de(usuarioId, TipoSeguimento.TIME, recenteId),
                Seguimento.de(usuarioId, TipoSeguimento.TIME, antigoId)));
        when(timeRepository.findById(recenteId)).thenReturn(Optional.of(recente));
        when(timeRepository.findById(antigoId)).thenReturn(Optional.of(antigo));

        List<SeguimentoResponseDTO> lista = service.listarDoUsuario(usuarioId, null);

        assertThat(lista).extracting(SeguimentoResponseDTO::alvoId)
                .containsExactly(recenteId, antigoId);
        assertThat(lista).extracting(SeguimentoResponseDTO::alvoNome)
                .containsExactly("Time Recente", "Time Antigo");
    }

    @Test
    @DisplayName("HU-21: deve filtrar os seguidos por tipo")
    void deveFiltrarSeguidosPorTipo() {
        UUID timeId = UUID.randomUUID();
        Time time = timeAtivo("Leões da UFCG");

        when(seguimentoRepository.findByUsuarioIdAndTipoOrderBySeguidoEmDesc(usuarioId, TipoSeguimento.TIME))
                .thenReturn(List.of(Seguimento.de(usuarioId, TipoSeguimento.TIME, timeId)));
        when(timeRepository.findById(timeId)).thenReturn(Optional.of(time));

        // minúsculas e espaços de propósito: o service faz trim() e toUpperCase()
        List<SeguimentoResponseDTO> lista = service.listarDoUsuario(usuarioId, " time ");

        assertThat(lista).hasSize(1);
        assertThat(lista.get(0).tipo()).isEqualTo(TipoSeguimento.TIME);
        verify(seguimentoRepository, never()).findByUsuarioIdOrderBySeguidoEmDesc(any());
    }

    @Test
    @DisplayName("HU-21: não deve listar alvo que foi removido")
    void naoDeveListarAlvoRemovido() {
        UUID existenteId = UUID.randomUUID();
        UUID removidoId = UUID.randomUUID();
        Time existente = timeAtivo("Time Existente");

        when(seguimentoRepository.findByUsuarioIdOrderBySeguidoEmDesc(usuarioId)).thenReturn(List.of(
                Seguimento.de(usuarioId, TipoSeguimento.TIME, removidoId),
                Seguimento.de(usuarioId, TipoSeguimento.TIME, existenteId)));
        when(timeRepository.findById(removidoId)).thenReturn(Optional.empty());
        when(timeRepository.findById(existenteId)).thenReturn(Optional.of(existente));

        List<SeguimentoResponseDTO> lista = service.listarDoUsuario(usuarioId, null);

        assertThat(lista).extracting(SeguimentoResponseDTO::alvoId)
                .containsExactly(existenteId)
                .doesNotContain(removidoId);
    }

    // ---------- Contrato ConsultaSeguidores ----------

    @Test
    @DisplayName("Contrato: deve retornar seguidores de vários alvos sem repetir")
    void deveRetornarSeguidoresDeVariosAlvosSemRepetir() {
        UUID alvo1 = UUID.randomUUID();
        UUID alvo2 = UUID.randomUUID();
        UUID ana = UUID.randomUUID();
        UUID bruno = UUID.randomUUID();

        // Repetição de propósito: o contrato promete Set sem duplicados.
        when(seguimentoRepository.findUsuarioIdsQueSeguem(TipoSeguimento.TIME, List.of(alvo1, alvo2)))
                .thenReturn(List.of(ana, bruno, ana));

        Set<UUID> seguidores = service.seguidores(TipoSeguimento.TIME, List.of(alvo1, alvo2));

        assertThat(seguidores).containsExactlyInAnyOrder(ana, bruno);
    }

    // ---------- Extras (fora dos 13, mas o service tem essas regras) ----------

    @Test
    @DisplayName("Contrato: lista vazia de alvos devolve conjunto vazio sem consultar o banco")
    void deveRetornarConjuntoVazioQuandoNaoHaAlvos() {
        Set<UUID> seguidores = service.seguidores(TipoSeguimento.TIME, List.of());

        assertThat(seguidores).isEmpty();
        verifyNoInteractions(seguimentoRepository);
    }

    @Test
    @DisplayName("Contrato: seguidosPor devolve os ids dos alvos do tipo")
    void deveRetornarIdsDosAlvosSeguidosPorUsuario() {
        UUID alvo1 = UUID.randomUUID();
        UUID alvo2 = UUID.randomUUID();
        when(seguimentoRepository.findAlvoIdsSeguidosPor(usuarioId, TipoSeguimento.TIME))
                .thenReturn(List.of(alvo1, alvo2));

        List<UUID> ids = service.seguidosPor(usuarioId, TipoSeguimento.TIME);

        assertThat(ids).containsExactly(alvo1, alvo2);
    }

    @Test
    @DisplayName("HU-21: type inválido deve lançar DADOS_INVALIDOS (400)")
    void deveLancarExcecaoQuandoTypeForInvalido() {
        assertThatThrownBy(() -> service.listarDoUsuario(usuarioId, "JOGADOR"))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessage("type deve ser TIME, CAMPEONATO ou ATLETA.");

        verifyNoInteractions(seguimentoRepository);
    }

    @Test
    @DisplayName("HU-21: type em branco lista tudo, igual a type nulo")
    void deveListarTudoQuandoTypeEstiverEmBranco() {
        when(seguimentoRepository.findByUsuarioIdOrderBySeguidoEmDesc(usuarioId)).thenReturn(List.of());

        assertThat(service.listarDoUsuario(usuarioId, "  ")).isEmpty();

        verify(seguimentoRepository, never())
                .findByUsuarioIdAndTipoOrderBySeguidoEmDesc(any(), any());
    }

    // ---------- Auxiliar ----------

    // Cria o mock ANTES de usá-lo em outro when(...), para não aninhar stubbing.
    private Time timeAtivo(String nome) {
        Time time = mock(Time.class);
        when(time.isAtivo()).thenReturn(true);
        when(time.getNome()).thenReturn(nome);
        return time;
    }
}