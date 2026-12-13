import { describe, it, expect, vi, beforeEach } from 'vitest';
import { render, screen, fireEvent, waitFor } from '@testing-library/react';

const createChampionship = vi.fn();
const navigateMock = vi.fn();

vi.mock('../application/services/organizerService', () => ({
  organizerService: { createChampionship: (p: unknown) => createChampionship(p) },
}));
vi.mock('react-router', async (importOriginal) => {
  const actual = await importOriginal<typeof import('react-router')>();
  return { ...actual, useNavigate: () => navigateMock };
});
vi.mock('../presentation/components/dashboard/SingleStepFormShell', () => ({
  SingleStepFormShell: ({ children }: { children: React.ReactNode }) => <div>{children}</div>,
}));

import { CreateChampionshipPage } from '../presentation/pages/CreateChampionshipPage';

function fillBasics() {
  fireEvent.change(screen.getByPlaceholderText('Ex: Jogos Universitários UFCG 2026'), {
    target: { value: 'Copa UFCG' },
  });
  fireEvent.change(screen.getByLabelText('Data de início'), {
    target: { value: '2026-01-10' },
  });
  fireEvent.change(screen.getByLabelText('Data de término'), {
    target: { value: '2026-03-20' },
  });
}

describe('CreateChampionshipPage', () => {
  beforeEach(() => {
    createChampionship.mockReset();
    navigateMock.mockReset();
  });

  it('exige modalidade quando não selecionada', () => {
    render(<CreateChampionshipPage />);
    fillBasics();
    fireEvent.click(screen.getByRole('button', { name: 'Criar Campeonato' }));
    expect(
      screen.getByText('Selecione a modalidade esportiva do campeonato.'),
    ).toBeInTheDocument();
    expect(createChampionship).not.toHaveBeenCalled();
  });

  it('exige o formato de disputa após escolher a modalidade', () => {
    render(<CreateChampionshipPage />);
    fillBasics();
    fireEvent.click(screen.getByText('Futebol de Campo'));
    fireEvent.click(screen.getByRole('button', { name: 'Criar Campeonato' }));
    expect(
      screen.getByText('Selecione o formato de disputa do campeonato.'),
    ).toBeInTheDocument();
    expect(createChampionship).not.toHaveBeenCalled();
  });

  it('cria o campeonato e navega para a página dele', async () => {
    createChampionship.mockResolvedValue({ id: 'c9' });
    render(<CreateChampionshipPage />);
    fillBasics();
    fireEvent.click(screen.getByText('Futebol de Campo'));
    fireEvent.click(screen.getByText('Pontos Corridos'));
    fireEvent.click(screen.getByRole('button', { name: 'Criar Campeonato' }));
    await waitFor(() => expect(createChampionship).toHaveBeenCalledTimes(1));
    const payload = createChampionship.mock.calls[0][0];
    expect(payload).toMatchObject({
      nome: 'Copa UFCG',
      modalidade: 'FUTEBOL',
      formato: 'PONTOS_CORRIDOS',
      maxTimes: 16,
      numeroMinimo: 1,
      numeroMaximo: 99,
      dataInicio: '2026-01-10',
      dataFim: '2026-03-20',
    });
    expect(navigateMock).toHaveBeenCalledWith('/campeonatos/c9');
  });
});
