package com.esproject4.arenaufcg.DTO;

import java.util.List;
import java.util.UUID;

import com.esproject4.arenaufcg.DTO.PartidaResponseDTO.TimeResumo;

// Resposta do GET /api/v1/championships/{championshipId}/bracket (T07).
// A chave inteira: rodadas já jogadas, a em andamento e as futuras ("a definir").
public record ChaveamentoResponseDTO(UUID campeonatoId, List<RodadaDTO> rodadas) {

    // Uma rodada da chave. O 3º lugar vem como uma rodada própria, depois da final.
    public record RodadaDTO(int numero, String nome, List<ConfrontoDTO> confrontos) {
    }

    // Uma posição da rodada: ou já tem partida, ou é folga, ou ainda será definida.
    public record ConfrontoDTO(int posicao, Situacao situacao, PartidaResponseDTO partida, TimeResumo folga) {

        public static ConfrontoDTO comPartida(int posicao, PartidaResponseDTO partida) {
            return new ConfrontoDTO(posicao, Situacao.PARTIDA, partida, null);
        }

        public static ConfrontoDTO comFolga(int posicao, TimeResumo time) {
            return new ConfrontoDTO(posicao, Situacao.FOLGA, null, time);
        }

        public static ConfrontoDTO aDefinir(int posicao) {
            return new ConfrontoDTO(posicao, Situacao.A_DEFINIR, null, null);
        }
    }

    public enum Situacao {
        PARTIDA,
        FOLGA,
        A_DEFINIR
    }

    // Nome da rodada pelo número de partidas dela (posições da chave).
    public static String nomeDaRodada(int partidas) {
        return switch (partidas) {
            case 1 -> "Final";
            case 2 -> "Semifinal";
            case 4 -> "Quartas";
            case 8 -> "Oitavas";
            default -> partidas + " avos de final";
        };
    }
}