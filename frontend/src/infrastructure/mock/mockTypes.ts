import type { User } from "../../domain/auth.types";
import type {
  Atleta,
  Campeonato,
  CompeticaoCampeonato,
  InscricaoCampeonato,
  MembroStaff,
  Partida,
  Sumula,
  Time,
} from "../../domain/sports.types";

export interface MockUserRecord extends User {
  senha: string;
  verificationCode?: string;
  resetCode?: string;
}

export interface MockStore {
  users: MockUserRecord[];
  teams: Time[];
  athletes: Atleta[];
  staff: MembroStaff[];
  championships: Campeonato[];
  registrations: InscricaoCampeonato[];
  matches: Partida[];
  scoresheets: Sumula[];
}

export interface PublicChampionshipSummary {
  championship: Campeonato;
  competition: CompeticaoCampeonato;
}