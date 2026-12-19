package com.esproject4.arenaufcg.Service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.esproject4.arenaufcg.DTO.InscricaoResponseDTO;
import com.esproject4.arenaufcg.Model.Campeonato;
import com.esproject4.arenaufcg.Model.FormatoDisputa;
import com.esproject4.arenaufcg.Model.Inscricao;
import com.esproject4.arenaufcg.Model.Modalidade;
import com.esproject4.arenaufcg.Model.StatusInscricao;
import com.esproject4.arenaufcg.Model.Time;
import com.esproject4.arenaufcg.Repository.CampeonatoRepository;
import com.esproject4.arenaufcg.Repository.InscricaoRepository;

// Mata InscricaoOrganizadorService:41 e :66: aprovar e remover devolviam null sem nenhum teste notar.
@ExtendWith(MockitoExtension.class)
class InscricaoOrganizadorServiceMutantesTest {

    @Mock private InscricaoRepository inscricaoRepository;
    @Mock private CampeonatoRepository campeonatoRepository;

    @InjectMocks private InscricaoOrganizadorService service;

    private final UUID organizadorId = UUID.randomUUID();
    private final UUID inscricaoId = UUID.randomUUID();
    private Inscricao inscricao;

    @BeforeEach
    void setUp() {
        Campeonato campeonato = new Campeonato("Copa UFCG", null, Modalidade.FUTSAL,
                FormatoDisputa.PONTOS_CORRIDOS, null, 4, LocalDate.now().plusDays(10),
                LocalDate.now().plusDays(40), organizadorId);
        Time time = new Time("Leões da UFCG", "LEO", Modalidade.FUTSAL, UUID.randomUUID());
        inscricao = new Inscricao(campeonato, time);
        when(inscricaoRepository.findById(inscricaoId)).thenReturn(Optional.of(inscricao));
    }

    @Test
    void aprovarDevolveAInscricaoAprovada() {
        InscricaoResponseDTO resposta = service.aprovar(inscricaoId, organizadorId);

        assertThat(resposta).isNotNull();
        assertThat(resposta.status()).isEqualTo(StatusInscricao.APROVADA);
        assertThat(resposta.time().sigla()).isEqualTo("LEO");
    }

    @Test
    void removerDevolveAInscricaoRemovidaComMotivo() {
        service.aprovar(inscricaoId, organizadorId);

        InscricaoResponseDTO resposta = service.remover(inscricaoId, "Desistência do time", organizadorId);

        assertThat(resposta).isNotNull();
        assertThat(resposta.status()).isEqualTo(StatusInscricao.REMOVIDA);
        assertThat(resposta.motivo()).isEqualTo("Desistência do time");
    }
}
