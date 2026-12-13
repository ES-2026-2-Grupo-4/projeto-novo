import { describe, it, expect, vi } from 'vitest';
import { render, screen } from '@testing-library/react';

vi.mock('../presentation/components/ui/ThemeToggle', () => ({
  ThemeToggle: () => <button>tema</button>,
}));

import { AuthSplitLayout } from '../presentation/components/auth/AuthSplitLayout';

describe('AuthSplitLayout', () => {
  it('renderiza título, subtítulo, tag padrão e children', () => {
    render(
      <AuthSplitLayout formTitle="Entrar" formSubtitle="Acesse sua conta">
        <form>campo</form>
      </AuthSplitLayout>,
    );
    expect(screen.getByText('Entrar')).toBeInTheDocument();
    expect(screen.getByText('Acesse sua conta')).toBeInTheDocument();
    expect(screen.getByText('Acesso ao Sistema')).toBeInTheDocument();
    expect(screen.getByText('campo')).toBeInTheDocument();
  });

  it('respeita um formTag customizado e exibe os indicadores', () => {
    render(
      <AuthSplitLayout formTag="Nova Conta" formTitle="Cadastro" formSubtitle="sub">
        <div />
      </AuthSplitLayout>,
    );
    expect(screen.getByText('Nova Conta')).toBeInTheDocument();
    expect(screen.getByText('1.420+')).toBeInTheDocument();
    expect(screen.getByText('Equipes Ativas')).toBeInTheDocument();
  });
});
