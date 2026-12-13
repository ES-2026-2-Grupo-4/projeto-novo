import { render, screen, fireEvent } from '@testing-library/react';
import { describe, it, expect, vi } from 'vitest';
import { SelectableCard } from '../presentation/components/ui/SelectableCard';

describe('SelectableCard', () => {
  it('renderiza titulo, descricao e badge', () => {
    render(
      <SelectableCard
        title="Futsal"
        description="5 jogadores"
        badge="MODALIDADE"
        selected={false}
        onClick={() => {}}
      />,
    );
    expect(screen.getByText('Futsal')).toBeInTheDocument();
    expect(screen.getByText('5 jogadores')).toBeInTheDocument();
    expect(screen.getByText('MODALIDADE')).toBeInTheDocument();
  });

  it('reflete o estado no aria-pressed', () => {
    const { rerender } = render(
      <SelectableCard title="A" selected={false} onClick={() => {}} />,
    );
    expect(screen.getByRole('button')).toHaveAttribute('aria-pressed', 'false');

    rerender(<SelectableCard title="A" selected={true} onClick={() => {}} />);
    expect(screen.getByRole('button')).toHaveAttribute('aria-pressed', 'true');
  });

  it('dispara onClick', () => {
    const onClick = vi.fn();
    render(<SelectableCard title="A" selected={false} onClick={onClick} />);
    fireEvent.click(screen.getByRole('button'));
    expect(onClick).toHaveBeenCalledTimes(1);
  });

  it('mostra o check (svg) apenas quando selecionado', () => {
    const { container, rerender } = render(
      <SelectableCard title="A" selected={false} onClick={() => {}} />,
    );
    expect(container.querySelector('svg')).toBeNull();

    rerender(<SelectableCard title="A" selected={true} onClick={() => {}} />);
    expect(container.querySelector('svg')).not.toBeNull();
  });
});
