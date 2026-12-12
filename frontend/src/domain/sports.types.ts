export type Modalidade = "FUTEBOL" | "FUTSAL" | "VOLEI" | "BASQUETE";

export type Posicao =
  // Futebol & Futsal
  | "GOLEIRO"
  // Futebol
  | "ZAGUEIRO"
  | "LATERAL"
  | "VOLANTE"
  | "MEIA"
  | "ATACANTE"
  // Futsal & Basquete
  | "FIXO"
  | "ALA"
  | "PIVO"
  // Vôlei
  | "LEVANTADOR"
  | "OPOSTO"
  | "PONTEIRO"
  | "CENTRAL"
  | "LIBERO"
  // Basquete
  | "ARMADOR"
  | "ALA_ARMADOR"
  | "ALA_PIVO";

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

export const MODALIDADE_LABELS: Record<Modalidade, string> = {
  FUTEBOL: "Futebol de Campo",
  FUTSAL: "Futsal",
  VOLEI: "Voleibol",
  BASQUETE: "Basquete",
};

export interface PosicaoOption {
  value: Posicao;
  label: string;
  modalidades: Modalidade[];
}

export const POSICOES_CATALOGO: PosicaoOption[] = [
  // Futebol e Futsal
  { value: "GOLEIRO", label: "Goleiro", modalidades: ["FUTEBOL", "FUTSAL"] },
  // Futebol
  { value: "ZAGUEIRO", label: "Zagueiro", modalidades: ["FUTEBOL"] },
  { value: "LATERAL", label: "Lateral", modalidades: ["FUTEBOL"] },
  { value: "VOLANTE", label: "Volante", modalidades: ["FUTEBOL"] },
  { value: "MEIA", label: "Meia", modalidades: ["FUTEBOL"] },
  { value: "ATACANTE", label: "Atacante", modalidades: ["FUTEBOL"] },
  // Futsal e Basquete
  { value: "FIXO", label: "Fixo", modalidades: ["FUTSAL"] },
  { value: "ALA", label: "Ala", modalidades: ["FUTSAL", "BASQUETE"] },
  { value: "PIVO", label: "Pivô", modalidades: ["FUTSAL", "BASQUETE"] },
  // Vôlei
  { value: "LEVANTADOR", label: "Levantador", modalidades: ["VOLEI"] },
  { value: "OPOSTO", label: "Oposto", modalidades: ["VOLEI"] },
  { value: "PONTEIRO", label: "Ponteiro", modalidades: ["VOLEI"] },
  { value: "CENTRAL", label: "Central", modalidades: ["VOLEI"] },
  { value: "LIBERO", label: "Líbero", modalidades: ["VOLEI"] },
  // Basquete
  { value: "ARMADOR", label: "Armador", modalidades: ["BASQUETE"] },
  { value: "ALA_ARMADOR", label: "Ala-Armador", modalidades: ["BASQUETE"] },
  { value: "ALA_PIVO", label: "Ala-Pivô", modalidades: ["BASQUETE"] },
];

export function getPosicoesPorModalidade(modalidade: Modalidade): PosicaoOption[] {
  return POSICOES_CATALOGO.filter((posicao) => posicao.modalidades.includes(modalidade));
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

// Adicione ao final de src/domain/sports.types.ts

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
  fase: FasePartida;
  grupo?: string; // Ex: "Grupo A", "Grupo B"
  rodada?: number; // Ex: 1, 2, 3...
  ordemChave?: number; // Ordenação visual na coluna do chaveamento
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