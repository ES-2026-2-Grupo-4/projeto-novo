package com.esproject4.arenaufcg.Model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.esproject4.arenaufcg.Exception.ValidacaoDominio;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "match_events")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class EventoPartida {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "team_id", nullable = false, updatable = false)
    private UUID timeId;

    @Column(name = "athlete_id", updatable = false)
    private UUID atletaId;

    @Column(name = "secondary_athlete_id", updatable = false)
    private UUID atletaSecundarioId;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false, length = 30, updatable = false)
    private TipoEventoPartida tipo;

    @JdbcTypeCode(SqlTypes.SMALLINT)
    @Column(name = "\"minute\"", updatable = false)
    private Integer minuto;

    @JdbcTypeCode(SqlTypes.SMALLINT)
    @Column(name = "\"period\"", updatable = false)
    private Integer periodo;

    @JdbcTypeCode(SqlTypes.SMALLINT)
    @Column(name = "\"value\"", updatable = false)
    private Integer valor;

    @Column(name = "description", length = 255, updatable = false)
    private String descricao;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime criadoEm;

    @PrePersist
    void aoCriar() {
        criadoEm = OffsetDateTime.now();
    }

    public static EventoPartida criar(UUID timeId, TipoEventoPartida tipo, UUID atletaId, UUID atletaSecundarioId,
                                      Integer minuto, Integer periodo, Integer valor, String descricao) {
        ValidacaoDominio.exigir(timeId != null, "O time do evento é obrigatório");
        ValidacaoDominio.exigir(tipo != null, "O tipo do evento é obrigatório");
        ValidacaoDominio.exigir(atletaId != null, "O atleta principal do evento é obrigatório");
        ValidacaoDominio.exigir(minuto == null || minuto >= 0, "O minuto do evento não pode ser negativo");
        ValidacaoDominio.exigir(periodo == null || periodo >= 1, "O período do evento deve ser maior ou igual a 1");
        ValidacaoDominio.exigir(valor == null || valor >= 0, "O valor do evento não pode ser negativo");
        ValidacaoDominio.exigir(descricao == null || descricao.length() <= 255,
                "A descrição do evento deve ter no máximo 255 caracteres");

        if (tipo.exigeAtletaSecundario()) {
            ValidacaoDominio.exigir(atletaSecundarioId != null,
                    "Substituição exige o atleta que entra (atleta secundário)");
        }
        if (atletaSecundarioId != null) {
            ValidacaoDominio.exigir(tipo.aceitaAtletaSecundario(),
                    "O tipo " + tipo + " não aceita atleta secundário");
            ValidacaoDominio.exigir(!atletaSecundarioId.equals(atletaId),
                    "O atleta secundário deve ser diferente do principal");
        }

        var e = new EventoPartida();
        e.timeId = timeId;
        e.tipo = tipo;
        e.atletaId = atletaId;
        e.atletaSecundarioId = atletaSecundarioId;
        e.minuto = minuto;
        e.periodo = periodo;
        e.valor = valor;
        e.descricao = descricao;
        return e;
    }

    /** Quanto o evento vale em gols/pontos (padrão 1). */
    public int valorOuPadrao() {
        return valor == null ? 1 : valor;
    }
}