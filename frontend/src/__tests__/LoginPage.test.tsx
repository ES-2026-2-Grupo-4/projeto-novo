import { describe, it, expect, vi, beforeEach } from 'vitest';
import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import { MemoryRouter } from 'react-router';

const signIn = vi.fn();
const navigateMock = vi.fn();
const locationState: { current: unknown } = { current: null };

vi.mock('../application/contexts/AuthContext', () => ({
  useAuth: () => ({ signIn }),
}));
vi.mock('react-router', async (importOriginal) => {
  const actual = await importOriginal<typeof import('react-router')>();
  return {
    ...actual,
    useNavigate: () => navigateMock,
    useLocation: () => ({ state: locationState.current }),
  };
});
vi.mock('../presentation/components/ui/ThemeToggle', () => ({
  ThemeToggle: () => <button>tema</button>,
}));

import { LoginPage } from '../presentation/pages/LoginPage';

function renderLogin() {
  return render(
    <MemoryRouter>
      <LoginPage />
    </MemoryRouter>,
  );
}

describe('LoginPage', () => {
  beforeEach(() => {
    signIn.mockReset();
    navigateMock.mockReset();
    locationState.current = null;
  });

  it('faz login normalizando o email e navega para /dashboard', async () => {
    signIn.mockResolvedValue(undefined);
    renderLogin();
    fireEvent.change(screen.getByPlaceholderText('nome@estudante.edu.br'), {
      target: { value: '  VITOR@UFCG.EDU.BR ' },
    });
    fireEvent.change(screen.getByPlaceholderText('Digite sua senha'), {
      target: { value: 'Senha@123' },
    });
    fireEvent.click(screen.getByRole('button', { name: 'Entrar' }));
    await waitFor(() =>
      expect(signIn).toHaveBeenCalledWith({
        email: 'vitor@ufcg.edu.br',
        senha: 'Senha@123',
      }),
    );
    expect(navigateMock).toHaveBeenCalledWith('/dashboard');
  });

  it('mostra mensagem de erro quando o login falha', async () => {
    signIn.mockRejectedValue(new Error('Credenciais inválidas'));
    renderLogin();
    fireEvent.change(screen.getByPlaceholderText('nome@estudante.edu.br'), {
      target: { value: 'a@b.com' },
    });
    fireEvent.change(screen.getByPlaceholderText('Digite sua senha'), {
      target: { value: 'x' },
    });
    fireEvent.click(screen.getByRole('button', { name: 'Entrar' }));
    expect(await screen.findByText('Credenciais inválidas')).toBeInTheDocument();
    expect(navigateMock).not.toHaveBeenCalled();
  });

  it('exibe a mensagem de verificação vinda do location.state', () => {
    locationState.current = { verifiedMessage: 'Conta verificada!' };
    renderLogin();
    expect(screen.getByText('Conta verificada!')).toBeInTheDocument();
  });
});
