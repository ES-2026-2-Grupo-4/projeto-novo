import type {
  Campeonato,
  CompeticaoCampeonato,
  CreateCampeonatoDTO,
  CreateLocalDTO,
  InscricaoCampeonato,
} from "../../domain/sports.types";
import { apiClient } from "../../infrastructure/http/apiClient";
import { mockDatabase } from "../../infrastructure/mock/mockDatabase";

const USE_MOCK = import.meta.env.VITE_USE_MOCK !== "false";

export const organizerService = {
  async listMyChampionships(): Promise<Campeonato[]> {
    if (USE_MOCK) return mockDatabase.listMyChampionships();
    return apiClient.get<Campeonato[]>("/championships/me", { requiresAuth: true });
  },

  async getChampionshipById(id: string): Promise<Campeonato> {
    if (USE_MOCK) return mockDatabase.getChampionshipById(id);
    return apiClient.get<Campeonato>(`/championships/${id}`, { requiresAuth: true });
  },

  async createChampionship(payload: CreateCampeonatoDTO): Promise<Campeonato> {
    if (USE_MOCK) return mockDatabase.createChampionship(payload);
    return apiClient.post<Campeonato>("/championships", payload, { requiresAuth: true });
  },

  async updateChampionshipVenues(championshipId: string, locais: CreateLocalDTO[]): Promise<Campeonato> {
    if (USE_MOCK) return mockDatabase.updateChampionshipVenues(championshipId, locais);
    return apiClient.put<Campeonato>(`/championships/${championshipId}/venues`, { locais }, { requiresAuth: true });
  },

  async listPendingRegistrations(): Promise<InscricaoCampeonato[]> {
    if (USE_MOCK) return mockDatabase.listOrganizerRegistrations();
    return apiClient.get<InscricaoCampeonato[]>("/championships/registrations/me", {
      requiresAuth: true,
    });
  },

  async getRegistrationById(registrationId: string): Promise<InscricaoCampeonato> {
    if (USE_MOCK) return mockDatabase.getRegistrationById(registrationId);
    return apiClient.get<InscricaoCampeonato>(`/championships/registrations/${registrationId}`, { requiresAuth: true });
  },

  async listApprovedTeams(championshipId: string): Promise<InscricaoCampeonato[]> {
    if (USE_MOCK) return mockDatabase.listChampionshipApprovedTeams(championshipId);
    return apiClient.get<InscricaoCampeonato[]>(`/championships/${championshipId}/teams`, { requiresAuth: true });
  },

  async reviewRegistration(
    registrationId: string,
    decision: "APROVADA" | "REPROVADA",
    motivoRecusa?: string,
  ): Promise<InscricaoCampeonato> {
    if (USE_MOCK) return mockDatabase.reviewRegistration(registrationId, decision, motivoRecusa);
    return apiClient.patch<InscricaoCampeonato>(
      `/championships/registrations/${registrationId}`,
      { status: decision, motivoRecusa },
      { requiresAuth: true },
    );
  },
  
  async getChampionshipCompetition(championshipId: string): Promise<CompeticaoCampeonato> {
    if (USE_MOCK) return mockDatabase.getChampionshipCompetition(championshipId);
    return apiClient.get<CompeticaoCampeonato>(`/championships/${championshipId}/competition`, {
      requiresAuth: true,
    });
  },
};
