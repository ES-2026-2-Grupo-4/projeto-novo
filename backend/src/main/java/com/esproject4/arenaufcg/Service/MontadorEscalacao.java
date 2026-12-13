package com.esproject4.arenaufcg.Service;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.esproject4.arenaufcg.DTO.EscalacaoResponseDTO;
import com.esproject4.arenaufcg.Model.Atleta;
import com.esproject4.arenaufcg.Model.AtletaEscalado;
import com.esproject4.arenaufcg.Model.Escalacao;
import com.esproject4.arenaufcg.Repository.AtletaRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

// Monta o EscalacaoResponseDTO buscando nome e idade dos atletas (T06) numa consulta só.
@Component
@RequiredArgsConstructor
public class MontadorEscalacao {

    private final AtletaRepository atletaRepository;
    private final Clock clock;

    @Transactional
    public EscalacaoResponseDTO montar(Escalacao escalacao) {
        List<UUID> ids = escalacao.getAtletas().stream().map(AtletaEscalado::getAtletaId).toList();
        Map<UUID, Atleta> atletasPorId = atletaRepository.findAllById(ids).stream()
                .collect(Collectors.toMap(Atleta::getId, Function.identity()));
        return EscalacaoResponseDTO.de(escalacao, atletasPorId, OffsetDateTime.now(clock));
    }

    // null quando o time ainda não montou a escalação (usado na HU-17).
    public EscalacaoResponseDTO montarOuNulo(Escalacao escalacao) {
        return escalacao == null ? null : montar(escalacao);
    }
}
