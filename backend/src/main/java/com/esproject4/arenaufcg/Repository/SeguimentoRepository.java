package com.esproject4.arenaufcg.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.esproject4.arenaufcg.Model.Seguimento;
import com.esproject4.arenaufcg.Model.TipoSeguimento;

public interface SeguimentoRepository extends JpaRepository<Seguimento, UUID> {

    Optional<Seguimento> findByUsuarioIdAndTipoAndAlvoId(UUID usuarioId, TipoSeguimento tipo, UUID alvoId);

    boolean existsByUsuarioIdAndTipoAndAlvoId(UUID usuarioId, TipoSeguimento tipo, UUID alvoId);

    // Total de seguidores de um alvo (botão "Seguir", HU-20).
    long countByTipoAndAlvoId(TipoSeguimento tipo, UUID alvoId);

    // "O que eu sigo" (HU-21), do mais recente para o mais antigo.
    List<Seguimento> findByUsuarioIdOrderBySeguidoEmDesc(UUID usuarioId);

    List<Seguimento> findByUsuarioIdAndTipoOrderBySeguidoEmDesc(UUID usuarioId, TipoSeguimento tipo);

    // Quem segue qualquer um dos alvos, sem repetir (ConsultaSeguidores, T13).
    @Query("select distinct s.usuarioId from Seguimento s where s.tipo = :tipo and s.alvoId in :alvoIds")
    List<UUID> findUsuarioIdsQueSeguem(@Param("tipo") TipoSeguimento tipo,
                                       @Param("alvoIds") Collection<UUID> alvoIds);

    // Alvos de um tipo que o usuário segue (ConsultaSeguidores, T16).
    @Query("select s.alvoId from Seguimento s where s.usuarioId = :usuarioId and s.tipo = :tipo")
    List<UUID> findAlvoIdsSeguidosPor(@Param("usuarioId") UUID usuarioId,
                                      @Param("tipo") TipoSeguimento tipo);
}
