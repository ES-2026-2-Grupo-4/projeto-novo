package com.esproject4.arenaufcg.Service;

import java.util.UUID;

/**
 * Contrato da T15 (UC15 Suspensão): diz se o atleta pode ser relacionado para a partida (RF-43).
 * A escalação (T08) só consulta; a condição do atleta (apto, suspenso, lesionado) é da T15.
 */
public interface ConsultaCondicaoAtleta {

    /** true se o atleta está APTO para a partida; false se está suspenso ou lesionado. */
    boolean estaApto(UUID atletaId, UUID partidaId);
}
