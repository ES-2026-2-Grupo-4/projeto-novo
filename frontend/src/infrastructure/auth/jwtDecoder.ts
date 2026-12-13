import type { UserRole } from '../../domain/auth.types';

const VALID_ROLES: readonly UserRole[] = [
  'ORGANIZADOR',
  'DIRIGENTE',
  'ARBITRO',
  'ESPECTADOR',
];

export interface JwtPayload {
  sub?: string;
  email?: string;
  role?: UserRole;
  exp?: number;
  iat?: number;
}

export function decodeJwtPayload(token: string): JwtPayload | null {
  try {
    const parts = token.split('.');
    if (parts.length !== 3) return null;

    // Converte Base64URL para Base64 padrão e decodifica UTF-8 corretamente
    const base64 = parts[1].replace(/-/g, '+').replace(/_/g, '/');
    const padded = base64.padEnd(base64.length + ((4 - (base64.length % 4)) % 4), '=');
    const binary = atob(padded);
    const bytes = Uint8Array.from(binary, (char) => char.charCodeAt(0));
    const json = new TextDecoder().decode(bytes);

    return JSON.parse(json) as JwtPayload;
  } catch {
    return null;
  }
}

export function extractRoleFromJwt(token: string): UserRole | null {
  const payload = decodeJwtPayload(token);
  if (!payload?.role) return null;

  return VALID_ROLES.includes(payload.role) ? payload.role : null;
}

export function isJwtExpired(token: string): boolean {
  const payload = decodeJwtPayload(token);
  if (!payload?.exp) return false;

  const nowInSeconds = Math.floor(Date.now() / 1000);
  return payload.exp <= nowInSeconds;
}