import type {
  AuthResponse,
  LoginDTO,
  OnboardingPreferences,
  RegisterRequestDTO,
  ResetPasswordConfirmDTO,
  ResetPasswordRequestDTO,
  User,
  UserRole,
  VerifyAccountDTO,
} from '../../domain/auth.types';
import { apiClient } from '../../infrastructure/http/apiClient';
import { mockDatabase } from '../../infrastructure/mock/mockDatabase';

const USE_MOCK = import.meta.env.VITE_USE_MOCK !== "false";
const ONBOARDING_STORAGE_KEY = '@arena:pending_onboarding';

interface BackendUserDTO {
  id: string;
  nome: string;
  email: string;
  perfil: UserRole;
  verificado: boolean;
  criadoEm?: string;
}

interface BackendAuthResponseDTO {
  accessToken: string;
  usuario: BackendUserDTO;
}

function mapBackendUser(dto: BackendUserDTO): User {
  return {
    id: dto.id,
    nome: dto.nome,
    email: dto.email,
    perfil: dto.perfil,
    verified: dto.verificado,
    criadoEm: dto.criadoEm,
  };
}

function mapBackendAuth(dto: BackendAuthResponseDTO): AuthResponse {
  return {
    token: dto.accessToken,
    user: mapBackendUser(dto.usuario),
  };
}

export const authService = {
  async login(payload: LoginDTO): Promise<AuthResponse> {
    if (USE_MOCK) return mockDatabase.login(payload);
    const res = await apiClient.post<BackendAuthResponseDTO>('/v1/auth/login', payload);
    return mapBackendAuth(res);
  },

  async register(
    payload: RegisterRequestDTO,
    preferences?: OnboardingPreferences
  ): Promise<{ message: string }> {
    if (preferences) {
      localStorage.setItem(ONBOARDING_STORAGE_KEY, JSON.stringify(preferences));
    }

    if (USE_MOCK) {
      return mockDatabase.register(payload, preferences?.equipeInicial);
    }

    await apiClient.post<BackendAuthResponseDTO>('/v1/auth/register', payload);
    return { message: 'Cadastro realizado! Verifique o código enviado para seu e-mail.' };
  },

  getPendingOnboarding(): OnboardingPreferences | null {
    const raw = localStorage.getItem(ONBOARDING_STORAGE_KEY);
    if (!raw) return null;
    try {
      return JSON.parse(raw) as OnboardingPreferences;
    } catch {
      return null;
    }
  },

  async verifyAccount(payload: VerifyAccountDTO): Promise<{ message: string }> {
    if (USE_MOCK) {
      await mockDatabase.verifyAccount(payload);
      return { message: 'Conta verificada com sucesso.' };
    }

    const res = await apiClient.post<{ mensagem: string; verificado: boolean }>('/v1/auth/verify', {
      email: payload.email.trim().toLowerCase(),
      codigoVerificacao: payload.code.trim(),
    });
    return { message: res.mensagem };
  },

  async requestPasswordReset(payload: ResetPasswordRequestDTO): Promise<{ message: string }> {
    if (USE_MOCK) return mockDatabase.requestPasswordReset(payload);
    const res = await apiClient.post<{ mensagem: string }>('/v1/auth/forgot-password', payload);
    return { message: res.mensagem };
  },

  async confirmPasswordReset(payload: ResetPasswordConfirmDTO): Promise<{ message: string }> {
    if (USE_MOCK) return mockDatabase.confirmPasswordReset(payload);
    const token = encodeURIComponent(payload.code.trim());
    const res = await apiClient.post<{ mensagem: string }>(`/v1/auth/reset-password/${token}`, {
      senha: payload.novaSenha,
      confirmaSenha: payload.confirmaNovaSenha,
    });
    return { message: res.mensagem };
  },

  async getProfile(): Promise<User> {
    if (USE_MOCK) return mockDatabase.getProfile();
    const res = await apiClient.get<BackendUserDTO>('/v1/auth/me', { requiresAuth: true });
    return mapBackendUser(res);
  },
};