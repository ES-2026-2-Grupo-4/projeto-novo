package com.esproject4.arenaufcg.Event;

import java.util.UUID;

// Publicado quando a data/hora (T07, agendar) ou o local (T08, definirLocal) de uma partida muda.
public record PartidaAlteradaEvent(UUID partidaId, String oQueMudou) {

    public static final String DATA = "DATA";
    public static final String LOCAL = "LOCAL";

    public PartidaAlteradaEvent {
        if (!DATA.equals(oQueMudou) && !LOCAL.equals(oQueMudou)) {
            throw new IllegalArgumentException("oQueMudou deve ser DATA ou LOCAL");
        }
    }
}
