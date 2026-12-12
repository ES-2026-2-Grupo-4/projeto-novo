package com.esproject4.arenaufcg.Service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.OffsetDateTime;

import org.junit.jupiter.api.Test;

import com.esproject4.arenaufcg.Event.PartidaAlteradaEvent;
import com.esproject4.arenaufcg.Service.MensagensNotificacao.Mensagem;

class MensagensNotificacaoTest {

    @Test
    void deveMontarMensagemDeInscricoesAbertas() {
        Mensagem mensagem = MensagensNotificacao.inscricoesAbertas("Copa X");

        assertEquals("Inscrições abertas", mensagem.titulo());
        assertEquals("Inscrições abertas: Copa X", mensagem.texto());
    }

    @Test
    void deveMontarMensagemDeTabelaPublicada() {
        Mensagem mensagem = MensagensNotificacao.tabelaPublicada("Copa X");

        assertEquals("Tabela publicada", mensagem.titulo());
        assertEquals("Tabela publicada: Copa X", mensagem.texto());
    }

    @Test
    void deveMontarMensagemDePartidaRemarcada() {
        Mensagem mensagem = MensagensNotificacao.partidaAlterada("Computação FC", "Engenharia EC",
                PartidaAlteradaEvent.DATA, OffsetDateTime.parse("2026-12-12T22:00:00Z"), "Ginásio da UFCG");

        assertEquals("Partida remarcada", mensagem.titulo());
        assertEquals("Computação FC x Engenharia EC agora em 12/12 às 19h00, no Ginásio da UFCG",
                mensagem.texto());
    }

    @Test
    void deveMontarMensagemDeLocalAlterado() {
        Mensagem mensagem = MensagensNotificacao.partidaAlterada("A", "B", PartidaAlteradaEvent.LOCAL,
                OffsetDateTime.parse("2026-04-05T08:05:00-03:00"), "Quadra do CCT");

        assertEquals("Local da partida alterado", mensagem.titulo());
        assertEquals("A x B agora em 05/04 às 08h05, na Quadra do CCT", mensagem.texto());
    }

    @Test
    void deveUsarDataADefinirQuandoSemData() {
        Mensagem mensagem = MensagensNotificacao.partidaAlterada("A", "B", PartidaAlteradaEvent.LOCAL,
                null, "Ginásio da UFCG");

        assertEquals("A x B com data a definir, no Ginásio da UFCG", mensagem.texto());
    }

    @Test
    void deveConverterParaODiaAnteriorEmFortalezaMesmoSemLocal() {
        Mensagem mensagem = MensagensNotificacao.partidaAlterada("A", "B", PartidaAlteradaEvent.DATA,
                OffsetDateTime.parse("2027-01-01T01:15:00Z"), null);

        assertEquals("A x B agora em 31/12 às 22h15", mensagem.texto());
    }

    @Test
    void deveMontarMensagemDeResultado() {
        Mensagem mensagem = MensagensNotificacao.resultado("A", 2, 1, "B");

        assertEquals("Resultado da partida", mensagem.titulo());
        assertEquals("Resultado: A 2 x 1 B", mensagem.texto());
    }

    @Test
    void deveMontarMensagemDeCampeao() {
        Mensagem mensagem = MensagensNotificacao.campeao("A", "Copa X");

        assertEquals("Campeão definido", mensagem.titulo());
        assertEquals("A é campeão da Copa X!", mensagem.texto());
    }

    @Test
    void deveMontarMensagemDeAviso() {
        Mensagem mensagem = MensagensNotificacao.aviso("Copa X", "Alteração no regulamento");

        assertEquals("Novo aviso", mensagem.titulo());
        assertEquals("Novo aviso em Copa X: Alteração no regulamento", mensagem.texto());
    }

    @Test
    void deveMontarMensagemDeAtletaSuspenso() {
        Mensagem mensagem = MensagensNotificacao.atletaSuspenso("Fulano", "Copa X", 2);

        assertEquals("Atleta suspenso", mensagem.titulo());
        assertEquals("Fulano está suspenso por 2 partidas na Copa X", mensagem.texto());
    }

    @Test
    void deveUsarSingularParaSuspensaoDeUmaPartida() {
        Mensagem mensagem = MensagensNotificacao.atletaSuspenso("Fulano", "Copa X", 1);

        assertEquals("Fulano está suspenso por 1 partida na Copa X", mensagem.texto());
    }
}
