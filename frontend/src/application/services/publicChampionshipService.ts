import type { Campeonato, CompeticaoCampeonato } from "../../domain/sports.types";
import { apiClient } from "../../infrastructure/http/apiClient";
import { mockDatabase } from "../../infrastructure/mock/mockDatabase";

const USE_MOCK = import.meta.env.VITE_USE_MOCK === "true";

export interface PublicChampionshipOverview {
  championship: Campeonato;
  competition: CompeticaoCampeonato;
}

export const publicChampionshipService = {
  async listActiveChampionshipsOverview(): Promise<PublicChampionshipOverview[]> {
    if (USE_MOCK) return mockDatabase.listPublicActiveChampionships();
    const championships = await apiClient.get<Campeonato[]>("/championships/public", {
      requiresAuth: false,
    });

    return championships.map((championship) => ({
      championship: {
        ...championship,
        locais: championship.locais ?? [],
      },
      competition: {
        classificacao: [],
        partidas: [],
      },
    }));
  },
};