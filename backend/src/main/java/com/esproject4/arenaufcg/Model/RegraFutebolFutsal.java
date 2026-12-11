package com.esproject4.arenaufcg.Model;

import java.util.Comparator;
import com.esproject4.arenaufcg.Exception.ValidacaoDominio;

public class RegraFutebolFutsal implements RegraPontuacaoModalidade {

    @Override
    public boolean permiteEmpate() {
        return true;
    }

    @Override
    public void validarPlacarFinal(int placarCasa, int placarVisitante) {
        ValidacaoDominio.exigir(
                placarCasa >= 0 && placarVisitante >= 0,
                "PLACAR_INVALIDO_MODALIDADE",
                "O placar não pode ser negativo");
    }

    @Override
    public int pontos(int pro, int contra, boolean perdeuPorWO) {
        if (perdeuPorWO || pro < contra) {
            return 0;
        }
        return pro > contra ? 3 : 1;
    }

    @Override
    public Comparator<ClassificacaoTime> criterioDesempate() {
        return Comparator.comparingInt(ClassificacaoTime::getPontos)
                .thenComparingInt(ClassificacaoTime::getVitorias)
                .thenComparingInt(ClassificacaoTime::getSaldoGols)
                .thenComparingInt(ClassificacaoTime::getGolsPro)
                .reversed();
    }
}