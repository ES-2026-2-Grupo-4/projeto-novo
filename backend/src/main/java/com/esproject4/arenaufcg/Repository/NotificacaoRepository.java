package com.esproject4.arenaufcg.Repository;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.esproject4.arenaufcg.Model.Notificacao;

public interface NotificacaoRepository extends JpaRepository<Notificacao, UUID> {

    // Caixa do usuário, da mais nova para a mais antiga.
    Page<Notificacao> findByUsuarioIdOrderByCriadaEmDesc(UUID usuarioId, Pageable pageable);

    // Só as não lidas.
    Page<Notificacao> findByUsuarioIdAndLidaFalseOrderByCriadaEmDesc(UUID usuarioId, Pageable pageable);

    long countByUsuarioIdAndLidaFalse(UUID usuarioId);

    // Busca SÓ se a notificação for do usuário: a de outra pessoa volta vazia (404).
    Optional<Notificacao> findByIdAndUsuarioId(UUID id, UUID usuarioId);

    // Marca todas as não lidas do usuário de uma vez. Devolve quantas mudaram.
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update Notificacao n set n.lida = true, n.lidaEm = :agora "
            + "where n.usuarioId = :usuarioId and n.lida = false")
    int marcarTodasComoLidas(@Param("usuarioId") UUID usuarioId, @Param("agora") OffsetDateTime agora);
}
