import { render, screen, fireEvent } from '@testing-library/react';
import { describe, it, expect, vi } from 'vitest';
import { Select } from '../presentation/components/ui/Select';

const options = [
  { value: 'FUTSAL', label: 'Futsal' },
  { value: 'VOLEI', label: 'Voleibol' },
];

describe('Select', () => {
  it('renderiza label, placeholder e opcoes', () => {
    render(<Select label="Modalidade" options={options} placeholder="Escolha..." />);
    expect(screen.getByLabelText('Modalidade')).toBeInTheDocument();
    expect(screen.getByRole('option', { name: 'Escolha...' })).toBeInTheDocument();
    expect(screen.getByRole('option', { name: 'Futsal' })).toBeInTheDocument();
    expect(screen.getByRole('option', { name: 'Voleibol' })).toBeInTheDocument();
  });

  it('deriva o id do label', () => {
    render(<Select label="Tipo de Local" options={options} />);
    expect(screen.getByLabelText('Tipo de Local')).toHaveAttribute('id', 'tipo-de-local');
  });

  it('mostra helperText e erro (borda vermelha)', () => {
    render(<Select label="M" options={options} helperText="obrigatorio" error="Selecione" />);
    expect(screen.getByText('obrigatorio')).toBeInTheDocument();
    expect(screen.getByText('Selecione')).toBeInTheDocument();
    expect(screen.getByLabelText('M').className).toContain('border-red-500');
  });

  it('dispara onChange', () => {
    const onChange = vi.fn();
    render(<Select label="M" options={options} onChange={onChange} />);
    fireEvent.change(screen.getByLabelText('M'), { target: { value: 'VOLEI' } });
    expect(onChange).toHaveBeenCalled();
  });
});
