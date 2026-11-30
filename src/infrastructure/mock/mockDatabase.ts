import type {
  AuthResponse,
  LoginDTO,
  RegisterRequestDTO,
  ResetPasswordConfirmDTO,
  ResetPasswordRequestDTO,
  User,
  VerifyAccountDTO,
} from '../../domain/auth.types';
import type {
  Atleta,
  CreateAtletaDTO,
  CreateMembroStaffDTO,
  CreateTimeDTO,
  MembroStaff,
  Time,
} from '../../domain/sports.types';
import { HttpError } from '../http/apiClient';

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
}

const STORAGE_KEY = '@arena:mock_db_v1';

const DEFAULT_STORE: MockStore = {
  users: [
    {
      id: 'usr-dirigente-01',
      nome: 'Carlos Dirigente',
      email: 'dirigente@arena.edu.br',
      senha: 'Password123',
      perfil: 'DIRIGENTE',
      verified: true,
    },
    {
      id: 'usr-organizador-01',
      nome: 'Mariana Organizadora',
      email: 'organizador@arena.edu.br',
      senha: 'Password123',
      perfil: 'ORGANIZADOR',
      verified: true,
    },
  ],
  teams: [
    {
      id: 'team-01',
      nome: 'Atlética Computação UFCG',
      sigla: 'ACOMP',
      modalidade: 'FUTSAL',
      dirigenteId: 'usr-dirigente-01',
      ativo: true,
      createdAt: '2026-10-12T10:00:00Z',
    },
    {
      id: 'team-02',
      nome: 'Engenharia Elétrica Vôlei',
      sigla: 'EEV',
      modalidade: 'VOLEI',
      dirigenteId: 'usr-dirigente-01',
      ativo: true,
      createdAt: '2026-10-18T14:30:00Z',
    },
  ],
  athletes: [
    {
      id: 'ath-01',
      timeId: 'team-01',
      timeNome: 'Atlética Computação UFCG',
      nome: 'Lucas Andrade Silva',
      apelido: 'Lukinha',
      dataNascimento: '2003-04-15',
      posicaoPreferida: 'ALA',
      ativo: true,
      criadoEm: '2026-10-14T09:00:00Z',
    },
  ],
  staff: [
    {
      id: 'stf-01',
      timeId: 'team-01',
      timeNome: 'Atlética Computação UFCG',
      nome: 'Prof. Henrique Nogueira',
      funcao: 'TECNICO',
      ativo: true,
      criadoEm: '2026-10-13T11:00:00Z',
    },
  ],
};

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
    };
  } catch {
    return structuredClone(DEFAULT_STORE);
  }
}

function writeStore(store: MockStore): void {
  localStorage.setItem(STORAGE_KEY, JSON.stringify(store));
}

function getCurrentUserIdFromToken(): string {
  const token = localStorage.getItem('@arena:token') ?? '';
  // Formato do token mock: "mock-token::<userId>"
  const parts = token.split('::');
  return parts[1] || 'usr-dirigente-01';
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
      throw new HttpError(401, 'E-mail ou senha inválidos.');
    }

    if (!user.verified) {
      throw new HttpError(
        403,
        `Conta pendente de ativação. Use o código: ${user.verificationCode ?? 'ARENA26'}`
      );
    }

    return {
      token: `mock-token::${user.id}`,
      user: toPublicUser(user),
    };
  },

  async register(
    payload: RegisterRequestDTO,
    initialTeam?: { nomeEquipe: string; modalidade?: Time['modalidade'] }
  ): Promise<{ message: string }> {
    await delay();
    const store = readStore();
    const normalizedEmail = payload.email.trim().toLowerCase();

    if (store.users.some((u) => u.email === normalizedEmail)) {
      throw new HttpError(409, 'Já existe uma conta cadastrada com este e-mail.');
    }

    const code = 'ARENA26';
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
    if (payload.perfil === 'DIRIGENTE' && initialTeam?.nomeEquipe) {
      const siglaAuto = initialTeam.nomeEquipe
        .replace(/[^A-Za-z]/g, '')
        .slice(0, 4)
        .toUpperCase() || 'TIME';

      store.teams.push({
        id: `team-${Date.now()}`,
        nome: initialTeam.nomeEquipe,
        sigla: siglaAuto,
        modalidade: initialTeam.modalidade ?? 'FUTSAL',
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
      throw new HttpError(404, 'Usuário não encontrado.');
    }

    const inputCode = payload.code.trim().toUpperCase();
    // Aceita o código gerado ou o código coringa "ARENA26" para agilizar testes
    if (inputCode !== user.verificationCode && inputCode !== 'ARENA26') {
      throw new HttpError(400, 'Código inválido. No modo mock, utilize ARENA26.');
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
      throw new HttpError(404, 'Nenhuma conta encontrada com este e-mail.');
    }

    user.resetCode = 'RESET26';
    writeStore(store);

    return {
      message: 'Código enviado! No modo mock, utilize o código: RESET26',
    };
  },

  async confirmPasswordReset(payload: ResetPasswordConfirmDTO): Promise<{ message: string }> {
    await delay();
    const store = readStore();
    const normalizedEmail = payload.email.trim().toLowerCase();
    const user = store.users.find((u) => u.email === normalizedEmail);

    if (!user) {
      throw new HttpError(404, 'Usuário não encontrado.');
    }

    const inputCode = payload.code.trim().toUpperCase();
    if (inputCode !== user.resetCode && inputCode !== 'RESET26') {
      throw new HttpError(400, 'Código de recuperação inválido. Utilize RESET26.');
    }

    user.senha = payload.novaSenha;
    user.resetCode = undefined;
    writeStore(store);

    return { message: 'Senha redefinida com sucesso.' };
  },

  async getProfile(): Promise<User> {
    await delay(200);
    const store = readStore();
    const userId = getCurrentUserIdFromToken();
    const user = store.users.find((u) => u.id === userId);

    if (!user) {
      throw new HttpError(401, 'Sessão expirada.');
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
    writeStore(store);
  },

  async listMyAthletes(): Promise<Atleta[]> {
    await delay(250);
    const store = readStore();
    const userId = getCurrentUserIdFromToken();
    const myTeamIds = new Set(
      store.teams.filter((t) => t.dirigenteId === userId).map((t) => t.id)
    );
    return store.athletes.filter((a) => myTeamIds.has(a.timeId));
  },

  async createAthlete(payload: CreateAtletaDTO): Promise<Atleta> {
    await delay(350);
    const store = readStore();
    const team = store.teams.find((t) => t.id === payload.timeId);

    if (!team) {
      throw new HttpError(404, 'Equipe selecionada não encontrada.');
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
    const myTeamIds = new Set(
      store.teams.filter((t) => t.dirigenteId === userId).map((t) => t.id)
    );
    return store.staff.filter((s) => myTeamIds.has(s.timeId));
  },

  async createStaffMember(payload: CreateMembroStaffDTO): Promise<MembroStaff> {
    await delay(350);
    const store = readStore();
    const team = store.teams.find((t) => t.id === payload.timeId);

    if (!team) {
      throw new HttpError(404, 'Equipe selecionada não encontrada.');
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
};