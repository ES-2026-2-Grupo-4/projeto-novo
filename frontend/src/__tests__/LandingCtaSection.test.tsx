import { describe, it, expect } from 'vitest';
import { render, screen } from '@testing-library/react';
import { MemoryRouter } from 'react-router';
import { LandingCtaSection } from '../presentation/components/landing/LandingCtaSection';

describe('LandingCtaSection', () => {
  it('renderiza os 4 cards de perfil', () => {
    render(
      <MemoryRouter>
        <LandingCtaSection />
      </MemoryRouter>,
    );
    expect(screen.getByText('Criador de Campeonatos')).toBeInTheDocument();
    expect(screen.getByText('Dono de Times')).toBeInTheDocument();
    expect(screen.getByText('Árbitro de Partidas')).toBeInTheDocument();
    expect(screen.getByText('Fã & Torcedor')).toBeInTheDocument();
  });

  it('mostra o banner de acesso rápido com links de login/registro', () => {
    render(
      <MemoryRouter>
        <LandingCtaSection />
      </MemoryRouter>,
    );
    expect(
      screen.getByRole('link', { name: 'Entrar na Plataforma' }),
    ).toHaveAttribute('href', '/login');
    expect(
      screen.getByRole('link', { name: 'Criar Nova Conta' }),
    ).toHaveAttribute('href', '/register');
  });
});
