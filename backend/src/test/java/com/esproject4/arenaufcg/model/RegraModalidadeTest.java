package com.esproject4.arenaufcg.model;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import com.esproject4.arenaufcg.Model.Modalidade;
import com.esproject4.arenaufcg.Model.RegraModalidade;

// Testes da HU-15: limites e formações de cada modalidade.
class RegraModalidadeTest {

    @Test
    void deveCalcularTitularesDaFormacaoNoFutsal() {
        // 2 + 2 + goleiro
        assertThat(RegraModalidade.FUTSAL.titularesDaFormacao("2-2")).isEqualTo(5);
        assertThat(RegraModalidade.FUTSAL.titularesDaFormacao("1-2-1")).isEqualTo(5);
    }

    @Test
    void deveCalcularTitularesDaFormacaoNoFutebol() {
        assertThat(RegraModalidade.FUTEBOL.titularesDaFormacao("4-4-2")).isEqualTo(11);
        assertThat(RegraModalidade.FUTEBOL.titularesDaFormacao("4-2-3-1")).isEqualTo(11);
    }

    @Test
    void deveCalcularTitularesNoBasquete() {
        // basquete não tem goleiro: só a soma
        assertThat(RegraModalidade.BASQUETE.titularesDaFormacao("2-3")).isEqualTo(5);
    }

    @Test
    void deveCalcularTitularesNoVolei() {
        assertThat(RegraModalidade.VOLEI.titularesDaFormacao("5-1")).isEqualTo(6);
        assertThat(RegraModalidade.VOLEI.titularesDaFormacao("6-2")).isEqualTo(6);
    }

    @Test
    void deveAcharARegraDaModalidade() {
        assertThat(RegraModalidade.de(Modalidade.FUTSAL)).isEqualTo(RegraModalidade.FUTSAL);
        assertThat(RegraModalidade.de(Modalidade.VOLEI).getMaxRelacionados()).isEqualTo(14);
    }

    @Test
    void todaFormacaoDaListaDeveFecharONumeroDeTitulares() {
        // Garante que a lista de formações não tem erro de digitação.
        for (RegraModalidade regra : RegraModalidade.values()) {
            for (String formacao : regra.getFormacoes()) {
                assertThat(regra.titularesDaFormacao(formacao))
                        .as("%s em %s", formacao, regra)
                        .isEqualTo(regra.getTitulares());
            }
        }
    }
}
