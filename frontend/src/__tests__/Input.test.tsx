import { render, screen } from '@testing-library/react';
import { describe, it, expect } from 'vitest';
import { Input } from '../presentation/components/ui/Input';

describe('Input', () => {
  it('renderiza o label e associa ao input por id derivado', () => {
    render(<Input label="Nome Completo" />);
    const input = screen.getByLabelText('Nome Completo');
    // "Nome Completo" -> "nome-completo"
    expect(input).toHaveAttribute('id', 'nome-completo');
  });

  it('usa o id informado quando passado', () => {
    render(<Input label="Email" id="meu-email" />);
    expect(screen.getByLabelText('Email')).toHaveAttribute('id', 'meu-email');
  });

  it('mostra o helperText', () => {
    render(<Input label="Senha" helperText="8 a 72 caracteres" />);
    expect(screen.getByText('8 a 72 caracteres')).toBeInTheDocument();
  });

  it('mostra a mensagem de erro e marca a borda vermelha', () => {
    render(<Input label="CPF" error="Campo obrigatorio" />);
    expect(screen.getByText('Campo obrigatorio')).toBeInTheDocument();
    expect(screen.getByLabelText('CPF').className).toContain('border-red-500');
  });

  it('nao mostra erro quando nao ha', () => {
    render(<Input label="Cidade" />);
    expect(screen.getByLabelText('Cidade').className).toContain('border-slate-300');
  });
});
