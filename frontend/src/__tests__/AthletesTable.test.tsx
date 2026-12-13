import { describe, it, expect } from 'vitest';
import { render, screen } from '@testing-library/react';
import { MemoryRouter } from 'react-router';
import { AthletesTable } from '../presentation/components/dashboard/AthletesTable';
import type { Atleta, Time } from '../domain/sports.types';

const team: Time = {
  id: 't1',
  nome: 'Leões',
  sigla: 'LEO',
  modalidade: 'FUTEBOL',
  dirigenteId: 'd1',
  ativo: true,
};

function renderWith(athletes: Atleta[], teams: Time[] = [team]) {
  return render(
    <MemoryRouter>
      <AthletesTable athletes={athletes} teams={teams} />
    </MemoryRouter>,
  );
}

describe('AthletesTable', () => {
  it('mostra o estado vazio', () => {
    renderWith([]);
    expect(screen.getByText('Nenhum atleta inscrito ainda')).toBeInTheDocument();
  });

  it('lista atleta com apelido, posição e nascimento formatado', () => {
    renderWith([
      {
        id: 'a1',
        timeId: 't1',
        nome: 'João Silva',
        apelido: 'Jô',
        dataNascimento: '2000-05-20',
        posicaoPreferida: 'ATACANTE',
        ativo: true,
      },
    ]);
    expect(screen.getByText('João Silva')).toBeInTheDocument();
    expect(screen.getByText('Apelido: Jô')).toBeInTheDocument();
    expect(screen.getByText('Atacante')).toBeInTheDocument();
    expect(screen.getByText('20/05/2000')).toBeInTheDocument();
  });

  it('trata atleta sem apelido/posição/time', () => {
    renderWith(
      [{ id: 'a2', timeId: 'xxx', nome: 'Pedro', ativo: true }],
      [team],
    );
    expect(screen.getByText('Sem apelido cadastrado')).toBeInTheDocument();
    expect(screen.getByText('Equipe removida')).toBeInTheDocument();
  });

  it('oculta o botão de criar quando showCreateButton=false', () => {
    render(
      <MemoryRouter>
        <AthletesTable athletes={[]} teams={[team]} showCreateButton={false} />
      </MemoryRouter>,
    );
    expect(screen.queryByText('+ Inscrever Novo Atleta')).not.toBeInTheDocument();
  });
});
