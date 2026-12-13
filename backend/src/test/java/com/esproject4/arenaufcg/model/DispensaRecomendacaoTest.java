package com.esproject4.arenaufcg.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import com.esproject4.arenaufcg.Exception.RegraNegocioException;
import com.esproject4.arenaufcg.Model.DispensaRecomendacao;
import com.esproject4.arenaufcg.Model.TipoSeguimento;

class DispensaRecomendacaoTest {

    @Test
    void deveCriarDispensa() {
        UUID usuarioId = UUID.randomUUID();
        UUID campeonatoId = UUID.randomUUID();

        DispensaRecomendacao dispensa = DispensaRecomendacao.de(usuarioId, TipoSeguimento.CAMPEONATO, campeonatoId);

        assertEquals(usuarioId, dispensa.getUsuarioId());
        assertEquals(TipoSeguimento.CAMPEONATO, dispensa.getTipo());
        assertEquals(campeonatoId, dispensa.getAlvoId());
    }

    @Test
    void deveRecusarDispensaSemUsuarioTipoOuAlvo() {
        UUID id = UUID.randomUUID();

        assertDadosInvalidos(() -> DispensaRecomendacao.de(null, TipoSeguimento.TIME, id));
        assertDadosInvalidos(() -> DispensaRecomendacao.de(id, null, id));
        assertDadosInvalidos(() -> DispensaRecomendacao.de(id, TipoSeguimento.ATLETA, null));
    }

    private void assertDadosInvalidos(Runnable criacao) {
        RegraNegocioException erro = assertThrows(RegraNegocioException.class, criacao::run);
        assertEquals("DADOS_INVALIDOS", erro.getCodigo());
        assertEquals(HttpStatus.BAD_REQUEST, erro.getStatus());
    }
}
