import { describe, it, expect } from 'vitest';
import { render, screen } from '@testing-library/react';
import { MemoryRouter } from 'react-router';
import { StaffTable } from '../presentation/components/dashboard/StaffTable';
import type { MembroStaff, Time } from '../domain/sports.types';

const team: Time = {
  id: 't1',
  nome: 'Leões',
  sigla: 'LEO',
  modalidade: 'FUTEBOL',
  dirigenteId: 'd1',
  ativo: true,
};

function renderWith(staffMembers: MembroStaff[], teams: Time[] = [team]) {
  return render(
    <MemoryRouter>
      <StaffTable staffMembers={staffMembers} teams={teams} />
    </MemoryRouter>,
  );
}

describe('StaffTable', () => {
  it('mostra o estado vazio quando não há staff', () => {
    renderWith([]);
    expect(
      screen.getByText('Nenhum membro de staff cadastrado'),
    ).toBeInTheDocument();
  });

  it('lista o membro com função, equipe e situação', () => {
    renderWith([
      { id: 's1', timeId: 't1', nome: 'Carlos', funcao: 'TECNICO', ativo: true },
    ]);
    expect(screen.getByText('Carlos')).toBeInTheDocument();
    expect(screen.getByText('Técnico(a)')).toBeInTheDocument();
    expect(screen.getByText('Leões')).toBeInTheDocument();
    expect(screen.getByText('Ativo')).toBeInTheDocument();
  });

  it('mostra "Inativo" e "Equipe removida" quando aplicável', () => {
    renderWith(
      [{ id: 's2', timeId: 'desconhecido', nome: 'Ana', funcao: 'MEDICO', ativo: false }],
      [team],
    );
    expect(screen.getByText('Inativo')).toBeInTheDocument();
    expect(screen.getByText('Equipe removida')).toBeInTheDocument();
  });
});
