package com.esproject4.arenaufcg.Event;

import java.util.UUID;

// Publicado quando a FINAL é validada (T09) ou o campeonato termina com um campeão.
public record CampeaoDefinidoEvent(UUID campeonatoId, UUID timeId) {
}
