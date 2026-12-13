import { describe, it, expect } from 'vitest';
import { render, screen, fireEvent } from '@testing-library/react';
import { ChampionshipCompetitionSection } from '../presentation/components/dashboard/ChampionshipCompetitionSection';
import type { CompeticaoCampeonato, LinhaClassificacao, Partida } from '../domain/sports.types';

const linha: LinhaClassificacao = {
  timeId: 't1',
  timeNome: 'Leões',
  timeSigla: 'LEO',
  partidasJogadas: 1,
  vitorias: 1,
  empates: 0,
  derrotas: 0,
  golsPro: 2,
  golsContra: 0,
  saldoGols: 2,
  pontos: 3,
};

const finalMatch: Partida = {
  id: 'f1',
  campeonatoId: 'c1',
  fase: 'FINAL',
  timeCasaNome: 'Leões',
  timeCasaSigla: 'LEO',
  timeVisitanteNome: 'Tigres',
  timeVisitanteSigla: 'TIG',
  status: 'AGENDADA',
};

const competition: CompeticaoCampeonato = {
  classificacao: [linha],
  partidas: [finalMatch],
};

describe('ChampionshipCompetitionSection', () => {
  it('formato PONTOS_CORRIDOS renderiza a tabela de classificação', () => {
    render(
      <ChampionshipCompetitionSection formato="PONTOS_CORRIDOS" competition={competition} />,
    );
    expect(screen.getByText('Leões')).toBeInTheDocument();
    expect(screen.getByText('Sistema de Pontos Corridos')).toBeInTheDocument();
  });

  it('formato MATA_MATA renderiza o chaveamento', () => {
    render(
      <ChampionshipCompetitionSection formato="MATA_MATA" competition={competition} />,
    );
    expect(screen.getByText('Chaveamento do Torneio')).toBeInTheDocument();
  });

  it('formato híbrido mostra abas e alterna para o mata-mata', () => {
    render(
      <ChampionshipCompetitionSection
        formato="GRUPOS_E_MATA_MATA"
        competition={competition}
      />,
    );
    // aba padrão: pontos (grupos)
    expect(screen.getByText('Classificação por Grupos')).toBeInTheDocument();
    // alterna
    fireEvent.click(screen.getByRole('tab', { name: 'Fase Mata-Mata' }));
    expect(screen.getByText('Chaveamento do Torneio')).toBeInTheDocument();
  });
});
