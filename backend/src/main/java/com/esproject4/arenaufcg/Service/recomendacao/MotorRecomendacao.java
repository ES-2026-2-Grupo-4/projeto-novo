package com.esproject4.arenaufcg.Service.recomendacao;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import com.esproject4.arenaufcg.Model.Modalidade;
import com.esproject4.arenaufcg.Model.TipoSeguimento;

// Motor de recomendação (T16, UC13): classe pura, sem banco e sem Spring.
// Recebe o que o usuário segue, o que dispensou, os candidatos e as ligações já lidas do banco,
// e devolve as recomendações pontuadas, filtradas e ordenadas.
//
// Pontuação (valores fixos da especificação):
//   Campeonato: +3 por time inscrito que o usuário segue (ou time de um atleta que ele segue)
//   Time:       +3 por campeonato seguido em que está inscrito; +3 se é o time de um atleta seguido
//   Atleta:     +3 se joga num time seguido; +2 por campeonato seguido em que o time dele está inscrito
//   Qualquer:   +1 se é da mesma modalidade de algo que o usuário segue
public final class MotorRecomendacao {

    static final int PONTOS_RELACAO_DIRETA = 3;
    static final int PONTOS_RELACAO_INDIRETA = 2;
    static final int PONTOS_MODALIDADE = 1;

    private static final Comparator<Candidato> POR_NOME =
            Comparator.comparing(Candidato::alvoNome, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER));

    private MotorRecomendacao() {}

    /**
     * @param seguidos    o que o usuário já segue (todos os tipos), com nome e modalidade
     * @param dispensados ids dos alvos que o usuário dispensou
     * @param candidatos  campeonatos, times e atletas que podem ser recomendados
     * @param inscricoes  inscrições APROVADA: origem = id do time, destino = id do campeonato
     * @param elencos     atleta e seu time: origem = id do atleta, destino = id do time
     */
    public static List<Recomendacao> recomendar(List<Candidato> seguidos,
                                                Set<UUID> dispensados,
                                                List<Candidato> candidatos,
                                                List<Ligacao> inscricoes,
                                                List<Ligacao> elencos) {

        // Nomes e modalidades de tudo que o motor conhece (para os motivos).
        Set<UUID> idsSeguidos = new HashSet<>();
        Map<UUID, Candidato> conhecidos = new HashMap<>();
        for (Candidato seguido : seguidos) {
            idsSeguidos.add(seguido.alvoId());
            conhecidos.put(seguido.alvoId(), seguido);
        }
        Map<UUID, Candidato> unicos = new LinkedHashMap<>();
        for (Candidato candidato : candidatos) {
            unicos.putIfAbsent(candidato.alvoId(), candidato);
            conhecidos.putIfAbsent(candidato.alvoId(), candidato);
        }

        List<Candidato> campeonatosSeguidos = doTipo(seguidos, TipoSeguimento.CAMPEONATO);
        List<Candidato> timesSeguidos = doTipo(seguidos, TipoSeguimento.TIME);
        List<Candidato> atletasSeguidos = doTipo(seguidos, TipoSeguimento.ATLETA);

        Set<Modalidade> modalidadesSeguidas = new HashSet<>();
        for (Candidato seguido : seguidos) {
            if (seguido.modalidade() != null) {
                modalidadesSeguidas.add(seguido.modalidade());
            }
        }

        // Ligações em mapas: time -> campeonatos, campeonato -> times, atleta -> time.
        Map<UUID, Set<UUID>> campeonatosDoTime = new HashMap<>();
        Map<UUID, Set<UUID>> timesDoCampeonato = new HashMap<>();
        for (Ligacao inscricao : inscricoes) {
            campeonatosDoTime.computeIfAbsent(inscricao.origemId(), k -> new LinkedHashSet<>())
                    .add(inscricao.destinoId());
            timesDoCampeonato.computeIfAbsent(inscricao.destinoId(), k -> new LinkedHashSet<>())
                    .add(inscricao.origemId());
        }
        Map<UUID, UUID> timeDoAtleta = new HashMap<>();
        for (Ligacao elenco : elencos) {
            timeDoAtleta.putIfAbsent(elenco.origemId(), elenco.destinoId());
        }

        // Times dos atletas que o usuário segue, com os atletas (por nome) de cada um.
        Map<UUID, List<Candidato>> atletasSeguidosPorTime = new LinkedHashMap<>();
        for (Candidato atleta : atletasSeguidos) {
            UUID timeId = timeDoAtleta.get(atleta.alvoId());
            if (timeId != null) {
                atletasSeguidosPorTime.computeIfAbsent(timeId, k -> new ArrayList<>()).add(atleta);
            }
        }

        // Times que "puxam" campeonatos: os seguidos e os times dos atletas seguidos (sem repetir).
        Map<UUID, Candidato> origensPorId = new LinkedHashMap<>();
        timesSeguidos.forEach(time -> origensPorId.put(time.alvoId(), time));
        for (UUID timeId : atletasSeguidosPorTime.keySet()) {
            Candidato time = conhecidos.get(timeId);
            if (time != null) {
                origensPorId.putIfAbsent(timeId, time);
            }
        }
        List<Candidato> timesDeOrigem = new ArrayList<>(origensPorId.values());
        timesDeOrigem.sort(POR_NOME);

        List<Recomendacao> resultado = new ArrayList<>();
        for (Candidato candidato : unicos.values()) {
            if (idsSeguidos.contains(candidato.alvoId()) || dispensados.contains(candidato.alvoId())) {
                continue;
            }

            Pontuacao pontuacao = new Pontuacao();
            switch (candidato.tipo()) {
                case CAMPEONATO -> {
                    Set<UUID> inscritos = timesDoCampeonato.getOrDefault(candidato.alvoId(), Set.of());
                    for (Candidato time : timesDeOrigem) {
                        if (inscritos.contains(time.alvoId())) {
                            pontuacao.somar(PONTOS_RELACAO_DIRETA, time.alvoNome() + " participa");
                        }
                    }
                }
                case TIME -> {
                    Set<UUID> campeonatos = campeonatosDoTime.getOrDefault(candidato.alvoId(), Set.of());
                    for (Candidato campeonato : campeonatosSeguidos) {
                        if (campeonatos.contains(campeonato.alvoId())) {
                            pontuacao.somar(PONTOS_RELACAO_DIRETA, "Participa da " + campeonato.alvoNome());
                        }
                    }
                    List<Candidato> atletasDoTime = atletasSeguidosPorTime.get(candidato.alvoId());
                    if (atletasDoTime != null) {
                        pontuacao.somar(PONTOS_RELACAO_DIRETA, "Time de " + atletasDoTime.get(0).alvoNome());
                    }
                }
                case ATLETA -> {
                    UUID timeId = timeDoAtleta.get(candidato.alvoId());
                    if (timeId != null) {
                        Candidato time = conhecidos.get(timeId);
                        if (idsSeguidos.contains(timeId) && time != null) {
                            pontuacao.somar(PONTOS_RELACAO_DIRETA, "Joga no " + time.alvoNome());
                        }
                        Set<UUID> campeonatos = campeonatosDoTime.getOrDefault(timeId, Set.of());
                        for (Candidato campeonato : campeonatosSeguidos) {
                            if (campeonatos.contains(campeonato.alvoId())) {
                                pontuacao.somar(PONTOS_RELACAO_INDIRETA, "Joga na " + campeonato.alvoNome());
                            }
                        }
                    }
                }
            }

            if (candidato.modalidade() != null && modalidadesSeguidas.contains(candidato.modalidade())) {
                pontuacao.somar(PONTOS_MODALIDADE,
                        nomeDaModalidade(candidato.modalidade()) + ", como o que você acompanha");
            }

            // Quem ficou com 0 ponto não é recomendado.
            if (pontuacao.pontos > 0) {
                resultado.add(new Recomendacao(candidato.tipo(), candidato.alvoId(), candidato.alvoNome(),
                        pontuacao.pontos, pontuacao.motivos));
            }
        }

        // Mais pontos primeiro; empate: mais seguidores; empate: nome.
        resultado.sort(Comparator
                .comparingInt(Recomendacao::pontuacao).reversed()
                .thenComparing(r -> unicos.get(r.alvoId()).seguidores(), Comparator.<Long>reverseOrder())
                .thenComparing(Recomendacao::alvoNome, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER))
                .thenComparing(Recomendacao::alvoId));
        return List.copyOf(resultado);
    }

    // Os seguidos de um tipo, em ordem de nome (deixa os motivos sempre na mesma ordem).
    private static List<Candidato> doTipo(List<Candidato> seguidos, TipoSeguimento tipo) {
        List<Candidato> lista = new ArrayList<>();
        for (Candidato seguido : seguidos) {
            if (seguido.tipo() == tipo) {
                lista.add(seguido);
            }
        }
        lista.sort(POR_NOME);
        return lista;
    }

    private static String nomeDaModalidade(Modalidade modalidade) {
        return switch (modalidade) {
            case FUTEBOL -> "Futebol";
            case FUTSAL -> "Futsal";
            case VOLEI -> "Vôlei";
            case BASQUETE -> "Basquete";
        };
    }

    // Soma de pontos e lista de motivos de um candidato.
    private static final class Pontuacao {
        private int pontos;
        private final List<String> motivos = new ArrayList<>();

        void somar(int valor, String motivo) {
            pontos += valor;
            motivos.add(motivo);
        }
    }
}