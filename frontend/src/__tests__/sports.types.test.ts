import { describe, it, expect } from 'vitest';
import {
  getPosicoesPorModalidade,
  POSICOES_CATALOGO,
  MODALIDADE_LABELS,
  type Modalidade,
} from '../domain/sports.types';

describe('getPosicoesPorModalidade', () => {
  it('FUTEBOL retorna as 6 posicoes de campo', () => {
    const r = getPosicoesPorModalidade('FUTEBOL').map((p) => p.value);
    expect(r).toEqual(
      expect.arrayContaining(['GOLEIRO', 'ZAGUEIRO', 'LATERAL', 'VOLANTE', 'MEIA', 'ATACANTE']),
    );
    expect(r).toHaveLength(6);
  });

  it('FUTSAL retorna goleiro, fixo, ala e pivo', () => {
    const r = getPosicoesPorModalidade('FUTSAL').map((p) => p.value);
    expect(r.sort()).toEqual(['ALA', 'FIXO', 'GOLEIRO', 'PIVO']);
  });

  it('VOLEI retorna as 5 posicoes de volei', () => {
    const r = getPosicoesPorModalidade('VOLEI').map((p) => p.value);
    expect(r).toEqual(
      expect.arrayContaining(['LEVANTADOR', 'OPOSTO', 'PONTEIRO', 'CENTRAL', 'LIBERO']),
    );
    expect(r).toHaveLength(5);
  });

  it('BASQUETE inclui ala, pivo, armador e variacoes', () => {
    const r = getPosicoesPorModalidade('BASQUETE').map((p) => p.value);
    expect(r).toEqual(
      expect.arrayContaining(['ALA', 'PIVO', 'ARMADOR', 'ALA_ARMADOR', 'ALA_PIVO']),
    );
    expect(r).toHaveLength(5);
  });

  it('toda posicao retornada realmente pertence a modalidade pedida', () => {
    (['FUTEBOL', 'FUTSAL', 'VOLEI', 'BASQUETE'] as Modalidade[]).forEach((m) => {
      getPosicoesPorModalidade(m).forEach((p) => {
        expect(p.modalidades).toContain(m);
      });
    });
  });

  it('o catalogo tem todas as 17 posicoes', () => {
    expect(POSICOES_CATALOGO).toHaveLength(17);
  });
});

describe('MODALIDADE_LABELS', () => {
  it('tem rotulo para as 4 modalidades', () => {
    expect(MODALIDADE_LABELS.FUTEBOL).toBe('Futebol de Campo');
    expect(MODALIDADE_LABELS.FUTSAL).toBe('Futsal');
    expect(MODALIDADE_LABELS.VOLEI).toBe('Voleibol');
    expect(MODALIDADE_LABELS.BASQUETE).toBe('Basquete');
  });
});
