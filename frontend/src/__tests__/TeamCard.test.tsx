import { describe, it, expect, vi, beforeEach } from 'vitest';
import { render, screen, fireEvent } from '@testing-library/react';
import { MemoryRouter } from 'react-router';

const navigateMock = vi.fn();
vi.mock('react-router', async (importOriginal) => {
  const actual = await importOriginal<typeof import('react-router')>();
  return { ...actual, useNavigate: () => navigateMock };
});

import { TeamCard } from '../presentation/components/dashboard/TeamCard';
import type { Time } from '../domain/sports.types';

const team: Time = {
  id: 't1',
  nome: 'Leões da Serra',
  sigla: 'LEO',
  modalidade: 'FUTSAL',
  dirigenteId: 'd1',
  ativo: true,
};

function renderCard(onDeleteRequest = vi.fn()) {
  render(
    <MemoryRouter>
      <TeamCard
        team={team}
        athletesCount={2}
        staffCount={3}
        managerName="Vitor"
        onDeleteRequest={onDeleteRequest}
      />
    </MemoryRouter>,
  );
  return { onDeleteRequest };
}

describe('TeamCard', () => {
  beforeEach(() => navigateMock.mockReset());

  it('exibe nome, modalidade, responsável e contagens', () => {
    renderCard();
    expect(screen.getByText('Leões da Serra')).toBeInTheDocument();
    expect(screen.getByText('Futsal')).toBeInTheDocument();
    expect(screen.getByText('Vitor')).toBeInTheDocument();
    expect(screen.getByText('2 Atletas')).toBeInTheDocument();
    expect(screen.getByText('3 Staff')).toBeInTheDocument();
  });

  it('clicar no card navega para a página do time', async () => {
    renderCard();
    fireEvent.click(screen.getByText('Leões da Serra'));
    expect(navigateMock).toHaveBeenCalledWith('/times/t1');
  });

  it('o botão excluir chama onDeleteRequest sem navegar', async () => {
    const { onDeleteRequest } = renderCard();
    fireEvent.click(
      screen.getByRole('button', { name: 'Excluir equipe Leões da Serra' }),
    );
    expect(onDeleteRequest).toHaveBeenCalledWith(team);
    expect(navigateMock).not.toHaveBeenCalled();
  });
});
