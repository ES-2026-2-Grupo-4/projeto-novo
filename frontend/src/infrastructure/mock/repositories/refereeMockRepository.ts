import type {
  Campeonato,
  EscalacoesDaPartida,
  Partida,
  RegistrarSumulaRequestDTO,
  Sumula,
} from "../../../domain/sports.types";
import { HttpError } from "../../http/apiClient";
import { delay, getCurrentUserIdFromToken, readStore, writeStore } from "../mockStorage";
import type { MockStore } from "../mockTypes";

function buildTeamLineup(store: MockStore, match: Partida, teamId?: string, teamNome?: string, teamSigla?: string) {
  if (!teamId || !teamNome) return null;

  const teamAthletes = store.athletes.filter((a) => a.timeId === teamId && a.ativo);
  const atletas =
    teamAthletes.length > 0
      ? teamAthletes.map((a, idx) => ({
          atletaId: a.id,
          nome: a.nome,
          idade: 21,
          numero: idx + 1,
          posicaoNaPartida: a.posicaoPreferida ?? null,
          titular: idx < 5,
        }))
      : [
          {
            atletaId: `${teamId}-ath-1`,
            nome: `Capitão ${teamSigla ?? "Time"} (#10)`,
            idade: 22,
            numero: 10,
            posicaoNaPartida: null,
            titular: true,
          },
          {
            atletaId: `${teamId}-ath-2`,
            nome: `Atleta 02 ${teamSigla ?? "Time"} (#7)`,
            idade: 20,
            numero: 7,
            posicaoNaPartida: null,
            titular: true,
          },
          {
            atletaId: `${teamId}-ath-3`,
            nome: `Reserva 01 ${teamSigla ?? "Time"} (#11)`,
            idade: 19,
            numero: 11,
            posicaoNaPartida: null,
            titular: false,
          },
        ];

  return {
    id: `lin-${match.id}-${teamId}`,
    partidaId: match.id,
    time: {
      id: teamId,
      nome: teamNome,
      sigla: teamSigla ?? teamNome.slice(0, 4).toUpperCase(),
    },
    formacao: null,
    fechada: true,
    fechaEm: match.dataHora ?? null,
    titulares: atletas.filter((a) => a.titular).length,
    relacionados: atletas.length,
    atletas,
  };
}

export const refereeMockRepository = {
  async listRefereeMatches(): Promise<Partida[]> {
    await delay(250);
    const store = readStore();
    const userId = getCurrentUserIdFromToken();
    const champMap = new Map(store.championships.map((c) => [c.id, c]));

    const assigned = store.matches.filter((m) => m.arbitroId === userId);
    const list = assigned.length > 0 ? assigned : store.matches;

    return list.map((m) => {
      const champ = champMap.get(m.campeonatoId);
      return {
        ...m,
        campeonatoNome: champ?.nome,
        modalidade: champ?.modalidade,
        arbitroId: m.arbitroId ?? userId,
      };
    });
  },

  async getMatchContext(matchId: string): Promise<{
    match: Partida;
    championship: Campeonato | null;
    lineups: EscalacoesDaPartida;
  }> {
    await delay(200);
    const store = readStore();
    const found = store.matches.find((m) => m.id === matchId);
    if (!found) {
      throw new HttpError(404, "Partida não encontrada.", null, "PARTIDA_NAO_ENCONTRADA");
    }

    const champ = store.championships.find((c) => c.id === found.campeonatoId) ?? null;
    const userId = getCurrentUserIdFromToken();

    const match: Partida = {
      ...found,
      campeonatoNome: champ?.nome,
      modalidade: champ?.modalidade,
      arbitroId: found.arbitroId ?? userId,
    };

    return {
      match,
      championship: champ,
      lineups: {
        partidaId: matchId,
        fechada: true,
        mandante: buildTeamLineup(store, match, match.timeCasaId, match.timeCasaNome, match.timeCasaSigla),
        visitante: buildTeamLineup(
          store,
          match,
          match.timeVisitanteId,
          match.timeVisitanteNome,
          match.timeVisitanteSigla,
        ),
      },
    };
  },

  async getScoresheet(matchId: string): Promise<Sumula> {
    await delay(200);
    const store = readStore();
    const existing = store.scoresheets.find((s) => s.partidaId === matchId);
    if (existing) return existing;

    const match = store.matches.find((m) => m.id === matchId);
    if (!match) {
      throw new HttpError(404, "Partida não encontrada.", null, "PARTIDA_NAO_ENCONTRADA");
    }

    if (match.status === "FINALIZADA") {
      const now = match.dataHora ?? new Date().toISOString();
      return {
        id: `sum-${matchId}`,
        partidaId: matchId,
        campeonatoId: match.campeonatoId,
        arbitroId: match.arbitroId ?? "usr-arbitro-01",
        status: "ENCERRADA",
        golsMandante: match.placarCasa ?? 0,
        golsVisitante: match.placarVisitante ?? 0,
        parciais: [],
        observacoes: "Súmula consolidada no encerramento da partida.",
        eventos: [],
        registradaEm: now,
        atualizadaEm: now,
        encerradaEm: now,
      };
    }

    throw new HttpError(404, "Súmula ainda não iniciada.", null, "SUMULA_NAO_ENCONTRADA");
  },

  async saveScoresheetDraft(matchId: string, payload: RegistrarSumulaRequestDTO): Promise<Sumula> {
    await delay(300);
    const store = readStore();
    const userId = getCurrentUserIdFromToken();
    const match = store.matches.find((m) => m.id === matchId);
    if (!match) {
      throw new HttpError(404, "Partida não encontrada.", null, "PARTIDA_NAO_ENCONTRADA");
    }

    const idx = store.scoresheets.findIndex((s) => s.partidaId === matchId);
    if (idx !== -1 && store.scoresheets[idx].status === "ENCERRADA") {
      throw new HttpError(409, "A súmula já está encerrada.", null, "SUMULA_JA_ENCERRADA");
    }

    const now = new Date().toISOString();
    const saved: Sumula = {
      id: idx !== -1 ? store.scoresheets[idx].id : `sum-${Date.now()}`,
      partidaId: matchId,
      campeonatoId: match.campeonatoId,
      arbitroId: match.arbitroId ?? userId,
      status: "RASCUNHO",
      golsMandante: payload.golsMandante,
      golsVisitante: payload.golsVisitante,
      parciais: payload.parciais ?? [],
      observacoes: payload.observacoes ?? null,
      eventos: payload.eventos ?? [],
      registradaEm: idx !== -1 ? store.scoresheets[idx].registradaEm : now,
      atualizadaEm: now,
      encerradaEm: null,
    };

    if (idx !== -1) {
      store.scoresheets[idx] = saved;
    } else {
      store.scoresheets.push(saved);
    }

    if (match.status === "AGENDADA") {
      match.status = "EM_ANDAMENTO";
    }

    writeStore(store);
    return saved;
  },

  async finalizeScoresheet(matchId: string): Promise<Sumula> {
    await delay(350);
    const store = readStore();
    const idx = store.scoresheets.findIndex((s) => s.partidaId === matchId);
    if (idx === -1) {
      throw new HttpError(404, "Salve um rascunho da súmula antes de finalizar.", null, "SUMULA_NAO_ENCONTRADA");
    }

    const sumula = store.scoresheets[idx];
    if (sumula.status === "ENCERRADA") {
      throw new HttpError(409, "A súmula já está encerrada.", null, "SUMULA_JA_ENCERRADA");
    }

    const now = new Date().toISOString();
    sumula.status = "ENCERRADA";
    sumula.atualizadaEm = now;
    sumula.encerradaEm = now;

    const match = store.matches.find((m) => m.id === matchId);
    if (match) {
      match.placarCasa = sumula.golsMandante;
      match.placarVisitante = sumula.golsVisitante;
      match.status = "FINALIZADA";
    }

    writeStore(store);
    return sumula;
  },
};