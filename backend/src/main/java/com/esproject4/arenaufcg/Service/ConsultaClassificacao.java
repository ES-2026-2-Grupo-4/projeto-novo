package com.esproject4.arenaufcg.Service;

import java.util.List;
import java.util.UUID;

/**
 * Classificação de um grupo, do 1º para o último (ids dos times).
 * A regra real (pontos, saldo, desempates) é da T09. Até lá vale a versão temporária.
 */
public interface ConsultaClassificacao {

    List<UUID> classificadosDoGrupo(UUID campeonatoId, String grupo, int quantidade);
}
