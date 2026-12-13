import type { Modalidade } from "./modalidade.types";

export type FormatoDisputa = "PONTOS_CORRIDOS" | "MATA_MATA" | "FASE_DE_GRUPOS";

export type StatusCampeonato =
  | "RASCUNHO"
  | "INSCRICOES_ABERTAS"
  | "INSCRICOES_ENCERRADAS"
  | "EM_ANDAMENTO"
  | "FINALIZADO";

export type TipoLocal = "QUADRA" | "GINASIO" | "CAMPO";

export interface Local {
  id: string;
  nome: string;
  endereco?: string;
  tipo: TipoLocal;
  criadoEm?: string;
}

export interface CreateLocalDTO {
  nome: string;
  endereco?: string;
  tipo: TipoLocal;
}

export interface Campeonato {
  id: string;
  nome: string;
  descricao?: string;
  premiacao?: string;
  modalidade: Modalidade;
  formato: FormatoDisputa;
  quantidadeGrupos?: number | null;
  maxTimes: number;
  vagasOcupadas: number;
  numeroMinimo?: number;
  numeroMaximo?: number;
  status: StatusCampeonato;
  dataInicio: string;
  dataFim: string;
  organizadorId: string;
  ativo?: boolean;
  versao?: number;
  criadoEm?: string;
  atualizadoEm?: string;
  locais: Local[];
}

export interface CreateCampeonatoDTO {
  nome: string;
  descricao?: string;
  premiacao?: string;
  modalidade: Modalidade;
  formato: FormatoDisputa;
  quantidadeGrupos?: number;
  maxTimes: number;
  numeroMinimo?: number;
  numeroMaximo?: number;
  dataInicio: string;
  dataFim: string;
  locais: CreateLocalDTO[];
}

export const FORMATO_DISPUTA_OPTIONS: {
  value: FormatoDisputa;
  title: string;
  description: string;
  requiresGroups?: boolean;
}[] = [
  {
    value: "PONTOS_CORRIDOS",
    title: "Pontos Corridos",
    description: "Todos contra todos em turno único ou returno, vencendo quem somar mais pontos.",
  },
  {
    value: "MATA_MATA",
    title: "Eliminatória (Mata-Mata)",
    description: "Confrontos diretos eliminatórios até a grande final.",
  },
  {
    value: "FASE_DE_GRUPOS",
    title: "Fase de Grupos + Mata-Mata",
    description: "Equipes divididas em chaves classificatórias avançando para eliminatórias.",
    requiresGroups: true,
  },
];

export const STATUS_CAMPEONATO_LABELS: Record<StatusCampeonato, string> = {
  RASCUNHO: "Rascunho",
  INSCRICOES_ABERTAS: "Inscrições Abertas",
  INSCRICOES_ENCERRADAS: "Inscrições Encerradas",
  EM_ANDAMENTO: "Em Andamento",
  FINALIZADO: "Finalizado",
};

export const TIPO_LOCAL_LABELS: Record<TipoLocal, string> = {
  QUADRA: "Quadra",
  GINASIO: "Ginásio",
  CAMPO: "Campo",
};

export const TIPO_LOCAL_OPTIONS: { value: TipoLocal; label: string }[] = [
  { value: "QUADRA", label: "Quadra" },
  { value: "GINASIO", label: "Ginásio" },
  { value: "CAMPO", label: "Campo" },
];