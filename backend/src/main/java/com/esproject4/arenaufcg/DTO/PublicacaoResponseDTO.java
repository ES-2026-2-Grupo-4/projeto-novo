package com.esproject4.arenaufcg.DTO;

import java.time.OffsetDateTime;
import java.util.UUID;

import com.esproject4.arenaufcg.Model.Campeonato;
import com.esproject4.arenaufcg.Model.Publicacao;
import com.esproject4.arenaufcg.Model.TipoPublicacao;
import com.esproject4.arenaufcg.Model.EventoNoticia;

public record PublicacaoResponseDTO(
    UUID id,
    CampeonatoResumoDTO campeonato,
    TipoPublicacao tipo,
    String titulo,
    String conteudo,
    EventoNoticia evento,
    UUID partidaId,
    OffsetDateTime criadaEm,
    OffsetDateTime editadaEm
    
) {

    public record CampeonatoResumoDTO(
        UUID id,
        String nome
    ) {
        public static CampeonatoResumoDTO de(Campeonato campeonato) {
            return new CampeonatoResumoDTO(
                campeonato.getId(),
                campeonato.getNome()
            );
        }
    }

    public static PublicacaoResponseDTO de(Publicacao publicacao) {
        return new PublicacaoResponseDTO(
            publicacao.getId(),
            CampeonatoResumoDTO.de(publicacao.getCampeonato()),
            publicacao.getTipo(),
            publicacao.getTitulo(),
            publicacao.getConteudo(),
            publicacao.getEvento(),
            publicacao.getPartidaId(),
            publicacao.getCreatedAt(),
            publicacao.getUpdatedAt()
        );
    }
}