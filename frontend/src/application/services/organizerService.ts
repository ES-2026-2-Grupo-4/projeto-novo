import type {
  Campeonato,
  CompeticaoCampeonato,
  CreateCampeonatoDTO,
  CreateLocalDTO,
  InscricaoCampeonato,
  LinhaClassificacao,
  Local,
  Partida,
  StatusInscricao,
} from "../../domain/sports.types";
import { type BackendPartidaDTO, mapBackendPartida } from "./scoresheetService";
import { apiClient } from "../../infrastructure/http/apiClient";
import { mockDatabase } from "../../infrastructure/mock/mockDatabase";

const USE_MOCK = import.meta.env.VITE_USE_MOCK === "true";

interface BackendInscricaoDTO {
  id: string;
  campeonato: { id: string; nome: string };
  time: { id: string; nome: string; sigla: string };
  status: StatusInscricao;
  motivo?: string | null;
  solicitadaEm: string;
  decididaEm?: string | null;
}

interface PageResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
}

export interface ArbitroResumo {
  id: string;
  nome: string;
  email?: string | null;
}

export function mapBackendChampionship(raw: Campeonato): Campeonato {
  return {
    ...raw,
    numeroMinimo: raw.numeroMinimo ?? 1,
    numeroMaximo: raw.numeroMaximo ?? 99,
    ativo: raw.ativo ?? true,
    locais: raw.locais ?? [],
  };
}

function mapBackendRegistration(dto: BackendInscricaoDTO): InscricaoCampeonato {
  return {
    id: dto.id,
    campeonatoId: dto.campeonato.id,
    campeonatoNome: dto.campeonato.nome,
    timeId: dto.time.id,
    timeNome: dto.time.nome,
    timeSigla: dto.time.sigla,
    status: dto.status,
    motivoRecusa: dto.motivo ?? undefined,
    solicitadoEm: dto.solicitadaEm,
    avaliadoEm: dto.decididaEm ?? undefined,
  };
}

async function resolveVenueIds(venues: CreateLocalDTO[]): Promise<string[]> {
  if (venues.length === 0) return [];

  const existingVenues = await apiClient.get<Local[]>("/venues", { requiresAuth: true });
  const localIds: string[] = [];

  for (const venue of venues) {
    const normalizedName = venue.nome.trim().toLowerCase();
    const normalizedAddress = (venue.endereco ?? "").trim().toLowerCase();

    const match = existingVenues.find(
      (v) =>
        v.nome.trim().toLowerCase() === normalizedName &&
        (v.endereco ?? "").trim().toLowerCase() === normalizedAddress &&
        v.tipo === venue.tipo,
    );

    if (match) {
      localIds.push(match.id);
    } else {
      const created = await apiClient.post<Local>(
        "/venues",
        {
          nome: venue.nome.trim(),
          endereco: venue.endereco?.trim() || undefined,
          tipo: venue.tipo,
        },
        { requiresAuth: true },
      );
      existingVenues.push(created);
      localIds.push(created.id);
    }
  }

  return localIds;
}

export const organizerService = {
  async listMyChampionships(): Promise<Campeonato[]> {
    if (USE_MOCK) return mockDatabase.listMyChampionships();
    const list = await apiClient.get<Campeonato[]>("/championships/me", { requiresAuth: true });
    return list.map(mapBackendChampionship);
  },

  async getChampionshipById(id: string): Promise<Campeonato> {
    if (USE_MOCK) return mockDatabase.getChampionshipById(id);
    const data = await apiClient.get<Campeonato>(`/championships/${id}`, { requiresAuth: true });
    return mapBackendChampionship(data);
  },

  async createChampionship(payload: CreateCampeonatoDTO): Promise<Campeonato> {
    if (USE_MOCK) return mockDatabase.createChampionship(payload);

    // 1. Cria o campeonato conforme CampeonatoRequestDTO
    const created = await apiClient.post<Campeonato>(
      "/championships",
      {
        nome: payload.nome,
        descricao: payload.descricao || null,
        modalidade: payload.modalidade,
        formato: payload.formato,
        quantidadeGrupos: payload.formato === "FASE_DE_GRUPOS" ? payload.quantidadeGrupos : null,
        maxTimes: payload.maxTimes,
        dataInicio: payload.dataInicio,
        dataFim: payload.dataFim,
      },
      { requiresAuth: true },
    );

    // 2. Se o organizador informou locais no formulário, cadastra em /venues e vincula em /championships/{id}/venues
    if (payload.locais && payload.locais.length > 0) {
      const localIds = await resolveVenueIds(payload.locais);
      const updated = await apiClient.put<Campeonato>(
        `/championships/${created.id}/venues`,
        { localIds },
        { requiresAuth: true },
      );
      return mapBackendChampionship(updated);
    }

    return mapBackendChampionship(created);
  },

  async updateChampionship(
    championshipId: string,
    payload: Omit<CreateCampeonatoDTO, "locais">,
  ): Promise<Campeonato> {
    const updated = await apiClient.put<Campeonato>(
      `/championships/${championshipId}`,
      {
        nome: payload.nome,
        descricao: payload.descricao || null,
        modalidade: payload.modalidade,
        formato: payload.formato,
        quantidadeGrupos: payload.formato === "FASE_DE_GRUPOS" ? payload.quantidadeGrupos : null,
        maxTimes: payload.maxTimes,
        dataInicio: payload.dataInicio,
        dataFim: payload.dataFim,
      },
      { requiresAuth: true },
    );
    return mapBackendChampionship(updated);
  },

  async deleteChampionship(championshipId: string): Promise<void> {
    await apiClient.delete<void>(`/championships/${championshipId}`, { requiresAuth: true });
  },

  async openRegistrations(championshipId: string): Promise<Campeonato> {
    const updated = await apiClient.post<Campeonato>(
      `/championships/${championshipId}/open-registrations`,
      undefined,
      { requiresAuth: true },
    );
    return mapBackendChampionship(updated);
  },

  async closeRegistrations(championshipId: string): Promise<Campeonato> {
    const updated = await apiClient.post<Campeonato>(
      `/championships/${championshipId}/close-registrations`,
      undefined,
      { requiresAuth: true },
    );
    return mapBackendChampionship(updated);
  },

  async updateChampionshipVenues(championshipId: string, locais: CreateLocalDTO[]): Promise<Campeonato> {
    if (USE_MOCK) return mockDatabase.updateChampionshipVenues(championshipId, locais);
    const localIds = await resolveVenueIds(locais);
    const updated = await apiClient.put<Campeonato>(
      `/championships/${championshipId}/venues`,
      { localIds },
      { requiresAuth: true },
    );
    return mapBackendChampionship(updated);
  },

  async listChampionshipRegistrations(
    championshipId: string,
    status?: StatusInscricao,
  ): Promise<InscricaoCampeonato[]> {
    const query = status ? `?status=${encodeURIComponent(status)}&size=100` : "?size=100";
    const page = await apiClient.get<PageResponse<BackendInscricaoDTO>>(
      `/championships/${championshipId}/registrations${query}`,
      { requiresAuth: true },
    );
    return (page.content ?? []).map(mapBackendRegistration);
  },

  async listPendingRegistrations(): Promise<InscricaoCampeonato[]> {
    if (USE_MOCK) return mockDatabase.listOrganizerRegistrations();
    const myChamps = await this.listMyChampionships();
    const perChamp = await Promise.all(
      myChamps.map((c) => this.listChampionshipRegistrations(c.id, "PENDENTE")),
    );
    return perChamp.flat();
  },

  async listApprovedTeams(championshipId: string): Promise<InscricaoCampeonato[]> {
    if (USE_MOCK) return mockDatabase.listChampionshipApprovedTeams(championshipId);
    return this.listChampionshipRegistrations(championshipId, "APROVADA");
  },

  async reviewRegistration(
    registrationId: string,
    decision: "APROVADA" | "REPROVADA",
    motivoRecusa?: string,
  ): Promise<InscricaoCampeonato> {
    if (USE_MOCK) return mockDatabase.reviewRegistration(registrationId, decision, motivoRecusa);

    if (decision === "APROVADA") {
      const res = await apiClient.post<BackendInscricaoDTO>(
        `/registrations/${registrationId}/approve`,
        undefined,
        { requiresAuth: true },
      );
      return mapBackendRegistration(res);
    }

    const res = await apiClient.post<BackendInscricaoDTO>(
      `/registrations/${registrationId}/reject`,
      { motivo: motivoRecusa?.trim() || "Inscrição recusada pelo organizador." },
      { requiresAuth: true },
    );
    return mapBackendRegistration(res);
  },

  async generateMatches(
    championshipId: string,
    cabecasDeChave?: string[],
  ): Promise<Partida[]> {
    if (USE_MOCK) {
      //return mockDatabase.generateMatches(championshipId, cabecasDeChave);
    }

    const payload =
      cabecasDeChave && cabecasDeChave.length > 0
        ? { cabecasDeChave }
        : undefined;

    const dtos = await apiClient.post<BackendPartidaDTO[]>(
      `/championships/${championshipId}/matches/generate`,
      payload,
      { requiresAuth: true },
    );

    return dtos.map((dto) => mapBackendPartida(dto));
  },

  async getChampionshipCompetition(
    championshipId: string,
  ): Promise<CompeticaoCampeonato> {
    if (USE_MOCK) return mockDatabase.getChampionshipCompetition(championshipId);

    const [partidasDtos, standingsDtos] = await Promise.all([
      apiClient
        .get<BackendPartidaDTO[]>(`/championships/${championshipId}/matches`, {
          requiresAuth: false,
        })
        .catch(() => [] as BackendPartidaDTO[]),
      apiClient
        .get<BackendStandingDTO[]>(`/championships/${championshipId}/standings`, {
          requiresAuth: false,
        })
        .catch(() => [] as BackendStandingDTO[]),
    ]);

    const partidas = partidasDtos.map((dto) => mapBackendPartida(dto));
    const classificacao =
      standingsDtos.length > 0
        ? standingsDtos.map(mapBackendStanding)
        : buildInitialStandingsFromMatches(partidas);

    return {
      classificacao,
      partidas,
    };
  },

  async getRegistrationById(registrationId: string): Promise<InscricaoCampeonato | null> {
    if (USE_MOCK) {
      const allMock = await mockDatabase.listOrganizerRegistrations();
      return allMock.find((r) => r.id === registrationId) ?? null;
    }

    const myChamps = await this.listMyChampionships();
    for (const champ of myChamps) {
      const registrations = await this.listChampionshipRegistrations(champ.id);
      const found = registrations.find((r) => r.id === registrationId);
      if (found) return found;
    }

    return null;
  },

  async listReferees(): Promise<ArbitroResumo[]> {
    return apiClient.get<ArbitroResumo[]>("/referees", { requiresAuth: true });
  },

  async assignMatchReferee(matchId: string, arbitroId: string): Promise<Partida> {
    const dto = await apiClient.put<BackendPartidaDTO>(
      `/matches/${matchId}/referee`,
      { arbitroId },
      { requiresAuth: true },
    );
    return mapBackendPartida(dto);
  },
};

export interface BackendStandingDTO {
  timeId?: string;
  timeNome?: string;
  timeSigla?: string;
  time?: { id: string; nome: string; sigla: string };
  grupo?: string | null;
  partidasJogadas?: number;
  jogos?: number;
  vitorias?: number;
  empates?: number;
  derrotas?: number;
  golsPro?: number;
  golsContra?: number;
  saldoGols?: number;
  pontos?: number;
}

export function mapBackendStanding(raw: BackendStandingDTO): LinhaClassificacao {
  const golsPro = raw.golsPro ?? 0;
  const golsContra = raw.golsContra ?? 0;

  return {
    timeId: raw.timeId ?? raw.time?.id ?? "",
    timeNome: raw.timeNome ?? raw.time?.nome ?? "Equipe",
    timeSigla: raw.timeSigla ?? raw.time?.sigla ?? "EQP",
    grupo: raw.grupo ?? undefined,
    partidasJogadas: raw.partidasJogadas ?? raw.jogos ?? 0,
    vitorias: raw.vitorias ?? 0,
    empates: raw.empates ?? 0,
    derrotas: raw.derrotas ?? 0,
    golsPro,
    golsContra,
    saldoGols: raw.saldoGols ?? golsPro - golsContra,
    pontos: raw.pontos ?? 0,
  };
}

export function buildInitialStandingsFromMatches(partidas: Partida[]): LinhaClassificacao[] {
  const teamsMap = new Map<string, LinhaClassificacao>();

  for (const p of partidas) {
    if (p.fase !== "PONTOS_CORRIDOS" && p.fase !== "FASE_GRUPOS") continue;

    if (p.timeCasaId && !teamsMap.has(p.timeCasaId)) {
      teamsMap.set(p.timeCasaId, {
        timeId: p.timeCasaId,
        timeNome: p.timeCasaNome,
        timeSigla: p.timeCasaSigla,
        grupo: p.grupo,
        partidasJogadas: 0,
        vitorias: 0,
        empates: 0,
        derrotas: 0,
        golsPro: 0,
        golsContra: 0,
        saldoGols: 0,
        pontos: 0,
      });
    }

    if (p.timeVisitanteId && !teamsMap.has(p.timeVisitanteId)) {
      teamsMap.set(p.timeVisitanteId, {
        timeId: p.timeVisitanteId,
        timeNome: p.timeVisitanteNome,
        timeSigla: p.timeVisitanteSigla,
        grupo: p.grupo,
        partidasJogadas: 0,
        vitorias: 0,
        empates: 0,
        derrotas: 0,
        golsPro: 0,
        golsContra: 0,
        saldoGols: 0,
        pontos: 0,
      });
    }
  }

  return Array.from(teamsMap.values()).sort((a, b) =>
    (a.grupo ?? "").localeCompare(b.grupo ?? "") || a.timeNome.localeCompare(b.timeNome),
  );
}