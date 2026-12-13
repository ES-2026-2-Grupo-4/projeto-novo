import type { Modalidade } from "./modalidade.types";

export type StatusSumula = "RASCUNHO" | "ENCERRADA";

export type ResultadoPartida = "VITORIA_CASA" | "VITORIA_VISITANTE" | "EMPATE";

export type TipoEventoPartida =
  | "GOL"
  | "PONTO"
  | "FALTA"
  | "CARTAO_AMARELO"
  | "CARTAO_VERMELHO"
  | "SUBSTITUICAO"
  | "DEFESA"
  | "BLOQUEIO"
  | "DESARME";

export interface Parcial {
  periodo: number;
  casa: number;
  visitante: number;
}

export interface EventoPartida {
  tipo: TipoEventoPartida;
  minuto?: number | null;
  periodo?: number | null;
  valor?: number | null;
  equipeId: string;
  jogadorId: string;
  atletaSecundarioId?: string | null;
  observacao?: string | null;
}

export interface Sumula {
  id: string;
  partidaId: string;
  campeonatoId: string;
  arbitroId: string;
  status: StatusSumula;
  golsMandante: number;
  golsVisitante: number;
  parciais: Parcial[];
  observacoes?: string | null;
  eventos: EventoPartida[];
  registradaEm: string;
  atualizadaEm: string;
  encerradaEm?: string | null;
}

export interface RegistrarSumulaRequestDTO {
  golsMandante: number;
  golsVisitante: number;
  parciais: Parcial[];
  observacoes?: string | null;
  eventos: EventoPartida[];
}

export interface EventoPartidaConfig {
  value: TipoEventoPartida;
  label: string;
  pontua: boolean;
  aceitaSecundario: boolean;
  exigeSecundario: boolean;
  secundarioLabel?: string;
}

export const EVENTOS_PARTIDA_CATALOGO: Record<TipoEventoPartida, EventoPartidaConfig> = {
  GOL: {
    value: "GOL",
    label: "Gol",
    pontua: true,
    aceitaSecundario: true,
    exigeSecundario: false,
    secundarioLabel: "Assistência (opcional)",
  },
  PONTO: {
    value: "PONTO",
    label: "Ponto",
    pontua: true,
    aceitaSecundario: true,
    exigeSecundario: false,
    secundarioLabel: "Assistência (opcional)",
  },
  FALTA: {
    value: "FALTA",
    label: "Falta",
    pontua: false,
    aceitaSecundario: false,
    exigeSecundario: false,
  },
  CARTAO_AMARELO: {
    value: "CARTAO_AMARELO",
    label: "Cartão Amarelo",
    pontua: false,
    aceitaSecundario: false,
    exigeSecundario: false,
  },
  CARTAO_VERMELHO: {
    value: "CARTAO_VERMELHO",
    label: "Cartão Vermelho",
    pontua: false,
    aceitaSecundario: false,
    exigeSecundario: false,
  },
  SUBSTITUICAO: {
    value: "SUBSTITUICAO",
    label: "Substituição",
    pontua: false,
    aceitaSecundario: true,
    exigeSecundario: true,
    secundarioLabel: "Atleta que entra (obrigatório)",
  },
  DEFESA: {
    value: "DEFESA",
    label: "Defesa",
    pontua: false,
    aceitaSecundario: false,
    exigeSecundario: false,
  },
  BLOQUEIO: {
    value: "BLOQUEIO",
    label: "Bloqueio",
    pontua: false,
    aceitaSecundario: false,
    exigeSecundario: false,
  },
  DESARME: {
    value: "DESARME",
    label: "Desarme",
    pontua: false,
    aceitaSecundario: false,
    exigeSecundario: false,
  },
};

/**
 * Espelha exatamente a regra de SumulaService.validarTipoEvento()
 */
export function getEventosPermitidosPorModalidade(modalidade?: Modalidade): EventoPartidaConfig[] {
  const tiposPorModalidade: Record<Modalidade, TipoEventoPartida[]> = {
    FUTEBOL: ["GOL", "FALTA", "CARTAO_AMARELO", "CARTAO_VERMELHO", "SUBSTITUICAO", "DEFESA", "DESARME"],
    FUTSAL: ["GOL", "FALTA", "CARTAO_AMARELO", "CARTAO_VERMELHO", "SUBSTITUICAO", "DEFESA", "DESARME"],
    VOLEI: ["PONTO", "FALTA", "SUBSTITUICAO", "DEFESA", "BLOQUEIO", "CARTAO_AMARELO", "CARTAO_VERMELHO"],
    BASQUETE: ["PONTO", "FALTA", "SUBSTITUICAO", "BLOQUEIO", "DESARME"],
  };

  const lista = modalidade
    ? tiposPorModalidade[modalidade]
    : (Object.keys(EVENTOS_PARTIDA_CATALOGO) as TipoEventoPartida[]);

  return lista.map((tipo) => EVENTOS_PARTIDA_CATALOGO[tipo]);
}