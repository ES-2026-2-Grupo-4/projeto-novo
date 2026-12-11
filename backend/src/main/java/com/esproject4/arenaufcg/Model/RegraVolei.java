package com.esproject4.arenaufcg.Model;

import com.esproject4.arenaufcg.Exception.ValidacaoDominio;

public class RegraVolei implements RegraPontuacaoModalidade {

    private static final int SETS_PARA_VENCER = 3;

    @Override
    public boolean permiteEmpate() {
        return false;
    }

    @Override
    public void validarPlacarFinal(int placarCasa, int placarVisitante) {
        int maior = Math.max(placarCasa, placarVisitante);
        int menor = Math.min(placarCasa, placarVisitante);

        ValidacaoDominio.exigir(
                menor >= 0
                        && maior == SETS_PARA_VENCER
                        && menor < SETS_PARA_VENCER,
                "PLACAR_INVALIDO_MODALIDADE",
                "Placar final inválido para o vôlei");
    }

    @Override
    public int pontos(int pro, int contra, boolean perdeuPorWO) {
        validarPlacarFinal(pro, contra);

        if (perdeuPorWO) {
            return 0;
        }
        if (pro > contra) {
            // 3x0 e 3x1 valem 3 pontos; 3x2 vale 2
            return contra == 2 ? 2 : 3;
        }
        // perdedor: 2x3 ganha 1 ponto; 0x3 e 1x3 não ganham nada
        return pro == 2 ? 1 : 0;
    }
}
