export interface AtletaEscalado {
  atletaId: string;
  nome: string;
  idade?: number | null;
  numero?: number | null;
  posicaoNaPartida?: string | null;
  titular: boolean;
}

export interface EscalacaoPartida {
  id: string;
  partidaId: string;
  time: {
    id: string;
    nome: string;
    sigla: string;
  };
  formacao?: string | null;
  fechada: boolean;
  fechaEm?: string | null;
  titulares: number;
  relacionados: number;
  atletas: AtletaEscalado[];
}

export interface EscalacoesDaPartida {
  partidaId: string;
  fechada: boolean;
  mandante: EscalacaoPartida | null;
  visitante: EscalacaoPartida | null;
}