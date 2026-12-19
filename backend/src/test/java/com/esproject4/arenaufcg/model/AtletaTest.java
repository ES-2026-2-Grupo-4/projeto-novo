package com.esproject4.arenaufcg.model;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import com.esproject4.arenaufcg.Exception.RegraNegocioException;
import com.esproject4.arenaufcg.Model.Atleta;
import com.esproject4.arenaufcg.Model.Modalidade;
import com.esproject4.arenaufcg.Model.Posicao;
import com.esproject4.arenaufcg.Model.Time;

// Regras da entidade Atleta. Mata Atleta:68 (posição), :106 (limite do nome) e os getters :139 e :143.
class AtletaTest {

    private final Time timeDeFutsal = new Time("Computação FC", "CCFC", Modalidade.FUTSAL, UUID.randomUUID());

    @Test
    void deveGuardarOsDadosInformados() {
        LocalDate nascimento = LocalDate.of(2003, 5, 10);

        Atleta atleta = new Atleta(timeDeFutsal, "Pedro Silva", "Pedrinho", nascimento, Posicao.ALA);

        assertEquals("Pedro Silva", atleta.getNome());
        assertEquals("Pedrinho", atleta.getApelido());
        assertEquals(nascimento, atleta.getDataNascimento());
        assertEquals(Posicao.ALA, atleta.getPosicaoPreferida());
    }

    @Test
    void naoDeveAceitarPosicaoDeOutraModalidade() {
        RegraNegocioException ex = assertThrows(RegraNegocioException.class,
                () -> new Atleta(timeDeFutsal, "Pedro Silva", null, null, Posicao.LEVANTADOR));

        assertEquals(HttpStatus.UNPROCESSABLE_CONTENT, ex.getStatus());
        assertEquals("POSICAO_INVALIDA", ex.getCodigo());
    }

    @Test
    void nomeComExatamenteOTamanhoMaximoEAceito() {
        String nome = "a".repeat(Atleta.TAMANHO_MAX_NOME);

        assertDoesNotThrow(() -> new Atleta(timeDeFutsal, nome, null, null, Posicao.ALA));
    }

    @Test
    void nomeUmCaractereAcimaDoMaximoERecusado() {
        String nome = "a".repeat(Atleta.TAMANHO_MAX_NOME + 1);

        RegraNegocioException ex = assertThrows(RegraNegocioException.class,
                () -> new Atleta(timeDeFutsal, nome, null, null, Posicao.ALA));

        assertEquals("DADOS_INVALIDOS", ex.getCodigo());
    }
}
