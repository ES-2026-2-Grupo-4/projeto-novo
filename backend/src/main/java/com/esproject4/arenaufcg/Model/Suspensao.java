package com.esproject4.arenaufcg.Model;

import java.time.OffsetDateTime;
import java.util.UUID;

import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;
import org.springframework.http.HttpStatus;

import com.esproject4.arenaufcg.Exception.RegraNegocioException;

import jakarta.persistence.CheckConstraint;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// Suspensão de um atleta OU de um time num campeonato (UC15, RF-43).
// É cumprida quando o time disputa "partidas" jogos do campeonato depois de "inicio".
// Nunca é apagada: revogar() só desativa (histórico, RF-38).
@Entity
@Table(name = "suspensions", check = @CheckConstraint(
        name = "ck_suspensions_target",
        constraint = "(athlete_id IS NULL) <> (team_id IS NULL)"))
public class Suspensao {

    public static final int TAMANHO_MAX_MOTIVO = 255;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "championship_id", nullable = false, updatable = false)
    private UUID campeonatoId;

    @Column(name = "athlete_id", updatable = false)
    private UUID atletaId;

    @Column(name = "team_id", updatable = false)
    private UUID timeId;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 20, updatable = false, columnDefinition = "VARCHAR(20)")
    private TipoSuspensao tipo;

    @JdbcTypeCode(SqlTypes.SMALLINT)
    @Column(name = "matches", nullable = false, updatable = false,
            columnDefinition = "SMALLINT CHECK (matches >= 1)")
    private int partidas;

    @Column(name = "reason", length = TAMANHO_MAX_MOTIVO)
    private String motivo;

    @Column(name = "origin_match_id", updatable = false)
    private UUID partidaOrigemId;

    @Column(name = "starts_at", nullable = false, updatable = false)
    private OffsetDateTime inicio;

    @Column(name = "created_by", updatable = false)
    private UUID criadoPor;

    @ColumnDefault("true")
    @Column(name = "active", nullable = false)
    private boolean ativa;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime criadoEm;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime atualizadoEm;

    protected Suspensao() {}

    private Suspensao(UUID campeonatoId, UUID atletaId, UUID timeId, TipoSuspensao tipo, int partidas,
                      String motivo, UUID partidaOrigemId, OffsetDateTime inicio, UUID criadoPor) {
        if (campeonatoId == null || tipo == null || inicio == null) {
            throw dadosInvalidos("Campeonato, tipo e início são obrigatórios.");
        }
        if ((atletaId == null) == (timeId == null)) {
            throw new RegraNegocioException(HttpStatus.UNPROCESSABLE_CONTENT, "ALVO_INVALIDO",
                    "Informe um atleta ou um time, não os dois.");
        }
        if (partidas < 1) {
            throw dadosInvalidos("A suspensão deve ser de pelo menos 1 partida.");
        }
        if (tipo == TipoSuspensao.PUNICAO && (motivo == null || motivo.isBlank())) {
            throw dadosInvalidos("O motivo da punição é obrigatório.");
        }
        if (motivo != null && motivo.length() > TAMANHO_MAX_MOTIVO) {
            throw dadosInvalidos("O motivo deve ter no máximo " + TAMANHO_MAX_MOTIVO + " caracteres.");
        }
        this.campeonatoId = campeonatoId;
        this.atletaId = atletaId;
        this.timeId = timeId;
        this.tipo = tipo;
        this.partidas = partidas;
        this.motivo = motivo;
        this.partidaOrigemId = partidaOrigemId;
        this.inicio = inicio;
        this.criadoPor = criadoPor;
        this.ativa = true;
    }

    // Suspensão automática de 1 partida gerada por cartão (vermelho ou acúmulo de amarelos).
    // Começa no horário da partida do cartão: conta a partir da próxima partida do time.
    public static Suspensao porCartao(Partida partida, UUID atletaId, TipoSuspensao tipo) {
        if (tipo == TipoSuspensao.PUNICAO) {
            throw dadosInvalidos("Punição não vem de cartão.");
        }
        return new Suspensao(partida.getCampeonato().getId(), atletaId, null, tipo, 1, null,
                partida.getId(), partida.getDataHora(), null);
    }

    // Punição aplicada pelo organizador a um atleta ou a um time, a partir de agora.
    public static Suspensao punicao(UUID campeonatoId, UUID atletaId, UUID timeId, int partidas,
                                    String motivo, OffsetDateTime inicio, UUID organizadorId) {
        return new Suspensao(campeonatoId, atletaId, timeId, TipoSuspensao.PUNICAO, partidas, motivo,
                null, inicio, organizadorId);
    }

    public void revogar() {
        this.ativa = false;
    }

    public boolean ehDoAtleta(UUID atletaId) {
        return this.atletaId != null && this.atletaId.equals(atletaId);
    }

    public boolean ehDoTime(UUID timeId) {
        return this.timeId != null && this.timeId.equals(timeId);
    }

    // Partidas que ainda faltam, dado quantas o time já disputou desde o início (nunca negativo).
    public int partidasRestantes(long partidasDisputadas) {
        return (int) Math.max(0, partidas - partidasDisputadas);
    }

    private static RegraNegocioException dadosInvalidos(String mensagem) {
        return new RegraNegocioException(HttpStatus.BAD_REQUEST, "DADOS_INVALIDOS", mensagem);
    }

    public UUID getId() {
        return id;
    }

    public UUID getCampeonatoId() {
        return campeonatoId;
    }

    public UUID getAtletaId() {
        return atletaId;
    }

    public UUID getTimeId() {
        return timeId;
    }

    public TipoSuspensao getTipo() {
        return tipo;
    }

    public int getPartidas() {
        return partidas;
    }

    public String getMotivo() {
        return motivo;
    }

    public UUID getPartidaOrigemId() {
        return partidaOrigemId;
    }

    public OffsetDateTime getInicio() {
        return inicio;
    }

    public UUID getCriadoPor() {
        return criadoPor;
    }

    public boolean isAtiva() {
        return ativa;
    }

    public OffsetDateTime getCriadoEm() {
        return criadoEm;
    }

    public OffsetDateTime getAtualizadoEm() {
        return atualizadoEm;
    }
}
