package com.esproject4.arenaufcg.Model;

import java.time.OffsetDateTime;
import java.util.UUID;

import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.springframework.http.HttpStatus;
import com.esproject4.arenaufcg.Exception.RegraNegocioException;

import jakarta.persistence.*;

@Entity
@Table(name = "athlete_team_history",
        indexes = {
                @Index(name = "idx_ath_team_history_athlete_joined",
                        columnList = "athlete_id, joined_at DESC"),
                @Index(name = "idx_ath_team_history_team_championship",
                        columnList = "team_id, championship_id")
        })
public class AthleteTeamHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "athlete_id", nullable = false, updatable = false)
    private Atleta atleta;

    @ManyToOne(optional = false)
    @JoinColumn(name = "team_id", nullable = false, updatable = false)
    private Time time;

    // Pode ser nulo: a passagem nao esta necessariamente vinculada a um campeonato.
    @ManyToOne
    @JoinColumn(name = "championship_id")
    private Campeonato campeonato;

    @Column(name = "joined_at", nullable = false)
    private OffsetDateTime joinedAt;

    @Column(name = "left_at")
    private OffsetDateTime leftAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20, nullable = false, columnDefinition = "VARCHAR(20)")
    private StatusHistoricoAtleta status;

    @JdbcTypeCode(SqlTypes.SMALLINT)
    @ColumnDefault("0")
    @Column(name = "titles_won", nullable = false)
    private int titlesWon;

    protected AthleteTeamHistory() {}

    public AthleteTeamHistory(Atleta atleta, Time time, Campeonato campeonato, OffsetDateTime joinedAt) {
        if (atleta == null || time == null || joinedAt == null) {
            throw dadosInvalidos(
                    "Atleta, time e data de entrada são obrigatórios.");
        }

        this.atleta = atleta;
        this.time = time;
        this.campeonato = campeonato;
        this.joinedAt = joinedAt;
        this.status = StatusHistoricoAtleta.ATIVO;
        this.titlesWon = 0;
    }

    // Encerra a passagem do atleta pelo time.
    public void encerrar(OffsetDateTime quando) {
        encerrarVinculo(quando);
    }

    public void registrarTitulo() {
        incrementarTitulo();
    }

    public UUID getId() { return id; }
    public Atleta getAtleta() { return atleta; }
    public Time getTime() { return time; }
    public Campeonato getCampeonato() { return campeonato; }
    public OffsetDateTime getJoinedAt() { return joinedAt; }
    public OffsetDateTime getLeftAt() { return leftAt; }
    public StatusHistoricoAtleta getStatus() { return status; }
    public int getTitlesWon() { return titlesWon; }

    public static AthleteTeamHistory registrarEntrada(Atleta atleta, Time time,
        Campeonato campeonato, OffsetDateTime dataEntrada) {
            return new AthleteTeamHistory(atleta, time, campeonato, dataEntrada);
    }

    public void encerrarVinculo(OffsetDateTime dataSaida) {
        if (dataSaida == null) {
            throw dadosInvalidos("A data de saída é obrigatória.");
        }

        if (dataSaida.isBefore(joinedAt)) {
            throw dadosInvalidos(
                    "A data de saída não pode ser anterior à data de entrada.");
        }

        if (status == StatusHistoricoAtleta.ENCERRADO) {
            throw new RegraNegocioException(
                    HttpStatus.CONFLICT,
                    "TRANSICAO_INVALIDA",
                    "O vínculo já está encerrado.");
        }

        this.leftAt = dataSaida;
        this.status = StatusHistoricoAtleta.ENCERRADO;
    }

    public void incrementarTitulo() {
        this.titlesWon++;
    }

    private RegraNegocioException dadosInvalidos(String mensagem) {
        return new RegraNegocioException(
                HttpStatus.BAD_REQUEST,
                "DADOS_INVALIDOS",
                mensagem);
    }
}
