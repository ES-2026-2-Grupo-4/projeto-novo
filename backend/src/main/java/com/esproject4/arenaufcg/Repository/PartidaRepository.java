package com.esproject4.arenaufcg.Repository;

import java.time.OffsetDateTime;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.esproject4.arenaufcg.Model.Partida;
import com.esproject4.arenaufcg.Model.StatusPartida;

// PROVISÓRIO (T08): sai quando a T07 entregar o repositório oficial da Partida.
public interface PartidaRepository extends JpaRepository<Partida, UUID> {

    // T15: partidas do time no campeonato com horário entre "de" e "ate" (os dois exclusivos),
    // sem contar as canceladas. Usado para saber se uma suspensão já foi cumprida.
    @Query("""
        select count(p) from Partida p
        where p.campeonato.id = :campeonatoId
          and (p.mandante.id = :timeId or p.visitante.id = :timeId)
          and p.dataHora > :de
          and p.dataHora < :ate
          and p.status <> :cancelada
        """)
    long contarDoTimeEntre(@Param("campeonatoId") UUID campeonatoId,
                           @Param("timeId") UUID timeId,
                           @Param("de") OffsetDateTime de,
                           @Param("ate") OffsetDateTime ate,
                           @Param("cancelada") StatusPartida cancelada);

    default long contarDisputadasDoTimeEntre(UUID campeonatoId, UUID timeId, OffsetDateTime de, OffsetDateTime ate) {
        return contarDoTimeEntre(campeonatoId, timeId, de, ate, StatusPartida.CANCELADA);
    }
}
