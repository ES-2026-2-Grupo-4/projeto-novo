import type {
  Campeonato,
  CompeticaoCampeonato,
  LinhaClassificacao,
  Partida,
} from "../../domain/sports.types";
import { apiClient } from "../../infrastructure/http/apiClient";
import { mockDatabase } from "../../infrastructure/mock/mockDatabase";
import {
  buildInitialStandingsFromMatches,
  mapBackendStanding,
  type BackendStandingDTO,
} from "./organizerService";
import { mapBackendPartida, type BackendPartidaDTO } from "./scoresheetService";

const USE_MOCK = import.meta.env.VITE_USE_MOCK === "true";

export interface PublicChampionshipOverview {
  championship: Campeonato;
  competition: CompeticaoCampeonato;
}

async function fetchPublicCompetition(championship: Campeonato): Promise<CompeticaoCampeonato> {
  const [matchesResult, standingsResult] = await Promise.allSettled([
    apiClient.get<BackendPartidaDTO[]>(`/championships/${championship.id}/matches`, {
      requiresAuth: false,
    }),
    apiClient.get<BackendStandingDTO[]>(`/championships/${championship.id}/standings`, {
      requiresAuth: false,
    }),
  ]);

  const partidas: Partida[] =
    matchesResult.status === "fulfilled" && Array.isArray(matchesResult.value)
      ? matchesResult.value.map((dto) =>
          mapBackendPartida(dto, {
            nome: championship.nome,
            modalidade: championship.modalidade,
          }),
        )
      : [];

  let classificacao: LinhaClassificacao[] =
    standingsResult.status === "fulfilled" && Array.isArray(standingsResult.value)
      ? standingsResult.value.map(mapBackendStanding)
      : [];

  if (classificacao.length === 0 && partidas.length > 0 && championship.formato !== "MATA_MATA") {
    classificacao = buildInitialStandingsFromMatches(partidas);
  }

  return {
    classificacao,
    partidas,
  };
}

export const publicChampionshipService = {
  async listActiveChampionshipsOverview(): Promise<PublicChampionshipOverview[]> {
    if (USE_MOCK) return mockDatabase.listPublicActiveChampionships();

    const championships = await apiClient.get<Campeonato[]>("/championships/public", {
      requiresAuth: false,
    });

    return Promise.all(
      championships.map(async (rawChampionship) => {
        const championship: Campeonato = {
          ...rawChampionship,
          locais: rawChampionship.locais ?? [],
        };

        const competition = await fetchPublicCompetition(championship);

        return {
          championship,
          competition,
        };
      }),
    );
  },
};