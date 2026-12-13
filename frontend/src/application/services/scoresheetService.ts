import type {
  AtletaElegivel,
  Campeonato,
  EscalacaoPartida,
  EscalacoesDaPartida,
  FasePartida,
  Modalidade,
  Partida,
  RegistrarSumulaRequestDTO,
  SalvarAtletaEscaladoDTO,
  StatusPartida,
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

export interface BackendPartidaDTO {
  id: string;
  campeonatoId: string;
  fase?: FasePartida;
  rodada?: number;
  grupo?: string | null;
  posicaoNaChave?: number | null;
  mandante: { id: string; nome: string; sigla: string };
  visitante: { id: string; nome: string; sigla: string };
  golsMandante?: number | null;
  golsVisitante?: number | null;
  dataHora?: string | null;
  localId?: string | null;
  localNome?: string | null;
  arbitroId?: string | null;
  status: StatusPartida;
  vencedorId?: string | null;
}

export function mapBackendPartida(
  dto: BackendPartidaDTO,
  championship?: Pick<Campeonato, "nome" | "modalidade">,
): Partida {
  return {
    id: dto.id,
    campeonatoId: dto.campeonatoId,
    campeonatoNome: championship?.nome,
    modalidade: championship?.modalidade,
    fase: dto.fase ?? "PONTOS_CORRIDOS",
    grupo: dto.grupo ?? undefined,
    rodada: dto.rodada ?? 1,
    ordemChave: dto.posicaoNaChave ?? undefined,
    timeCasaId: dto.mandante.id,
    timeCasaNome: dto.mandante.nome,
    timeCasaSigla: dto.mandante.sigla,
    timeVisitanteId: dto.visitante.id,
    timeVisitanteNome: dto.visitante.nome,
    timeVisitanteSigla: dto.visitante.sigla,
    placarCasa: dto.golsMandante ?? undefined,
    placarVisitante: dto.golsVisitante ?? undefined,
    dataHora: dto.dataHora ?? undefined,
    localNome: dto.localNome ?? dto.localId ?? undefined,
    arbitroId: dto.arbitroId ?? undefined,
    status: dto.status,
  };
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
    const normalizedPayload: RegistrarSumulaRequestDTO = {
      golsMandante: Math.min(32767, Math.max(0, Number(payload.golsMandante) || 0)),
      golsVisitante: Math.min(32767, Math.max(0, Number(payload.golsVisitante) || 0)),
      parciais: payload.parciais ?? [],
      observacoes: payload.observacoes?.trim() ? payload.observacoes.trim().slice(0, 1000) : null,
      eventos: payload.eventos ?? [],
    };

    if (USE_MOCK) {
      return mockDatabase.saveScoresheetDraft(matchId, normalizedPayload);
    }

    return apiClient.post<Sumula>(`/matches/${matchId}/scoresheet`, normalizedPayload, {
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
   * Busca as escalações dos dois times na partida usando o endpoint real por equipe:
   * GET /api/v1/matches/{matchId}/lineups/{teamId}
   */
  async getMatchLineups(
    matchId: string,
    mandanteId?: string,
    visitanteId?: string,
  ): Promise<EscalacoesDaPartida> {
    if (USE_MOCK) {
      const ctx = await mockDatabase.getMatchContext(matchId);
      return ctx.lineups;
    }

    let resolvedMandanteId = mandanteId;
    let resolvedVisitanteId = visitanteId;

    // Se os IDs dos times não foram informados, busca os dados da partida primeiro
    if (!resolvedMandanteId || !resolvedVisitanteId) {
      const partidaDto = await apiClient.get<BackendPartidaDTO>(`/matches/${matchId}`, {
        requiresAuth: false,
      });
      resolvedMandanteId = partidaDto.mandante.id;
      resolvedVisitanteId = partidaDto.visitante.id;
    }

    const fetchTeamLineup = async (teamId: string): Promise<EscalacaoPartida | null> => {
      try {
        return await apiClient.get<EscalacaoPartida>(
          `/matches/${matchId}/lineups/${teamId}`,
          { requiresAuth: true },
        );
      } catch (err) {
        if (err instanceof HttpError && (err.status === 404 || err.status === 403)) {
          return null;
        }
        throw err;
      }
    };

    const [mandante, visitante] = await Promise.all([
      fetchTeamLineup(resolvedMandanteId),
      fetchTeamLineup(resolvedVisitanteId),
    ]);

    return {
      partidaId: matchId,
      fechada: Boolean(mandante?.fechada && visitante?.fechada),
      mandante,
      visitante,
    };
  },

  /**
   * Lista campeonatos e partidas estritamente designadas ao árbitro autenticado,
   * respeitando SumulaService.validarPermissao().
   */
  async listAssignedMatchesByChampionship(refereeUserId: string): Promise<{
    championships: Campeonato[];
    matches: Partida[];
  }> {
    if (USE_MOCK) {
      const matches = await mockDatabase.listRefereeMatches();
      const publicList = await mockDatabase.listPublicActiveChampionships();
      const championships = publicList.map((item) => item.championship);
      return { championships, matches };
    }

    const publicChamps = await apiClient.get<
      Array<{ championship?: Campeonato } & Campeonato>
    >("/championships/public", { requiresAuth: false });

    const allChampionships: Campeonato[] = publicChamps.map((item) =>
      item.championship ? item.championship : item,
    );

    const matchesPerChamp = await Promise.all(
      allChampionships.map(async (champ) => {
        try {
          const dtos = await apiClient.get<BackendPartidaDTO[]>(
            `/championships/${champ.id}/matches`,
            { requiresAuth: false },
          );
          return dtos.map((dto) =>
            mapBackendPartida(dto, { nome: champ.nome, modalidade: champ.modalidade }),
          );
        } catch {
          return [];
        }
      }),
    );

    const assignedMatches = matchesPerChamp
      .flat()
      .filter((m) => m.arbitroId === refereeUserId);

    const champIdsWithMatches = new Set(assignedMatches.map((m) => m.campeonatoId));
    const assignedChampionships = allChampionships.filter((c) =>
      champIdsWithMatches.has(c.id),
    );

    return {
      championships: assignedChampionships,
      matches: assignedMatches,
    };
  },

  /**
   * Mantido para compatibilidade com RefereeDashboardView caso já esteja sendo chamado lá.
   */
async listRefereeMatches(refereeUserId?: string): Promise<Partida[]> {
  if (USE_MOCK) {
    return mockDatabase.listRefereeMatches();
  }
  if (!refereeUserId) {
    return [];
  }

  const dtos = await apiClient.get<BackendPartidaDTO[]>("/referees/me/matches", {
    requiresAuth: true,
  });

  return dtos.map((dto) => mapBackendPartida(dto));
},

  /**
   * Carrega o contexto completo da tela de súmula: dados da partida, campeonato, escalações e súmula atual.
   */
  async loadMatchScoresheetContext(
    matchId: string,
    fallbackMatch?: Partida,
  ): Promise<MatchScoresheetContext> {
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

    const [scoresheet, partidaDto] = await Promise.all([
      this.getScoresheet(matchId),
      fallbackMatch
        ? Promise.resolve(null)
        : apiClient
            .get<BackendPartidaDTO>(`/matches/${matchId}`, { requiresAuth: false })
            .catch(() => null),
    ]);

    const mandanteId = fallbackMatch?.timeCasaId ?? partidaDto?.mandante.id;
    const visitanteId = fallbackMatch?.timeVisitanteId ?? partidaDto?.visitante.id;

    const lineups = await this.getMatchLineups(matchId, mandanteId, visitanteId);

    let championship: Campeonato | null = null;
    const champId =
      scoresheet?.campeonatoId ?? fallbackMatch?.campeonatoId ?? partidaDto?.campeonatoId;

    if (champId) {
      try {
        championship = await apiClient.get<Campeonato>(`/championships/${champId}`, {
          requiresAuth: true,
        });
      } catch {
        try {
          const publicChamps = await apiClient.get<
            Array<{ championship?: Campeonato } & Campeonato>
          >("/championships/public", { requiresAuth: false });
          const found = publicChamps
            .map((item) => (item.championship ? item.championship : item))
            .find((c) => c.id === champId);
          championship = found ?? null;
        } catch {
          championship = null;
        }
      }
    }

    const baseMatch =
      fallbackMatch ??
      (partidaDto
        ? mapBackendPartida(partidaDto, {
            nome: championship?.nome ?? "",
            modalidade: (championship?.modalidade ?? "FUTSAL") as Modalidade,
          })
        : null);

    const match: Partida = baseMatch ?? {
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

  /**
   * Lista os atletas elegíveis do elenco aprovado do time para a partida
   * (GET /api/v1/matches/{matchId}/lineups/{teamId}/eligible-athletes).
   */
  async listEligibleAthletes(matchId: string, teamId: string): Promise<AtletaElegivel[]> {
    return apiClient.get<AtletaElegivel[]>(
      `/matches/${matchId}/lineups/${teamId}/eligible-athletes`,
      { requiresAuth: true },
    );
  },

  /**
   * Adiciona ou atualiza um atleta na escalação da partida (titular/reserva e posição)
   * (PUT /api/v1/matches/{matchId}/lineups/{teamId}/players/{athleteId}).
   */
  async upsertLineupPlayer(
    matchId: string,
    teamId: string,
    athleteId: string,
    payload: SalvarAtletaEscaladoDTO,
  ): Promise<EscalacaoPartida> {
    return apiClient.put<EscalacaoPartida>(
      `/matches/${matchId}/lineups/${teamId}/players/${athleteId}`,
      payload,
      { requiresAuth: true },
    );
  },

  /**
   * Remove um atleta da escalação da partida
   * (DELETE /api/v1/matches/{matchId}/lineups/{teamId}/players/{athleteId}).
   */
  async removeLineupPlayer(
    matchId: string,
    teamId: string,
    athleteId: string,
  ): Promise<EscalacaoPartida> {
    return apiClient.delete<EscalacaoPartida>(
      `/matches/${matchId}/lineups/${teamId}/players/${athleteId}`,
      { requiresAuth: true },
    );
  },
};