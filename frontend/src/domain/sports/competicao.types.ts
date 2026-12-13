import type { Modalidade } from "./modalidade.types";

export type FasePartida =
  | "PONTOS_CORRIDOS"
  | "FASE_GRUPOS"
  | "OITAVAS"
  | "QUARTAS"
  | "SEMIFINAL"
  | "FINAL";

export type StatusPartida = "AGENDADA" | "EM_ANDAMENTO" | "FINALIZADA";

export interface Partida {
  id: string;
  campeonatoId: string;
  campeonatoNome?: string;
  modalidade?: Modalidade;
  fase: FasePartida;
  grupo?: string;
  rodada?: number;
  ordemChave?: number;
  timeCasaId?: string;
  timeCasaNome: string;
  timeCasaSigla: string;
  timeVisitanteId?: string;
  timeVisitanteNome: string;
  timeVisitanteSigla: string;
  placarCasa?: number;
  placarVisitante?: number;
  dataHora?: string;
  localNome?: string;
  arbitroId?: string;
  status: StatusPartida;
}

export interface LinhaClassificacao {
  timeId: string;
  timeNome: string;
  timeSigla: string;
  grupo?: string;
  partidasJogadas: number;
  vitorias: number;
  empates: number;
  derrotas: number;
  golsPro: number;
  golsContra: number;
  saldoGols: number;
  pontos: number;
}

export interface CompeticaoCampeonato {
  classificacao: LinhaClassificacao[];
  partidas: Partida[];
}

export const FASE_PARTIDA_LABELS: Record<FasePartida, string> = {
  PONTOS_CORRIDOS: "Pontos Corridos",
  FASE_GRUPOS: "Fase de Grupos",
  OITAVAS: "Oitavas de Final",
  QUARTAS: "Quartas de Final",
  SEMIFINAL: "Semifinais",
  FINAL: "Grande Final",
};