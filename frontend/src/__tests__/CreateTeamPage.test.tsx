import { describe, it, expect, vi, beforeEach } from 'vitest';
import { render, screen, fireEvent, waitFor } from '@testing-library/react';

const createTeam = vi.fn();
const navigateMock = vi.fn();

vi.mock('../application/services/managerService', () => ({
  managerService: { createTeam: (p: unknown) => createTeam(p) },
}));
vi.mock('react-router', async (importOriginal) => {
  const actual = await importOriginal<typeof import('react-router')>();
  return { ...actual, useNavigate: () => navigateMock };
});
vi.mock('../presentation/components/dashboard/SingleStepFormShell', () => ({
  SingleStepFormShell: ({ children }: { children: React.ReactNode }) => <div>{children}</div>,
}));

import { CreateTeamPage } from '../presentation/pages/CreateTeamPage';

describe('CreateTeamPage', () => {
  beforeEach(() => {
    createTeam.mockReset();
    navigateMock.mockReset();
  });

  function fillIdentity() {
    fireEvent.change(screen.getByPlaceholderText('Ex: Atlética Computação UFCG'), {
      target: { value: 'Atlética Computação' },
    });
    fireEvent.change(screen.getByPlaceholderText('ACOMP'), {
      target: { value: 'acx' },
    });
  }

  it('cria a equipe com sigla em maiúsculas e navega ao dashboard', async () => {
    createTeam.mockResolvedValue({});
    render(<CreateTeamPage />);
    fillIdentity();
    fireEvent.click(screen.getByText('Futebol de Campo'));
    fireEvent.click(screen.getByRole('button', { name: 'Salvar Equipe' }));
    await waitFor(() =>
      expect(createTeam).toHaveBeenCalledWith({
        nome: 'Atlética Computação',
        sigla: 'ACX',
        modalidade: 'FUTEBOL',
      }),
    );
    expect(navigateMock).toHaveBeenCalledWith('/dashboard');
  });

  it('exige a modalidade antes de salvar', () => {
    render(<CreateTeamPage />);
    fillIdentity();
    fireEvent.click(screen.getByRole('button', { name: 'Salvar Equipe' }));
    expect(
      screen.getByText('Selecione a modalidade esportiva da equipe.'),
    ).toBeInTheDocument();
    expect(createTeam).not.toHaveBeenCalled();
  });

  it('o botão Cancelar volta ao dashboard', () => {
    render(<CreateTeamPage />);
    fireEvent.click(screen.getByRole('button', { name: 'Cancelar' }));
    expect(navigateMock).toHaveBeenCalledWith('/dashboard');
  });
});
