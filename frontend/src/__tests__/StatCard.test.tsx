import { describe, it, expect } from 'vitest';
import { render, screen } from '@testing-library/react';
import { StatCard } from '../presentation/components/dashboard/StatCard';

describe('StatCard', () => {
  it('renderiza label, value e ícone', () => {
    render(
      <StatCard
        label="Times"
        value={5}
        icon={<svg data-testid="icon" />}
      />,
    );
    expect(screen.getByText('Times')).toBeInTheDocument();
    expect(screen.getByText('5')).toBeInTheDocument();
    expect(screen.getByTestId('icon')).toBeInTheDocument();
  });

  it('mostra o meta quando informado', () => {
    render(<StatCard label="Atletas" value="12" meta="ativos" icon={<i />} />);
    expect(screen.getByText('ativos')).toBeInTheDocument();
  });

  it('não renderiza meta quando ausente', () => {
    render(<StatCard label="Staff" value={0} icon={<i />} />);
    expect(screen.queryByText('ativos')).not.toBeInTheDocument();
  });
});
