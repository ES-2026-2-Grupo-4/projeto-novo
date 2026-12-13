import { describe, it, expect, vi, beforeEach } from 'vitest';
import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import { MemoryRouter } from 'react-router';

const listMyTeams = vi.fn();
const createAthlete = vi.fn();
const navigateMock = vi.fn();

vi.mock('../application/services/managerService', () => ({
  managerService: {
    listMyTeams: () => listMyTeams(),
    createAthlete: (p: unknown) => createAthlete(p),
  },
}));
vi.mock('react-router', async (importOriginal) => {
  const actual = await importOriginal<typeof import('react-router')>();
  return { ...actual, useNavigate: () => navigateMock };
});
vi.mock('../presentation/components/dashboard/SingleStepFormShell', () => ({
  SingleStepFormShell: ({ children }: { children: React.ReactNode }) => <div>{children}</div>,
}));

import { CreateAthletePage } from '../presentation/pages/CreateAthletePage';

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
      <CreateAthletePage />
    </MemoryRouter>,
  );
}

describe('CreateAthletePage', () => {
  beforeEach(() => {
    listMyTeams.mockReset();
    createAthlete.mockReset();
    navigateMock.mockReset();
  });

  it('sem equipes, orienta a cadastrar um time antes', async () => {
    listMyTeams.mockResolvedValue([]);
    renderPage();
    expect(
      await screen.findByText('Cadastre uma equipe antes de adicionar atletas'),
    ).toBeInTheDocument();
  });

  it('libera as posições da modalidade após a equipe ser selecionada', async () => {
    listMyTeams.mockResolvedValue([team]);
    renderPage();
    await waitFor(() =>
      expect((screen.getByLabelText('Equipe do atleta') as HTMLSelectElement).value).toBe('t1'),
    );
    const posSelect = screen.getByLabelText('Posição preferida') as HTMLSelectElement;
    expect(posSelect.disabled).toBe(false);
    // FUTEBOL deve ter a posição Atacante disponível
    expect(
      Array.from(posSelect.options).some((o) => o.value === 'ATACANTE'),
    ).toBe(true);
  });

  it('cadastra o atleta com os campos opcionais tratados e navega', async () => {
    listMyTeams.mockResolvedValue([team]);
    createAthlete.mockResolvedValue({});
    renderPage();
    await waitFor(() =>
      expect((screen.getByLabelText('Equipe do atleta') as HTMLSelectElement).value).toBe('t1'),
    );
    fireEvent.change(screen.getByPlaceholderText('Ex: Gabriel Martins Costa'), {
      target: { value: 'Gabriel Costa' },
    });
    fireEvent.change(screen.getByLabelText('Posição preferida'), {
      target: { value: 'ATACANTE' },
    });
    fireEvent.click(screen.getByRole('button', { name: 'Salvar Atleta' }));
    await waitFor(() =>
      expect(createAthlete).toHaveBeenCalledWith({
        timeId: 't1',
        nome: 'Gabriel Costa',
        apelido: undefined,
        dataNascimento: undefined,
        posicaoPreferida: 'ATACANTE',
      }),
    );
    expect(navigateMock).toHaveBeenCalledWith('/dashboard');
  });
});
