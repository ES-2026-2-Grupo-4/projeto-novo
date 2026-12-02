package com.esproject4.arenaufcg.Service;

import java.util.UUID;

import org.springframework.stereotype.Component;

/**
 * TEMPORÁRIA: considera todo atleta APTO enquanto a T15 (UC15 Suspensão) não está integrada.
 * A T15 substitui esta classe pela implementação que consulta suspensões e lesões.
 */
@Component
public class ConsultaCondicaoAtletaTemporaria implements ConsultaCondicaoAtleta {

    @Override
    public boolean estaApto(UUID atletaId, UUID partidaId) {
        return true;
    }
}
