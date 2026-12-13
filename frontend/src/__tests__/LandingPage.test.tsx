import { describe, it, expect, vi, beforeEach } from 'vitest';
import { render, screen, waitFor } from '@testing-library/react';
import { MemoryRouter } from 'react-router';

const useAuthMock = vi.fn();
const listActive = vi.fn();

vi.mock('../application/contexts/AuthContext', () => ({
  useAuth: () => useAuthMock(),
}));
vi.mock('../application/services/publicChampionshipService', () => ({
  publicChampionshipService: {
    listActiveChampionshipsOverview: () => listActive(),
  },
}));
vi.mock('../presentation/components/ui/ThemeToggle', () => ({
  ThemeToggle: () => <button>tema</button>,
}));
vi.mock('../presentation/components/landing/LandingHeroSection', () => ({
  LandingHeroSection: () => <div>HERO</div>,
}));
vi.mock('../presentation/components/landing/PublicChampionshipsSection', () => ({
  PublicChampionshipsSection: () => <div>PUBLIC SECTION</div>,
}));
vi.mock('../presentation/components/landing/LandingCtaSection', () => ({
  LandingCtaSection: () => <div>CTA</div>,
}));

import { LandingPage } from '../presentation/pages/LandingPage';

function renderLanding() {
  return render(
    <MemoryRouter>
      <LandingPage />
    </MemoryRouter>,
  );
}

describe('LandingPage', () => {
  beforeEach(() => {
    useAuthMock.mockReset();
    listActive.mockReset();
    listActive.mockResolvedValue([]);
  });

  it('visitante vê os botões Entrar e Cadastrar e carrega os dados públicos', async () => {
    useAuthMock.mockReturnValue({ isAuthenticated: false, user: null });
    renderLanding();
    expect(screen.getByRole('link', { name: 'Entrar' })).toBeInTheDocument();
    expect(screen.getByRole('link', { name: 'Cadastrar' })).toBeInTheDocument();
    await waitFor(() => expect(listActive).toHaveBeenCalled());
  });

  it('autenticado vê o atalho para o painel com o primeiro nome', () => {
    useAuthMock.mockReturnValue({
      isAuthenticated: true,
      user: { nome: 'Vitor Hugo' },
    });
    renderLanding();
    expect(screen.getByText('Painel (Vitor)')).toBeInTheDocument();
  });

  it('renderiza as três seções principais da landing', async () => {
    useAuthMock.mockReturnValue({ isAuthenticated: false, user: null });
    renderLanding();
    expect(screen.getByText('HERO')).toBeInTheDocument();
    expect(screen.getByText('PUBLIC SECTION')).toBeInTheDocument();
    expect(screen.getByText('CTA')).toBeInTheDocument();
  });
});
