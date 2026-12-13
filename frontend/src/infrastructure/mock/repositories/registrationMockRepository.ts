import type { CreateInscricaoDTO, InscricaoCampeonato } from "../../../domain/sports.types";
import { HttpError } from "../../http/apiClient";
import { delay, getCurrentUserIdFromToken, readStore, writeStore } from "../mockStorage";

export const registrationMockRepository = {
  async requestChampionshipRegistration(payload: CreateInscricaoDTO): Promise<InscricaoCampeonato> {
    await delay(350);
    const store = readStore();
    const userId = getCurrentUserIdFromToken();
    const user = store.users.find((u) => u.id === userId);
    const team = store.teams.find((t) => t.id === payload.timeId);
    const champ = store.championships.find((c) => c.id === payload.campeonatoId);

    if (!team) throw new HttpError(404, "Equipe não encontrada.");
    if (!champ) throw new HttpError(404, "Campeonato não encontrado.");
    if (team.modalidade !== champ.modalidade) {
      throw new HttpError(400, "A modalidade da equipe não corresponde à do campeonato.");
    }
    if (champ.vagasOcupadas >= champ.maxTimes) {
      throw new HttpError(400, "Este campeonato já atingiu o limite máximo de vagas.");
    }

    const existing = store.registrations.find(
      (r) =>
        r.campeonatoId === champ.id && r.timeId === team.id && (r.status === "PENDENTE" || r.status === "APROVADA"),
    );
    if (existing) {
      throw new HttpError(
        409,
        "Esta equipe já possui uma solicitação pendente ou inscrição aprovada neste campeonato.",
      );
    }

    const newRegistration: InscricaoCampeonato = {
      id: `reg-${Date.now()}`,
      campeonatoId: champ.id,
      campeonatoNome: champ.nome,
      campeonatoModalidade: champ.modalidade,
      timeId: team.id,
      timeNome: team.nome,
      timeSigla: team.sigla,
      dirigenteId: userId,
      dirigenteNome: user?.nome ?? "Dirigente",
      status: "PENDENTE",
      observacao: payload.observacao?.trim() || undefined,
      solicitadoEm: new Date().toISOString(),
    };

    store.registrations.push(newRegistration);
    writeStore(store);
    return newRegistration;
  },

  async listOrganizerRegistrations(): Promise<InscricaoCampeonato[]> {
    await delay(250);
    const store = readStore();
    const userId = getCurrentUserIdFromToken();
    const myChampIds = new Set(store.championships.filter((c) => c.organizadorId === userId).map((c) => c.id));
    return store.registrations.filter((r) => myChampIds.has(r.campeonatoId));
  },

  async getRegistrationById(registrationId: string): Promise<InscricaoCampeonato> {
    await delay(200);
    const store = readStore();
    const found = store.registrations.find((r) => r.id === registrationId);
    if (!found) throw new HttpError(404, "Solicitação de inscrição não encontrada.");
    return found;
  },

  async listChampionshipApprovedTeams(championshipId: string): Promise<InscricaoCampeonato[]> {
    await delay(200);
    const store = readStore();
    return store.registrations.filter((r) => r.campeonatoId === championshipId && r.status === "APROVADA");
  },

  async reviewRegistration(
    registrationId: string,
    decision: "APROVADA" | "REPROVADA",
    motivoRecusa?: string,
  ): Promise<InscricaoCampeonato> {
    await delay(350);
    const store = readStore();
    const reg = store.registrations.find((r) => r.id === registrationId);
    if (!reg) throw new HttpError(404, "Solicitação não encontrada.");
    if (reg.status !== "PENDENTE") {
      throw new HttpError(400, "Esta solicitação já foi avaliada anteriormente.");
    }

    const champ = store.championships.find((c) => c.id === reg.campeonatoId);
    if (decision === "APROVADA" && champ) {
      if (champ.vagasOcupadas >= champ.maxTimes) {
        throw new HttpError(400, "Não há mais vagas disponíveis neste campeonato.");
      }
      champ.vagasOcupadas += 1;
    }

    reg.status = decision;
    reg.motivoRecusa = decision === "REPROVADA" ? motivoRecusa?.trim() || undefined : undefined;
    reg.avaliadoEm = new Date().toISOString();

    writeStore(store);
    return reg;
  },

  async listManagerRegistrations(): Promise<InscricaoCampeonato[]> {
    await delay(250);
    const store = readStore();
    const userId = getCurrentUserIdFromToken();
    const myTeamIds = new Set(store.teams.filter((t) => t.dirigenteId === userId).map((t) => t.id));

    return store.registrations
      .filter((r) => r.dirigenteId === userId || myTeamIds.has(r.timeId))
      .sort((a, b) => new Date(b.solicitadoEm).getTime() - new Date(a.solicitadoEm).getTime());
  },
};