import type {
  AuthResponse,
  LoginDTO,
  RegisterRequestDTO,
  ResetPasswordConfirmDTO,
  ResetPasswordRequestDTO,
  User,
  VerifyAccountDTO,
} from "../../../domain/auth.types";
import type { Time } from "../../../domain/sports.types";
import { HttpError } from "../../http/apiClient";
import { delay, getCurrentUserIdFromToken, readStore, writeStore } from "../mockStorage";
import type { MockUserRecord } from "../mockTypes";

function toPublicUser(record: MockUserRecord): User {
  return {
    id: record.id,
    nome: record.nome,
    email: record.email,
    perfil: record.perfil,
    verified: record.verified,
  };
}

export const authMockRepository = {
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
};