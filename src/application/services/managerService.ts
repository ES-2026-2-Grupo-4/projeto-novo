import type { Atleta, CreateAtletaDTO, CreateTimeDTO, Time } from '../../domain/sports.types';
import { apiClient } from '../../infrastructure/http/apiClient';

const USE_MOCK = false; // Altere para true se quiser testar sem backend ativo

const MOCK_TEAMS: Time[] = [
  {
    id: 'team-01',
    nome: 'Atlética Computação UFCG',
    sigla: 'ACOMP',
    modalidade: 'FUTSAL',
    dirigenteId: 'usr-01',
    ativo: true,
    createdAt: '2026-10-12T10:00:00Z',
  },
  {
    id: 'team-02',
    nome: 'Engenharia Elétrica Vôlei',
    sigla: 'EEV',
    modalidade: 'VOLEI',
    dirigenteId: 'usr-01',
    ativo: true,
    createdAt: '2026-10-18T14:30:00Z',
  },
];

const MOCK_ATHLETES: Atleta[] = [
  {
    id: 'ath-01',
    timeId: 'team-01',
    timeNome: 'Atlética Computação UFCG',
    nome: 'Lucas Andrade Silva',
    apelido: 'Lukinha',
    dataNascimento: '2003-04-15',
    posicaoPreferida: 'ALA',
    ativo: true,
  },
];

const delay = (ms: number) => new Promise((res) => setTimeout(res, ms));

export const managerService = {
  async listMyTeams(): Promise<Time[]> {
    if (USE_MOCK) {
      await delay(300);
      return [...MOCK_TEAMS];
    }
    return apiClient.get<Time[]>('/teams/me', { requiresAuth: true });
  },

  async createTeam(payload: CreateTimeDTO): Promise<Time> {
    if (USE_MOCK) {
      await delay(500);
      const created: Time = {
        id: `team-${Date.now()}`,
        nome: payload.nome,
        sigla: payload.sigla.toUpperCase(),
        modalidade: payload.modalidade,
        dirigenteId: 'usr-01',
        ativo: true,
        createdAt: new Date().toISOString(),
      };
      MOCK_TEAMS.push(created);
      return created;
    }
    return apiClient.post<Time>('/teams', payload, { requiresAuth: true });
  },

  async listMyAthletes(): Promise<Atleta[]> {
    if (USE_MOCK) {
      await delay(300);
      return [...MOCK_ATHLETES];
    }
    return apiClient.get<Atleta[]>('/athletes/me', { requiresAuth: true });
  },

  async createAthlete(payload: CreateAtletaDTO): Promise<Atleta> {
    if (USE_MOCK) {
      await delay(500);
      const team = MOCK_TEAMS.find((t) => t.id === payload.timeId);
      const created: Atleta = {
        id: `ath-${Date.now()}`,
        timeId: payload.timeId,
        timeNome: team?.nome,
        nome: payload.nome,
        apelido: payload.apelido,
        dataNascimento: payload.dataNascimento,
        posicaoPreferida: payload.posicaoPreferida,
        ativo: true,
        criadoEm: new Date().toISOString(),
      };
      MOCK_ATHLETES.push(created);
      return created;
    }
    return apiClient.post<Atleta>('/athletes', payload, { requiresAuth: true });
  },
};