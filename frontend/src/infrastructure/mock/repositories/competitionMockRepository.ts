import type { CompeticaoCampeonato } from "../../../domain/sports.types";
import { delay, readStore } from "../mockStorage";
import type { PublicChampionshipSummary } from "../mockTypes";
import { buildStandingsFromMatches } from "../standingsCalculator";

export const competitionMockRepository = {
  async getChampionshipCompetition(championshipId: string): Promise<CompeticaoCampeonato> {
    await delay(250);
    const store = readStore();
    const matches = store.matches.filter((m) => m.campeonatoId === championshipId);
    const classificacao = buildStandingsFromMatches(matches);
    return {
      classificacao,
      partidas: matches,
    };
  },

  async listPublicActiveChampionships(): Promise<PublicChampionshipSummary[]> {
    await delay(250);
    const store = readStore();
    const activeChampionships = store.championships
      .filter((c) => c.ativo && (c.status === "EM_ANDAMENTO" || c.status === "INSCRICOES_ABERTAS"))
      .sort((a, b) => new Date(b.criadoEm!).getTime() - new Date(a.criadoEm!).getTime());

    return activeChampionships.map((championship) => {
      const matches = store.matches.filter((m) => m.campeonatoId === championship.id);
      const classificacao = buildStandingsFromMatches(matches);
      return {
        championship,
        competition: {
          classificacao,
          partidas: matches,
        },
      };
    });
  },
};