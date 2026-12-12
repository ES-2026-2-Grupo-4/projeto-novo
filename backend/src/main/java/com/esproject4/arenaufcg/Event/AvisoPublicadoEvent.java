package com.esproject4.arenaufcg.Event;

import java.util.UUID;

// Publicado pela T11 (PublicacaoService.publicarAviso), depois de salvar o aviso.
public record AvisoPublicadoEvent(UUID publicacaoId, UUID campeonatoId) {
}
