import type { Modalidade, Posicao } from "./modalidade.types";

export interface Time {
  id: string;
  nome: string;
  sigla: string;
  modalidade: Modalidade;
  dirigenteId: string;
  ativo: boolean;
  createdAt?: string;
  updatedAt?: string;
}

export interface CreateTimeDTO {
  nome: string;
  sigla: string;
  modalidade: Modalidade;
}

export interface Atleta {
  id: string;
  timeId: string;
  timeNome?: string;
  nome: string;
  apelido?: string;
  dataNascimento?: string;
  posicaoPreferida?: Posicao;
  ativo: boolean;
  criadoEm?: string;
  atualizadoEm?: string;
}

export interface CreateAtletaDTO {
  timeId: string;
  nome: string;
  apelido?: string;
  dataNascimento?: string;
  posicaoPreferida?: Posicao;
}

export type FuncaoStaff =
  | "TECNICO"
  | "AUXILIAR_TECNICO"
  | "PREPARADOR_FISICO"
  | "MEDICO"
  | "FISIOTERAPEUTA"
  | "MASSAGISTA"
  | "OUTRO";

export interface MembroStaff {
  id: string;
  timeId: string;
  timeNome?: string;
  nome: string;
  funcao: FuncaoStaff;
  ativo: boolean;
  criadoEm?: string;
  atualizadoEm?: string;
}

export interface CreateMembroStaffDTO {
  timeId: string;
  nome: string;
  funcao: FuncaoStaff;
}

export const FUNCAO_STAFF_LABELS: Record<FuncaoStaff, string> = {
  TECNICO: "Técnico(a)",
  AUXILIAR_TECNICO: "Auxiliar Técnico(a)",
  PREPARADOR_FISICO: "Preparador(a) Físico(a)",
  MEDICO: "Médico(a)",
  FISIOTERAPEUTA: "Fisioterapeuta",
  MASSAGISTA: "Massagista",
  OUTRO: "Outro",
};

export const FUNCOES_STAFF_OPTIONS: { value: FuncaoStaff; label: string }[] = Object.entries(FUNCAO_STAFF_LABELS).map(
  ([value, label]) => ({
    value: value as FuncaoStaff,
    label,
  }),
);