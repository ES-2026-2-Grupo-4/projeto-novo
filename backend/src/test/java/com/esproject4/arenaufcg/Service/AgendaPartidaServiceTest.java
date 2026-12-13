
package com.esproject4.arenaufcg.Service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import com.esproject4.arenaufcg.Exception.RegraNegocioException;
import com.esproject4.arenaufcg.Model.Campeonato;
import com.esproject4.arenaufcg.Model.Partida;
import com.esproject4.arenaufcg.Model.User;
import com.esproject4.arenaufcg.Model.UserRole;
import com.esproject4.arenaufcg.Repository.PartidaRepository;
import com.esproject4.arenaufcg.Repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class AgendaPartidaServiceTest {

    @Mock
    private PartidaRepository partidaRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private Partida partida;

    @Mock
    private Campeonato campeonato;

    @Mock
    private User arbitro;

    private AgendaPartidaService agendaPartidaService;

    private UUID partidaId;
    private UUID usuarioId;
    private UUID arbitroId;
    private OffsetDateTime dataHora;

    @BeforeEach
    void setUp() {
        agendaPartidaService = new AgendaPartidaService(
                partidaRepository, userRepository);

        partidaId = UUID.randomUUID();
        usuarioId = UUID.randomUUID();
        arbitroId = UUID.randomUUID();
        dataHora = OffsetDateTime.now().plusDays(5);

        when(partida.getCampeonato()).thenReturn(campeonato);
    }

    @Test
    void deveAgendarDentroDoPeriodoDoCampeonato() {
        when(partidaRepository.findById(partidaId))
                .thenReturn(Optional.of(partida));
        when(campeonato.pertenceA(usuarioId)).thenReturn(true);
        when(partidaRepository.save(partida)).thenReturn(partida);

        Partida resultado = agendaPartidaService.agendar(
                partidaId, dataHora, usuarioId);

        assertThat(resultado).isSameAs(partida);
        verify(partida).agendar(dataHora);
        verify(partidaRepository).save(partida);
    }

    @Test
    void deveRecusarDataForaDoCampeonato() {
        when(partidaRepository.findById(partidaId))
                .thenReturn(Optional.of(partida));
        when(campeonato.pertenceA(usuarioId)).thenReturn(true);

        doThrow(new RegraNegocioException(
                HttpStatus.UNPROCESSABLE_CONTENT,
                "DATA_FORA_DO_CAMPEONATO",
                "A data da partida precisa estar dentro do período do campeonato."
        )).when(partida).agendar(dataHora);

        assertThatThrownBy(() -> agendaPartidaService.agendar(
                partidaId, dataHora, usuarioId))
                .isInstanceOf(RegraNegocioException.class)
                .satisfies(ex -> {
                    RegraNegocioException erro = (RegraNegocioException) ex;
                    assertThat(erro.getStatus())
                            .isEqualTo(HttpStatus.UNPROCESSABLE_CONTENT);
                    assertThat(erro.getCodigo())
                            .isEqualTo("DATA_FORA_DO_CAMPEONATO");
                });

        verify(partidaRepository, never()).save(any());
    }

    @Test
    void deveRecusarAgendarPartidaFinalizada() {
        when(partidaRepository.findById(partidaId))
                .thenReturn(Optional.of(partida));
        when(campeonato.pertenceA(usuarioId)).thenReturn(true);

        doThrow(new RegraNegocioException(
                HttpStatus.CONFLICT,
                "PARTIDA_NAO_EDITAVEL",
                "Só é possível agendar uma partida que ainda está agendada."
        )).when(partida).agendar(dataHora);

        assertThatThrownBy(() -> agendaPartidaService.agendar(
                partidaId, dataHora, usuarioId))
                .isInstanceOf(RegraNegocioException.class)
                .satisfies(ex -> {
                    RegraNegocioException erro = (RegraNegocioException) ex;
                    assertThat(erro.getStatus()).isEqualTo(HttpStatus.CONFLICT);
                    assertThat(erro.getCodigo()).isEqualTo("PARTIDA_NAO_EDITAVEL");
                });

        verify(partidaRepository, never()).save(any());
    }

    @Test
    void deveNegarAgendarQuemNaoEOrganizador() {
        when(partidaRepository.findById(partidaId))
                .thenReturn(Optional.of(partida));
        when(campeonato.pertenceA(usuarioId)).thenReturn(false);

        assertThatThrownBy(() -> agendaPartidaService.agendar(
                partidaId, dataHora, usuarioId))
                .isInstanceOf(RegraNegocioException.class)
                .satisfies(ex -> {
                    RegraNegocioException erro = (RegraNegocioException) ex;
                    assertThat(erro.getStatus()).isEqualTo(HttpStatus.FORBIDDEN);
                    assertThat(erro.getCodigo()).isEqualTo("ACESSO_NEGADO");
                });

        verify(partida, never()).agendar(any());
        verify(partidaRepository, never()).save(any());
    }

    @Test
    void deveDesignarArbitro() {
        when(partidaRepository.findById(partidaId))
                .thenReturn(Optional.of(partida));
        when(campeonato.pertenceA(usuarioId)).thenReturn(true);
        when(userRepository.findById(arbitroId))
                .thenReturn(Optional.of(arbitro));
        when(arbitro.getRole()).thenReturn(UserRole.ARBITRO);
        when(partidaRepository.save(partida)).thenReturn(partida);

        Partida resultado = agendaPartidaService.designarArbitro(
                partidaId, arbitroId, usuarioId);

        assertThat(resultado).isSameAs(partida);
        verify(partida).definirArbitro(arbitroId);
        verify(partidaRepository).save(partida);
    }

    @Test
    void deveRecusarUsuarioQueNaoEArbitro() {
        when(partidaRepository.findById(partidaId))
                .thenReturn(Optional.of(partida));
        when(campeonato.pertenceA(usuarioId)).thenReturn(true);
        when(userRepository.findById(arbitroId))
                .thenReturn(Optional.of(arbitro));
        when(arbitro.getRole()).thenReturn(UserRole.DIRIGENTE);

        assertThatThrownBy(() -> agendaPartidaService.designarArbitro(
                partidaId, arbitroId, usuarioId))
                .isInstanceOf(RegraNegocioException.class)
                .satisfies(ex -> {
                    RegraNegocioException erro = (RegraNegocioException) ex;
                    assertThat(erro.getStatus())
                            .isEqualTo(HttpStatus.UNPROCESSABLE_CONTENT);
                    assertThat(erro.getCodigo()).isEqualTo("ARBITRO_INVALIDO");
                });

        verify(partida, never()).definirArbitro(any());
        verify(partidaRepository, never()).save(any());
    }
}