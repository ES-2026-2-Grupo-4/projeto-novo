import { describe, it, expect, vi, beforeEach } from 'vitest';
import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import { MemoryRouter } from 'react-router';

const requestPasswordReset = vi.fn();
const confirmPasswordReset = vi.fn();
const navigateMock = vi.fn();

vi.mock('../application/services/authService', () => ({
  authService: {
    requestPasswordReset: (p: unknown) => requestPasswordReset(p),
    confirmPasswordReset: (p: unknown) => confirmPasswordReset(p),
  },
}));
vi.mock('react-router', async (importOriginal) => {
  const actual = await importOriginal<typeof import('react-router')>();
  return { ...actual, useNavigate: () => navigateMock };
});
vi.mock('../presentation/components/ui/ThemeToggle', () => ({
  ThemeToggle: () => <button>tema</button>,
}));

import { ForgotPasswordPage } from '../presentation/pages/ForgotPasswordPage';

function renderPage() {
  return render(
    <MemoryRouter>
      <ForgotPasswordPage />
    </MemoryRouter>,
  );
}

async function goToConfirmStep() {
  requestPasswordReset.mockResolvedValue({ message: 'Código enviado' });
  fireEvent.change(screen.getByPlaceholderText('nome@estudante.edu.br'), {
    target: { value: 'vitor@ufcg.edu.br' },
  });
  fireEvent.click(
    screen.getByRole('button', { name: 'Enviar código de recuperação' }),
  );
  await screen.findByText('Etapa 02 de 02');
}

describe('ForgotPasswordPage', () => {
  beforeEach(() => {
    requestPasswordReset.mockReset();
    confirmPasswordReset.mockReset();
    navigateMock.mockReset();
  });

  it('etapa 1: solicita o código e avança para a etapa 2', async () => {
    renderPage();
    expect(screen.getByText('Etapa 01 de 02')).toBeInTheDocument();
    await goToConfirmStep();
    expect(requestPasswordReset).toHaveBeenCalledWith({
      email: 'vitor@ufcg.edu.br',
    });
    expect(screen.getByText('Código enviado')).toBeInTheDocument();
  });

  it('etapa 2: bloqueia senha curta', async () => {
    renderPage();
    await goToConfirmStep();
    fireEvent.change(screen.getByPlaceholderText('Código de verificação'), {
      target: { value: 'ABC123' },
    });
    fireEvent.change(screen.getByPlaceholderText('Mínimo 8 caracteres'), {
      target: { value: 'a1' },
    });
    fireEvent.change(screen.getByPlaceholderText('Repita a nova senha'), {
      target: { value: 'a1' },
    });
    fireEvent.click(screen.getByRole('button', { name: 'Salvar nova senha' }));
    expect(
      await screen.findByText('A senha deve ter entre 8 e 72 caracteres.'),
    ).toBeInTheDocument();
    expect(confirmPasswordReset).not.toHaveBeenCalled();
  });

  it('etapa 2: bloqueia senhas que não conferem', async () => {
    renderPage();
    await goToConfirmStep();
    fireEvent.change(screen.getByPlaceholderText('Código de verificação'), {
      target: { value: 'ABC123' },
    });
    fireEvent.change(screen.getByPlaceholderText('Mínimo 8 caracteres'), {
      target: { value: 'Senha@123' },
    });
    fireEvent.change(screen.getByPlaceholderText('Repita a nova senha'), {
      target: { value: 'Outra@123' },
    });
    fireEvent.click(screen.getByRole('button', { name: 'Salvar nova senha' }));
    expect(await screen.findByText('As senhas não conferem.')).toBeInTheDocument();
  });

  it('etapa 2: redefine a senha e navega para /login', async () => {
    confirmPasswordReset.mockResolvedValue({ message: 'ok' });
    renderPage();
    await goToConfirmStep();
    fireEvent.change(screen.getByPlaceholderText('Código de verificação'), {
      target: { value: 'ABC123' },
    });
    fireEvent.change(screen.getByPlaceholderText('Mínimo 8 caracteres'), {
      target: { value: 'Senha@123' },
    });
    fireEvent.change(screen.getByPlaceholderText('Repita a nova senha'), {
      target: { value: 'Senha@123' },
    });
    fireEvent.click(screen.getByRole('button', { name: 'Salvar nova senha' }));
    await waitFor(() =>
      expect(confirmPasswordReset).toHaveBeenCalledWith({
        email: 'vitor@ufcg.edu.br',
        code: 'ABC123',
        novaSenha: 'Senha@123',
        confirmaNovaSenha: 'Senha@123',
      }),
    );
    expect(navigateMock).toHaveBeenCalledWith('/login');
  });
});
