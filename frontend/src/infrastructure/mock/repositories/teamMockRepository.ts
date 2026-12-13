import type {
  Atleta,
  CreateAtletaDTO,
  CreateMembroStaffDTO,
  CreateTimeDTO,
  InscricaoCampeonato,
  MembroStaff,
  Time,
} from "../../../domain/sports.types";
import { HttpError } from "../../http/apiClient";
import { delay, getCurrentUserIdFromToken, readStore, writeStore } from "../mockStorage";

export const teamMockRepository = {
  async listMyTeams(): Promise<Time[]> {
    await delay(250);
    const store = readStore();
    const userId = getCurrentUserIdFromToken();
    return store.teams.filter((t) => t.dirigenteId === userId);
  },

  async createTeam(payload: CreateTimeDTO): Promise<Time> {
    await delay(350);
    const store = readStore();
    const userId = getCurrentUserIdFromToken();

    const newTeam: Time = {
      id: `team-${Date.now()}`,
      nome: payload.nome,
      sigla: payload.sigla.toUpperCase(),
      modalidade: payload.modalidade,
      dirigenteId: userId,
      ativo: true,
      createdAt: new Date().toISOString(),
    };

    store.teams.push(newTeam);
    writeStore(store);
    return newTeam;
  },

  async deleteTeam(teamId: string): Promise<void> {
    await delay(300);
    const store = readStore();
    store.teams = store.teams.filter((t) => t.id !== teamId);
    store.athletes = store.athletes.filter((a) => a.timeId !== teamId);
    store.staff = store.staff.filter((s) => s.timeId !== teamId);
    store.registrations = store.registrations.filter((r) => r.timeId !== teamId);
    writeStore(store);
  },

  async listMyAthletes(): Promise<Atleta[]> {
    await delay(250);
    const store = readStore();
    const userId = getCurrentUserIdFromToken();
    const myTeamIds = new Set(store.teams.filter((t) => t.dirigenteId === userId).map((t) => t.id));
    return store.athletes.filter((a) => myTeamIds.has(a.timeId));
  },

  async createAthlete(payload: CreateAtletaDTO): Promise<Atleta> {
    await delay(350);
    const store = readStore();
    const team = store.teams.find((t) => t.id === payload.timeId);

    if (!team) {
      throw new HttpError(404, "Equipe selecionada não encontrada.");
    }

    const newAthlete: Atleta = {
      id: `ath-${Date.now()}`,
      timeId: payload.timeId,
      timeNome: team.nome,
      nome: payload.nome,
      apelido: payload.apelido,
      dataNascimento: payload.dataNascimento,
      posicaoPreferida: payload.posicaoPreferida,
      ativo: true,
      criadoEm: new Date().toISOString(),
    };

    store.athletes.push(newAthlete);
    writeStore(store);
    return newAthlete;
  },

  async listMyStaff(): Promise<MembroStaff[]> {
    await delay(250);
    const store = readStore();
    const userId = getCurrentUserIdFromToken();
    const myTeamIds = new Set(store.teams.filter((t) => t.dirigenteId === userId).map((t) => t.id));
    return store.staff.filter((s) => myTeamIds.has(s.timeId));
  },

  async createStaffMember(payload: CreateMembroStaffDTO): Promise<MembroStaff> {
    await delay(350);
    const store = readStore();
    const team = store.teams.find((t) => t.id === payload.timeId);

    if (!team) {
      throw new HttpError(404, "Equipe selecionada não encontrada.");
    }

    const newMember: MembroStaff = {
      id: `stf-${Date.now()}`,
      timeId: payload.timeId,
      timeNome: team.nome,
      nome: payload.nome,
      funcao: payload.funcao,
      ativo: true,
      criadoEm: new Date().toISOString(),
    };

    store.staff.push(newMember);
    writeStore(store);
    return newMember;
  },

  async getTeamDetails(teamId: string): Promise<{
    team: Time;
    athletes: Atleta[];
    staff: MembroStaff[];
    managerName: string;
    registrations: InscricaoCampeonato[];
  }> {
    await delay(250);
    const store = readStore();
    const team = store.teams.find((t) => t.id === teamId);
    if (!team) {
      throw new HttpError(404, "Equipe não encontrada.");
    }
    const manager = store.users.find((u) => u.id === team.dirigenteId);
    return {
      team,
      athletes: store.athletes.filter((a) => a.timeId === teamId),
      staff: store.staff.filter((s) => s.timeId === teamId),
      managerName: manager?.nome ?? "Dirigente",
      registrations: store.registrations.filter((r) => r.timeId === teamId),
    };
  },
};