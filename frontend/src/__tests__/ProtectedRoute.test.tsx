import { describe, it, expect, vi, beforeEach } from 'vitest';
import { render, screen } from '@testing-library/react';
import { MemoryRouter, Routes, Route } from 'react-router';

const useAuthMock = vi.fn();
vi.mock('../application/contexts/AuthContext', () => ({
  useAuth: () => useAuthMock(),
}));

import { ProtectedRoute } from '../presentation/routes/ProtectedRoute';

function renderWith(state: { isAuthenticated: boolean; isLoading: boolean }) {
  useAuthMock.mockReturnValue(state);
  return render(
    <MemoryRouter initialEntries={['/privado']}>
      <Routes>
        <Route element={<ProtectedRoute />}>
          <Route path="/privado" element={<div>Área Privada</div>} />
        </Route>
        <Route path="/login" element={<div>Página de Login</div>} />
      </Routes>
    </MemoryRouter>,
  );
}

describe('ProtectedRoute', () => {
  beforeEach(() => useAuthMock.mockReset());

  it('mostra o spinner enquanto carrega', () => {
    const { container } = renderWith({ isAuthenticated: false, isLoading: true });
    expect(container.querySelector('.animate-spin')).not.toBeNull();
  });

  it('renderiza o Outlet quando autenticado', () => {
    renderWith({ isAuthenticated: true, isLoading: false });
    expect(screen.getByText('Área Privada')).toBeInTheDocument();
  });

  it('redireciona para /login quando não autenticado', () => {
    renderWith({ isAuthenticated: false, isLoading: false });
    expect(screen.getByText('Página de Login')).toBeInTheDocument();
  });
});
