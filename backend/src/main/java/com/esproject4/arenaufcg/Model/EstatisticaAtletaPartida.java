package com.esproject4.arenaufcg.Model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.esproject4.arenaufcg.Exception.ValidacaoDominio;

@Entity
@Table(name = "match_player_statistics")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class EstatisticaAtletaPartida {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "match_id", nullable = false, updatable = false)
    private UUID partidaId;

    @Column(name = "team_id", nullable = false, updatable = false)
    private UUID timeId;

    @Column(name = "athlete_id", nullable = false, updatable = false)
    private UUID atletaId;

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

    @Enumerated(EnumType.STRING)
    @Column(name = "source", nullable = false, length = 20)
    private OrigemEstatistica origem;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime atualizadoEm;

    @PrePersist
    @PreUpdate
    void aoSalvar() {
        atualizadoEm = OffsetDateTime.now();
    }

    public static EstatisticaAtletaPartida nova(UUID partidaId, UUID timeId, UUID atletaId,
                                                OrigemEstatistica origem) {
        ValidacaoDominio.exigir(partidaId != null && timeId != null && atletaId != null,
                "Partida, time e atleta são obrigatórios");
        ValidacaoDominio.exigir(origem != null, "A origem da estatística é obrigatória");

        var e = new EstatisticaAtletaPartida();
        e.partidaId = partidaId;
        e.timeId = timeId;
        e.atletaId = atletaId;
        e.origem = origem;
        return e;
    }

    /** Consolida os eventos da súmula em estatísticas AUTOMATICA, uma por atleta. */
    public static List<EstatisticaAtletaPartida> consolidarEventos(UUID partidaId,
                                                                   Collection<EventoPartida> eventos) {
        Map<UUID, EstatisticaAtletaPartida> porAtleta = new LinkedHashMap<>();

        for (EventoPartida ev : eventos) {
            EstatisticaAtletaPartida principal = porAtleta.computeIfAbsent(ev.getAtletaId(),
                    id -> nova(partidaId, ev.getTimeId(), id, OrigemEstatistica.AUTOMATICA));
            principal.aplicar(ev);

            // Em GOL/PONTO, o atleta secundário é quem deu a assistência
            if (ev.getTipo().pontua() && ev.getAtletaSecundarioId() != null) {
                EstatisticaAtletaPartida assistente = porAtleta.computeIfAbsent(ev.getAtletaSecundarioId(),
                        id -> nova(partidaId, ev.getTimeId(), id, OrigemEstatistica.AUTOMATICA));
                assistente.assistencias++;
            }
        }
        return List.copyOf(porAtleta.values());
    }

    private void aplicar(EventoPartida ev) {
        switch (ev.getTipo()) {
            case GOL, PONTO -> golsOuPontos += ev.valorOuPadrao();
            case FALTA -> faltas++;
            case CARTAO_AMARELO -> cartoesAmarelos++;
            case CARTAO_VERMELHO -> cartoesVermelhos++;
            case DEFESA -> defesas++;
            case BLOQUEIO -> bloqueios++;
            case DESARME -> desarmes++;
            case SUBSTITUICAO -> { /* não gera estatística */ }
        }
    }

    /** Lançamento manual (por modalidade): a estatística passa a valer como origem MANUAL. */
    public void lancarManualmente(int golsOuPontos, int assistencias, int faltas, int defesas,
                                  int bloqueios, int desarmes, int cartoesAmarelos, int cartoesVermelhos) {
        ValidacaoDominio.exigir(golsOuPontos >= 0 && assistencias >= 0 && faltas >= 0 && defesas >= 0
                        && bloqueios >= 0 && desarmes >= 0 && cartoesAmarelos >= 0 && cartoesVermelhos >= 0,
                "As estatísticas não podem ser negativas");

        this.golsOuPontos = golsOuPontos;
        this.assistencias = assistencias;
        this.faltas = faltas;
        this.defesas = defesas;
        this.bloqueios = bloqueios;
        this.desarmes = desarmes;
        this.cartoesAmarelos = cartoesAmarelos;
        this.cartoesVermelhos = cartoesVermelhos;
        this.origem = OrigemEstatistica.MANUAL;
    }
}
