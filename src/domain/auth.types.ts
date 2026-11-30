export interface User {
  id: string;
  name: string;
  email: string;
  institution?: string;
  verified: boolean;
}

export interface AuthResponse {
  token: string;
  user: User;
}

export interface LoginDTO {
  email: string;
  password: string;
}

export interface RegisterDTO {
  name: string;
  email: string;
  institution: string;
  password: string;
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
  newPassword: string;
}
