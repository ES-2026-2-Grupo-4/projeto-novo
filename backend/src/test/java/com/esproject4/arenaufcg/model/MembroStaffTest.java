package com.esproject4.arenaufcg.model;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import com.esproject4.arenaufcg.Exception.RegraNegocioException;
import com.esproject4.arenaufcg.Model.FuncaoStaff;
import com.esproject4.arenaufcg.Model.MembroStaff;
import com.esproject4.arenaufcg.Model.Modalidade;
import com.esproject4.arenaufcg.Model.Time;

// Regras da entidade MembroStaff. Mata MembroStaff:54 (validação no construtor) e :82 (limite do nome).
class MembroStaffTest {

    private final Time time = new Time("Computação FC", "CCFC", Modalidade.FUTSAL, UUID.randomUUID());

    @Test
    void construtorDeveRecusarNomeVazio() {
        RegraNegocioException ex = assertThrows(RegraNegocioException.class,
                () -> new MembroStaff(time, " ", FuncaoStaff.TECNICO));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        assertEquals("DADOS_INVALIDOS", ex.getCodigo());
    }

    @Test
    void construtorDeveRecusarFuncaoVazia() {
        RegraNegocioException ex = assertThrows(RegraNegocioException.class,
                () -> new MembroStaff(time, "Carlos Lima", null));

        assertEquals("DADOS_INVALIDOS", ex.getCodigo());
    }

    @Test
    void nomeComExatamenteOTamanhoMaximoEAceito() {
        String nome = "a".repeat(MembroStaff.TAMANHO_MAX_NOME);

        assertDoesNotThrow(() -> new MembroStaff(time, nome, FuncaoStaff.MEDICO));
    }

    @Test
    void nomeUmCaractereAcimaDoMaximoERecusado() {
        String nome = "a".repeat(MembroStaff.TAMANHO_MAX_NOME + 1);

        assertThrows(RegraNegocioException.class, () -> new MembroStaff(time, nome, FuncaoStaff.MEDICO));
    }
}
