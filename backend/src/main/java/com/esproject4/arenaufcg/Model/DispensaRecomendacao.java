package com.esproject4.arenaufcg.Model;

import java.time.OffsetDateTime;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;
import org.springframework.http.HttpStatus;

import com.esproject4.arenaufcg.Exception.RegraNegocioException;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

// Uma recomendação que o usuário dispensou (UC13, HU-23): o alvo não volta a ser recomendado para ele.
// target_id não tem FK porque aponta para três tabelas (como em follows, T12): o serviço confere o alvo antes de salvar.
@Entity
@Table(name = "recommendation_dismissals",
        uniqueConstraints = @UniqueConstraint(name = "uk_recommendation_dismissals_user_target",
                columnNames = {"user_id", "target_type", "target_id"}))
public class DispensaRecomendacao {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false, updatable = false)
    private UUID usuarioId;

    @Enumerated(EnumType.STRING)
    @Column(name = "target_type", nullable = false, length = 20, updatable = false, columnDefinition = "VARCHAR(20)")
    private TipoSeguimento tipo;

    @Column(name = "target_id", nullable = false, updatable = false)
    private UUID alvoId;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime dispensadaEm;

    protected DispensaRecomendacao() {}

    private DispensaRecomendacao(UUID usuarioId, TipoSeguimento tipo, UUID alvoId) {
        this.usuarioId = usuarioId;
        this.tipo = tipo;
        this.alvoId = alvoId;
    }

    public static DispensaRecomendacao de(UUID usuarioId, TipoSeguimento tipo, UUID alvoId) {
        if (usuarioId == null || tipo == null || alvoId == null) {
            throw new RegraNegocioException(HttpStatus.BAD_REQUEST, "DADOS_INVALIDOS",
                    "Usuário, tipo e alvo são obrigatórios para dispensar uma recomendação.");
        }
        return new DispensaRecomendacao(usuarioId, tipo, alvoId);
    }

    public UUID getId() {
        return id;
    }

    public UUID getUsuarioId() {
        return usuarioId;
    }

    public TipoSeguimento getTipo() {
        return tipo;
    }

    public UUID getAlvoId() {
        return alvoId;
    }

    public OffsetDateTime getDispensadaEm() {
        return dispensadaEm;
    }
}
