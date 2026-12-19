package com.esproject4.arenaufcg.model;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

// O Campeonato lança a RegraNegocioException do pacote Service, não a do pacote Exception.
import com.esproject4.arenaufcg.Service.RegraNegocioException;
import com.esproject4.arenaufcg.Model.Campeonato;
import com.esproject4.arenaufcg.Model.FormatoDisputa;
import com.esproject4.arenaufcg.Model.Modalidade;

// Valores-limite do Campeonato que o CampeonatoTest não usava.
// Mata Campeonato:148 (atualizar sem validar), :169, :312 (2), :318 (2) e :323.
class CampeonatoLimitesTest {

    private static final LocalDate INICIO = LocalDate.of(2026, 12, 20);
    private static final LocalDate FIM = LocalDate.of(2027, 1, 20);

    private static Campeonato pontosCorridos(int maxTimes) {
        return new Campeonato("Copa UFCG", null, Modalidade.FUTSAL, FormatoDisputa.PONTOS_CORRIDOS,
                null, maxTimes, INICIO, FIM, UUID.randomUUID());
    }

    private static Campeonato faseDeGrupos(int grupos, int maxTimes) {
        return new Campeonato("Copa UFCG", null, Modalidade.FUTSAL, FormatoDisputa.FASE_DE_GRUPOS,
                grupos, maxTimes, INICIO, FIM, UUID.randomUUID());
    }

    // ---------- quantidade de grupos: de 1 até maxTimes ----------

    @Test
    void umGrupoEAceito() {
        assertEquals(1, faseDeGrupos(1, 8).getQuantidadeGrupos());
    }

    @Test
    void tantosGruposQuantoTimesEAceito() {
        assertEquals(8, faseDeGrupos(8, 8).getQuantidadeGrupos());
    }

    @Test
    void maisGruposQueTimesERecusado() {
        RegraNegocioException ex = assertThrows(RegraNegocioException.class, () -> faseDeGrupos(9, 8));

        assertEquals("DADOS_INVALIDOS", ex.getCodigo());
    }

    // ---------- faixa de números: de 0 a 99, mínimo <= máximo ----------

    @Test
    void faixaComecandoEmZeroEAceita() {
        Campeonato campeonato = pontosCorridos(8);

        campeonato.definirFaixaNumeros(0, 10);

        assertEquals(0, campeonato.getNumeroMinimo());
    }

    @Test
    void faixaDeUmUnicoNumeroNoTopoEAceita() {
        Campeonato campeonato = pontosCorridos(8);

        campeonato.definirFaixaNumeros(99, 99);

        assertEquals(99, campeonato.getNumeroMinimo());
        assertEquals(99, campeonato.getNumeroMaximo());
    }

    @Test
    void minimoMaiorQueMaximoERecusado() {
        Campeonato campeonato = pontosCorridos(8);

        RegraNegocioException ex = assertThrows(RegraNegocioException.class,
                () -> campeonato.definirFaixaNumeros(11, 10));

        assertEquals("FAIXA_DE_NUMEROS_INVALIDA", ex.getCodigo());
    }

    // ---------- atualizar ----------

    @Test
    void atualizarDeveValidarOsDados() {
        Campeonato campeonato = pontosCorridos(8);

        RegraNegocioException ex = assertThrows(RegraNegocioException.class,
                () -> campeonato.atualizar("Copa UFCG", null, Modalidade.FUTSAL, FormatoDisputa.PONTOS_CORRIDOS,
                        null, 8, FIM, INICIO));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        assertEquals("DADOS_INVALIDOS", ex.getCodigo());
        assertEquals(INICIO, campeonato.getDataInicio());
    }

    @Test
    void maxTimesIgualAsVagasOcupadasEAceito() {
        Campeonato campeonato = pontosCorridos(4);
        campeonato.reservarVaga();
        campeonato.reservarVaga();

        assertDoesNotThrow(() -> campeonato.atualizar("Copa UFCG", null, Modalidade.FUTSAL,
                FormatoDisputa.PONTOS_CORRIDOS, null, 2, INICIO, FIM));
        assertEquals(2, campeonato.getMaxTimes());
    }

    @Test
    void maxTimesMenorQueAsVagasOcupadasERecusado() {
        Campeonato campeonato = pontosCorridos(4);
        campeonato.reservarVaga();
        campeonato.reservarVaga();
        campeonato.reservarVaga();

        RegraNegocioException ex = assertThrows(RegraNegocioException.class,
                () -> campeonato.atualizar("Copa UFCG", null, Modalidade.FUTSAL, FormatoDisputa.PONTOS_CORRIDOS,
                        null, 2, INICIO, FIM));

        assertEquals("MAX_TIMES_MENOR_QUE_VAGAS", ex.getCodigo());
    }

    // Rodada 2: mata Campeonato:318 (maximo < 0 trocado por maximo <= 0).
    @Test
    void faixaDeUmUnicoNumeroNaBaseEAceita() {
        Campeonato campeonato = pontosCorridos(8);

        campeonato.definirFaixaNumeros(0, 0);

        assertEquals(0, campeonato.getNumeroMinimo());
        assertEquals(0, campeonato.getNumeroMaximo());
    }
}
