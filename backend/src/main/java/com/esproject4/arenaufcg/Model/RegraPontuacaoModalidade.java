package com.esproject4.arenaufcg.Model;

import java.util.Comparator;

public interface RegraPontuacaoModalidade {

    boolean permiteEmpate();

    /** Lança RegraNegocioException se o placar final é impossível na modalidade. */
    void validarPlacarFinal(int placarCasa, int placarVisitante);

    /** Pontos que um time ganha na classificação; perdeuPorWO = este time perdeu por W.O. */
    int pontos(int pro, int contra, boolean perdeuPorWO);

    default int pontos(int pro, int contra) {
        return pontos(pro, contra, false);
    }

    default Comparator<ClassificacaoTime> criterioDesempate() {
    return Comparator.comparingInt(ClassificacaoTime::getPontos)
            .thenComparingInt(ClassificacaoTime::getVitorias)
            .thenComparingInt(ClassificacaoTime::getSaldoGols)
            .thenComparingInt(ClassificacaoTime::getGolsPro)
            .reversed();
    }
}