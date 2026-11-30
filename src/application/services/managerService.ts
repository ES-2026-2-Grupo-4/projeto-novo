import type { Atleta, CreateAtletaDTO, CreateTimeDTO, Time } from '../../domain/sports.types';
import { apiClient } from '../../infrastructure/http/apiClient';
import { mockDatabase } from '../../infrastructure/mock/mockDatabase';

const USE_MOCK = true;

export const managerService = {
  async listMyTeams(): Promise<Time[]> {
    if (USE_MOCK) return mockDatabase.listMyTeams();
    return apiClient.get<Time[]>('/teams/me', { requiresAuth: true });
  },

  async createTeam(payload: CreateTimeDTO): Promise<Time> {
    if (USE_MOCK) return mockDatabase.createTeam(payload);
    return apiClient.post<Time>('/teams', payload, { requiresAuth: true });
  },

  async listMyAthletes(): Promise<Atleta[]> {
    if (USE_MOCK) return mockDatabase.listMyAthletes();
    return apiClient.get<Atleta[]>('/athletes/me', { requiresAuth: true });
  },

  async createAthlete(payload: CreateAtletaDTO): Promise<Atleta> {
    if (USE_MOCK) return mockDatabase.createAthlete(payload);
    return apiClient.post<Atleta>('/athletes', payload, { requiresAuth: true });
  },

  async deleteTeam(teamId: string): Promise<void> {
    if (USE_MOCK) return mockDatabase.deleteTeam(teamId);
    return apiClient.delete<void>(`/teams/${teamId}`, { requiresAuth: true });
  },
};