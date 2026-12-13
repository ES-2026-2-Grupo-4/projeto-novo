import { describe, it, expect, vi, beforeEach } from 'vitest';
import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import { MemoryRouter } from 'react-router';

const verifyAccount = vi.fn();
const navigateMock = vi.fn();

vi.mock('../application/services/authService', () => ({
  authService: { verifyAccount: (p: unknown) => verifyAccount(p) },
}));
vi.mock('react-router', async (importOriginal) => {
  const actual = await importOriginal<typeof import('react-router')>();
  return { ...actual, useNavigate: () => navigateMock };
});
vi.mock('../presentation/components/ui/ThemeToggle', () => ({
  ThemeToggle: () => <button>tema</button>,
}));

import { VerifyAccountPage } from '../presentation/pages/VerifyAccountPage';

function renderPage() {
  return render(
    <MemoryRouter initialEntries={['/verificar-conta?email=vitor@ufcg.edu.br']}>
      <VerifyAccountPage />
    </MemoryRouter>,
  );
}

describe('VerifyAccountPage', () => {
  beforeEach(() => {
    verifyAccount.mockReset();
    navigateMock.mockReset();
  });

  it('pré-preenche o email a partir da query string', () => {
    renderPage();
    expect(screen.getByDisplayValue('vitor@ufcg.edu.br')).toBeInTheDocument();
  });

  it('verifica a conta e redireciona para /login com mensagem', async () => {
    verifyAccount.mockResolvedValue({ message: 'ok' });
    renderPage();
    fireEvent.change(screen.getByPlaceholderText('000000'), {
      target: { value: ' 123456 ' },
    });
    fireEvent.click(
      screen.getByRole('button', { name: 'Confirmar e acessar sistema' }),
    );
    await waitFor(() =>
      expect(verifyAccount).toHaveBeenCalledWith({
        email: 'vitor@ufcg.edu.br',
        code: '123456',
      }),
    );
    expect(navigateMock).toHaveBeenCalledWith(
      '/login',
      expect.objectContaining({
        state: expect.objectContaining({ verifiedMessage: expect.any(String) }),
      }),
    );
  });

  it('mostra erro quando a verificação falha', async () => {
    verifyAccount.mockRejectedValue(new Error('Código inválido'));
    renderPage();
    fireEvent.change(screen.getByPlaceholderText('000000'), {
      target: { value: '000000' },
    });
    fireEvent.click(
      screen.getByRole('button', { name: 'Confirmar e acessar sistema' }),
    );
    expect(await screen.findByText('Código inválido')).toBeInTheDocument();
    expect(navigateMock).not.toHaveBeenCalled();
  });
});
