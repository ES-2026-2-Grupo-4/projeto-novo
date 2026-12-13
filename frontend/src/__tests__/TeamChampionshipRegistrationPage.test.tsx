import { describe, it, expect, vi, beforeEach } from 'vitest';
import { render, screen, fireEvent, waitFor } from '@testing-library/react';

const getTeamDetails = vi.fn();
const listAvailableChampionships = vi.fn();
const requestRegistration = vi.fn();
const navigateMock = vi.fn();

vi.mock('../application/services/managerService', () => ({
  managerService: {
    getTeamDetails: (id: string) => getTeamDetails(id),
    listAvailableChampionships: (m: unknown) => listAvailableChampionships(m),
    requestRegistration: (p: unknown) => requestRegistration(p),
  },
}));
vi.mock('react-router', async (importOriginal) => {
  const actual = await importOriginal<typeof import('react-router')>();
  return { ...actual, useNavigate: () => navigateMock, useParams: () => ({ id: 't1' }) };
});
vi.mock('../presentation/components/dashboard/SingleStepFormShell', () => ({
  SingleStepFormShell: ({ children }: { children: React.ReactNode }) => <div>{children}</div>,
}));

import { TeamChampionshipRegistrationPage } from '../presentation/pages/TeamChampionshipRegistrationPage';

const team = {
  id: 't1',
  nome: 'Leões',
  sigla: 'LEO',
  modalidade: 'FUTEBOL' as const,
  dirigenteId: 'd1',
  ativo: true,
};

function champ(id = 'c1', nome = 'Copa UFCG') {
  return {
    id,
    nome,
    modalidade: 'FUTEBOL',
    formato: 'PONTOS_CORRIDOS',
    maxTimes: 8,
    vagasOcupadas: 2,
    dataInicio: '2026-01-10',
    dataFim: '2026-03-20',
    status: 'INSCRICOES_ABERTAS',
  };
}

describe('TeamChampionshipRegistrationPage', () => {
  beforeEach(() => {
    getTeamDetails.mockReset();
    listAvailableChampionships.mockReset();
    requestRegistration.mockReset();
    navigateMock.mockReset();
    getTeamDetails.mockResolvedValue({ team, athletes: [{ id: 'a1' }] });
  });

  it('sem campeonatos abertos, mostra aviso e desabilita o envio', async () => {
    listAvailableChampionships.mockResolvedValue([]);
    render(<TeamChampionshipRegistrationPage />);
    expect(
      await screen.findByText('Nenhum campeonato aberto para Futebol de Campo'),
    ).toBeInTheDocument();
    expect(
      screen.getByRole('button', { name: 'Enviar Solicitação de Inscrição' }),
    ).toBeDisabled();
  });

  it('com um campeonato (auto-selecionado), envia a inscrição e navega', async () => {
    listAvailableChampionships.mockResolvedValue([champ()]);
    requestRegistration.mockResolvedValue({});
    render(<TeamChampionshipRegistrationPage />);
    expect(await screen.findByText('Copa UFCG')).toBeInTheDocument();
    fireEvent.click(
      screen.getByRole('button', { name: 'Enviar Solicitação de Inscrição' }),
    );
    await waitFor(() =>
      expect(requestRegistration).toHaveBeenCalledWith({
        campeonatoId: 'c1',
        timeId: 't1',
        observacao: '',
      }),
    );
    expect(navigateMock).toHaveBeenCalledWith('/times/t1');
  });

  it('com vários campeonatos, exige seleção antes de enviar', async () => {
    listAvailableChampionships.mockResolvedValue([champ('c1', 'Copa A'), champ('c2', 'Copa B')]);
    render(<TeamChampionshipRegistrationPage />);
    await screen.findByText('Copa A');
    fireEvent.click(
      screen.getByRole('button', { name: 'Enviar Solicitação de Inscrição' }),
    );
    expect(
      await screen.findByText(
        'Selecione um campeonato disponível para solicitar a inscrição.',
      ),
    ).toBeInTheDocument();
    expect(requestRegistration).not.toHaveBeenCalled();
  });
});
