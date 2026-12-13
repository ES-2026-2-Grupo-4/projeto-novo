import type {
  Campeonato,
  CreateCampeonatoDTO,
  CreateLocalDTO,
  Local,
  Time,
} from "../../../domain/sports.types";
import { HttpError } from "../../http/apiClient";
import { delay, getCurrentUserIdFromToken, readStore, writeStore } from "../mockStorage";

export const championshipMockRepository = {
  async listMyChampionships(): Promise<Campeonato[]> {
    await delay(250);
    const store = readStore();
    const userId = getCurrentUserIdFromToken();
    return store.championships.filter((c) => c.organizadorId === userId);
  },

  async getChampionshipById(championshipId: string): Promise<Campeonato> {
    await delay(200);
    const store = readStore();
    const found = store.championships.find((c) => c.id === championshipId);
    if (!found) {
      throw new HttpError(404, "Campeonato não encontrado.");
    }
    return found;
  },

  async createChampionship(payload: CreateCampeonatoDTO): Promise<Campeonato> {
    await delay(350);
    const store = readStore();
    const userId = getCurrentUserIdFromToken();
    const now = new Date().toISOString();

    const mappedVenues: Local[] = (payload.locais ?? []).map((loc, idx) => ({
      id: `ven-${Date.now()}-${idx}`,
      nome: loc.nome.trim(),
      endereco: loc.endereco?.trim() || undefined,
      tipo: loc.tipo,
      criadoEm: now,
    }));

    const newChampionship: Campeonato = {
      id: `champ-${Date.now()}`,
      nome: payload.nome.trim(),
      descricao: payload.descricao?.trim() || undefined,
      premiacao: payload.premiacao?.trim() || undefined,
      modalidade: payload.modalidade,
      formato: payload.formato,
      quantidadeGrupos: payload.formato === "PONTOS_CORRIDOS" ? payload.quantidadeGrupos : undefined,
      maxTimes: payload.maxTimes,
      vagasOcupadas: 0,
      numeroMinimo: payload.numeroMinimo,
      numeroMaximo: payload.numeroMaximo,
      status: "INSCRICOES_ABERTAS",
      dataInicio: payload.dataInicio,
      dataFim: payload.dataFim,
      organizadorId: userId,
      ativo: true,
      versao: 0,
      criadoEm: now,
      atualizadoEm: now,
      locais: mappedVenues,
    };

    store.championships.push(newChampionship);
    writeStore(store);
    return newChampionship;
  },

  async updateChampionshipVenues(championshipId: string, locais: CreateLocalDTO[]): Promise<Campeonato> {
    await delay(300);
    const store = readStore();
    const championship = store.championships.find((c) => c.id === championshipId);
    if (!championship) {
      throw new HttpError(404, "Campeonato não encontrado.");
    }

    const now = new Date().toISOString();
    championship.locais = locais.map((loc, idx) => ({
      id: `ven-${Date.now()}-${idx}`,
      nome: loc.nome.trim(),
      endereco: loc.endereco?.trim() || undefined,
      tipo: loc.tipo,
      criadoEm: now,
    }));
    championship.atualizadoEm = now;
    championship.versao = (championship.versao ?? 0) + 1;

    writeStore(store);
    return championship;
  },

  async listOpenChampionshipsByModality(modalidade?: Time["modalidade"]): Promise<Campeonato[]> {
    await delay(250);
    const store = readStore();
    return store.championships.filter(
      (c) => c.ativo && c.status === "INSCRICOES_ABERTAS" && (!modalidade || c.modalidade === modalidade),
    );
  },
};