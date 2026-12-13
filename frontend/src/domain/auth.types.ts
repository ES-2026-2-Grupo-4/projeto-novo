export type UserRole = 'ORGANIZADOR' | 'DIRIGENTE' | 'ARBITRO' | 'ESPECTADOR';

export type SportModality =
  | 'FUTSAL'
  | 'FUTEBOL_CAMPO'
  | 'VOLEI'
  | 'BASQUETE'
  | 'HANDEBOL'
  | 'TENIS_MESA'
  | 'XADREZ'
  | 'E_SPORTS';

export interface User {
  id: string;
  nome: string;
  email: string;
  perfil: UserRole;
  verified?: boolean;
  criadoEm?: string;
}

export interface AuthResponse {
  token: string;
  user: User;
}

export interface LoginDTO {
  email: string;
  senha: string;
}

/**
 * Contrato exato esperado pelo RegisterRequestDTO.java do Spring Boot
 */
export interface RegisterRequestDTO {
  nome: string;
  email: string;
  senha: string;
  confirmaSenha: string;
  perfil: UserRole;
  aceiteTermos: boolean;
}

/**
 * Dados complementares da Etapa 3 do onboarding (modalidades e time inicial opcional)
 */
export interface OnboardingPreferences {
  modalidades: SportModality[];
  equipeInicial?: {
    nomeEquipe: string;
    cidade: string;
    estado: string;
    bairro: string;
    localMandoJogos: string;
  };
}

export interface VerifyAccountDTO {
  email: string;
  code: string;
}

export interface ResetPasswordRequestDTO {
  email: string;
}

export interface ResetPasswordConfirmDTO {
  email: string;
  code: string;
  novaSenha: string;
  confirmaNovaSenha: string;
}