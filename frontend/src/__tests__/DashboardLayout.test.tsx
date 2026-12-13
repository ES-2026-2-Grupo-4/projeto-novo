import { describe, it, expect, vi, beforeEach } from 'vitest';
import { render, screen, fireEvent } from '@testing-library/react';
import { MemoryRouter } from 'react-router';

const useAuthMock = vi.fn();
vi.mock('../application/contexts/AuthContext', () => ({
  useAuth: () => useAuthMock(),
}));
vi.mock('../presentation/components/ui/ThemeToggle', () => ({
  ThemeToggle: () => <button>tema</button>,
}));

import { DashboardLayout } from '../presentation/components/dashboard/DashboardLayout';

function renderLayout(authState: unknown, props: Record<string, unknown> = {}) {
  useAuthMock.mockReturnValue(authState);
  return render(
    <MemoryRouter>
      <DashboardLayout {...props}>
        <div>Conteúdo da tela</div>
      </DashboardLayout>
    </MemoryRouter>,
  );
}

describe('DashboardLayout', () => {
  const signOut = vi.fn();
  beforeEach(() => {
    useAuthMock.mockReset();
    signOut.mockReset();
  });

  it('mostra o headline do papel, nome e email do usuário', () => {
    renderLayout({
      user: { nome: 'Vitor', email: 'vitor@ufcg.edu.br', perfil: 'ORGANIZADOR' },
      signOut,
    });
    expect(screen.getByText('Painel do Organizador')).toBeInTheDocument();
    expect(screen.getByText('Vitor')).toBeInTheDocument();
    expect(screen.getByText('vitor@ufcg.edu.br')).toBeInTheDocument();
    expect(screen.getByText('Conteúdo da tela')).toBeInTheDocument();
  });

  it('usa fallbacks quando não há usuário', () => {
    renderLayout({ user: null, signOut });
    expect(screen.getByText('Área Logada')).toBeInTheDocument();
    expect(screen.getByText('Usuário')).toBeInTheDocument();
  });

  it('o botão Sair aciona signOut', async () => {
    renderLayout({
      user: { nome: 'Vitor', email: 'v@x', perfil: 'DIRIGENTE' },
      signOut,
    });
    fireEvent.click(screen.getByRole('button', { name: /sair/i }));
    expect(signOut).toHaveBeenCalledOnce();
  });

  it('renderiza as actions quando fornecidas', () => {
    renderLayout(
      { user: { nome: 'A', email: 'a', perfil: 'ARBITRO' }, signOut },
      { actions: <button>Ação X</button> },
    );
    expect(screen.getByRole('button', { name: 'Ação X' })).toBeInTheDocument();
  });
});
