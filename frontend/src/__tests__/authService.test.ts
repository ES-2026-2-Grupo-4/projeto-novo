import { describe, it, expect, vi, beforeEach, afterEach } from 'vitest';

// Mocka o apiClient para exercitar o caminho real (VITE_USE_MOCK="false"),
// isolando o service da camada HTTP.
const { post, get } = vi.hoisted(() => ({ post: vi.fn(), get: vi.fn() }));

vi.mock('../infrastructure/http/apiClient', () => ({
  apiClient: { post, get, put: vi.fn(), patch: vi.fn(), delete: vi.fn() },
  HttpError: class HttpError extends Error {},
}));

type AuthService = typeof import('../application/services/authService').authService;

const backendUser = {
  id: 'u1',
  nome: 'Vitor',
  email: 'vitor@ufcg.edu.br',
  perfil: 'ORGANIZADOR',
  verificado: true,
  criadoEm: '2026-01-01T00:00:00Z',
};

describe('authService (caminho real, sem mock)', () => {
  let authService: AuthService;

  beforeEach(async () => {
    vi.resetModules();
    vi.stubEnv('VITE_USE_MOCK', 'false');
    post.mockReset();
    get.mockReset();
    localStorage.clear();
    authService = (await import('../application/services/authService')).authService;
  });

  afterEach(() => {
    vi.unstubAllEnvs();
  });

  it('login mapeia accessToken->token e usuario->user (verificado->verified)', async () => {
    post.mockResolvedValue({ accessToken: 'jwt-123', usuario: backendUser });
    const res = await authService.login({ email: 'vitor@ufcg.edu.br', senha: 'x' } as never);
    expect(post).toHaveBeenCalledWith('/v1/auth/login', {
      email: 'vitor@ufcg.edu.br',
      senha: 'x',
    });
    expect(res.token).toBe('jwt-123');
    expect(res.user).toEqual({
      id: 'u1',
      nome: 'Vitor',
      email: 'vitor@ufcg.edu.br',
      perfil: 'ORGANIZADOR',
      verified: true,
      criadoEm: '2026-01-01T00:00:00Z',
    });
  });

  it('register chama /v1/auth/register e retorna mensagem padrão', async () => {
    post.mockResolvedValue({ accessToken: 't', usuario: backendUser });
    const res = await authService.register({ email: 'a@b.com' } as never);
    expect(post).toHaveBeenCalledWith('/v1/auth/register', { email: 'a@b.com' });
    expect(res.message).toMatch(/verifique o código/i);
  });

  it('register persiste as preferências de onboarding no localStorage', async () => {
    post.mockResolvedValue({ accessToken: 't', usuario: backendUser });
    await authService.register({ email: 'a@b.com' } as never, {
      equipeInicial: 'Time X',
    } as never);
    const raw = localStorage.getItem('@arena:pending_onboarding');
    expect(raw).toBeTruthy();
    expect(JSON.parse(raw as string)).toEqual({ equipeInicial: 'Time X' });
  });

  it('getPendingOnboarding retorna o objeto salvo e null se JSON inválido', async () => {
    localStorage.setItem('@arena:pending_onboarding', JSON.stringify({ equipeInicial: 'T' }));
    expect(authService.getPendingOnboarding()).toEqual({ equipeInicial: 'T' });

    localStorage.setItem('@arena:pending_onboarding', '{ quebrado');
    expect(authService.getPendingOnboarding()).toBeNull();

    localStorage.removeItem('@arena:pending_onboarding');
    expect(authService.getPendingOnboarding()).toBeNull();
  });

  it('verifyAccount normaliza email (trim+lowercase) e código (trim)', async () => {
    post.mockResolvedValue({ mensagem: 'ok', verificado: true });
    const res = await authService.verifyAccount({
      email: '  VITOR@UFCG.EDU.BR ',
      code: ' 123456 ',
    } as never);
    expect(post).toHaveBeenCalledWith('/v1/auth/verify', {
      email: 'vitor@ufcg.edu.br',
      codigoVerificacao: '123456',
    });
    expect(res.message).toBe('ok');
  });

  it('confirmPasswordReset codifica o token na URL e envia senha/confirmaSenha', async () => {
    post.mockResolvedValue({ mensagem: 'senha alterada' });
    const res = await authService.confirmPasswordReset({
      code: 'a b/c',
      novaSenha: 'Nova@123',
      confirmaNovaSenha: 'Nova@123',
    } as never);
    expect(post).toHaveBeenCalledWith('/v1/auth/reset-password/a%20b%2Fc', {
      senha: 'Nova@123',
      confirmaSenha: 'Nova@123',
    });
    expect(res.message).toBe('senha alterada');
  });

  it('getProfile busca /v1/auth/me com auth e mapeia o usuário', async () => {
    get.mockResolvedValue(backendUser);
    const user = await authService.getProfile();
    expect(get).toHaveBeenCalledWith('/v1/auth/me', { requiresAuth: true });
    expect(user.verified).toBe(true);
    expect(user.id).toBe('u1');
  });
});
