import { render, screen, fireEvent } from '@testing-library/react';
import { describe, it, expect } from 'vitest';
import { PasswordInput } from '../presentation/components/ui/PasswordInput';

describe('PasswordInput', () => {
  it('comeca como password e alterna para text e volta', () => {
    render(<PasswordInput label="Senha" />);
    const input = screen.getByLabelText('Senha');
    expect(input).toHaveAttribute('type', 'password');

    fireEvent.click(screen.getByRole('button', { name: 'Mostrar senha' }));
    expect(input).toHaveAttribute('type', 'text');

    fireEvent.click(screen.getByRole('button', { name: 'Ocultar senha' }));
    expect(input).toHaveAttribute('type', 'password');
  });

  it('deriva o id do label', () => {
    render(<PasswordInput label="Nova Senha" />);
    expect(screen.getByLabelText('Nova Senha')).toHaveAttribute('id', 'nova-senha');
  });

  it('mostra erro e helperText', () => {
    render(<PasswordInput label="Senha" helperText="min 8" error="Senha fraca" />);
    expect(screen.getByText('min 8')).toBeInTheDocument();
    expect(screen.getByText('Senha fraca')).toBeInTheDocument();
    expect(screen.getByLabelText('Senha').className).toContain('border-red-500');
  });
});
