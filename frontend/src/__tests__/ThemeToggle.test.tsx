import { render, screen, fireEvent } from '@testing-library/react';
import { describe, it, expect, vi, beforeEach } from 'vitest';

const { state } = vi.hoisted(() => ({
  state: { theme: 'light' as 'light' | 'dark', toggleTheme: vi.fn() },
}));

vi.mock('../application/contexts/ThemeContext', () => ({
  useTheme: () => state,
}));

import { ThemeToggle } from '../presentation/components/ui/ThemeToggle';

describe('ThemeToggle', () => {
  beforeEach(() => {
    state.toggleTheme.mockClear();
  });

  it('mostra "Tema Claro" no tema claro', () => {
    state.theme = 'light';
    render(<ThemeToggle />);
    expect(screen.getByText('Tema Claro')).toBeInTheDocument();
  });

  it('mostra "Tema Escuro" no tema escuro', () => {
    state.theme = 'dark';
    render(<ThemeToggle />);
    expect(screen.getByText('Tema Escuro')).toBeInTheDocument();
  });

  it('dispara toggleTheme ao clicar', () => {
    state.theme = 'light';
    render(<ThemeToggle />);
    fireEvent.click(screen.getByRole('button', { name: 'Alternar tema claro e escuro' }));
    expect(state.toggleTheme).toHaveBeenCalledTimes(1);
  });
});
