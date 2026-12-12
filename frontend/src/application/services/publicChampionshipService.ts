import type { Campeonato, CompeticaoCampeonato } from "../../domain/sports.types";
import { apiClient } from "../../infrastructure/http/apiClient";
import { mockDatabase } from "../../infrastructure/mock/mockDatabase";

const USE_MOCK = import.meta.env.VITE_USE_MOCK !== "false";

export interface PublicChampionshipOverview {
  championship: Campeonato;
  competition: CompeticaoCampeonato;
}

export const publicChampionshipService = {
  async listActiveChampionshipsOverview(): Promise<PublicChampionshipOverview[]> {
    if (USE_MOCK) return mockDatabase.listPublicActiveChampionships();
    return apiClient.get<PublicChampionshipOverview[]>("/public/championships/active", {
      requiresAuth: false,
    });
  },
};