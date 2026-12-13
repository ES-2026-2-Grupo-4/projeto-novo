import type { Modalidade } from "./modalidade.types";

export type StatusInscricao = "PENDENTE" | "APROVADA" | "REPROVADA" | "RECUSADA" | "CANCELADA";

export interface InscricaoCampeonato {
  id: string;
  campeonatoId: string;
  campeonatoNome: string;
  campeonatoModalidade?: Modalidade;
  timeId: string;
  timeNome: string;
  timeSigla: string;
  dirigenteId?: string;
  dirigenteNome?: string;
  status: StatusInscricao;
  observacao?: string;
  motivoRecusa?: string;
  solicitadoEm: string;
  avaliadoEm?: string;
}

export interface CreateInscricaoDTO {
  campeonatoId: string;
  timeId: string;
  observacao?: string;
}

export const STATUS_INSCRICAO_LABELS: Record<StatusInscricao, string> = {
  PENDENTE: "Pendente de Análise",
  APROVADA: "Inscrita / Aprovada",
  REPROVADA: "Reprovada",
  RECUSADA: "Recusada pelo Time",
  CANCELADA: "Cancelada pelo Time",
};