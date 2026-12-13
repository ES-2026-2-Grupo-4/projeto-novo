import { describe, it, expect, vi, beforeEach } from 'vitest';
import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import { MemoryRouter } from 'react-router';

const listMyTeams = vi.fn();
const createStaffMember = vi.fn();
const navigateMock = vi.fn();

vi.mock('../application/services/managerService', () => ({
  managerService: {
    listMyTeams: () => listMyTeams(),
    createStaffMember: (p: unknown) => createStaffMember(p),
  },
}));
vi.mock('react-router', async (importOriginal) => {
  const actual = await importOriginal<typeof import('react-router')>();
  return { ...actual, useNavigate: () => navigateMock };
});
vi.mock('../presentation/components/dashboard/SingleStepFormShell', () => ({
  SingleStepFormShell: ({ children }: { children: React.ReactNode }) => <div>{children}</div>,
}));

import { CreateStaffPage } from '../presentation/pages/CreateStaffPage';

const team = {
  id: 't1',
  nome: 'Leões',
  sigla: 'LEO',
  modalidade: 'FUTEBOL' as const,
  dirigenteId: 'd1',
  ativo: true,
};

function renderPage() {
  return render(
    <MemoryRouter>
      <CreateStaffPage />
    </MemoryRouter>,
  );
}

describe('CreateStaffPage', () => {
  beforeEach(() => {
    listMyTeams.mockReset();
    createStaffMember.mockReset();
    navigateMock.mockReset();
  });

  it('sem equipes, orienta a cadastrar um time primeiro', async () => {
    listMyTeams.mockResolvedValue([]);
    renderPage();
    expect(
      await screen.findByText(
        'Cadastre uma equipe antes de adicionar membros da staff',
      ),
    ).toBeInTheDocument();
    expect(
      screen.getByText('Criar minha primeira equipe'),
    ).toBeInTheDocument();
  });

  it('com uma equipe (auto-selecionada), cadastra o membro e navega', async () => {
    listMyTeams.mockResolvedValue([team]);
    createStaffMember.mockResolvedValue({});
    renderPage();
    // espera a equipe carregar/auto-selecionar
    await waitFor(() =>
      expect((screen.getByLabelText('Equipe') as HTMLSelectElement).value).toBe('t1'),
    );
    fireEvent.change(screen.getByPlaceholderText('Ex: Prof. Roberto Almeida'), {
      target: { value: 'Roberto Almeida' },
    });
    fireEvent.change(screen.getByLabelText('Função na comissão técnica'), {
      target: { value: 'TECNICO' },
    });
    fireEvent.click(
      screen.getByRole('button', { name: 'Salvar Membro da Staff' }),
    );
    await waitFor(() =>
      expect(createStaffMember).toHaveBeenCalledWith({
        timeId: 't1',
        nome: 'Roberto Almeida',
        funcao: 'TECNICO',
      }),
    );
    expect(navigateMock).toHaveBeenCalledWith('/dashboard');
  });
});
