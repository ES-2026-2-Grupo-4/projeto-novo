import type {
  Atleta,
  Campeonato,
  CreateAtletaDTO,
  CreateInscricaoDTO,
  CreateMembroStaffDTO,
  CreateTimeDTO,
  InscricaoCampeonato,
  MembroStaff,
  Time,
} from "../../domain/sports.types";
import { apiClient } from "../../infrastructure/http/apiClient";
import { mockDatabase } from "../../infrastructure/mock/mockDatabase";

const USE_MOCK = import.meta.env.VITE_USE_MOCK !== "false";

export const managerService = {
  async listMyTeams(): Promise<Time[]> {
    if (USE_MOCK) return mockDatabase.listMyTeams();
    return apiClient.get<Time[]>("/teams/me", { requiresAuth: true });
  },

  async createTeam(payload: CreateTimeDTO): Promise<Time> {
    if (USE_MOCK) return mockDatabase.createTeam(payload);
    return apiClient.post<Time>("/teams", payload, { requiresAuth: true });
  },

  async listMyAthletes(): Promise<Atleta[]> {
    if (USE_MOCK) return mockDatabase.listMyAthletes();
    return apiClient.get<Atleta[]>("/athletes/me", { requiresAuth: true });
  },

  async createAthlete(payload: CreateAtletaDTO): Promise<Atleta> {
    if (USE_MOCK) return mockDatabase.createAthlete(payload);
    return apiClient.post<Atleta>("/athletes", payload, { requiresAuth: true });
  },

  async deleteTeam(teamId: string): Promise<void> {
    if (USE_MOCK) return mockDatabase.deleteTeam(teamId);
    return apiClient.delete<void>(`/teams/${teamId}`, { requiresAuth: true });
  },

  async listMyStaff(): Promise<MembroStaff[]> {
    if (USE_MOCK) return mockDatabase.listMyStaff();
    return apiClient.get<MembroStaff[]>("/staff/me", { requiresAuth: true });
  },

  async createStaffMember(payload: CreateMembroStaffDTO): Promise<MembroStaff> {
    if (USE_MOCK) return mockDatabase.createStaffMember(payload);
    return apiClient.post<MembroStaff>("/staff", payload, { requiresAuth: true });
  },

  async getTeamDetails(teamId: string) {
    if (USE_MOCK) return mockDatabase.getTeamDetails(teamId);
    return apiClient.get<{
      team: Time;
      athletes: Atleta[];
      staff: MembroStaff[];
      managerName: string;
      registrations: InscricaoCampeonato[];
    }>(`/teams/${teamId}`, { requiresAuth: true });
  },

  async listAvailableChampionships(modalidade?: Time["modalidade"]): Promise<Campeonato[]> {
    if (USE_MOCK) return mockDatabase.listOpenChampionshipsByModality(modalidade);
    const query = modalidade ? `?modalidade=${encodeURIComponent(modalidade)}` : "";
    return apiClient.get<Campeonato[]>(`/championships/open${query}`, { requiresAuth: false });
  },

  async requestRegistration(payload: CreateInscricaoDTO): Promise<InscricaoCampeonato> {
    if (USE_MOCK) return mockDatabase.requestChampionshipRegistration(payload);
    // Backend (CriarInscricaoRequest) aceita apenas { timeId }
    return apiClient.post<InscricaoCampeonato>(
      `/championships/${payload.campeonatoId}/registrations`,
      { timeId: payload.timeId },
      { requiresAuth: true },
    );
  },

  async listMyRegistrations(): Promise<InscricaoCampeonato[]> {
    if (USE_MOCK) return mockDatabase.listManagerRegistrations();
    return apiClient.get<InscricaoCampeonato[]>("/championships/registrations/my", {
      requiresAuth: true,
    });
  },
};
