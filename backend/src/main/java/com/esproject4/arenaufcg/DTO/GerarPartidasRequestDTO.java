package com.esproject4.arenaufcg.DTO;

import java.util.List;
import java.util.UUID;

// Corpo do POST .../matches/generate. A lista pode vir vazia ou ausente
// (pontos corridos não usa cabeças de chave). Ordem = da melhor para a pior cabeça.
public record GerarPartidasRequestDTO(List<UUID> cabecasDeChave) {
}
