import { render, screen } from '@testing-library/react';
import { describe, it, expect } from 'vitest';
import { PasswordStrengthMeter } from '../presentation/components/ui/PasswordStrengthMeter';

describe('PasswordStrengthMeter', () => {
  it('senha vazia: aguardando senha', () => {
    render(<PasswordStrengthMeter password="" />);
    expect(screen.getByText('Aguardando senha')).toBeInTheDocument();
  });

  it('senha curta: fraca / fora do padrao', () => {
    render(<PasswordStrengthMeter password="abc" />);
    expect(screen.getByText('Fraca • Fora do padrão')).toBeInTheDocument();
  });

  it('minimo + letra e numero: razoavel', () => {
    render(<PasswordStrengthMeter password="abcd1234" />);
    expect(screen.getByText('Razoável • Atende ao mínimo')).toBeInTheDocument();
  });

  it('com maiuscula/minuscula: boa', () => {
    render(<PasswordStrengthMeter password="Abcd1234" />);
    expect(screen.getByText('Boa • Segura')).toBeInTheDocument();
  });

  it('longa com especial e mixed case: forte', () => {
    render(<PasswordStrengthMeter password="Abcd1234!@" />);
    expect(screen.getByText('Forte • Excelente')).toBeInTheDocument();
  });

  it('mostra o checklist tecnico', () => {
    render(<PasswordStrengthMeter password="abcd1234" />);
    expect(screen.getByText('8 a 72 caracteres')).toBeInTheDocument();
    expect(screen.getByText('Letras e números')).toBeInTheDocument();
  });
});
