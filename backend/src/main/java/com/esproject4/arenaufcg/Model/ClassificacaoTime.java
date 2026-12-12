package com.esproject4.arenaufcg.Model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import com.esproject4.arenaufcg.Exception.ValidacaoDominio;

@Entity
@Table(name = "standings",
        indexes = @Index(name = "idx_standings_championship_team", columnList = "championship_id, team_id"))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ClassificacaoTime {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "championship_id", nullable = false, updatable = false)
    private UUID campeonatoId;

    @Column(name = "team_id", nullable = false, updatable = false)
    private UUID timeId;

    @Column(name = "group_name", length = 10)
    private String grupo;

    @Column(name = "points", nullable = false)
    private int pontos;

    @Column(name = "played", nullable = false)
    private int jogos;

    @Column(name = "wins", nullable = false)
    private int vitorias;

    @Column(name = "draws", nullable = false)
    private int empates;

    @Column(name = "losses", nullable = false)
    private int derrotas;

    @Column(name = "scored", nullable = false)
    private int golsPro;

    @Column(name = "conceded", nullable = false)
    private int golsContra;

    @Column(name = "goal_difference", nullable = false)
    private int saldoGols;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime atualizadoEm;

    @PrePersist
    @PreUpdate
    void aoSalvar() {
        atualizadoEm = OffsetDateTime.now();
    }

    public static ClassificacaoTime nova(UUID campeonatoId, UUID timeId, String grupo) {
        ValidacaoDominio.exigir(campeonatoId != null && timeId != null,
                "Campeonato e time são obrigatórios");

        var c = new ClassificacaoTime();
        c.campeonatoId = campeonatoId;
        c.timeId = timeId;
        c.grupo = grupo;
        return c;
    }

    public void aplicarResultado(int pro, int contra, RegraPontuacaoModalidade regra) {
        aplicarResultado(pro, contra, regra, false);
    }

    /** Variante com W.O.: perdeuPorWO indica que ESTE time perdeu por W.O. */
    public void aplicarResultado(int pro, int contra, RegraPontuacaoModalidade regra, boolean perdeuPorWO) {
        ValidacaoDominio.exigir(regra != null, "A regra de pontuação da modalidade é obrigatória");
        ValidacaoDominio.exigir(pro >= 0 && contra >= 0, "O placar não pode ser negativo");
        ValidacaoDominio.exigir(pro != contra || regra.permiteEmpate(),
                "Esta modalidade não admite empate");

        int ganhos = regra.pontos(pro, contra, perdeuPorWO);

        jogos++;
        golsPro += pro;
        golsContra += contra;
        saldoGols = golsPro - golsContra;
        pontos += ganhos;

        if (pro > contra) {
            vitorias++;
        } else if (pro == contra) {
            empates++;
        } else {
            derrotas++;
        }
    }

    /**
     * Zera a campanha do time e reaplica as súmulas ENCERRADAS em que ele jogou.
     * As súmulas precisam estar com vincularPartida(...) já chamado.
     */
    public void recalcular(List<Sumula> sumulas, RegraPontuacaoModalidade regra) {
        zerar();
        for (Sumula s : sumulas) {
            if (s.estaEncerrada() && s.envolve(timeId)) {
                aplicarResultado(s.placarDo(timeId), s.placarContra(timeId), regra);
            }
        }
    }

    public void definirGrupo(String grupo) {
        this.grupo = grupo;
    }

    private void zerar() {
        pontos = 0;
        jogos = 0;
        vitorias = 0;
        empates = 0;
        derrotas = 0;
        golsPro = 0;
        golsContra = 0;
        saldoGols = 0;
    }
}
