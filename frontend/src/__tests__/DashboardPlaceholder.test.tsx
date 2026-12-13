import { describe, it, expect, vi, beforeEach } from 'vitest';
import { render, screen } from '@testing-library/react';

const useAuthMock = vi.fn();
const getPendingOnboarding = vi.fn();

vi.mock('../application/contexts/AuthContext', () => ({
  useAuth: () => useAuthMock(),
}));
vi.mock('../application/services/authService', () => ({
  authService: { getPendingOnboarding: () => getPendingOnboarding() },
}));
vi.mock('../presentation/components/ui/ThemeToggle', () => ({
  ThemeToggle: () => <button>tema</button>,
}));

import { DashboardPlaceholder } from '../presentation/pages/DashboardPlaceholder';

describe('DashboardPlaceholder', () => {
  beforeEach(() => {
    useAuthMock.mockReset();
    getPendingOnboarding.mockReset();
  });

  it('mostra nome, perfil e preferências de onboarding', () => {
    useAuthMock.mockReturnValue({
      user: { nome: 'Vitor', perfil: 'ORGANIZADOR' },
      signOut: vi.fn(),
    });
    getPendingOnboarding.mockReturnValue({ equipeInicial: 'Time X' });
    render(<DashboardPlaceholder />);
    expect(screen.getByText('Olá, Vitor!')).toBeInTheDocument();
    expect(screen.getByText('Perfil: ORGANIZADOR')).toBeInTheDocument();
    expect(screen.getByText(/Time X/)).toBeInTheDocument();
  });

  it('usa fallbacks quando não há usuário nem onboarding', () => {
    useAuthMock.mockReturnValue({ user: null, signOut: vi.fn() });
    getPendingOnboarding.mockReturnValue(null);
    render(<DashboardPlaceholder />);
    expect(screen.getByText('Olá, Usuário!')).toBeInTheDocument();
    expect(screen.getByText('Perfil: N/A')).toBeInTheDocument();
    expect(screen.getByText(/Nenhum dado pendente/)).toBeInTheDocument();
  });
});
