import type {
  Campeonato,
  CompeticaoCampeonato,
  CreateCampeonatoDTO,
  CreateLocalDTO,
  InscricaoCampeonato,
  Local,
  StatusInscricao,
} from "../../domain/sports.types";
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

function mapBackendChampionship(raw: Campeonato): Campeonato {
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

  async getChampionshipCompetition(championshipId: string): Promise<CompeticaoCampeonato> {
    if (USE_MOCK) return mockDatabase.getChampionshipCompetition(championshipId);
    // Enquanto o módulo de geração de partidas/tabela não estiver exposto no controller, retorna vazio sem quebrar a tela
    return {
      classificacao: [],
      partidas: [],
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
};