package com.esproject4.arenaufcg.Service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import com.esproject4.arenaufcg.DTO.*;
import com.esproject4.arenaufcg.Exception.RegraNegocioException;
import com.esproject4.arenaufcg.Model.*;
import com.esproject4.arenaufcg.Repository.*;

@ExtendWith(MockitoExtension.class)
class SumulaServiceTest {

    @Mock
    private SumulaRepository sumulaRepository;

    @Mock
    private PartidaRepository partidaRepository;

    @Mock
    private CampeonatoRepository campeonatoRepository;

    @Mock
    private EscalacaoRepository escalacaoRepository;

    @Mock
    private AuthService authService;

    @Mock
    private RegistroCartoes registroCartoes;

    @Mock
    private EstatisticaPartidaService estatisticaService;

    @Mock
    private ClassificacaoService classificacaoService;

    @InjectMocks
    private SumulaService service;

    private UUID partidaId;
    private UUID campeonatoId;
    private UUID mandanteId;
    private UUID visitanteId;
    private UUID arbitroId;
    private UUID atletaId;

    private Campeonato campeonato;
    private Partida partida;

    private static final String TOKEN = "Bearer token-teste";

    @BeforeEach
    void configurar() {
        partidaId = UUID.randomUUID();
        campeonatoId = UUID.randomUUID();
        mandanteId = UUID.randomUUID();
        visitanteId = UUID.randomUUID();
        arbitroId = UUID.randomUUID();
        atletaId = UUID.randomUUID();

        campeonato = mock(Campeonato.class);

        Time mandante = mock(Time.class);
        Time visitante = mock(Time.class);

        when(mandante.getId()).thenReturn(mandanteId);
        when(visitante.getId()).thenReturn(visitanteId);

        partida = new Partida(
                campeonato,
                mandante,
                visitante,
                OffsetDateTime.now().minusHours(2),
                null);

        ReflectionTestUtils.setField(partida, "id", partidaId);

        partida.definirArbitro(arbitroId);

        when(partidaRepository.findById(partidaId))
                .thenReturn(Optional.of(partida));

        when(campeonatoRepository.bloquearPorPartida(partidaId))
                .thenReturn(Optional.of(campeonato));
    }

    @Test
    void deveCadastrarSumulaEmRascunhoComSucesso() {
        autenticar(arbitroId, UserRole.ARBITRO);

        prepararNovaSumula();

        relacionarAtleta();

        when(campeonato.getModalidade())
                .thenReturn(Modalidade.FUTSAL);

        when(sumulaRepository.saveAndFlush(any(Sumula.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        RegistrarSumulaRequestDTO request = criarRequest(
                List.of(criarEventoDTO(TipoEventoPartida.GOL)));

        SumulaResponseDTO resposta =
                service.salvarRascunho(partidaId, request, TOKEN);

        assertEquals(StatusSumula.RASCUNHO, resposta.status());
        assertEquals(partidaId, resposta.partidaId());
        assertEquals(arbitroId, resposta.arbitroId());
        assertEquals(2, resposta.golsMandante());
        assertEquals(1, resposta.golsVisitante());
        assertEquals("Partida sem ocorrências", resposta.observacoes());

        assertEquals(1, resposta.eventos().size());

        assertEquals(
                TipoEventoPartida.GOL,
                resposta.eventos().get(0).tipo());

        assertEquals(
                atletaId,
                resposta.eventos().get(0).jogadorId());

        verify(sumulaRepository).saveAndFlush(any(Sumula.class));

        verifyNoInteractions(registroCartoes);
    }

    @Test
    void deveLancarExcecaoQuandoUsuarioNaoForArbitroNemOrganizador() {

        RegistrarSumulaRequestDTO request =
                criarRequest(List.of());

        List<UserRole> perfis = List.of(
                UserRole.DIRIGENTE,
                UserRole.ESPECTADOR,
                UserRole.ARBITRO,
                UserRole.ORGANIZADOR);

        when(campeonato.getOrganizadorId())
                .thenReturn(UUID.randomUUID());

        for (UserRole perfil : perfis) {
            autenticar(UUID.randomUUID(), perfil);

            RegraNegocioException ex = assertThrows(
                    RegraNegocioException.class,
                    () -> service.salvarRascunho(
                            partidaId, request, TOKEN));

            assertEquals(403, ex.getStatus().value());
            assertEquals("ACESSO_NEGADO", ex.getCodigo());
        }

        verifyNoInteractions(sumulaRepository);
        verifyNoInteractions(registroCartoes);
    }

    @Test
    void deveLancarExcecaoQuandoAtletaDoEventoNaoEstiverRelacionado() {
        autenticar(arbitroId, UserRole.ARBITRO);

        prepararNovaSumula();

        when(campeonato.getModalidade())
                .thenReturn(Modalidade.FUTSAL);

        when(escalacaoRepository.findByPartidaIdAndTimeId(
                partidaId, mandanteId))
                .thenReturn(Optional.empty());

        RegistrarSumulaRequestDTO request = criarRequest(
                List.of(criarEventoDTO(TipoEventoPartida.GOL)));

        RegraNegocioException ex = assertThrows(
                RegraNegocioException.class,
                () -> service.salvarRascunho(
                        partidaId, request, TOKEN));

        assertEquals(422, ex.getStatus().value());
        assertEquals("ATLETA_NAO_RELACIONADO", ex.getCodigo());

        verify(sumulaRepository, never())
                .saveAndFlush(any(Sumula.class));
    }

    @Test
    void deveLancarExcecaoQuandoEventoForIncompativelComModalidade() {
        autenticar(arbitroId, UserRole.ARBITRO);

        prepararNovaSumula();

        when(campeonato.getModalidade())
                .thenReturn(Modalidade.FUTSAL);

        RegistrarSumulaRequestDTO request = criarRequest(
                List.of(criarEventoDTO(TipoEventoPartida.BLOQUEIO)));

        RegraNegocioException ex = assertThrows(
                RegraNegocioException.class,
                () -> service.salvarRascunho(
                        partidaId, request, TOKEN));

        assertEquals(422, ex.getStatus().value());
        assertEquals("EVENTO_INCOMPATIVEL_MODALIDADE", ex.getCodigo());

        verify(sumulaRepository, never())
                .saveAndFlush(any(Sumula.class));
    }

    @Test
    void deveEncerrarSumulaECongelarEdicoesFuturas() {
        autenticar(arbitroId, UserRole.ARBITRO);

        Sumula sumula = criarSumula();

        prepararEncerramento(sumula);

        SumulaResponseDTO resposta =
                service.finalizar(partidaId, TOKEN);

        assertEquals(StatusSumula.ENCERRADA, resposta.status());
        assertEquals(StatusSumula.ENCERRADA, sumula.getStatus());
        assertEquals(StatusPartida.FINALIZADA, partida.getStatus());

        assertNotNull(sumula.getEncerradaEm());

        verify(partidaRepository).save(partida);
        verify(estatisticaService).consolidarEstatisticas(sumula);
        verify(classificacaoService).recalcular(campeonatoId);

        RegraNegocioException ex = assertThrows(
                RegraNegocioException.class,
                () -> service.salvarRascunho(
                        partidaId, criarRequest(List.of()), TOKEN));

        assertEquals(409, ex.getStatus().value());
        assertEquals("SUMULA_JA_ENCERRADA", ex.getCodigo());

        RegraNegocioException segundoEncerramento = assertThrows(
                RegraNegocioException.class,
                () -> service.finalizar(partidaId, TOKEN));

        assertEquals(
                "SUMULA_JA_ENCERRADA",
                segundoEncerramento.getCodigo());

        verify(sumulaRepository, times(1)).saveAndFlush(sumula);
        verifyNoInteractions(registroCartoes);
    }

    @Test
    void deveEnviarCartoesParaServicoDeSuspensaoAoEncerrarSumula() {
        autenticar(arbitroId, UserRole.ARBITRO);

        Sumula sumula = criarSumula();

        sumula.adicionarEvento(
                criarEvento(TipoEventoPartida.CARTAO_AMARELO));

        sumula.adicionarEvento(
                criarEvento(TipoEventoPartida.CARTAO_VERMELHO));

        sumula.adicionarEvento(
                criarEvento(TipoEventoPartida.GOL));

        relacionarAtleta();

        prepararEncerramento(sumula);

        service.finalizar(partidaId, TOKEN);

        verify(registroCartoes, times(1)).registrarCartao(
                partidaId,
                atletaId,
                TipoCartao.AMARELO);

        verify(registroCartoes, times(1)).registrarCartao(
                partidaId,
                atletaId,
                TipoCartao.VERMELHO);

        assertThrows(
                RegraNegocioException.class,
                () -> service.finalizar(partidaId, TOKEN));

        verifyNoMoreInteractions(registroCartoes);
    }

    private void autenticar(UUID usuarioId, UserRole perfil) {
        UserResponseDTO usuario = new UserResponseDTO(
                usuarioId,
                "Usuario Teste",
                "usuario@teste.com",
                perfil,
                true,
                OffsetDateTime.now());

        when(authService.getSessionUser(TOKEN))
                .thenReturn(usuario);
    }

    private void prepararNovaSumula() {
        when(campeonato.getId()).thenReturn(campeonatoId);

        when(sumulaRepository.findByPartidaId(partidaId))
                .thenReturn(Optional.empty());
    }

    private void prepararEncerramento(Sumula sumula) {
        when(campeonato.getId()).thenReturn(campeonatoId);

        when(campeonato.getModalidade())
                .thenReturn(Modalidade.FUTSAL);

        when(sumulaRepository.findByPartidaId(partidaId))
                .thenReturn(Optional.of(sumula));

        when(classificacaoService.selecionarRegra(Modalidade.FUTSAL))
                .thenReturn(new RegraFutebolFutsal());
    }

    private void relacionarAtleta() {
        Escalacao escalacao = mock(Escalacao.class);

        AtletaEscalado atleta = new AtletaEscalado(
                atletaId, 10, "ALA", true);

        when(escalacaoRepository.findByPartidaIdAndTimeId(
                partidaId, mandanteId))
                .thenReturn(Optional.of(escalacao));

        when(escalacao.buscarAtleta(atletaId))
                .thenReturn(Optional.of(atleta));
    }

    private RegistrarSumulaRequestDTO criarRequest(
            List<EventoPartidaDTO> eventos) {

        return new RegistrarSumulaRequestDTO(
                2,
                1,
                List.of(),
                "Partida sem ocorrências",
                eventos);
    }

    private EventoPartidaDTO criarEventoDTO(TipoEventoPartida tipo) {
        return new EventoPartidaDTO(
                tipo,
                15,
                1,
                1,
                mandanteId,
                atletaId,
                null,
                "Evento de teste");
    }

    private EventoPartida criarEvento(TipoEventoPartida tipo) {
        return EventoPartida.criar(
                mandanteId,
                tipo,
                atletaId,
                null,
                15,
                1,
                1,
                "Evento de teste");
    }

    private Sumula criarSumula() {
        Sumula sumula = Sumula.abrir(
                partidaId, campeonatoId, arbitroId);

        sumula.vincularPartida(mandanteId, visitanteId);

        sumula.registrarOuAtualizarDados(
                2, 1, List.of(), null);

        return sumula;
    }
}