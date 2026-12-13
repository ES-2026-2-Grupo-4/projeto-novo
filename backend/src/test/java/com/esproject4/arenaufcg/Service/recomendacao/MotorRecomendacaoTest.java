package com.esproject4.arenaufcg.Service.recomendacao;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.esproject4.arenaufcg.Model.Modalidade;
import com.esproject4.arenaufcg.Model.TipoSeguimento;

class MotorRecomendacaoTest {

    @Test
    void deveRecomendarCampeonatoDoTimeSeguido() {

        Candidato time = criarCandidato(
                TipoSeguimento.TIME, "Computação FC", 10);

        Candidato campeonato = criarCandidato(
                TipoSeguimento.CAMPEONATO, "Copa Arena", 20);

        List<Recomendacao> resultado = MotorRecomendacao.recomendar(
                List.of(time),
                Set.of(),
                List.of(campeonato),
                List.of(new Ligacao(time.alvoId(), campeonato.alvoId())),
                List.of());

        assertEquals(1, resultado.size());

        Recomendacao recomendacao = resultado.get(0);

        assertEquals(campeonato.alvoId(), recomendacao.alvoId());
        assertEquals(TipoSeguimento.CAMPEONATO, recomendacao.tipo());
        assertEquals(4, recomendacao.pontuacao());

        assertTrue(recomendacao.motivos()
                .contains("Computação FC participa"));

        assertTrue(recomendacao.motivos()
                .contains("Futsal, como o que você acompanha"));
    }

    @Test
    void deveRecomendarTimesDoCampeonatoSeguido() {

        Candidato campeonato = criarCandidato(
                TipoSeguimento.CAMPEONATO, "Copa Arena", 20);

        Candidato timeA = criarCandidato(
                TipoSeguimento.TIME, "Computação FC", 15);

        Candidato timeB = criarCandidato(
                TipoSeguimento.TIME, "Engenharia FC", 10);

        List<Recomendacao> resultado = MotorRecomendacao.recomendar(
                List.of(campeonato),
                Set.of(),
                List.of(timeA, timeB),
                List.of(
                        new Ligacao(timeA.alvoId(), campeonato.alvoId()),
                        new Ligacao(timeB.alvoId(), campeonato.alvoId())),
                List.of());

        assertEquals(2, resultado.size());
        assertEquals(timeA.alvoId(), resultado.get(0).alvoId());
        assertEquals(timeB.alvoId(), resultado.get(1).alvoId());

        for (Recomendacao recomendacao : resultado) {
            assertEquals(TipoSeguimento.TIME, recomendacao.tipo());
            assertEquals(4, recomendacao.pontuacao());

            assertTrue(recomendacao.motivos()
                    .contains("Participa da Copa Arena"));
        }
    }

    @Test
    void deveRecomendarAtletasDoTimeSeguido() {

        Candidato time = criarCandidato(
                TipoSeguimento.TIME, "Computação FC", 20);

        Candidato atletaA = criarCandidato(
                TipoSeguimento.ATLETA, "Pedro", 10);

        Candidato atletaB = criarCandidato(
                TipoSeguimento.ATLETA, "Lucas", 5);

        List<Recomendacao> resultado = MotorRecomendacao.recomendar(
                List.of(time),
                Set.of(),
                List.of(atletaA, atletaB),
                List.of(),
                List.of(
                        new Ligacao(atletaA.alvoId(), time.alvoId()),
                        new Ligacao(atletaB.alvoId(), time.alvoId())));

        assertEquals(2, resultado.size());
        assertEquals(atletaA.alvoId(), resultado.get(0).alvoId());
        assertEquals(atletaB.alvoId(), resultado.get(1).alvoId());

        for (Recomendacao recomendacao : resultado) {
            assertEquals(TipoSeguimento.ATLETA, recomendacao.tipo());
            assertEquals(4, recomendacao.pontuacao());

            assertTrue(recomendacao.motivos()
                    .contains("Joga no Computação FC"));
        }
    }

    @Test
    void deveRecomendarTimeDoAtletaSeguido() {

        Candidato atleta = criarCandidato(
                TipoSeguimento.ATLETA, "Pedro", 10);

        Candidato time = criarCandidato(
                TipoSeguimento.TIME, "Computação FC", 20);

        List<Recomendacao> resultado = MotorRecomendacao.recomendar(
                List.of(atleta),
                Set.of(),
                List.of(time),
                List.of(),
                List.of(new Ligacao(atleta.alvoId(), time.alvoId())));

        assertEquals(1, resultado.size());
        assertEquals(time.alvoId(), resultado.get(0).alvoId());
        assertEquals(TipoSeguimento.TIME, resultado.get(0).tipo());
        assertEquals(4, resultado.get(0).pontuacao());

        assertTrue(resultado.get(0).motivos()
                .contains("Time de Pedro"));
    }

    @Test
    void naoDeveRecomendarOQueJaSegue() {

        Candidato timeSeguido = criarCandidato(
                TipoSeguimento.TIME, "Computação FC", 20);

        Candidato campeonatoSeguido = criarCandidato(
                TipoSeguimento.CAMPEONATO, "Copa Arena", 15);

        Candidato atletaSeguido = criarCandidato(
                TipoSeguimento.ATLETA, "Pedro", 10);

        Candidato novoTime = criarCandidato(
                TipoSeguimento.TIME, "Engenharia FC", 5);

        List<Recomendacao> resultado = MotorRecomendacao.recomendar(
                List.of(timeSeguido, campeonatoSeguido, atletaSeguido),
                Set.of(),
                List.of(
                        timeSeguido,
                        campeonatoSeguido,
                        atletaSeguido,
                        novoTime),
                List.of(),
                List.of());

        assertEquals(1, resultado.size());
        assertEquals(novoTime.alvoId(), resultado.get(0).alvoId());
        assertEquals(1, resultado.get(0).pontuacao());
    }

    @Test
    void deveOrdenarPorPontuacaoEDepoisPorSeguidores() {

        Candidato campeonato = criarCandidato(
                TipoSeguimento.CAMPEONATO, "Copa Arena", 10);

        Candidato timeA = criarCandidato(
                TipoSeguimento.TIME, "Computação FC", 100);

        Candidato timeB = criarCandidato(
                TipoSeguimento.TIME, "Engenharia FC", 50);

        Candidato timeC = criarCandidato(
                TipoSeguimento.TIME, "Administração FC", 50);

        Candidato timeD = criarCandidato(
                TipoSeguimento.TIME, "Direito FC", 500);

        List<Recomendacao> resultado = MotorRecomendacao.recomendar(
                List.of(campeonato),
                Set.of(),
                List.of(timeD, timeB, timeC, timeA),
                List.of(
                        new Ligacao(timeA.alvoId(), campeonato.alvoId()),
                        new Ligacao(timeB.alvoId(), campeonato.alvoId()),
                        new Ligacao(timeC.alvoId(), campeonato.alvoId())),
                List.of());

        assertEquals(4, resultado.size());

        List<UUID> ordemEsperada = List.of(
                timeA.alvoId(),
                timeC.alvoId(),
                timeB.alvoId(),
                timeD.alvoId());

        List<UUID> ordemObtida = resultado.stream()
                .map(Recomendacao::alvoId)
                .toList();

        assertEquals(ordemEsperada, ordemObtida);

        assertEquals(4, resultado.get(0).pontuacao());
        assertEquals(4, resultado.get(1).pontuacao());
        assertEquals(4, resultado.get(2).pontuacao());
        assertEquals(1, resultado.get(3).pontuacao());
    }

    @Test
    void naoDeveRecomendarAlvoDispensado() {

        Candidato time = criarCandidato(
                TipoSeguimento.TIME, "Computação FC", 20);

        Candidato campeonatoDispensado = criarCandidato(
                TipoSeguimento.CAMPEONATO, "Copa Arena", 100);

        Candidato outroCampeonato = criarCandidato(
                TipoSeguimento.CAMPEONATO, "Copa UFCG", 10);

        List<Recomendacao> resultado = MotorRecomendacao.recomendar(
                List.of(time),
                Set.of(campeonatoDispensado.alvoId()),
                List.of(campeonatoDispensado, outroCampeonato),
                List.of(
                        new Ligacao(time.alvoId(),
                                campeonatoDispensado.alvoId()),
                        new Ligacao(time.alvoId(),
                                outroCampeonato.alvoId())),
                List.of());

        assertEquals(1, resultado.size());
        assertEquals(outroCampeonato.alvoId(),
                resultado.get(0).alvoId());

        assertFalse(resultado.stream()
                .anyMatch(r -> r.alvoId()
                        .equals(campeonatoDispensado.alvoId())));
    }

    private Candidato criarCandidato(
            TipoSeguimento tipo, String nome, long seguidores) {

        return new Candidato(
                tipo,
                UUID.randomUUID(),
                nome,
                Modalidade.FUTSAL,
                seguidores);
    }
}