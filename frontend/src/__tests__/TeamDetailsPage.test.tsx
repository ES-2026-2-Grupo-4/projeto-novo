import { describe, it, expect, vi, beforeEach } from 'vitest';
import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import { MemoryRouter } from 'react-router';

const useAuthMock = vi.fn();
const getTeamDetails = vi.fn();
const getRegistrationById = vi.fn();
const reviewRegistration = vi.fn();
const regIdRef: { current: string | null } = { current: null };

vi.mock('../application/contexts/AuthContext', () => ({
  useAuth: () => useAuthMock(),
}));
vi.mock('../application/services/managerService', () => ({
  managerService: { getTeamDetails: (id: string) => getTeamDetails(id) },
}));
vi.mock('../application/services/organizerService', () => ({
  organizerService: {
    getRegistrationById: (id: string) => getRegistrationById(id),
    reviewRegistration: (id: string, s: string, m: string) => reviewRegistration(id, s, m),
  },
}));
vi.mock('react-router', async (importOriginal) => {
  const actual = await importOriginal<typeof import('react-router')>();
  return {
    ...actual,
    useParams: () => ({ id: 't1' }),
    useSearchParams: () => [
      { get: (k: string) => (k === 'registrationId' ? regIdRef.current : null) },
    ],
  };
});
vi.mock('../presentation/components/dashboard/DashboardLayout', () => ({
  DashboardLayout: ({ children, actions }: { children: React.ReactNode; actions?: React.ReactNode }) => (
    <div>{actions}{children}</div>
  ),
}));
vi.mock('../presentation/components/dashboard/AthletesTable', () => ({
  AthletesTable: () => <div>TABELA DE ATLETAS</div>,
}));
vi.mock('../presentation/components/ui/Modal', () => ({
  Modal: ({ isOpen, title, children, footer }: {
    isOpen: boolean; title: string; children?: React.ReactNode; footer?: React.ReactNode;
  }) => (isOpen ? <div role="dialog"><h2>{title}</h2>{children}{footer}</div> : null),
}));

import { TeamDetailsPage } from '../presentation/pages/TeamDetailsPage';

const team = {
  id: 't1',
  nome: 'Leões',
  sigla: 'LEO',
  modalidade: 'FUTEBOL' as const,
  dirigenteId: 'd1',
  ativo: true,
};

function details(over = {}) {
  return {
    team,
    athletes: [],
    staff: [],
    managerName: 'Vitor',
    registrations: [],
    ...over,
  };
}

function renderPage() {
  return render(
    <MemoryRouter>
      <TeamDetailsPage />
    </MemoryRouter>,
  );
}

describe('TeamDetailsPage', () => {
  beforeEach(() => {
    useAuthMock.mockReset();
    getTeamDetails.mockReset();
    getRegistrationById.mockReset();
    reviewRegistration.mockReset();
    regIdRef.current = null;
  });

  it('mostra erro quando o carregamento falha', async () => {
    useAuthMock.mockReturnValue({ user: { id: 'd1', perfil: 'DIRIGENTE' } });
    getTeamDetails.mockRejectedValue(new Error('Falha ao carregar'));
    renderPage();
    expect(await screen.findByText('Falha ao carregar')).toBeInTheDocument();
  });

  it('dirigente dono vê o cabeçalho e os atalhos da equipe', async () => {
    useAuthMock.mockReturnValue({ user: { id: 'd1', perfil: 'DIRIGENTE' } });
    getTeamDetails.mockResolvedValue(details());
    renderPage();
    expect(await screen.findByText('Leões')).toBeInTheDocument();
    expect(screen.getByText('Equipe Ativa')).toBeInTheDocument();
    expect(screen.getByText('+ Adicionar Atleta ao Elenco')).toBeInTheDocument();
    expect(screen.getByText('TABELA DE ATLETAS')).toBeInTheDocument();
  });

  it('organizador avaliando inscrição pendente aprova e recebe feedback', async () => {
    regIdRef.current = 'r1';
    useAuthMock.mockReturnValue({ user: { id: 'org1', perfil: 'ORGANIZADOR' } });
    getTeamDetails.mockResolvedValue(details());
    const pending = {
      id: 'r1',
      campeonatoId: 'c1',
      campeonatoNome: 'Copa UFCG',
      status: 'PENDENTE',
      solicitadoEm: '2026-02-01T10:00:00Z',
      dirigenteNome: 'Vitor',
    };
    getRegistrationById.mockResolvedValue(pending);
    reviewRegistration.mockResolvedValue({ ...pending, status: 'APROVADA' });
    renderPage();

    expect(
      await screen.findByText('Análise de Solicitação de Inscrição'),
    ).toBeInTheDocument();
    fireEvent.click(screen.getByRole('button', { name: 'Aprovar Equipe no Torneio' }));
    fireEvent.click(screen.getByRole('button', { name: 'Confirmar Aprovação' }));
    await waitFor(() =>
      expect(reviewRegistration).toHaveBeenCalledWith('r1', 'APROVADA', ''),
    );
    expect(await screen.findByText(/Inscrição aprovada!/)).toBeInTheDocument();
  });
});
