import { describe, it, expect, vi, beforeEach } from 'vitest';
import { render, screen, waitFor, fireEvent } from '@testing-library/react';

const svc = vi.hoisted(() => ({
  getProfile: vi.fn(),
  login: vi.fn(),
  verifyAccount: vi.fn(),
}));

vi.mock('../application/services/authService', () => ({ authService: svc }));

import { AuthProvider, useAuth } from '../application/contexts/AuthContext';

function Consumer() {
  const { isAuthenticated, isLoading, user, signIn, signOut } = useAuth();
  return (
    <div>
      <span data-testid="status">
        {isLoading ? 'loading' : isAuthenticated ? 'in' : 'out'}
      </span>
      <span data-testid="user">{user?.nome ?? ''}</span>
      <button onClick={() => signIn({ email: 'a@b.com', senha: 'x' } as never)}>
        entrar
      </button>
      <button onClick={() => signOut()}>sair</button>
    </div>
  );
}

function renderProvider() {
  return render(
    <AuthProvider>
      <Consumer />
    </AuthProvider>,
  );
}

describe('AuthContext', () => {
  beforeEach(() => {
    localStorage.clear();
    svc.getProfile.mockReset();
    svc.login.mockReset();
    svc.verifyAccount.mockReset();
  });

  it('sem token, termina o loading como não autenticado', async () => {
    renderProvider();
    await waitFor(() =>
      expect(screen.getByTestId('status').textContent).toBe('out'),
    );
    expect(svc.getProfile).not.toHaveBeenCalled();
  });

  it('com token salvo, restaura a sessão via getProfile', async () => {
    localStorage.setItem('@arena:token', 'tok');
    svc.getProfile.mockResolvedValue({ id: 'u1', nome: 'Vitor' });
    renderProvider();
    await waitFor(() =>
      expect(screen.getByTestId('status').textContent).toBe('in'),
    );
    expect(screen.getByTestId('user').textContent).toBe('Vitor');
  });

  it('getProfile falhando remove o token e mantém deslogado', async () => {
    localStorage.setItem('@arena:token', 'tok');
    svc.getProfile.mockRejectedValue(new Error('401'));
    renderProvider();
    await waitFor(() =>
      expect(screen.getByTestId('status').textContent).toBe('out'),
    );
    expect(localStorage.getItem('@arena:token')).toBeNull();
  });

  it('signIn guarda o token e autentica o usuário', async () => {
    svc.getProfile.mockResolvedValue(null);
    svc.login.mockResolvedValue({ token: 'jwt', user: { id: 'u1', nome: 'Vitor' } });
    renderProvider();
    await waitFor(() =>
      expect(screen.getByTestId('status').textContent).toBe('out'),
    );
    fireEvent.click(screen.getByRole('button', { name: 'entrar' }));
    await waitFor(() =>
      expect(screen.getByTestId('status').textContent).toBe('in'),
    );
    expect(localStorage.getItem('@arena:token')).toBe('jwt');
    expect(screen.getByTestId('user').textContent).toBe('Vitor');
  });

  it('signOut limpa token e usuário', async () => {
    svc.login.mockResolvedValue({ token: 'jwt', user: { id: 'u1', nome: 'Vitor' } });
    renderProvider();
    fireEvent.click(screen.getByRole('button', { name: 'entrar' }));
    await waitFor(() =>
      expect(screen.getByTestId('status').textContent).toBe('in'),
    );
    fireEvent.click(screen.getByRole('button', { name: 'sair' }));
    expect(screen.getByTestId('status').textContent).toBe('out');
    expect(localStorage.getItem('@arena:token')).toBeNull();
  });

  it('useAuth fora do AuthProvider lança erro', () => {
    const spy = vi.spyOn(console, 'error').mockImplementation(() => {});
    expect(() => render(<Consumer />)).toThrow(/AuthProvider/);
    spy.mockRestore();
  });
});
