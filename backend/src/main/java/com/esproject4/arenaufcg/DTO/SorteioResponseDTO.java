package com.esproject4.arenaufcg.DTO;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import com.esproject4.arenaufcg.Model.Sorteio;
import com.esproject4.arenaufcg.Model.TipoSorteio;

// Sorteio auditável: com a mesma semente e os mesmos times, o resultado se repete.
// Na "ordem", null = folga.
public record SorteioResponseDTO(UUID id, TipoSorteio tipo, Long semente, List<UUID> ordem, OffsetDateTime criadoEm) {

    public static SorteioResponseDTO de(Sorteio s) {
        return new SorteioResponseDTO(s.getId(), s.getTipo(), s.getSemente(), s.getOrdem(), s.getCriadoEm());
    }
}
