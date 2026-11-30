export type Modalidade = 'FUTEBOL' | 'FUTSAL' | 'VOLEI' | 'BASQUETE';

export type Posicao =
  // Futebol & Futsal
  | 'GOLEIRO'
  // Futebol
  | 'ZAGUEIRO'
  | 'LATERAL'
  | 'VOLANTE'
  | 'MEIA'
  | 'ATACANTE'
  // Futsal & Basquete
  | 'FIXO'
  | 'ALA'
  | 'PIVO'
  // Vôlei
  | 'LEVANTADOR'
  | 'OPOSTO'
  | 'PONTEIRO'
  | 'CENTRAL'
  | 'LIBERO'
  // Basquete
  | 'ARMADOR'
  | 'ALA_ARMADOR'
  | 'ALA_PIVO';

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
  FUTEBOL: 'Futebol de Campo',
  FUTSAL: 'Futsal',
  VOLEI: 'Voleibol',
  BASQUETE: 'Basquete',
};

export interface PosicaoOption {
  value: Posicao;
  label: string;
  modalidades: Modalidade[];
}

export const POSICOES_CATALOGO: PosicaoOption[] = [
  // Futebol e Futsal
  { value: 'GOLEIRO', label: 'Goleiro', modalidades: ['FUTEBOL', 'FUTSAL'] },
  // Futebol
  { value: 'ZAGUEIRO', label: 'Zagueiro', modalidades: ['FUTEBOL'] },
  { value: 'LATERAL', label: 'Lateral', modalidades: ['FUTEBOL'] },
  { value: 'VOLANTE', label: 'Volante', modalidades: ['FUTEBOL'] },
  { value: 'MEIA', label: 'Meia', modalidades: ['FUTEBOL'] },
  { value: 'ATACANTE', label: 'Atacante', modalidades: ['FUTEBOL'] },
  // Futsal e Basquete
  { value: 'FIXO', label: 'Fixo', modalidades: ['FUTSAL'] },
  { value: 'ALA', label: 'Ala', modalidades: ['FUTSAL', 'BASQUETE'] },
  { value: 'PIVO', label: 'Pivô', modalidades: ['FUTSAL', 'BASQUETE'] },
  // Vôlei
  { value: 'LEVANTADOR', label: 'Levantador', modalidades: ['VOLEI'] },
  { value: 'OPOSTO', label: 'Oposto', modalidades: ['VOLEI'] },
  { value: 'PONTEIRO', label: 'Ponteiro', modalidades: ['VOLEI'] },
  { value: 'CENTRAL', label: 'Central', modalidades: ['VOLEI'] },
  { value: 'LIBERO', label: 'Líbero', modalidades: ['VOLEI'] },
  // Basquete
  { value: 'ARMADOR', label: 'Armador', modalidades: ['BASQUETE'] },
  { value: 'ALA_ARMADOR', label: 'Ala-Armador', modalidades: ['BASQUETE'] },
  { value: 'ALA_PIVO', label: 'Ala-Pivô', modalidades: ['BASQUETE'] },
];

export function getPosicoesPorModalidade(modalidade: Modalidade): PosicaoOption[] {
  return POSICOES_CATALOGO.filter((posicao) => posicao.modalidades.includes(modalidade));
}