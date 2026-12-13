import type {
  Atleta,
  Campeonato,
  CreateAtletaDTO,
  CreateInscricaoDTO,
  CreateMembroStaffDTO,
  CreateTimeDTO,
  InscricaoCampeonato,
  MembroStaff,
  Partida,
  StatusInscricao,
  Time,
} from "../../domain/sports.types";
import { apiClient } from "../../infrastructure/http/apiClient";
import { mockDatabase } from "../../infrastructure/mock/mockDatabase";
import { mapBackendPartida, type BackendPartidaDTO } from "./scoresheetService";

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
}

function mapBackendTime(raw: Time): Time {
  return {
    ...raw,
    ativo: raw.ativo ?? true,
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

export const managerService = {
  async listMyTeams(): Promise<Time[]> {
    if (USE_MOCK) return mockDatabase.listMyTeams();
    const list = await apiClient.get<Time[]>("/teams/me", { requiresAuth: true });
    return list.map(mapBackendTime);
  },

  async createTeam(payload: CreateTimeDTO): Promise<Time> {
    if (USE_MOCK) return mockDatabase.createTeam(payload);
    const created = await apiClient.post<Time>(
      "/teams",
      {
        nome: payload.nome.trim(),
        sigla: payload.sigla.trim().toUpperCase(),
        modalidade: payload.modalidade,
      },
      { requiresAuth: true },
    );
    return mapBackendTime(created);
  },

  async updateTeam(teamId: string, payload: Pick<CreateTimeDTO, "nome" | "sigla">): Promise<Time> {
    const updated = await apiClient.put<Time>(
      `/teams/${teamId}`,
      {
        nome: payload.nome.trim(),
        sigla: payload.sigla.trim().toUpperCase(),
      },
      { requiresAuth: true },
    );
    return mapBackendTime(updated);
  },

  async deleteTeam(teamId: string): Promise<void> {
    if (USE_MOCK) return mockDatabase.deleteTeam(teamId);
    return apiClient.delete<void>(`/teams/${teamId}`, { requiresAuth: true });
  },

  async listTeamAthletes(teamId: string): Promise<Atleta[]> {
    return apiClient.get<Atleta[]>(`/teams/${teamId}/athletes`, { requiresAuth: true });
  },

  async listMyAthletes(): Promise<Atleta[]> {
    if (USE_MOCK) return mockDatabase.listMyAthletes();
    const teams = await this.listMyTeams();
    const perTeam = await Promise.all(teams.map((t) => this.listTeamAthletes(t.id)));
    return perTeam.flat();
  },

  async createAthlete(payload: CreateAtletaDTO): Promise<Atleta> {
    if (USE_MOCK) return mockDatabase.createAthlete(payload);
    return apiClient.post<Atleta>(
      `/teams/${payload.timeId}/athletes`,
      {
        nome: payload.nome.trim(),
        apelido: payload.apelido?.trim() || null,
        dataNascimento: payload.dataNascimento || null,
        posicaoPreferida: payload.posicaoPreferida || null,
      },
      { requiresAuth: true },
    );
  },

  async updateAthlete(athleteId: string, payload: Omit<CreateAtletaDTO, "timeId">): Promise<Atleta> {
    return apiClient.put<Atleta>(
      `/athletes/${athleteId}`,
      {
        nome: payload.nome.trim(),
        apelido: payload.apelido?.trim() || null,
        dataNascimento: payload.dataNascimento || null,
        posicaoPreferida: payload.posicaoPreferida || null,
      },
      { requiresAuth: true },
    );
  },

  async deleteAthlete(athleteId: string): Promise<void> {
    return apiClient.delete<void>(`/athletes/${athleteId}`, { requiresAuth: true });
  },

  async listTeamStaff(teamId: string): Promise<MembroStaff[]> {
    return apiClient.get<MembroStaff[]>(`/teams/${teamId}/staff`, { requiresAuth: true });
  },

  async listMyStaff(): Promise<MembroStaff[]> {
    if (USE_MOCK) return mockDatabase.listMyStaff();
    const teams = await this.listMyTeams();
    const perTeam = await Promise.all(teams.map((t) => this.listTeamStaff(t.id)));
    return perTeam.flat();
  },

  async createStaffMember(payload: CreateMembroStaffDTO): Promise<MembroStaff> {
    if (USE_MOCK) return mockDatabase.createStaffMember(payload);
    return apiClient.post<MembroStaff>(
      `/teams/${payload.timeId}/staff`,
      {
        nome: payload.nome.trim(),
        funcao: payload.funcao,
      },
      { requiresAuth: true },
    );
  },

  async updateStaffMember(staffId: string, payload: Omit<CreateMembroStaffDTO, "timeId">): Promise<MembroStaff> {
    return apiClient.put<MembroStaff>(
      `/staff/${staffId}`,
      {
        nome: payload.nome.trim(),
        funcao: payload.funcao,
      },
      { requiresAuth: true },
    );
  },

  async deleteStaffMember(staffId: string): Promise<void> {
    return apiClient.delete<void>(`/staff/${staffId}`, { requiresAuth: true });
  },

  async listTeamRegistrations(teamId: string): Promise<InscricaoCampeonato[]> {
    const list = await apiClient.get<BackendInscricaoDTO[]>(`/teams/${teamId}/registrations`, {
      requiresAuth: true,
    });
    return list.map(mapBackendRegistration);
  },

  async listMyRegistrations(): Promise<InscricaoCampeonato[]> {
    if (USE_MOCK) return mockDatabase.listManagerRegistrations();
    const teams = await this.listMyTeams();
    const perTeam = await Promise.all(teams.map((t) => this.listTeamRegistrations(t.id)));
    return perTeam.flat();
  },

  async getTeamDetails(teamId: string) {
    if (USE_MOCK) return mockDatabase.getTeamDetails(teamId);

    const [teamRes, athletesRes, staffRes, registrationsRes] = await Promise.allSettled([
      apiClient.get<Time>(`/teams/${teamId}`, { requiresAuth: true }).then(mapBackendTime),
      this.listTeamAthletes(teamId),
      this.listTeamStaff(teamId),
      this.listTeamRegistrations(teamId),
    ]);

    if (teamRes.status === "rejected") {
      throw teamRes.reason;
    }

    return {
      team: teamRes.value,
      athletes: athletesRes.status === "fulfilled" ? athletesRes.value : [],
      staff: staffRes.status === "fulfilled" ? staffRes.value : [],
      managerName: "",
      registrations: registrationsRes.status === "fulfilled" ? registrationsRes.value : [],
    };
  },

  async listAvailableChampionships(modalidade?: Time["modalidade"]): Promise<Campeonato[]> {
    if (USE_MOCK) return mockDatabase.listOpenChampionshipsByModality(modalidade);

    const query = modalidade ? `?modalidade=${encodeURIComponent(modalidade)}` : "";
    const list = await apiClient.get<Campeonato[]>(`/championships/open${query}`, {
      requiresAuth: false,
    });

    return list.map((raw) => ({
      ...raw,
      numeroMinimo: raw.numeroMinimo ?? 1,
      numeroMaximo: raw.numeroMaximo ?? 99,
      ativo: raw.ativo ?? true,
      locais: raw.locais ?? [],
    }));
  },

  async requestRegistration(payload: CreateInscricaoDTO): Promise<InscricaoCampeonato> {
    if (USE_MOCK) return mockDatabase.requestChampionshipRegistration(payload);
    const res = await apiClient.post<BackendInscricaoDTO>(
      `/championships/${payload.campeonatoId}/registrations`,
      { timeId: payload.timeId },
      { requiresAuth: true },
    );
    return mapBackendRegistration(res);
  },

  async cancelRegistration(registrationId: string): Promise<InscricaoCampeonato> {
    const res = await apiClient.post<BackendInscricaoDTO>(
      `/registrations/${registrationId}/cancel`,
      undefined,
      { requiresAuth: true },
    );
    return mapBackendRegistration(res);
  },

  async listMyMatches(): Promise<Partida[]> {
    const dtos = await apiClient.get<BackendPartidaDTO[]>("/teams/me/matches", {
      requiresAuth: true,
    });
    return dtos.map((dto) => mapBackendPartida(dto));
  },
};