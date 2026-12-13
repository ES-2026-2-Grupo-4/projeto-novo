import { describe, it, expect, vi, beforeEach } from 'vitest';
import { render, screen } from '@testing-library/react';

const useAuthMock = vi.fn();
vi.mock('../application/contexts/AuthContext', () => ({
  useAuth: () => useAuthMock(),
}));
vi.mock('../presentation/components/dashboard/OrganizerDashboardView', () => ({
  OrganizerDashboardView: () => <div>VIEW DO ORGANIZADOR</div>,
}));
vi.mock('../presentation/components/dashboard/ManagerDashboardView', () => ({
  ManagerDashboardView: () => <div>VIEW DO DIRIGENTE</div>,
}));
vi.mock('../presentation/components/dashboard/DashboardLayout', () => ({
  DashboardLayout: ({ children }: { children: React.ReactNode }) => <div>{children}</div>,
}));

import { DashboardPage } from '../presentation/pages/DashboardPage';

describe('DashboardPage', () => {
  beforeEach(() => useAuthMock.mockReset());

  it('ORGANIZADOR vê a view do organizador', () => {
    useAuthMock.mockReturnValue({ user: { perfil: 'ORGANIZADOR' } });
    render(<DashboardPage />);
    expect(screen.getByText('VIEW DO ORGANIZADOR')).toBeInTheDocument();
  });

  it('DIRIGENTE vê a view do dirigente', () => {
    useAuthMock.mockReturnValue({ user: { perfil: 'DIRIGENTE' } });
    render(<DashboardPage />);
    expect(screen.getByText('VIEW DO DIRIGENTE')).toBeInTheDocument();
  });

  it('outros perfis veem o painel em construção', () => {
    useAuthMock.mockReturnValue({ user: { perfil: 'ARBITRO' } });
    render(<DashboardPage />);
    expect(screen.getByText('Painel em Construção')).toBeInTheDocument();
    expect(screen.getByText(/Área do perfil ARBITRO/)).toBeInTheDocument();
  });
});
