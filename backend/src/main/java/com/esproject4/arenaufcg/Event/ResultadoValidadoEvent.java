package com.esproject4.arenaufcg.Event;

import java.util.UUID;

// Publicado pela T09 quando a súmula é validada (depois de partida.finalizar(vencedorId)).
public record ResultadoValidadoEvent(UUID partidaId, int golsMandante, int golsVisitante) {
}
