import { describe, it, expect } from 'vitest';
import { render, screen } from '@testing-library/react';
import { KnockoutBracketView } from '../presentation/components/dashboard/KnockoutBracketView';
import type { Partida } from '../domain/sports.types';

function match(over: Partial<Partida>): Partida {
  return {
    id: 'm1',
    campeonatoId: 'c1',
    fase: 'FINAL',
    timeCasaNome: 'Leões',
    timeCasaSigla: 'LEO',
    timeVisitanteNome: 'Tigres',
    timeVisitanteSigla: 'TIG',
    status: 'AGENDADA',
    ...over,
  };
}

describe('KnockoutBracketView', () => {
  it('mostra o estado vazio sem partidas de mata-mata', () => {
    render(
      <KnockoutBracketView
        matches={[match({ fase: 'PONTOS_CORRIDOS' })]}
      />,
    );
    expect(
      screen.getByText('Chaveamento eliminatório ainda não gerado'),
    ).toBeInTheDocument();
  });

  it('renderiza as fases eliminatórias com os confrontos', () => {
    render(
      <KnockoutBracketView
        matches={[
          match({ id: 's1', fase: 'SEMIFINAL' }),
          match({ id: 'f1', fase: 'FINAL' }),
        ]}
      />,
    );
    expect(screen.getByText('Chaveamento do Torneio')).toBeInTheDocument();
    expect(screen.getByText('Semifinais')).toBeInTheDocument();
    expect(screen.getByText('Grande Final')).toBeInTheDocument();
    expect(screen.getAllByText('Leões').length).toBeGreaterThan(0);
  });

  it('marca o confronto como Finalizado quando há placar', () => {
    render(
      <KnockoutBracketView
        matches={[
          match({ fase: 'FINAL', status: 'FINALIZADA', placarCasa: 3, placarVisitante: 1 }),
        ]}
      />,
    );
    expect(screen.getByText('Finalizado')).toBeInTheDocument();
    expect(screen.getByText('3')).toBeInTheDocument();
  });
});
