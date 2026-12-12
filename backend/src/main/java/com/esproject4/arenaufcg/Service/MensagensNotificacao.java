package com.esproject4.arenaufcg.Service;

import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import com.esproject4.arenaufcg.Event.PartidaAlteradaEvent;

public final class MensagensNotificacao {

    private static final DateTimeFormatter DATA_HORA = DateTimeFormatter
            .ofPattern("dd/MM 'às' HH'h'mm", Locale.ROOT)
            .withZone(ZoneId.of("America/Fortaleza"));

    private MensagensNotificacao() {
    }

    public record Mensagem(String titulo, String texto) {}

    public static Mensagem inscricoesAbertas(String campeonato) {
        return new Mensagem("Inscrições abertas", "Inscrições abertas: " + campeonato);
    }

    public static Mensagem tabelaPublicada(String campeonato) {
        return new Mensagem("Tabela publicada", "Tabela publicada: " + campeonato);
    }

    public static Mensagem partidaAlterada(String mandante, String visitante, String oQueMudou,
                                           OffsetDateTime dataHora, String local) {
        String titulo = PartidaAlteradaEvent.LOCAL.equals(oQueMudou)
                ? "Local da partida alterado" : "Partida remarcada";
        String quando = dataHora == null ? " com data a definir" : " agora em " + DATA_HORA.format(dataHora);
        String texto = mandante + " x " + visitante + quando;
        if (local != null && !local.isBlank()) {
            String nome = local.toLowerCase(Locale.ROOT);
            String preposicao = nome.startsWith("quadra") || nome.startsWith("arena") ? ", na " : ", no ";
            texto += preposicao + local;
        }
        return new Mensagem(titulo, texto);
    }

    public static Mensagem resultado(String mandante, int golsMandante, int golsVisitante, String visitante) {
        String placar = mandante + " " + golsMandante + " x " + golsVisitante + " " + visitante;
        return new Mensagem("Resultado da partida", "Resultado: " + placar);
    }

    public static Mensagem campeao(String time, String campeonato) {
        return new Mensagem("Campeão definido", time + " é campeão da " + campeonato + "!");
    }

    public static Mensagem aviso(String campeonato, String tituloAviso) {
        return new Mensagem("Novo aviso", "Novo aviso em " + campeonato + ": " + tituloAviso);
    }

    public static Mensagem atletaSuspenso(String atleta, String campeonato, int partidas) {
        String duracao = partidas == 1 ? "1 partida" : partidas + " partidas";
        return new Mensagem("Atleta suspenso", atleta + " está suspenso por " + duracao + " na " + campeonato);
    }
}
