import { describe, it, expect, vi, beforeEach } from 'vitest';
import { render, screen, fireEvent } from '@testing-library/react';
import { MemoryRouter } from 'react-router';

const navigateMock = vi.fn();
vi.mock('react-router', async (importOriginal) => {
  const actual = await importOriginal<typeof import('react-router')>();
  return { ...actual, useNavigate: () => navigateMock };
});

import { ManagerRegistrationsTable } from '../presentation/components/dashboard/ManagerRegistrationsTable';
import type { InscricaoCampeonato, Time } from '../domain/sports.types';

const team: Time = {
  id: 't1',
  nome: 'Leões',
  sigla: 'LEO',
  modalidade: 'FUTEBOL',
  dirigenteId: 'd1',
  ativo: true,
};

function reg(over: Partial<InscricaoCampeonato> = {}): InscricaoCampeonato {
  return {
    id: 'r1',
    campeonatoId: 'c1',
    campeonatoNome: 'Copa UFCG',
    campeonatoModalidade: 'FUTEBOL',
    timeId: 't1',
    timeNome: 'Leões',
    timeSigla: 'LEO',
    dirigenteId: 'd1',
    dirigenteNome: 'Vitor',
    status: 'PENDENTE',
    solicitadoEm: '2026-02-01T10:00:00Z',
    ...over,
  };
}

function renderTable(registrations: InscricaoCampeonato[], teams: Time[] = [team]) {
  return render(
    <MemoryRouter>
      <ManagerRegistrationsTable registrations={registrations} teams={teams} />
    </MemoryRouter>,
  );
}

describe('ManagerRegistrationsTable', () => {
  beforeEach(() => navigateMock.mockReset());

  it('estado vazio com time pede para inscrever', () => {
    renderTable([]);
    expect(screen.getByText('Nenhuma inscrição submetida ainda')).toBeInTheDocument();
    expect(screen.getByText('Inscrever Equipe em Torneio')).toBeInTheDocument();
  });

  it('estado vazio sem time pede para cadastrar time', () => {
    renderTable([], []);
    expect(screen.getByText('+ Adicionar Time')).toBeInTheDocument();
  });

  it('lista a inscrição com campeonato, equipe e status', () => {
    renderTable([reg()]);
    expect(screen.getByText('Copa UFCG')).toBeInTheDocument();
    expect(screen.getByText('Leões')).toBeInTheDocument();
    expect(screen.getByText('Pendente de Análise')).toBeInTheDocument();
  });

  it('mostra o motivo da recusa quando reprovada', () => {
    renderTable([reg({ status: 'REPROVADA', motivoRecusa: 'Elenco incompleto' })]);
    expect(screen.getByText('Motivo: Elenco incompleto')).toBeInTheDocument();
    expect(screen.getByText('Reprovada')).toBeInTheDocument();
  });

  it('clicar na linha navega para a equipe', () => {
    renderTable([reg()]);
    fireEvent.click(screen.getByText('Copa UFCG'));
    expect(navigateMock).toHaveBeenCalledWith('/times/t1');
  });
});
