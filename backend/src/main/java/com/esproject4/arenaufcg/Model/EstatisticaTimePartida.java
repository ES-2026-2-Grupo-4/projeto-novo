package com.esproject4.arenaufcg.Model;

import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.UUID;

import jakarta.persistence.*;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(
    name = "match_team_statistics",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_match_team_stats",
        columnNames = {"match_id", "team_id"}
    )
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class EstatisticaTimePartida {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "match_id", nullable = false, updatable = false)
    private UUID partidaId;

    @Column(name = "team_id", nullable = false, updatable = false)
    private UUID timeId;

    @Column(name = "goals_or_points", nullable = false)
    private int golsOuPontos;

    @Column(name = "assists", nullable = false)
    private int assistencias;

    @Column(name = "fouls", nullable = false)
    private int faltas;

    @Column(name = "saves", nullable = false)
    private int defesas;

    @Column(name = "blocks", nullable = false)
    private int bloqueios;

    @Column(name = "tackles", nullable = false)
    private int desarmes;

    @Column(name = "yellow_cards", nullable = false)
    private int cartoesAmarelos;

    @Column(name = "red_cards", nullable = false)
    private int cartoesVermelhos;

    @Column(name = "possession")
    private Integer posseBola;

    @Column(name = "shots")
    private Integer finalizacoes;

    @Column(name = "shots_on_target")
    private Integer finalizacoesNoGol;

    @Column(name = "corners")
    private Integer escanteios;

    @Column(name = "offsides")
    private Integer impedimentos;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime atualizadoEm;

    public static EstatisticaTimePartida nova(
            UUID partidaId, UUID timeId) {

        EstatisticaTimePartida estatistica =
                new EstatisticaTimePartida();

        estatistica.partidaId = partidaId;
        estatistica.timeId = timeId;

        return estatistica;
    }

    public void recalcular(
            Collection<EstatisticaAtletaPartida> atletas) {

        zerarEstatisticasAutomaticas();

        for (EstatisticaAtletaPartida atleta : atletas) {
            if (timeId.equals(atleta.getTimeId())) {
                somar(atleta);
            }
        }
    }

    private void somar(EstatisticaAtletaPartida atleta) {
        golsOuPontos += atleta.getGolsOuPontos();
        assistencias += atleta.getAssistencias();
        faltas += atleta.getFaltas();
        defesas += atleta.getDefesas();
        bloqueios += atleta.getBloqueios();
        desarmes += atleta.getDesarmes();
        cartoesAmarelos += atleta.getCartoesAmarelos();
        cartoesVermelhos += atleta.getCartoesVermelhos();
    }

    private void zerarEstatisticasAutomaticas() {
        golsOuPontos = 0;
        assistencias = 0;
        faltas = 0;
        defesas = 0;
        bloqueios = 0;
        desarmes = 0;
        cartoesAmarelos = 0;
        cartoesVermelhos = 0;
    }

    public void atualizarManualmente(
            Integer posseBola,
            Integer finalizacoes,
            Integer finalizacoesNoGol,
            Integer escanteios,
            Integer impedimentos) {

        this.posseBola = posseBola;
        this.finalizacoes = finalizacoes;
        this.finalizacoesNoGol = finalizacoesNoGol;
        this.escanteios = escanteios;
        this.impedimentos = impedimentos;
    }

    @PrePersist
    @PreUpdate
    void aoSalvar() {
        atualizadoEm = OffsetDateTime.now();
    }
}