import type { LinhaClassificacao, Partida } from "../../domain/sports.types";

export function buildStandingsFromMatches(matches: Partida[]): LinhaClassificacao[] {
  const leagueMatches = matches.filter(
    (m) => m.fase === "PONTOS_CORRIDOS" || m.fase === "FASE_GRUPOS",
  );

  const tableMap = new Map<string, LinhaClassificacao>();

  function ensureTeamRow(id: string | undefined, nome: string, sigla: string, grupo?: string): LinhaClassificacao {
    const key = `${grupo ?? "GERAL"}::${id ?? nome}`;
    let existing = tableMap.get(key);
    if (!existing) {
      existing = {
        timeId: id ?? key,
        timeNome: nome,
        timeSigla: sigla,
        grupo,
        partidasJogadas: 0,
        vitorias: 0,
        empates: 0,
        derrotas: 0,
        golsPro: 0,
        golsContra: 0,
        saldoGols: 0,
        pontos: 0,
      };
      tableMap.set(key, existing);
    }
    return existing;
  }

  for (const match of leagueMatches) {
    const home = ensureTeamRow(match.timeCasaId, match.timeCasaNome, match.timeCasaSigla, match.grupo);
    const away = ensureTeamRow(
      match.timeVisitanteId,
      match.timeVisitanteNome,
      match.timeVisitanteSigla,
      match.grupo,
    );

    if (
      match.status === "FINALIZADA" &&
      typeof match.placarCasa === "number" &&
      typeof match.placarVisitante === "number"
    ) {
      home.partidasJogadas += 1;
      away.partidasJogadas += 1;

      home.golsPro += match.placarCasa;
      home.golsContra += match.placarVisitante;
      home.saldoGols = home.golsPro - home.golsContra;

      away.golsPro += match.placarVisitante;
      away.golsContra += match.placarCasa;
      away.saldoGols = away.golsPro - away.golsContra;

      if (match.placarCasa > match.placarVisitante) {
        home.vitorias += 1;
        home.pontos += 3;
        away.derrotas += 1;
      } else if (match.placarCasa < match.placarVisitante) {
        away.vitorias += 1;
        away.pontos += 3;
        home.derrotas += 1;
      } else {
        home.empates += 1;
        away.empates += 1;
        home.pontos += 1;
        away.pontos += 1;
      }
    }
  }

  return Array.from(tableMap.values()).sort((a, b) => {
    if (b.pontos !== a.pontos) return b.pontos - a.pontos;
    if (b.vitorias !== a.vitorias) return b.vitorias - a.vitorias;
    if (b.saldoGols !== a.saldoGols) return b.saldoGols - a.saldoGols;
    return b.golsPro - a.golsPro;
  });
}