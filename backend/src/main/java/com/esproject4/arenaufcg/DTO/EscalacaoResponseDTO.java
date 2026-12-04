package com.esproject4.arenaufcg.DTO;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.esproject4.arenaufcg.Model.Atleta;
import com.esproject4.arenaufcg.Model.AtletaEscalado;
import com.esproject4.arenaufcg.Model.Escalacao;
import com.esproject4.arenaufcg.Model.Time;

// Resposta de todos os endpoints de escalação. SEM CPF e SEM data de nascimento (só a idade).
// "fechada" e "fechaEm" servem para o front travar a tela no horário da partida.
public record EscalacaoResponseDTO(
        UUID id,
        UUID partidaId,
        TimeResumo time,
        String formacao,
        boolean fechada,
        OffsetDateTime fechaEm,
        int titulares,
        int relacionados,
        List<AtletaEscaladoDTO> atletas) {

    public record TimeResumo(UUID id, String nome, String sigla) {
        public static TimeResumo de(Time time) {
            return new TimeResumo(time.getId(), time.getNome(), time.getSigla());
        }
    }

    // atletasPorId vem do MontadorEscalacao (nome e data de nascimento do Atleta da T06).
    public static EscalacaoResponseDTO de(Escalacao e, Map<UUID, Atleta> atletasPorId, OffsetDateTime agora) {
        List<AtletaEscaladoDTO> atletas = e.getAtletas().stream()
                .map(a -> paraDTO(a, atletasPorId))
                .toList();

        return new EscalacaoResponseDTO(
                e.getId(),
                e.getPartida().getId(),
                TimeResumo.de(e.getTime()),
                e.getFormacao(),
                e.estaFechada(agora),
                e.getFechaEm(),
                e.contarTitulares(),
                e.contarRelacionados(),
                atletas);
    }

    private static AtletaEscaladoDTO paraDTO(AtletaEscalado a, Map<UUID, Atleta> atletasPorId) {
        Atleta atleta = atletasPorId.get(a.getAtletaId());
        String nome = (atleta != null) ? atleta.getNome() : null;
        LocalDate dataNascimento = (atleta != null) ? atleta.getDataNascimento() : null;
        return AtletaEscaladoDTO.de(a, nome, dataNascimento);
    }
}
