import { apiClient } from "../../infrastructure/http/apiClient";
import type {
  AuthResponse,
  LoginDTO,
  RegisterDTO,
  ResetPasswordConfirmDTO,
  ResetPasswordRequestDTO,
  User,
  VerifyAccountDTO,
} from "../../domain/auth.types";

const USE_MOCK = false; // Altere para true se quiser testar sem backend ativo

const delay = (ms: number) => new Promise((res) => setTimeout(res, ms));

export const authService = {
  async login(payload: LoginDTO): Promise<AuthResponse> {
    if (USE_MOCK) {
      await delay(600);
      return {
        token: "mock-jwt-token-2026",
        user: {
          id: "usr-01",
          name: "Atleta Universitário",
          email: payload.email,
          institution: "UFCG",
          verified: true,
        },
      };
    }
    return apiClient.post<AuthResponse>("/auth/login", payload);
  },

  async register(payload: RegisterDTO): Promise<{ message: string }> {
    if (USE_MOCK) {
      await delay(600);
      return { message: "Cadastro realizado. Verifique seu e-mail." };
    }
    return apiClient.post<{ message: string }>("/auth/register", payload);
  },

  async verifyAccount(payload: VerifyAccountDTO): Promise<AuthResponse> {
    if (USE_MOCK) {
      await delay(600);
      return {
        token: "mock-jwt-token-verified",
        user: {
          id: "usr-01",
          name: "Atleta Universitário",
          email: payload.email,
          institution: "UFCG",
          verified: true,
        },
      };
    }
    return apiClient.post<AuthResponse>("/auth/verify", payload);
  },

  async requestPasswordReset(payload: ResetPasswordRequestDTO): Promise<{ message: string }> {
    if (USE_MOCK) {
      await delay(500);
      return { message: "Código de recuperação enviado." };
    }
    return apiClient.post<{ message: string }>("/auth/forgot-password", payload);
  },

  async confirmPasswordReset(payload: ResetPasswordConfirmDTO): Promise<{ message: string }> {
    if (USE_MOCK) {
      await delay(600);
      return { message: "Senha alterada com sucesso." };
    }
    return apiClient.post<{ message: string }>("/auth/reset-password", payload);
  },

  async getProfile(): Promise<User> {
    if (USE_MOCK) {
      await delay(300);
      return {
        id: "usr-01",
        name: "Atleta Universitário",
        email: "atleta@estudante.edu.br",
        institution: "UFCG",
        verified: true,
      };
    }
    return apiClient.get<User>("/auth/me", { requiresAuth: true });
  },
};
