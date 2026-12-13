import type {
  Campeonato,
  EscalacoesDaPartida,
  Partida,
  RegistrarSumulaRequestDTO,
  Sumula,
} from "../../domain/sports.types";
import { apiClient, HttpError } from "../../infrastructure/http/apiClient";
import { mockDatabase } from "../../infrastructure/mock/mockDatabase";

const USE_MOCK = import.meta.env.VITE_USE_MOCK === "true";

export interface MatchScoresheetContext {
  match: Partida;
  championship: Campeonato | null;
  lineups: EscalacoesDaPartida;
  scoresheet: Sumula | null;
}

export const scoresheetService = {
  /**
   * Consulta a súmula da partida (GET /api/v1/matches/{matchId}/scoresheet).
   * Retorna null se a súmula ainda não foi iniciada (HTTP 404 SUMULA_NAO_ENCONTRADA).
   */
  async getScoresheet(matchId: string): Promise<Sumula | null> {
    try {
      if (USE_MOCK) {
        return await mockDatabase.getScoresheet(matchId);
      }
      return await apiClient.get<Sumula>(`/matches/${matchId}/scoresheet`, {
        requiresAuth: true,
      });
    } catch (err) {
      if (err instanceof HttpError && err.status === 404) {
        return null;
      }
      throw err;
    }
  },

  /**
   * Salva ou atualiza o rascunho da súmula (POST /api/v1/matches/{matchId}/scoresheet).
   */
  async saveDraft(matchId: string, payload: RegistrarSumulaRequestDTO): Promise<Sumula> {
    if (USE_MOCK) {
      return mockDatabase.saveScoresheetDraft(matchId, payload);
    }

    return apiClient.post<Sumula>(`/matches/${matchId}/scoresheet`, payload, {
      requiresAuth: true,
    });
  },

  /**
   * Encerra definitivamente a súmula, consolida estatísticas e recalcula a classificação
   * (POST /api/v1/matches/{matchId}/scoresheet/finalize).
   */
  async finalize(matchId: string): Promise<Sumula> {
    if (USE_MOCK) {
      return mockDatabase.finalizeScoresheet(matchId);
    }

    return apiClient.post<Sumula>(`/matches/${matchId}/scoresheet/finalize`, undefined, {
      requiresAuth: true,
    });
  },

  /**
   * Busca as escalações dos dois times na partida (GET /api/v1/matches/{matchId}/lineups).
   */
  async getMatchLineups(matchId: string): Promise<EscalacoesDaPartida> {
    if (USE_MOCK) {
      const ctx = await mockDatabase.getMatchContext(matchId);
      return ctx.lineups;
    }

    return apiClient.get<EscalacoesDaPartida>(`/matches/${matchId}/lineups`, {
      requiresAuth: true,
    });
  },

  /**
   * Lista as partidas atribuídas ao árbitro autenticado.
   */
  async listRefereeMatches(): Promise<Partida[]> {
    if (USE_MOCK) {
      return mockDatabase.listRefereeMatches();
    }

    // Quando o endpoint de escalas do árbitro estiver exposto no backend, consome diretamente:
    try {
      return await apiClient.get<Partida[]>("/matches/referee/me", { requiresAuth: true });
    } catch (err) {
      if (err instanceof HttpError && (err.status === 404 || err.status === 405)) {
        return [];
      }
      throw err;
    }
  },

  /**
   * Carrega o contexto completo da tela de súmula: dados da partida, campeonato, escalações e súmula atual.
   */
  async loadMatchScoresheetContext(matchId: string, fallbackMatch?: Partida): Promise<MatchScoresheetContext> {
    if (USE_MOCK) {
      const [ctx, scoresheet] = await Promise.all([
        mockDatabase.getMatchContext(matchId),
        this.getScoresheet(matchId),
      ]);
      return {
        match: ctx.match,
        championship: ctx.championship,
        lineups: ctx.lineups,
        scoresheet,
      };
    }

    const [lineups, scoresheet] = await Promise.all([
      this.getMatchLineups(matchId),
      this.getScoresheet(matchId),
    ]);

    let championship: Campeonato | null = null;
    const champId = scoresheet?.campeonatoId ?? fallbackMatch?.campeonatoId;
    if (champId) {
      try {
        championship = await apiClient.get<Campeonato>(`/championships/${champId}`, {
          requiresAuth: true,
        });
      } catch {
        championship = null;
      }
    }

    const match: Partida = fallbackMatch ?? {
      id: matchId,
      campeonatoId: champId ?? "",
      campeonatoNome: championship?.nome,
      modalidade: championship?.modalidade,
      fase: "PONTOS_CORRIDOS",
      timeCasaId: lineups.mandante?.time.id,
      timeCasaNome: lineups.mandante?.time.nome ?? "Mandante",
      timeCasaSigla: lineups.mandante?.time.sigla ?? "CASA",
      timeVisitanteId: lineups.visitante?.time.id,
      timeVisitanteNome: lineups.visitante?.time.nome ?? "Visitante",
      timeVisitanteSigla: lineups.visitante?.time.sigla ?? "VIS",
      placarCasa: scoresheet?.golsMandante,
      placarVisitante: scoresheet?.golsVisitante,
      arbitroId: scoresheet?.arbitroId,
      status: scoresheet?.status === "ENCERRADA" ? "FINALIZADA" : "EM_ANDAMENTO",
    };

    return {
      match,
      championship,
      lineups,
      scoresheet,
    };
  },
};