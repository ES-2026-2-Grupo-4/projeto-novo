import { describe, it, expect } from 'vitest';
import { render, screen } from '@testing-library/react';
import { ChampionshipStandingsTable } from '../presentation/components/dashboard/ChampionshipStandingsTable';
import type { LinhaClassificacao, Partida } from '../domain/sports.types';

function linha(over: Partial<LinhaClassificacao>): LinhaClassificacao {
  return {
    timeId: 't1',
    timeNome: 'Leões',
    timeSigla: 'LEO',
    partidasJogadas: 3,
    vitorias: 2,
    empates: 1,
    derrotas: 0,
    golsPro: 6,
    golsContra: 2,
    saldoGols: 4,
    pontos: 7,
    ...over,
  };
}

describe('ChampionshipStandingsTable', () => {
  it('mostra o estado vazio sem classificação', () => {
    render(<ChampionshipStandingsTable standings={[]} matches={[]} />);
    expect(
      screen.getByText('Nenhuma partida ou classificação registrada ainda'),
    ).toBeInTheDocument();
  });

  it('renderiza a linha com nome, pontos e posição', () => {
    render(
      <ChampionshipStandingsTable standings={[linha({})]} matches={[]} />,
    );
    expect(screen.getByText('Leões')).toBeInTheDocument();
    expect(screen.getByText('7')).toBeInTheDocument();
    expect(screen.getByText('1º')).toBeInTheDocument();
  });

  it('agrupa por grupo quando as linhas têm grupo', () => {
    render(
      <ChampionshipStandingsTable
        standings={[
          linha({ timeId: 'a', timeNome: 'Time A', grupo: 'Grupo A' }),
          linha({ timeId: 'b', timeNome: 'Time B', grupo: 'Grupo B' }),
        ]}
        matches={[]}
      />,
    );
    expect(screen.getByText('Grupo A')).toBeInTheDocument();
    expect(screen.getByText('Grupo B')).toBeInTheDocument();
  });

  it('exibe os jogos da fase e o placar quando finalizada', () => {
    const match: Partida = {
      id: 'm1',
      campeonatoId: 'c1',
      fase: 'PONTOS_CORRIDOS',
      rodada: 1,
      timeCasaNome: 'Leões',
      timeCasaSigla: 'LEO',
      timeVisitanteNome: 'Tigres',
      timeVisitanteSigla: 'TIG',
      placarCasa: 2,
      placarVisitante: 1,
      status: 'FINALIZADA',
    };
    render(
      <ChampionshipStandingsTable standings={[linha({})]} matches={[match]} />,
    );
    expect(screen.getByText('Jogos da Fase (1)')).toBeInTheDocument();
    expect(screen.getByText('Tigres')).toBeInTheDocument();
    expect(screen.getByText('Rodada 1')).toBeInTheDocument();
    // FINALIZADA mostra o placar real, não o placeholder "—"
    expect(screen.queryByText('—')).not.toBeInTheDocument();
  });

  it('ignora partidas de mata-mata na lista da fase', () => {
    const match: Partida = {
      id: 'm2',
      campeonatoId: 'c1',
      fase: 'FINAL',
      timeCasaNome: 'A',
      timeCasaSigla: 'A',
      timeVisitanteNome: 'B',
      timeVisitanteSigla: 'B',
      status: 'AGENDADA',
    };
    render(
      <ChampionshipStandingsTable standings={[linha({})]} matches={[match]} />,
    );
    expect(screen.queryByText(/Jogos da Fase/)).not.toBeInTheDocument();
  });
});
