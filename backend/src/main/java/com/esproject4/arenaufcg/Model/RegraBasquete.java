package com.esproject4.arenaufcg.Model;

import com.esproject4.arenaufcg.Exception.ValidacaoDominio;

public class RegraBasquete implements RegraPontuacaoModalidade {

    @Override
    public boolean permiteEmpate() {
        return false;
    }

    @Override
    public void validarPlacarFinal(int placarCasa, int placarVisitante) {
        ValidacaoDominio.exigir(
                placarCasa >= 0 && placarVisitante >= 0,
                "PLACAR_INVALIDO_MODALIDADE",
                "O placar não pode ser negativo");

        ValidacaoDominio.exigir(
                placarCasa != placarVisitante,
                "PLACAR_INVALIDO_MODALIDADE",
                "Basquete não admite empate: registre o placar após a prorrogação");
    }

    @Override
    public int pontos(int pro, int contra, boolean perdeuPorWO) {
        if (perdeuPorWO) {
            return 0;
        }
        validarPlacarFinal(pro, contra);
        return pro > contra ? 2 : 1;
    }
}
