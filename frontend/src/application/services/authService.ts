import type {
  AuthResponse,
  LoginDTO,
  OnboardingPreferences,
  RegisterRequestDTO,
  ResetPasswordConfirmDTO,
  ResetPasswordRequestDTO,
  User,
  VerifyAccountDTO,
} from '../../domain/auth.types';
import { apiClient } from '../../infrastructure/http/apiClient';
import { mockDatabase } from '../../infrastructure/mock/mockDatabase';

const USE_MOCK = import.meta.env.VITE_USE_MOCK !== "false";
const ONBOARDING_STORAGE_KEY = '@arena:pending_onboarding';

export const authService = {
  async login(payload: LoginDTO): Promise<AuthResponse> {
    if (USE_MOCK) return mockDatabase.login(payload);
    return apiClient.post<AuthResponse>('/auth/login', payload);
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

    return apiClient.post<{ message: string }>('/auth/register', payload);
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

  async verifyAccount(payload: VerifyAccountDTO): Promise<AuthResponse> {
    if (USE_MOCK) return mockDatabase.verifyAccount(payload);
    return apiClient.post<AuthResponse>('/auth/verify', payload);
  },

  async requestPasswordReset(payload: ResetPasswordRequestDTO): Promise<{ message: string }> {
    if (USE_MOCK) return mockDatabase.requestPasswordReset(payload);
    return apiClient.post<{ message: string }>('/auth/forgot-password', payload);
  },

  async confirmPasswordReset(payload: ResetPasswordConfirmDTO): Promise<{ message: string }> {
    if (USE_MOCK) return mockDatabase.confirmPasswordReset(payload);
    return apiClient.post<{ message: string }>('/auth/reset-password', payload);
  },

  async getProfile(): Promise<User> {
    if (USE_MOCK) return mockDatabase.getProfile();
    return apiClient.get<User>('/auth/me', { requiresAuth: true });
  },
};