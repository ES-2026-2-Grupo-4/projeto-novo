package com.esproject4.arenaufcg.DTO;

import java.util.UUID;

import com.esproject4.arenaufcg.Model.CondicaoAtleta;

// suspensaoId e partidasRestantes são nulos quando o atleta não está SUSPENSO.
public record CondicaoAtletaResponseDTO(UUID atletaId, UUID partidaId, CondicaoAtleta condicao,
                                        UUID suspensaoId, Integer partidasRestantes) {
}
