package com.esproject4.arenaufcg.Repository;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.transaction.annotation.Transactional;

import com.esproject4.arenaufcg.Model.Campeonato;
import com.esproject4.arenaufcg.Model.FormatoDisputa;
import com.esproject4.arenaufcg.Model.Modalidade;
import com.esproject4.arenaufcg.Model.StatusCampeonato;
import com.esproject4.arenaufcg.Service.recomendacao.Candidato;

@SpringBootTest
@Transactional
class DispensaRecomendacaoRepositoryTest {

    @Autowired
    private DispensaRecomendacaoRepository dispensaRepository;

    @Autowired
    private CampeonatoRepository campeonatoRepository;

    @Test
    void naoDeveRecomendarCampeonatoEmRascunhoOuFinalizado() {

        Campeonato rascunho = criarCampeonato(
                "Copa Rascunho",
                StatusCampeonato.RASCUNHO);

        Campeonato finalizado = criarCampeonato(
                "Copa Finalizada",
                StatusCampeonato.FINALIZADO);

        Campeonato aberto = criarCampeonato(
                "Copa Aberta",
                StatusCampeonato.INSCRICOES_ABERTAS);

        Campeonato encerrado = criarCampeonato(
                "Copa Inscricoes Encerradas",
                StatusCampeonato.INSCRICOES_ENCERRADAS);

        Campeonato emAndamento = criarCampeonato(
                "Copa Em Andamento",
                StatusCampeonato.EM_ANDAMENTO);

        campeonatoRepository.saveAllAndFlush(List.of(
                rascunho,
                finalizado,
                aberto,
                encerrado,
                emAndamento));

        List<UUID> ids = List.of(
                rascunho.getId(),
                finalizado.getId(),
                aberto.getId(),
                encerrado.getId(),
                emAndamento.getId());

        // Consulta de candidatos pelos IDs.
        List<Candidato> porIds =
                dispensaRepository.campeonatosVisiveisPorIds(ids);

        assertEquals(3, porIds.size());

        verificarCampeonatosVisiveis(
                porIds, rascunho, finalizado,
                aberto, encerrado, emAndamento);

        // Consulta de candidatos pela modalidade.
        List<Candidato> porModalidade =
                dispensaRepository.campeonatosVisiveisPorModalidade(
                        List.of(Modalidade.FUTSAL));

        verificarCampeonatosVisiveis(
                porModalidade, rascunho, finalizado,
                aberto, encerrado, emAndamento);

        // Consulta de campeonatos populares.
        List<Candidato> populares =
                dispensaRepository.campeonatosMaisSeguidos(
                        Pageable.unpaged());

        verificarCampeonatosVisiveis(
                populares, rascunho, finalizado,
                aberto, encerrado, emAndamento);
    }

    private Campeonato criarCampeonato(
            String nome, StatusCampeonato status) {

        Campeonato campeonato = new Campeonato(
                nome,
                "Campeonato de teste",
                Modalidade.FUTSAL,
                FormatoDisputa.FASE_DE_GRUPOS,
                2,
                4,
                LocalDate.now().plusDays(1),
                LocalDate.now().plusDays(10),
                UUID.randomUUID());

        ReflectionTestUtils.setField(
                campeonato, "status", status);

        return campeonato;
    }

    private void verificarCampeonatosVisiveis(
            List<Candidato> candidatos,
            Campeonato rascunho,
            Campeonato finalizado,
            Campeonato aberto,
            Campeonato encerrado,
            Campeonato emAndamento) {

        List<UUID> ids = candidatos.stream()
                .map(Candidato::alvoId)
                .toList();

        assertFalse(ids.contains(rascunho.getId()));
        assertFalse(ids.contains(finalizado.getId()));

        assertTrue(ids.contains(aberto.getId()));
        assertTrue(ids.contains(encerrado.getId()));
        assertTrue(ids.contains(emAndamento.getId()));
    }
}