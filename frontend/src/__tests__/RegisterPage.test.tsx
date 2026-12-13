import { describe, it, expect, vi, beforeEach } from 'vitest';
import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import { MemoryRouter } from 'react-router';

const register = vi.fn();
const navigateMock = vi.fn();

vi.mock('../application/services/authService', () => ({
  authService: { register: (dto: unknown, extra: unknown) => register(dto, extra) },
}));
vi.mock('react-router', async (importOriginal) => {
  const actual = await importOriginal<typeof import('react-router')>();
  return { ...actual, useNavigate: () => navigateMock };
});
vi.mock('../presentation/components/ui/ThemeToggle', () => ({
  ThemeToggle: () => <button>tema</button>,
}));

import { RegisterPage } from '../presentation/pages/RegisterPage';

function renderPage() {
  return render(
    <MemoryRouter>
      <RegisterPage />
    </MemoryRouter>,
  );
}

function fillStep1Valid() {
  fireEvent.change(screen.getByPlaceholderText('Ex: Lucas Andrade'), {
    target: { value: 'Lucas Andrade' },
  });
  fireEvent.change(screen.getByPlaceholderText('nome@estudante.edu.br'), {
    target: { value: 'lucas@estudante.edu.br' },
  });
  fireEvent.change(screen.getByPlaceholderText('Mínimo 8 caracteres'), {
    target: { value: 'Senha123' },
  });
  fireEvent.change(screen.getByPlaceholderText('Repita a senha digitada'), {
    target: { value: 'Senha123' },
  });
}

describe('RegisterPage (wizard 3 etapas)', () => {
  beforeEach(() => {
    register.mockReset();
    navigateMock.mockReset();
  });

  it('etapa 1: exige nome', () => {
    renderPage();
    fireEvent.click(screen.getByRole('button', { name: 'Continuar para perfil' }));
    expect(screen.getByText('O nome é obrigatório.')).toBeInTheDocument();
  });

  it('etapa 1: valida senhas que não conferem', () => {
    renderPage();
    fillStep1Valid();
    fireEvent.change(screen.getByPlaceholderText('Repita a senha digitada'), {
      target: { value: 'Outra123' },
    });
    fireEvent.click(screen.getByRole('button', { name: 'Continuar para perfil' }));
    expect(screen.getByText('As senhas não conferem.')).toBeInTheDocument();
  });

  it('etapa 2: exige um perfil antes de avançar', () => {
    renderPage();
    fillStep1Valid();
    fireEvent.click(screen.getByRole('button', { name: 'Continuar para perfil' }));
    fireEvent.click(screen.getByRole('button', { name: 'Continuar' }));
    expect(screen.getByText('Selecione um perfil para continuar.')).toBeInTheDocument();
  });

  it('etapa 3: exige ao menos uma modalidade', () => {
    renderPage();
    fillStep1Valid();
    fireEvent.click(screen.getByRole('button', { name: 'Continuar para perfil' }));
    fireEvent.click(screen.getByText('Espectador'));
    fireEvent.click(screen.getByRole('button', { name: 'Continuar' }));
    fireEvent.click(screen.getByRole('button', { name: 'Finalizar cadastro' }));
    expect(
      screen.getByText('Selecione pelo menos uma modalidade esportiva.'),
    ).toBeInTheDocument();
    expect(register).not.toHaveBeenCalled();
  });

  it('fluxo completo: cadastra e navega para verificação', async () => {
    register.mockResolvedValue({ message: 'ok' });
    renderPage();
    fillStep1Valid();
    fireEvent.click(screen.getByRole('button', { name: 'Continuar para perfil' }));
    fireEvent.click(screen.getByText('Espectador'));
    fireEvent.click(screen.getByRole('button', { name: 'Continuar' }));
    fireEvent.click(screen.getByText('Futsal'));
    fireEvent.click(screen.getByRole('checkbox'));
    fireEvent.click(screen.getByRole('button', { name: 'Finalizar cadastro' }));
    await waitFor(() => expect(register).toHaveBeenCalledTimes(1));
    const [dto, extra] = register.mock.calls[0];
    expect(dto).toMatchObject({
      nome: 'Lucas Andrade',
      email: 'lucas@estudante.edu.br',
      senha: 'Senha123',
      perfil: 'ESPECTADOR',
      aceiteTermos: true,
    });
    expect(extra).toMatchObject({ modalidades: ['FUTSAL'] });
    expect(navigateMock).toHaveBeenCalledWith(
      '/verificar-conta?email=lucas%40estudante.edu.br',
    );
  });
});
