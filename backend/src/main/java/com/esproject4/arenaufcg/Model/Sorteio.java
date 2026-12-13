package com.esproject4.arenaufcg.Model;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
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
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

// Registro auditável de um sorteio (regra do UC-07): guarda a semente e o resultado.
// Com a mesma semente e os mesmos times, o sorteio se repete igual.
@Entity
@Table(name = "draws")
public class Sorteio {

    // Marca uma folga na ordem (posição da chave sem time).
    private static final String FOLGA = "-";

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "championship_id", nullable = false, updatable = false)
    private Campeonato campeonato;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 20)
    private TipoSorteio tipo;

    // Nula quando não houve sorteio de fato (ex.: chave montada pela classificação dos grupos).
    @Column(name = "seed")
    private Long semente;

    // Ids dos times na ordem do resultado, separados por vírgula; "-" = folga.
    // Guardado numa coluna só para não perder as folgas (nulos) nem a ordem.
    @Column(name = "slots", nullable = false, length = 4000)
    private String ordem;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private OffsetDateTime criadoEm;

    protected Sorteio() {
    }

    public Sorteio(Campeonato campeonato, TipoSorteio tipo, Long semente, List<UUID> ordem) {
        if (campeonato == null || tipo == null || ordem == null || ordem.isEmpty()) {
            throw new RegraNegocioException(HttpStatus.BAD_REQUEST, "DADOS_INVALIDOS",
                    "Campeonato, tipo e ordem do sorteio são obrigatórios.");
        }
        this.campeonato = campeonato;
        this.tipo = tipo;
        this.semente = semente;
        List<String> partes = new ArrayList<>();
        for (UUID id : ordem) {
            partes.add(id == null ? FOLGA : id.toString());
        }
        this.ordem = String.join(",", partes);
    }

    // A ordem como lista; null nas posições de folga.
    public List<UUID> getOrdem() {
        List<UUID> lista = new ArrayList<>();
        for (String parte : ordem.split(",")) {
            lista.add(FOLGA.equals(parte) ? null : UUID.fromString(parte));
        }
        return Collections.unmodifiableList(lista);
    }

    public UUID getId() {
        return id;
    }

    public Campeonato getCampeonato() {
        return campeonato;
    }

    public TipoSorteio getTipo() {
        return tipo;
    }

    public Long getSemente() {
        return semente;
    }

    public OffsetDateTime getCriadoEm() {
        return criadoEm;
    }
}
