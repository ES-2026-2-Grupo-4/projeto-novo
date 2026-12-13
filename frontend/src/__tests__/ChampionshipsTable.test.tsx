import { describe, it, expect, vi, beforeEach } from 'vitest';
import { render, screen, fireEvent } from '@testing-library/react';
import { MemoryRouter } from 'react-router';

const navigateMock = vi.fn();
vi.mock('react-router', async (importOriginal) => {
  const actual = await importOriginal<typeof import('react-router')>();
  return { ...actual, useNavigate: () => navigateMock };
});

import { ChampionshipsTable } from '../presentation/components/dashboard/ChampionshipsTable';
import type { Campeonato } from '../domain/sports.types';

function champ(over: Partial<Campeonato> = {}): Campeonato {
  return {
    id: 'c1',
    nome: 'Copa UFCG',
    modalidade: 'FUTEBOL',
    formato: 'PONTOS_CORRIDOS',
    maxTimes: 8,
    vagasOcupadas: 3,
    numeroMinimo: 5,
    numeroMaximo: 11,
    status: 'INSCRICOES_ABERTAS',
    dataInicio: '2026-01-10',
    dataFim: '2026-03-20',
    organizadorId: 'o1',
    ativo: true,
    premiacao: 'R$ 2.000',
    locais: [],
    ...over,
  };
}

function renderTable(championships: Campeonato[]) {
  return render(
    <MemoryRouter>
      <ChampionshipsTable championships={championships} />
    </MemoryRouter>,
  );
}

describe('ChampionshipsTable', () => {
  beforeEach(() => navigateMock.mockReset());

  it('mostra o estado vazio', () => {
    renderTable([]);
    expect(
      screen.getByText('Nenhum campeonato cadastrado ainda'),
    ).toBeInTheDocument();
  });

  it('renderiza nome, modalidade, formato, vagas, premiação e status', () => {
    renderTable([champ()]);
    expect(screen.getByText('Copa UFCG')).toBeInTheDocument();
    expect(screen.getByText('Futebol de Campo')).toBeInTheDocument();
    expect(screen.getByText('• Pontos Corridos')).toBeInTheDocument();
    expect(screen.getByText('3/8')).toBeInTheDocument();
    expect(screen.getByText('R$ 2.000')).toBeInTheDocument();
    expect(screen.getByText('Inscrições Abertas')).toBeInTheDocument();
  });

  it('mostra "Não informada" quando não há premiação', () => {
    renderTable([champ({ premiacao: undefined })]);
    expect(screen.getByText('Não informada')).toBeInTheDocument();
  });

  it('clicar na linha navega para os detalhes', () => {
    renderTable([champ()]);
    fireEvent.click(screen.getByText('Copa UFCG'));
    expect(navigateMock).toHaveBeenCalledWith('/campeonatos/c1');
  });
});
