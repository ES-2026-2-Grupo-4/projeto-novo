import { describe, it, expect, vi, beforeEach } from 'vitest';
import { render, screen } from '@testing-library/react';
import { MemoryRouter } from 'react-router';

const useAuthMock = vi.fn();
vi.mock('../application/contexts/AuthContext', () => ({
  useAuth: () => useAuthMock(),
}));

import { LandingHeroSection } from '../presentation/components/landing/LandingHeroSection';

function renderHero(isAuthenticated: boolean, active = 3, matches = 12) {
  useAuthMock.mockReturnValue({ isAuthenticated });
  return render(
    <MemoryRouter>
      <LandingHeroSection activeCount={active} totalMatchesCount={matches} />
    </MemoryRouter>,
  );
}

describe('LandingHeroSection', () => {
  beforeEach(() => useAuthMock.mockReset());

  it('mostra os contadores com padding de 2 dígitos', () => {
    renderHero(false, 3, 12);
    expect(screen.getByText('03')).toBeInTheDocument();
    expect(screen.getByText('12')).toBeInTheDocument();
  });

  it('visitante vê "Criar Conta Gratuita"', () => {
    renderHero(false);
    expect(screen.getByText('Criar Conta Gratuita')).toBeInTheDocument();
    expect(screen.queryByText('Acessar Meu Painel')).not.toBeInTheDocument();
  });

  it('autenticado vê "Acessar Meu Painel"', () => {
    renderHero(true);
    expect(screen.getByText('Acessar Meu Painel')).toBeInTheDocument();
    expect(screen.queryByText('Criar Conta Gratuita')).not.toBeInTheDocument();
  });
});
