import type {
  AuthResponse,
  LoginDTO,
  RegisterRequestDTO,
  ResetPasswordConfirmDTO,
  ResetPasswordRequestDTO,
  User,
  VerifyAccountDTO,
} from "../../domain/auth.types";
import type {
  Atleta,
  Campeonato,
  CompeticaoCampeonato,
  CreateAtletaDTO,
  CreateCampeonatoDTO,
  CreateInscricaoDTO,
  CreateLocalDTO,
  CreateMembroStaffDTO,
  CreateTimeDTO,
  InscricaoCampeonato,
  LinhaClassificacao,
  Local,
  MembroStaff,
  Partida,
  Time,
} from "../../domain/sports.types";
import { HttpError } from "../http/apiClient";

interface MockUserRecord extends User {
  senha: string;
  verificationCode?: string;
  resetCode?: string;
}

interface MockStore {
  users: MockUserRecord[];
  teams: Time[];
  athletes: Atleta[];
  staff: MembroStaff[];
  championships: Campeonato[];
  registrations: InscricaoCampeonato[];
  matches: Partida[];
}

export interface PublicChampionshipSummary {
  championship: Campeonato;
  competition: CompeticaoCampeonato;
}

const DEFAULT_STORE: MockStore = {
  users: [
    {
      id: "usr-dirigente-01",
      nome: "Carlos Dirigente",
      email: "dirigente@arena.edu.br",
      senha: "Password123",
      perfil: "DIRIGENTE",
      verified: true,
    },
    {
      id: "usr-organizador-01",
      nome: "Mariana Organizadora",
      email: "organizador@arena.edu.br",
      senha: "Password123",
      perfil: "ORGANIZADOR",
      verified: true,
    },
  ],
  teams: [
    {
      id: "team-01",
      nome: "Atlética Computação UFCG",
      sigla: "ACOMP",
      modalidade: "FUTSAL",
      dirigenteId: "usr-dirigente-01",
      ativo: true,
      createdAt: "2026-10-12T10:00:00Z",
    },
    {
      id: "team-02",
      nome: "Engenharia Elétrica Vôlei",
      sigla: "EEV",
      modalidade: "VOLEI",
      dirigenteId: "usr-dirigente-01",
      ativo: true,
      createdAt: "2026-10-18T14:30:00Z",
    },
    {
      id: "team-03",
      nome: "Medicina UFCG Futsal",
      sigla: "MED",
      modalidade: "FUTSAL",
      dirigenteId: "usr-dirigente-01",
      ativo: true,
      createdAt: "2026-10-19T11:00:00Z",
    },
    {
      id: "team-04",
      nome: "Engenharia Mecânica FC",
      sigla: "EMEC",
      modalidade: "FUTSAL",
      dirigenteId: "usr-dirigente-01",
      ativo: true,
      createdAt: "2026-10-20T09:15:00Z",
    },
    {
      id: "team-05",
      nome: "Direito CCJS United",
      sigla: "DIR",
      modalidade: "FUTSAL",
      dirigenteId: "usr-dirigente-01",
      ativo: true,
      createdAt: "2026-10-21T16:40:00Z",
    },
    {
      id: "team-06",
      nome: "Arquitetura & Urbanismo",
      sigla: "ARQ",
      modalidade: "FUTSAL",
      dirigenteId: "usr-dirigente-01",
      ativo: true,
      createdAt: "2026-10-22T15:00:00Z",
    },
  ],
  athletes: [
    {
      id: "ath-01",
      timeId: "team-01",
      timeNome: "Atlética Computação UFCG",
      nome: "Lucas Andrade Silva",
      apelido: "Lukinha",
      dataNascimento: "2003-04-15",
      posicaoPreferida: "ALA",
      ativo: true,
      criadoEm: "2026-10-14T09:00:00Z",
    },
  ],
  staff: [
    {
      id: "stf-01",
      timeId: "team-01",
      timeNome: "Atlética Computação UFCG",
      nome: "Prof. Henrique Nogueira",
      funcao: "TECNICO",
      ativo: true,
      criadoEm: "2026-10-13T11:00:00Z",
    },
  ],
  championships: [
    // Caso 1: Híbrido (Fase de Grupos + Mata-Mata)
    {
      id: "champ-01",
      nome: "Copa UFCG de Futsal 2026.2 (Híbrido)",
      descricao: "Torneio universitário oficial com fase de grupos classificatória seguida de eliminatórias.",
      premiacao: "Troféu + R$ 1.500,00",
      modalidade: "FUTSAL",
      formato: "GRUPOS_E_MATA_MATA",
      quantidadeGrupos: 2,
      maxTimes: 8,
      vagasOcupadas: 6,
      numeroMinimo: 1,
      numeroMaximo: 99,
      status: "EM_ANDAMENTO",
      dataInicio: "2026-12-10",
      dataFim: "2027-01-25",
      organizadorId: "usr-organizador-01",
      ativo: true,
      versao: 1,
      criadoEm: "2026-11-15T10:00:00Z",
      locais: [
        {
          id: "ven-01",
          nome: "Ginásio Poliesportivo da UFCG",
          endereco: "Rua Aprígio Veloso, 882 - Universitário, Campina Grande - PB",
          tipo: "GINASIO",
          criadoEm: "2026-11-15T10:00:00Z",
        },
      ],
    },
    // Caso 2: Pontos Corridos
    {
      id: "champ-02",
      nome: "Liga Acadêmica de Futsal — Pontos Corridos",
      descricao: "Campeonato em turno único onde todos os times se enfrentam somando pontos corridos.",
      premiacao: "Medalhas + Troféu Transitório",
      modalidade: "FUTSAL",
      formato: "PONTOS_CORRIDOS",
      maxTimes: 6,
      vagasOcupadas: 5,
      numeroMinimo: 1,
      numeroMaximo: 99,
      status: "EM_ANDAMENTO",
      dataInicio: "2026-11-20",
      dataFim: "2026-12-22",
      organizadorId: "usr-organizador-01",
      ativo: true,
      versao: 1,
      criadoEm: "2026-11-05T10:00:00Z",
      locais: [
        {
          id: "ven-02",
          nome: "Quadra Coberta CEEI",
          endereco: "Campus Sede UFCG - Campina Grande - PB",
          tipo: "QUADRA",
          criadoEm: "2026-11-05T10:00:00Z",
        },
      ],
    },
    // Caso 3: Mata-Mata Puro
    {
      id: "champ-03",
      nome: "Torneio Relâmpago Mata-Mata UFCG",
      descricao: "Eliminatória simples em jogo único desde as quartas de final até a grande decisão.",
      premiacao: "Troféu Campeão + Kit Esportivo",
      modalidade: "FUTSAL",
      formato: "MATA_MATA",
      maxTimes: 8,
      vagasOcupadas: 8,
      numeroMinimo: 1,
      numeroMaximo: 99,
      status: "EM_ANDAMENTO",
      dataInicio: "2026-12-01",
      dataFim: "2026-12-18",
      organizadorId: "usr-organizador-01",
      ativo: true,
      versao: 1,
      criadoEm: "2026-11-18T10:00:00Z",
      locais: [
        {
          id: "ven-03",
          nome: "Ginásio Poliesportivo da UFCG",
          endereco: "Rua Aprígio Veloso, 882 - Universitário, Campina Grande - PB",
          tipo: "GINASIO",
          criadoEm: "2026-11-18T10:00:00Z",
        },
      ],
    },
  ],
  registrations: [
    {
      id: "reg-01",
      campeonatoId: "champ-01",
      campeonatoNome: "Copa UFCG de Futsal 2026.2 (Híbrido)",
      campeonatoModalidade: "FUTSAL",
      timeId: "team-01",
      timeNome: "Atlética Computação UFCG",
      timeSigla: "ACOMP",
      dirigenteId: "usr-dirigente-01",
      dirigenteNome: "Carlos Dirigente",
      status: "APROVADA",
      observacao: "Elenco completo regularizado para a temporada 2026.2.",
      solicitadoEm: "2026-11-28T14:20:00Z",
      avaliadoEm: "2026-11-29T09:10:00Z",
    },
  ],
  matches: [
    // =========================================================================
    // PARTIDAS DO CAMPEONATO 01 (HÍBRIDO: GRUPOS + MATA-MATA)
    // =========================================================================
    // Grupo A
    {
      id: "m-c1-ga-1",
      campeonatoId: "champ-01",
      fase: "FASE_GRUPOS",
      grupo: "Grupo A",
      rodada: 1,
      timeCasaId: "team-01",
      timeCasaNome: "Atlética Computação UFCG",
      timeCasaSigla: "ACOMP",
      timeVisitanteId: "team-03",
      timeVisitanteNome: "Medicina UFCG Futsal",
      timeVisitanteSigla: "MED",
      placarCasa: 4,
      placarVisitante: 2,
      dataHora: "2026-12-10T19:00:00Z",
      localNome: "Ginásio Poliesportivo da UFCG",
      status: "FINALIZADA",
    },
    {
      id: "m-c1-ga-2",
      campeonatoId: "champ-01",
      fase: "FASE_GRUPOS",
      grupo: "Grupo A",
      rodada: 2,
      timeCasaId: "team-01",
      timeCasaNome: "Atlética Computação UFCG",
      timeCasaSigla: "ACOMP",
      timeVisitanteId: "team-05",
      timeVisitanteNome: "Direito CCJS United",
      timeVisitanteSigla: "DIR",
      placarCasa: 3,
      placarVisitante: 3,
      dataHora: "2026-12-12T20:00:00Z",
      localNome: "Ginásio Poliesportivo da UFCG",
      status: "FINALIZADA",
    },
    {
      id: "m-c1-ga-3",
      campeonatoId: "champ-01",
      fase: "FASE_GRUPOS",
      grupo: "Grupo A",
      rodada: 3,
      timeCasaId: "team-03",
      timeCasaNome: "Medicina UFCG Futsal",
      timeCasaSigla: "MED",
      timeVisitanteId: "team-05",
      timeVisitanteNome: "Direito CCJS United",
      timeVisitanteSigla: "DIR",
      placarCasa: 2,
      placarVisitante: 1,
      dataHora: "2026-12-14T19:00:00Z",
      localNome: "Ginásio Poliesportivo da UFCG",
      status: "FINALIZADA",
    },
    // Grupo B
    {
      id: "m-c1-gb-1",
      campeonatoId: "champ-01",
      fase: "FASE_GRUPOS",
      grupo: "Grupo B",
      rodada: 1,
      timeCasaId: "team-04",
      timeCasaNome: "Engenharia Mecânica FC",
      timeCasaSigla: "EMEC",
      timeVisitanteId: "team-06",
      timeVisitanteNome: "Arquitetura & Urbanismo",
      timeVisitanteSigla: "ARQ",
      placarCasa: 5,
      placarVisitante: 1,
      dataHora: "2026-12-10T20:30:00Z",
      localNome: "Ginásio Poliesportivo da UFCG",
      status: "FINALIZADA",
    },
    {
      id: "m-c1-gb-2",
      campeonatoId: "champ-01",
      fase: "FASE_GRUPOS",
      grupo: "Grupo B",
      rodada: 2,
      timeCasaId: "team-04",
      timeCasaNome: "Engenharia Mecânica FC",
      timeCasaSigla: "EMEC",
      timeVisitanteId: "team-ext-1",
      timeVisitanteNome: "Física & Matemática",
      timeVisitanteSigla: "FIS",
      placarCasa: 2,
      placarVisitante: 0,
      dataHora: "2026-12-12T21:15:00Z",
      localNome: "Ginásio Poliesportivo da UFCG",
      status: "FINALIZADA",
    },
    {
      id: "m-c1-gb-3",
      campeonatoId: "champ-01",
      fase: "FASE_GRUPOS",
      grupo: "Grupo B",
      rodada: 3,
      timeCasaId: "team-06",
      timeCasaNome: "Arquitetura & Urbanismo",
      timeCasaSigla: "ARQ",
      timeVisitanteId: "team-ext-1",
      timeVisitanteNome: "Física & Matemática",
      timeVisitanteSigla: "FIS",
      placarCasa: 1,
      placarVisitante: 2,
      dataHora: "2026-12-14T20:30:00Z",
      localNome: "Ginásio Poliesportivo da UFCG",
      status: "FINALIZADA",
    },
    // Fase Mata-Mata do Campeonato Híbrido (Semifinais + Final)
    {
      id: "m-c1-sf-1",
      campeonatoId: "champ-01",
      fase: "SEMIFINAL",
      ordemChave: 1,
      timeCasaId: "team-01",
      timeCasaNome: "Atlética Computação UFCG",
      timeCasaSigla: "ACOMP",
      timeVisitanteId: "team-ext-1",
      timeVisitanteNome: "Física & Matemática",
      timeVisitanteSigla: "FIS",
      placarCasa: 3,
      placarVisitante: 1,
      dataHora: "2027-01-18T19:30:00Z",
      localNome: "Ginásio Poliesportivo da UFCG",
      status: "FINALIZADA",
    },
    {
      id: "m-c1-sf-2",
      campeonatoId: "champ-01",
      fase: "SEMIFINAL",
      ordemChave: 2,
      timeCasaId: "team-04",
      timeCasaNome: "Engenharia Mecânica FC",
      timeCasaSigla: "EMEC",
      timeVisitanteId: "team-03",
      timeVisitanteNome: "Medicina UFCG Futsal",
      timeVisitanteSigla: "MED",
      placarCasa: 2,
      placarVisitante: 4,
      dataHora: "2027-01-18T21:00:00Z",
      localNome: "Ginásio Poliesportivo da UFCG",
      status: "FINALIZADA",
    },
    {
      id: "m-c1-fin-1",
      campeonatoId: "champ-01",
      fase: "FINAL",
      ordemChave: 1,
      timeCasaId: "team-01",
      timeCasaNome: "Atlética Computação UFCG",
      timeCasaSigla: "ACOMP",
      timeVisitanteId: "team-03",
      timeVisitanteNome: "Medicina UFCG Futsal",
      timeVisitanteSigla: "MED",
      dataHora: "2027-01-25T20:00:00Z",
      localNome: "Ginásio Poliesportivo da UFCG",
      status: "AGENDADA",
    },

    // =========================================================================
    // PARTIDAS DO CAMPEONATO 02 (PONTOS CORRIDOS)
    // =========================================================================
    {
      id: "m-c2-1",
      campeonatoId: "champ-02",
      fase: "PONTOS_CORRIDOS",
      rodada: 1,
      timeCasaId: "team-01",
      timeCasaNome: "Atlética Computação UFCG",
      timeCasaSigla: "ACOMP",
      timeVisitanteId: "team-04",
      timeVisitanteNome: "Engenharia Mecânica FC",
      timeVisitanteSigla: "EMEC",
      placarCasa: 4,
      placarVisitante: 1,
      dataHora: "2026-11-20T19:00:00Z",
      localNome: "Quadra Coberta CEEI",
      status: "FINALIZADA",
    },
    {
      id: "m-c2-2",
      campeonatoId: "champ-02",
      fase: "PONTOS_CORRIDOS",
      rodada: 1,
      timeCasaId: "team-03",
      timeCasaNome: "Medicina UFCG Futsal",
      timeCasaSigla: "MED",
      timeVisitanteId: "team-05",
      timeVisitanteNome: "Direito CCJS United",
      timeVisitanteSigla: "DIR",
      placarCasa: 2,
      placarVisitante: 2,
      dataHora: "2026-11-20T20:30:00Z",
      localNome: "Quadra Coberta CEEI",
      status: "FINALIZADA",
    },
    {
      id: "m-c2-3",
      campeonatoId: "champ-02",
      fase: "PONTOS_CORRIDOS",
      rodada: 2,
      timeCasaId: "team-01",
      timeCasaNome: "Atlética Computação UFCG",
      timeCasaSigla: "ACOMP",
      timeVisitanteId: "team-03",
      timeVisitanteNome: "Medicina UFCG Futsal",
      timeVisitanteSigla: "MED",
      placarCasa: 3,
      placarVisitante: 1,
      dataHora: "2026-11-25T19:00:00Z",
      localNome: "Quadra Coberta CEEI",
      status: "FINALIZADA",
    },
    {
      id: "m-c2-4",
      campeonatoId: "champ-02",
      fase: "PONTOS_CORRIDOS",
      rodada: 2,
      timeCasaId: "team-06",
      timeCasaNome: "Arquitetura & Urbanismo",
      timeCasaSigla: "ARQ",
      timeVisitanteId: "team-04",
      timeVisitanteNome: "Engenharia Mecânica FC",
      timeVisitanteSigla: "EMEC",
      placarCasa: 1,
      placarVisitante: 3,
      dataHora: "2026-11-25T20:30:00Z",
      localNome: "Quadra Coberta CEEI",
      status: "FINALIZADA",
    },
    {
      id: "m-c2-5",
      campeonatoId: "champ-02",
      fase: "PONTOS_CORRIDOS",
      rodada: 3,
      timeCasaId: "team-05",
      timeCasaNome: "Direito CCJS United",
      timeCasaSigla: "DIR",
      timeVisitanteId: "team-06",
      timeVisitanteNome: "Arquitetura & Urbanismo",
      timeVisitanteSigla: "ARQ",
      placarCasa: 4,
      placarVisitante: 2,
      dataHora: "2026-12-01T19:30:00Z",
      localNome: "Quadra Coberta CEEI",
      status: "FINALIZADA",
    },
    {
      id: "m-c2-6",
      campeonatoId: "champ-02",
      fase: "PONTOS_CORRIDOS",
      rodada: 3,
      timeCasaId: "team-01",
      timeCasaNome: "Atlética Computação UFCG",
      timeCasaSigla: "ACOMP",
      timeVisitanteId: "team-05",
      timeVisitanteNome: "Direito CCJS United",
      timeVisitanteSigla: "DIR",
      dataHora: "2026-12-12T19:30:00Z",
      localNome: "Quadra Coberta CEEI",
      status: "AGENDADA",
    },

    // =========================================================================
    // PARTIDAS DO CAMPEONATO 03 (MATA-MATA PURO: QUARTAS -> SEMIFINAL -> FINAL)
    // =========================================================================
    {
      id: "m-c3-qf-1",
      campeonatoId: "champ-03",
      fase: "QUARTAS",
      ordemChave: 1,
      timeCasaId: "team-01",
      timeCasaNome: "Atlética Computação UFCG",
      timeCasaSigla: "ACOMP",
      timeVisitanteId: "team-06",
      timeVisitanteNome: "Arquitetura & Urbanismo",
      timeVisitanteSigla: "ARQ",
      placarCasa: 5,
      placarVisitante: 2,
      dataHora: "2026-12-01T18:30:00Z",
      localNome: "Ginásio Poliesportivo da UFCG",
      status: "FINALIZADA",
    },
    {
      id: "m-c3-qf-2",
      campeonatoId: "champ-03",
      fase: "QUARTAS",
      ordemChave: 2,
      timeCasaId: "team-05",
      timeCasaNome: "Direito CCJS United",
      timeCasaSigla: "DIR",
      timeVisitanteId: "team-ext-2",
      timeVisitanteNome: "Administração UFCG",
      timeVisitanteSigla: "ADM",
      placarCasa: 2,
      placarVisitante: 3,
      dataHora: "2026-12-01T19:45:00Z",
      localNome: "Ginásio Poliesportivo da UFCG",
      status: "FINALIZADA",
    },
    {
      id: "m-c3-qf-3",
      campeonatoId: "champ-03",
      fase: "QUARTAS",
      ordemChave: 3,
      timeCasaId: "team-03",
      timeCasaNome: "Medicina UFCG Futsal",
      timeCasaSigla: "MED",
      timeVisitanteId: "team-ext-3",
      timeVisitanteNome: "Enfermagem UFCG",
      timeVisitanteSigla: "ENF",
      placarCasa: 4,
      placarVisitante: 1,
      dataHora: "2026-12-02T18:30:00Z",
      localNome: "Ginásio Poliesportivo da UFCG",
      status: "FINALIZADA",
    },
    {
      id: "m-c3-qf-4",
      campeonatoId: "champ-03",
      fase: "QUARTAS",
      ordemChave: 4,
      timeCasaId: "team-04",
      timeCasaNome: "Engenharia Mecânica FC",
      timeCasaSigla: "EMEC",
      timeVisitanteId: "team-ext-4",
      timeVisitanteNome: "Engenharia Civil",
      timeVisitanteSigla: "ECIV",
      placarCasa: 3,
      placarVisitante: 2,
      dataHora: "2026-12-02T19:45:00Z",
      localNome: "Ginásio Poliesportivo da UFCG",
      status: "FINALIZADA",
    },
    {
      id: "m-c3-sf-1",
      campeonatoId: "champ-03",
      fase: "SEMIFINAL",
      ordemChave: 1,
      timeCasaId: "team-01",
      timeCasaNome: "Atlética Computação UFCG",
      timeCasaSigla: "ACOMP",
      timeVisitanteId: "team-ext-2",
      timeVisitanteNome: "Administração UFCG",
      timeVisitanteSigla: "ADM",
      placarCasa: 4,
      placarVisitante: 3,
      dataHora: "2026-12-10T19:30:00Z",
      localNome: "Ginásio Poliesportivo da UFCG",
      status: "FINALIZADA",
    },
    {
      id: "m-c3-sf-2",
      campeonatoId: "champ-03",
      fase: "SEMIFINAL",
      ordemChave: 2,
      timeCasaId: "team-03",
      timeCasaNome: "Medicina UFCG Futsal",
      timeCasaSigla: "MED",
      timeVisitanteId: "team-04",
      timeVisitanteNome: "Engenharia Mecânica FC",
      timeVisitanteSigla: "EMEC",
      dataHora: "2026-12-10T21:00:00Z",
      localNome: "Ginásio Poliesportivo da UFCG",
      status: "AGENDADA",
    },
    {
      id: "m-c3-fin-1",
      campeonatoId: "champ-03",
      fase: "FINAL",
      ordemChave: 1,
      timeCasaId: "team-01",
      timeCasaNome: "Atlética Computação UFCG",
      timeCasaSigla: "ACOMP",
      timeVisitanteNome: "Vencedor Semifinal 2",
      timeVisitanteSigla: "TBD",
      dataHora: "2026-12-18T20:00:00Z",
      localNome: "Ginásio Poliesportivo da UFCG",
      status: "AGENDADA",
    },
  ],
};

const STORAGE_KEY = "@arena:mock_db_v1";

function readStore(): MockStore {
  const raw = localStorage.getItem(STORAGE_KEY);
  if (!raw) {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(DEFAULT_STORE));
    return structuredClone(DEFAULT_STORE);
  }
  try {
    const parsed = JSON.parse(raw) as Partial<MockStore>;
    return {
      users: parsed.users ?? structuredClone(DEFAULT_STORE.users),
      teams: parsed.teams ?? structuredClone(DEFAULT_STORE.teams),
      athletes: parsed.athletes ?? structuredClone(DEFAULT_STORE.athletes),
      staff: parsed.staff ?? structuredClone(DEFAULT_STORE.staff),
      championships: parsed.championships ?? structuredClone(DEFAULT_STORE.championships),
      registrations: parsed.registrations ?? structuredClone(DEFAULT_STORE.registrations),
      matches: parsed.matches ?? structuredClone(DEFAULT_STORE.matches),
    };
  } catch {
    return structuredClone(DEFAULT_STORE);
  }
}

function writeStore(store: MockStore): void {
  localStorage.setItem(STORAGE_KEY, JSON.stringify(store));
}

function buildStandingsFromMatches(matches: Partida[]): LinhaClassificacao[] {
  const leagueMatches = matches.filter(
    (m) => m.fase === "PONTOS_CORRIDOS" || m.fase === "FASE_GRUPOS",
  );

  const tableMap = new Map<string, LinhaClassificacao>();

  function ensureTeamRow(id: string | undefined, nome: string, sigla: string, grupo?: string): LinhaClassificacao {
    const key = `${grupo ?? "GERAL"}::${id ?? nome}`;
    let existing = tableMap.get(key);
    if (!existing) {
      existing = {
        timeId: id ?? key,
        timeNome: nome,
        timeSigla: sigla,
        grupo,
        partidasJogadas: 0,
        vitorias: 0,
        empates: 0,
        derrotas: 0,
        golsPro: 0,
        golsContra: 0,
        saldoGols: 0,
        pontos: 0,
      };
      tableMap.set(key, existing);
    }
    return existing;
  }

  for (const match of leagueMatches) {
    const home = ensureTeamRow(match.timeCasaId, match.timeCasaNome, match.timeCasaSigla, match.grupo);
    const away = ensureTeamRow(
      match.timeVisitanteId,
      match.timeVisitanteNome,
      match.timeVisitanteSigla,
      match.grupo,
    );

    if (
      match.status === "FINALIZADA" &&
      typeof match.placarCasa === "number" &&
      typeof match.placarVisitante === "number"
    ) {
      home.partidasJogadas += 1;
      away.partidasJogadas += 1;

      home.golsPro += match.placarCasa;
      home.golsContra += match.placarVisitante;
      home.saldoGols = home.golsPro - home.golsContra;

      away.golsPro += match.placarVisitante;
      away.golsContra += match.placarCasa;
      away.saldoGols = away.golsPro - away.golsContra;

      if (match.placarCasa > match.placarVisitante) {
        home.vitorias += 1;
        home.pontos += 3;
        away.derrotas += 1;
      } else if (match.placarCasa < match.placarVisitante) {
        away.vitorias += 1;
        away.pontos += 3;
        home.derrotas += 1;
      } else {
        home.empates += 1;
        away.empates += 1;
        home.pontos += 1;
        away.pontos += 1;
      }
    }
  }

  return Array.from(tableMap.values()).sort((a, b) => {
    if (b.pontos !== a.pontos) return b.pontos - a.pontos;
    if (b.vitorias !== a.vitorias) return b.vitorias - a.vitorias;
    if (b.saldoGols !== a.saldoGols) return b.saldoGols - a.saldoGols;
    return b.golsPro - a.golsPro;
  });
}

function getCurrentUserIdFromToken(): string {
  const token = localStorage.getItem("@arena:token") ?? "";
  // Formato do token mock: "mock-token::<userId>"
  const parts = token.split("::");
  return parts[1] || "usr-dirigente-01";
}

function toPublicUser(record: MockUserRecord): User {
  return {
    id: record.id,
    nome: record.nome,
    email: record.email,
    perfil: record.perfil,
    verified: record.verified,
  };
}

export const delay = (ms = 350) => new Promise((res) => setTimeout(res, ms));

export const mockDatabase = {
  async login(payload: LoginDTO): Promise<AuthResponse> {
    await delay();
    const store = readStore();
    const normalizedEmail = payload.email.trim().toLowerCase();
    const user = store.users.find((u) => u.email === normalizedEmail);

    if (!user || user.senha !== payload.senha) {
      throw new HttpError(401, "E-mail ou senha inválidos.");
    }

    if (!user.verified) {
      throw new HttpError(403, `Conta pendente de ativação. Use o código: ${user.verificationCode ?? "ARENA26"}`);
    }

    return {
      token: `mock-token::${user.id}`,
      user: toPublicUser(user),
    };
  },

  async register(
    payload: RegisterRequestDTO,
    initialTeam?: { nomeEquipe: string; modalidade?: Time["modalidade"] },
  ): Promise<{ message: string }> {
    await delay();
    const store = readStore();
    const normalizedEmail = payload.email.trim().toLowerCase();

    if (store.users.some((u) => u.email === normalizedEmail)) {
      throw new HttpError(409, "Já existe uma conta cadastrada com este e-mail.");
    }

    const code = "ARENA26";
    const newUserId = `usr-${Date.now()}`;

    store.users.push({
      id: newUserId,
      nome: payload.nome.trim(),
      email: normalizedEmail,
      senha: payload.senha,
      perfil: payload.perfil,
      verified: false,
      verificationCode: code,
    });

    // Se o dirigente informou uma equipe inicial na etapa 3, já cria vinculada a ele
    if (payload.perfil === "DIRIGENTE" && initialTeam?.nomeEquipe) {
      const siglaAuto =
        initialTeam.nomeEquipe
          .replace(/[^A-Za-z]/g, "")
          .slice(0, 4)
          .toUpperCase() || "TIME";

      store.teams.push({
        id: `team-${Date.now()}`,
        nome: initialTeam.nomeEquipe,
        sigla: siglaAuto,
        modalidade: initialTeam.modalidade ?? "FUTSAL",
        dirigenteId: newUserId,
        ativo: true,
        createdAt: new Date().toISOString(),
      });
    }

    writeStore(store);
    return {
      message: `Cadastro realizado! Código de verificação (Mock): ${code}`,
    };
  },

  async verifyAccount(payload: VerifyAccountDTO): Promise<AuthResponse> {
    await delay();
    const store = readStore();
    const normalizedEmail = payload.email.trim().toLowerCase();
    const user = store.users.find((u) => u.email === normalizedEmail);

    if (!user) {
      throw new HttpError(404, "Usuário não encontrado.");
    }

    const inputCode = payload.code.trim().toUpperCase();
    // Aceita o código gerado ou o código coringa "ARENA26" para agilizar testes
    if (inputCode !== user.verificationCode && inputCode !== "ARENA26") {
      throw new HttpError(400, "Código inválido. No modo mock, utilize ARENA26.");
    }

    user.verified = true;
    user.verificationCode = undefined;
    writeStore(store);

    return {
      token: `mock-token::${user.id}`,
      user: toPublicUser(user),
    };
  },

  async requestPasswordReset(payload: ResetPasswordRequestDTO): Promise<{ message: string }> {
    await delay();
    const store = readStore();
    const normalizedEmail = payload.email.trim().toLowerCase();
    const user = store.users.find((u) => u.email === normalizedEmail);

    if (!user) {
      throw new HttpError(404, "Nenhuma conta encontrada com este e-mail.");
    }

    user.resetCode = "RESET26";
    writeStore(store);

    return {
      message: "Código enviado! No modo mock, utilize o código: RESET26",
    };
  },

  async confirmPasswordReset(payload: ResetPasswordConfirmDTO): Promise<{ message: string }> {
    await delay();
    const store = readStore();
    const normalizedEmail = payload.email.trim().toLowerCase();
    const user = store.users.find((u) => u.email === normalizedEmail);

    if (!user) {
      throw new HttpError(404, "Usuário não encontrado.");
    }

    const inputCode = payload.code.trim().toUpperCase();
    if (inputCode !== user.resetCode && inputCode !== "RESET26") {
      throw new HttpError(400, "Código de recuperação inválido. Utilize RESET26.");
    }

    user.senha = payload.novaSenha;
    user.resetCode = undefined;
    writeStore(store);

    return { message: "Senha redefinida com sucesso." };
  },

  async getProfile(): Promise<User> {
    await delay(200);
    const store = readStore();
    const userId = getCurrentUserIdFromToken();
    const user = store.users.find((u) => u.id === userId);

    if (!user) {
      throw new HttpError(401, "Sessão expirada.");
    }

    return toPublicUser(user);
  },

  async listMyTeams(): Promise<Time[]> {
    await delay(250);
    const store = readStore();
    const userId = getCurrentUserIdFromToken();
    return store.teams.filter((t) => t.dirigenteId === userId);
  },

  async createTeam(payload: CreateTimeDTO): Promise<Time> {
    await delay(350);
    const store = readStore();
    const userId = getCurrentUserIdFromToken();

    const newTeam: Time = {
      id: `team-${Date.now()}`,
      nome: payload.nome,
      sigla: payload.sigla.toUpperCase(),
      modalidade: payload.modalidade,
      dirigenteId: userId,
      ativo: true,
      createdAt: new Date().toISOString(),
    };

    store.teams.push(newTeam);
    writeStore(store);
    return newTeam;
  },

  async deleteTeam(teamId: string): Promise<void> {
    await delay(300);
    const store = readStore();
    store.teams = store.teams.filter((t) => t.id !== teamId);
    store.athletes = store.athletes.filter((a) => a.timeId !== teamId);
    store.staff = store.staff.filter((s) => s.timeId !== teamId);
    store.registrations = store.registrations.filter((r) => r.timeId !== teamId);
    writeStore(store);
  },

  async listMyAthletes(): Promise<Atleta[]> {
    await delay(250);
    const store = readStore();
    const userId = getCurrentUserIdFromToken();
    const myTeamIds = new Set(store.teams.filter((t) => t.dirigenteId === userId).map((t) => t.id));
    return store.athletes.filter((a) => myTeamIds.has(a.timeId));
  },

  async createAthlete(payload: CreateAtletaDTO): Promise<Atleta> {
    await delay(350);
    const store = readStore();
    const team = store.teams.find((t) => t.id === payload.timeId);

    if (!team) {
      throw new HttpError(404, "Equipe selecionada não encontrada.");
    }

    const newAthlete: Atleta = {
      id: `ath-${Date.now()}`,
      timeId: payload.timeId,
      timeNome: team.nome,
      nome: payload.nome,
      apelido: payload.apelido,
      dataNascimento: payload.dataNascimento,
      posicaoPreferida: payload.posicaoPreferida,
      ativo: true,
      criadoEm: new Date().toISOString(),
    };

    store.athletes.push(newAthlete);
    writeStore(store);
    return newAthlete;
  },

  async listMyStaff(): Promise<MembroStaff[]> {
    await delay(250);
    const store = readStore();
    const userId = getCurrentUserIdFromToken();
    const myTeamIds = new Set(store.teams.filter((t) => t.dirigenteId === userId).map((t) => t.id));
    return store.staff.filter((s) => myTeamIds.has(s.timeId));
  },

  async createStaffMember(payload: CreateMembroStaffDTO): Promise<MembroStaff> {
    await delay(350);
    const store = readStore();
    const team = store.teams.find((t) => t.id === payload.timeId);

    if (!team) {
      throw new HttpError(404, "Equipe selecionada não encontrada.");
    }

    const newMember: MembroStaff = {
      id: `stf-${Date.now()}`,
      timeId: payload.timeId,
      timeNome: team.nome,
      nome: payload.nome,
      funcao: payload.funcao,
      ativo: true,
      criadoEm: new Date().toISOString(),
    };

    store.staff.push(newMember);
    writeStore(store);
    return newMember;
  },

  async listMyChampionships(): Promise<Campeonato[]> {
    await delay(250);
    const store = readStore();
    const userId = getCurrentUserIdFromToken();
    return store.championships.filter((c) => c.organizadorId === userId);
  },

  async getChampionshipById(championshipId: string): Promise<Campeonato> {
    await delay(200);
    const store = readStore();
    const found = store.championships.find((c) => c.id === championshipId);
    if (!found) {
      throw new HttpError(404, "Campeonato não encontrado.");
    }
    return found;
  },

  async createChampionship(payload: CreateCampeonatoDTO): Promise<Campeonato> {
    await delay(350);
    const store = readStore();
    const userId = getCurrentUserIdFromToken();
    const now = new Date().toISOString();

    const mappedVenues: Local[] = (payload.locais ?? []).map((loc, idx) => ({
      id: `ven-${Date.now()}-${idx}`,
      nome: loc.nome.trim(),
      endereco: loc.endereco?.trim() || undefined,
      tipo: loc.tipo,
      criadoEm: now,
    }));

    const newChampionship: Campeonato = {
      id: `champ-${Date.now()}`,
      nome: payload.nome.trim(),
      descricao: payload.descricao?.trim() || undefined,
      premiacao: payload.premiacao?.trim() || undefined,
      modalidade: payload.modalidade,
      formato: payload.formato,
      quantidadeGrupos: payload.formato === "GRUPOS_E_MATA_MATA" ? payload.quantidadeGrupos : undefined,
      maxTimes: payload.maxTimes,
      vagasOcupadas: 0,
      numeroMinimo: payload.numeroMinimo,
      numeroMaximo: payload.numeroMaximo,
      status: "INSCRICOES_ABERTAS",
      dataInicio: payload.dataInicio,
      dataFim: payload.dataFim,
      organizadorId: userId,
      ativo: true,
      versao: 0,
      criadoEm: now,
      atualizadoEm: now,
      locais: mappedVenues,
    };

    store.championships.push(newChampionship);
    writeStore(store);
    return newChampionship;
  },

  async updateChampionshipVenues(championshipId: string, locais: CreateLocalDTO[]): Promise<Campeonato> {
    await delay(300);
    const store = readStore();
    const championship = store.championships.find((c) => c.id === championshipId);
    if (!championship) {
      throw new HttpError(404, "Campeonato não encontrado.");
    }

    const now = new Date().toISOString();
    championship.locais = locais.map((loc, idx) => ({
      id: `ven-${Date.now()}-${idx}`,
      nome: loc.nome.trim(),
      endereco: loc.endereco?.trim() || undefined,
      tipo: loc.tipo,
      criadoEm: now,
    }));
    championship.atualizadoEm = now;
    championship.versao = (championship.versao ?? 0) + 1;

    writeStore(store);
    return championship;
  },

  async getTeamDetails(teamId: string): Promise<{
    team: Time;
    athletes: Atleta[];
    staff: MembroStaff[];
    managerName: string;
    registrations: InscricaoCampeonato[];
  }> {
    await delay(250);
    const store = readStore();
    const team = store.teams.find((t) => t.id === teamId);
    if (!team) {
      throw new HttpError(404, "Equipe não encontrada.");
    }
    const manager = store.users.find((u) => u.id === team.dirigenteId);
    return {
      team,
      athletes: store.athletes.filter((a) => a.timeId === teamId),
      staff: store.staff.filter((s) => s.timeId === teamId),
      managerName: manager?.nome ?? "Dirigente",
      registrations: store.registrations.filter((r) => r.timeId === teamId),
    };
  },

  async listOpenChampionshipsByModality(modalidade?: Time["modalidade"]): Promise<Campeonato[]> {
    await delay(250);
    const store = readStore();
    return store.championships.filter(
      (c) => c.ativo && c.status === "INSCRICOES_ABERTAS" && (!modalidade || c.modalidade === modalidade),
    );
  },

  async requestChampionshipRegistration(payload: CreateInscricaoDTO): Promise<InscricaoCampeonato> {
    await delay(350);
    const store = readStore();
    const userId = getCurrentUserIdFromToken();
    const user = store.users.find((u) => u.id === userId);
    const team = store.teams.find((t) => t.id === payload.timeId);
    const champ = store.championships.find((c) => c.id === payload.campeonatoId);

    if (!team) throw new HttpError(404, "Equipe não encontrada.");
    if (!champ) throw new HttpError(404, "Campeonato não encontrado.");
    if (team.modalidade !== champ.modalidade) {
      throw new HttpError(400, "A modalidade da equipe não corresponde à do campeonato.");
    }
    if (champ.vagasOcupadas >= champ.maxTimes) {
      throw new HttpError(400, "Este campeonato já atingiu o limite máximo de vagas.");
    }

    const existing = store.registrations.find(
      (r) =>
        r.campeonatoId === champ.id && r.timeId === team.id && (r.status === "PENDENTE" || r.status === "APROVADA"),
    );
    if (existing) {
      throw new HttpError(
        409,
        "Esta equipe já possui uma solicitação pendente ou inscrição aprovada neste campeonato.",
      );
    }

    const newRegistration: InscricaoCampeonato = {
      id: `reg-${Date.now()}`,
      campeonatoId: champ.id,
      campeonatoNome: champ.nome,
      campeonatoModalidade: champ.modalidade,
      timeId: team.id,
      timeNome: team.nome,
      timeSigla: team.sigla,
      dirigenteId: userId,
      dirigenteNome: user?.nome ?? "Dirigente",
      status: "PENDENTE",
      observacao: payload.observacao?.trim() || undefined,
      solicitadoEm: new Date().toISOString(),
    };

    store.registrations.push(newRegistration);
    writeStore(store);
    return newRegistration;
  },

  async listOrganizerRegistrations(): Promise<InscricaoCampeonato[]> {
    await delay(250);
    const store = readStore();
    const userId = getCurrentUserIdFromToken();
    const myChampIds = new Set(store.championships.filter((c) => c.organizadorId === userId).map((c) => c.id));
    return store.registrations.filter((r) => myChampIds.has(r.campeonatoId));
  },

  async getRegistrationById(registrationId: string): Promise<InscricaoCampeonato> {
    await delay(200);
    const store = readStore();
    const found = store.registrations.find((r) => r.id === registrationId);
    if (!found) throw new HttpError(404, "Solicitação de inscrição não encontrada.");
    return found;
  },

  async listChampionshipApprovedTeams(championshipId: string): Promise<InscricaoCampeonato[]> {
    await delay(200);
    const store = readStore();
    return store.registrations.filter((r) => r.campeonatoId === championshipId && r.status === "APROVADA");
  },

  async reviewRegistration(
    registrationId: string,
    decision: "APROVADA" | "REPROVADA",
    motivoRecusa?: string,
  ): Promise<InscricaoCampeonato> {
    await delay(350);
    const store = readStore();
    const reg = store.registrations.find((r) => r.id === registrationId);
    if (!reg) throw new HttpError(404, "Solicitação não encontrada.");
    if (reg.status !== "PENDENTE") {
      throw new HttpError(400, "Esta solicitação já foi avaliada anteriormente.");
    }

    const champ = store.championships.find((c) => c.id === reg.campeonatoId);
    if (decision === "APROVADA" && champ) {
      if (champ.vagasOcupadas >= champ.maxTimes) {
        throw new HttpError(400, "Não há mais vagas disponíveis neste campeonato.");
      }
      champ.vagasOcupadas += 1;
    }

    reg.status = decision;
    reg.motivoRecusa = decision === "REPROVADA" ? motivoRecusa?.trim() || undefined : undefined;
    reg.avaliadoEm = new Date().toISOString();

    writeStore(store);
    return reg;
  },

  async listManagerRegistrations(): Promise<InscricaoCampeonato[]> {
    await delay(250);
    const store = readStore();
    const userId = getCurrentUserIdFromToken();
    const myTeamIds = new Set(store.teams.filter((t) => t.dirigenteId === userId).map((t) => t.id));

    return store.registrations
      .filter((r) => r.dirigenteId === userId || myTeamIds.has(r.timeId))
      .sort((a, b) => new Date(b.solicitadoEm).getTime() - new Date(a.solicitadoEm).getTime());
  },

  async getChampionshipCompetition(championshipId: string): Promise<CompeticaoCampeonato> {
    await delay(250);
    const store = readStore();
    const matches = store.matches.filter((m) => m.campeonatoId === championshipId);
    const classificacao = buildStandingsFromMatches(matches);
    return {
      classificacao,
      partidas: matches,
    };
  },

  async listPublicActiveChampionships(): Promise<PublicChampionshipSummary[]> {
    await delay(250);
    const store = readStore();
    const activeChampionships = store.championships
      .filter((c) => c.ativo && (c.status === "EM_ANDAMENTO" || c.status === "INSCRICOES_ABERTAS"))
      .sort((a, b) => new Date(b.criadoEm!).getTime() - new Date(a.criadoEm!).getTime());

    return activeChampionships.map((championship) => {
      const matches = store.matches.filter((m) => m.campeonatoId === championship.id);
      const classificacao = buildStandingsFromMatches(matches);
      return {
        championship,
        competition: {
          classificacao,
          partidas: matches,
        },
      };
    });
  },
};
