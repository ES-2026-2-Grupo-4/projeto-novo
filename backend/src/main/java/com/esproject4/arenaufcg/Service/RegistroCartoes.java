package com.esproject4.arenaufcg.Service;

import java.util.UUID;

import com.esproject4.arenaufcg.Model.TipoCartao;

/**
 * Contrato da T15 (UC15 Suspensão) com a T09 (súmula): ao encerrar a súmula, a T09 informa
 * cada cartão. A T15 guarda o cartão e aplica as suspensões automáticas (RF-43).
 * Atleta que não joga por um dos times da partida: 422 ATLETA_FORA_DA_PARTIDA.
 */
public interface RegistroCartoes {

    void registrarCartao(UUID partidaId, UUID atletaId, TipoCartao tipo);
}
