package com.esproject4.arenaufcg.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import com.esproject4.arenaufcg.Exception.RegraNegocioException;
import com.esproject4.arenaufcg.Model.Campeonato;
import com.esproject4.arenaufcg.Model.FormatoDisputa;
import com.esproject4.arenaufcg.Model.Inscricao;
import com.esproject4.arenaufcg.Model.Modalidade;
import com.esproject4.arenaufcg.Model.StatusInscricao;
import com.esproject4.arenaufcg.Model.Time;

// Regras da entidade Inscricao. Mata Inscricao:69, :71, :89 e :90 e os getters de data.
class InscricaoTest {

    private final UUID organizadorId = UUID.randomUUID();
    private Inscricao inscricao;

    @BeforeEach
    void setUp() {
        Campeonato campeonato = new Campeonato("Copa UFCG", null, Modalidade.FUTSAL, FormatoDisputa.PONTOS_CORRIDOS,
                null, 4, LocalDate.of(2026, 12, 20), LocalDate.of(2027, 1, 20), organizadorId);
        Time time = new Time("Computação FC", "CCFC", Modalidade.FUTSAL, UUID.randomUUID());
        inscricao = new Inscricao(campeonato, time);
    }

    private static void assertErro(HttpStatus status, String codigo, RegraNegocioException ex) {
        assertEquals(status, ex.getStatus());
        assertEquals(codigo, ex.getCodigo());
    }

    @Test
    void novaInscricaoComecaPendenteComDataDeSolicitacao() {
        assertEquals(StatusInscricao.PENDENTE, inscricao.getStatus());
        assertNotNull(inscricao.getSolicitadaEm());
        assertNull(inscricao.getDecididaEm());
    }

    @Test
    void aprovarDeveRegistrarQuemDecidiuEQuando() {
        inscricao.aprovar(organizadorId);

        assertEquals(StatusInscricao.APROVADA, inscricao.getStatus());
        assertNotNull(inscricao.getDecididaEm());
        assertEquals(organizadorId, inscricao.getDecididaPor());
    }

    @Test
    void naoDeveAprovarInscricaoQueNaoEstaPendente() {
        inscricao.aprovar(organizadorId);

        RegraNegocioException ex = assertThrows(RegraNegocioException.class,
                () -> inscricao.aprovar(organizadorId));

        assertErro(HttpStatus.CONFLICT, "TRANSICAO_INVALIDA", ex);
    }

    @Test
    void removerExigeMotivo() {
        inscricao.aprovar(organizadorId);

        RegraNegocioException ex = assertThrows(RegraNegocioException.class, () -> inscricao.remover("  "));

        assertErro(HttpStatus.BAD_REQUEST, "MOTIVO_OBRIGATORIO", ex);
        assertEquals(StatusInscricao.APROVADA, inscricao.getStatus());
    }

    @Test
    void soInscricaoAprovadaPodeSerRemovida() {
        RegraNegocioException ex = assertThrows(RegraNegocioException.class,
                () -> inscricao.remover("Desistência do time"));

        assertErro(HttpStatus.CONFLICT, "TRANSICAO_INVALIDA", ex);
        assertEquals(StatusInscricao.PENDENTE, inscricao.getStatus());
    }

    @Test
    void removerInscricaoAprovadaGuardaOMotivo() {
        inscricao.aprovar(organizadorId);

        inscricao.remover("Desistência do time");

        assertEquals(StatusInscricao.REMOVIDA, inscricao.getStatus());
        assertEquals("Desistência do time", inscricao.getMotivo());
    }
}
