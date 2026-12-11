package com.esproject4.arenaufcg.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import com.esproject4.arenaufcg.Exception.RegraNegocioException;
import com.esproject4.arenaufcg.Model.Seguimento;
import com.esproject4.arenaufcg.Model.TipoSeguimento;

class SeguimentoTest {

    @Test
    void deveCriarSeguimento() {
        UUID usuarioId = UUID.randomUUID();
        UUID timeId = UUID.randomUUID();

        Seguimento seguimento = Seguimento.de(usuarioId, TipoSeguimento.TIME, timeId);

        assertEquals(usuarioId, seguimento.getUsuarioId());
        assertEquals(TipoSeguimento.TIME, seguimento.getTipo());
        assertEquals(timeId, seguimento.getAlvoId());
    }

    @Test
    void deveRecusarSeguimentoSemUsuarioTipoOuAlvo() {
        UUID id = UUID.randomUUID();

        assertDadosInvalidos(() -> Seguimento.de(null, TipoSeguimento.TIME, id));
        assertDadosInvalidos(() -> Seguimento.de(id, null, id));
        assertDadosInvalidos(() -> Seguimento.de(id, TipoSeguimento.ATLETA, null));
    }

    private void assertDadosInvalidos(Runnable criacao) {
        RegraNegocioException erro = assertThrows(RegraNegocioException.class, criacao::run);
        assertEquals("DADOS_INVALIDOS", erro.getCodigo());
        assertEquals(HttpStatus.BAD_REQUEST, erro.getStatus());
    }
}
