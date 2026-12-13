import { render, screen, fireEvent } from '@testing-library/react';
import { describe, it, expect, vi } from 'vitest';
import { Button } from '../presentation/components/ui/Button';

describe('Button', () => {
  it('renderiza o conteudo (children)', () => {
    render(<Button>Entrar</Button>);
    expect(screen.getByRole('button', { name: 'Entrar' })).toBeInTheDocument();
  });

  it('mostra "Processando..." e fica desabilitado quando isLoading', () => {
    render(<Button isLoading>Salvar</Button>);
    const botao = screen.getByRole('button');
    expect(botao).toBeDisabled();
    expect(screen.getByText('Processando...')).toBeInTheDocument();
    expect(screen.queryByText('Salvar')).not.toBeInTheDocument();
  });

  it('respeita o disabled e nao dispara onClick', () => {
    const onClick = vi.fn();
    render(
      <Button disabled onClick={onClick}>
        Clique
      </Button>,
    );
    const botao = screen.getByRole('button');
    expect(botao).toBeDisabled();
    fireEvent.click(botao);
    expect(onClick).not.toHaveBeenCalled();
  });

  it('dispara onClick quando habilitado', () => {
    const onClick = vi.fn();
    render(<Button onClick={onClick}>Ok</Button>);
    fireEvent.click(screen.getByRole('button'));
    expect(onClick).toHaveBeenCalledTimes(1);
  });

  it('aplica as classes de cada variant', () => {
    const { rerender } = render(<Button variant="secondary">v</Button>);
    expect(screen.getByRole('button').className).toContain('border');

    rerender(<Button variant="ghost">v</Button>);
    expect(screen.getByRole('button').className).toContain('text-sky-600');
  });
});
