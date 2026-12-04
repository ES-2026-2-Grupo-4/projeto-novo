package com.esproject4.arenaufcg.Service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;

import com.esproject4.arenaufcg.DTO.FormacoesResponseDTO;
import com.esproject4.arenaufcg.Exception.RegraNegocioException;
import com.esproject4.arenaufcg.Model.Campeonato;
import com.esproject4.arenaufcg.Model.Escalacao;
import com.esproject4.arenaufcg.Model.FormatoDisputa;
import com.esproject4.arenaufcg.Model.Modalidade;
import com.esproject4.arenaufcg.Model.Partida;
import com.esproject4.arenaufcg.Model.Time;
import com.esproject4.arenaufcg.Repository.EscalacaoRepository;
import com.esproject4.arenaufcg.Repository.PartidaRepository;

// Testes da HU-15 (formação tática). A PermissaoPartida é a real; só os repositórios são simulados.
@ExtendWith(MockitoExtension.class)
class FormacaoTaticaServiceTest {

    private static final OffsetDateTime AGORA = OffsetDateTime.of(2026, 12, 10, 12, 0, 0, 0, ZoneOffset.ofHours(-3));

    @Mock
    private PartidaRepository partidaRepository;

    @Mock
    private EscalacaoRepository escalacaoRepository;

    private FormacaoTaticaService service;

    private Campeonato campeonato;
    private UUID dirigenteId;
    private Time mandante;
    private Time visitante;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(AGORA.toInstant(), ZoneOffset.ofHours(-3));
        service = new FormacaoTaticaService(new PermissaoPartida(), partidaRepository, escalacaoRepository, clock);

        campeonato = new Campeonato("Copa Teste", null, Modalidade.FUTSAL, FormatoDisputa.PONTOS_CORRIDOS,
                null, 4, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31), UUID.randomUUID());
        dirigenteId = UUID.randomUUID();
        mandante = time("Computação FC", "CCFC", dirigenteId);
        visitante = time("Engenharia EC", "ENG", UUID.randomUUID());
    }

    @Test
    void deveAceitarFormacaoDaListaDaModalidade() {
        Partida partida = partida(AGORA.plusDays(2));
        Escalacao escalacao = new Escalacao(partida, mandante);
        when(escalacaoRepository.findByPartidaIdAndTimeId(partida.getId(), mandante.getId()))
                .thenReturn(Optional.of(escalacao));

        Escalacao resultado = service.definirFormacao(partida.getId(), mandante.getId(), "2-2", dirigenteId);

        assertThat(resultado.getFormacao()).isEqualTo("2-2");
    }

    @Test
    void deveRecusarFormacaoForaDaLista() {
        Partida partida = partida(AGORA.plusDays(2));
        when(escalacaoRepository.findByPartidaIdAndTimeId(partida.getId(), mandante.getId()))
                .thenReturn(Optional.of(new Escalacao(partida, mandante)));

        // 4-4-2 é formação de futebol, não de futsal.
        assertThatThrownBy(() -> service.definirFormacao(partida.getId(), mandante.getId(), "4-4-2", dirigenteId))
                .isInstanceOf(RegraNegocioException.class)
                .satisfies(ex -> {
                    RegraNegocioException rne = (RegraNegocioException) ex;
                    assertThat(rne.getStatus()).isEqualTo(HttpStatus.UNPROCESSABLE_CONTENT);
                    assertThat(rne.getCodigo()).isEqualTo("FORMACAO_INVALIDA");
                });
    }

    @Test
    void deveRecusarFormacaoComEscalacaoFechada() {
        Partida partida = partida(AGORA.minusMinutes(1));
        when(escalacaoRepository.findByPartidaIdAndTimeId(partida.getId(), mandante.getId()))
                .thenReturn(Optional.of(new Escalacao(partida, mandante)));

        assertThatThrownBy(() -> service.definirFormacao(partida.getId(), mandante.getId(), "2-2", dirigenteId))
                .isInstanceOf(RegraNegocioException.class)
                .satisfies(ex -> {
                    RegraNegocioException rne = (RegraNegocioException) ex;
                    assertThat(rne.getStatus()).isEqualTo(HttpStatus.CONFLICT);
                    assertThat(rne.getCodigo()).isEqualTo("ESCALACAO_FECHADA");
                });
    }

    @Test
    void deveNegarQuemNaoEDirigenteDoTime() {
        Partida partida = partida(AGORA.plusDays(2));

        assertThatThrownBy(() -> service.definirFormacao(partida.getId(), mandante.getId(), "2-2", UUID.randomUUID()))
                .isInstanceOf(RegraNegocioException.class)
                .satisfies(ex -> assertThat(((RegraNegocioException) ex).getCodigo()).isEqualTo("ACESSO_NEGADO"));
    }

    @Test
    void deveRecusarPartidaInexistente() {
        UUID partidaId = UUID.randomUUID();
        when(partidaRepository.findById(partidaId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.definirFormacao(partidaId, mandante.getId(), "2-2", dirigenteId))
                .isInstanceOf(RegraNegocioException.class)
                .satisfies(ex -> assertThat(((RegraNegocioException) ex).getCodigo()).isEqualTo("NAO_ENCONTRADO"));
    }

    @Test
    void deveCriarEscalacaoQuandoAindaNaoExiste() {
        Partida partida = partida(AGORA.plusDays(2));
        when(escalacaoRepository.findByPartidaIdAndTimeId(partida.getId(), mandante.getId()))
                .thenReturn(Optional.empty());
        when(escalacaoRepository.save(any(Escalacao.class))).thenAnswer(inv -> inv.getArgument(0));

        Escalacao resultado = service.definirFormacao(partida.getId(), mandante.getId(), "3-1", dirigenteId);

        assertThat(resultado.getTime()).isSameAs(mandante);
        assertThat(resultado.getFormacao()).isEqualTo("3-1");
    }

    @Test
    void devePermitirFormacoesDiferentesEmPartidasDiferentes() {
        Partida primeira = partida(AGORA.plusDays(2));
        Partida segunda = partida(AGORA.plusDays(9));
        when(escalacaoRepository.findByPartidaIdAndTimeId(primeira.getId(), mandante.getId()))
                .thenReturn(Optional.of(new Escalacao(primeira, mandante)));
        when(escalacaoRepository.findByPartidaIdAndTimeId(segunda.getId(), mandante.getId()))
                .thenReturn(Optional.of(new Escalacao(segunda, mandante)));

        Escalacao a = service.definirFormacao(primeira.getId(), mandante.getId(), "2-2", dirigenteId);
        Escalacao b = service.definirFormacao(segunda.getId(), mandante.getId(), "3-1", dirigenteId);

        assertThat(a.getFormacao()).isEqualTo("2-2");
        assertThat(b.getFormacao()).isEqualTo("3-1");
    }

    @Test
    void deveListarFormacoesDaModalidade() {
        FormacoesResponseDTO resposta = service.listarFormacoes(Modalidade.FUTSAL);

        assertThat(resposta.modalidade()).isEqualTo(Modalidade.FUTSAL);
        assertThat(resposta.titulares()).isEqualTo(5);
        assertThat(resposta.maxRelacionados()).isEqualTo(14);
        assertThat(resposta.formacoes()).isEqualTo(List.of("2-2", "3-1", "1-2-1", "4-0"));
    }

    // ---------- auxiliares ----------

    private Partida partida(OffsetDateTime horario) {
        Partida partida = new Partida(campeonato, mandante, visitante, horario, null);
        ReflectionTestUtils.setField(partida, "id", UUID.randomUUID());
        when(partidaRepository.findById(partida.getId())).thenReturn(Optional.of(partida));
        return partida;
    }

    private static Time time(String nome, String sigla, UUID dirigenteId) {
        Time time = new Time(nome, sigla, Modalidade.FUTSAL, dirigenteId);
        ReflectionTestUtils.setField(time, "id", UUID.randomUUID());
        return time;
    }
}
