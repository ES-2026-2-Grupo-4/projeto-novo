package com.esproject4.arenaufcg.Event;

import java.util.UUID;

// Publicado pela T15 (SuspensaoService.aplicarPunicao e suspensões automáticas).
public record AtletaSuspensoEvent(UUID atletaId, UUID campeonatoId, int partidas) {
}
