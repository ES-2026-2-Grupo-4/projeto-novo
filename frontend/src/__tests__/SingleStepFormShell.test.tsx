import { describe, it, expect, vi } from 'vitest';
import { render, screen } from '@testing-library/react';
import { MemoryRouter } from 'react-router';

vi.mock('../application/contexts/AuthContext', () => ({
  useAuth: () => ({ user: { nome: 'Vitor', email: 'v@x', perfil: 'ORGANIZADOR' }, signOut: vi.fn() }),
}));
vi.mock('../presentation/components/ui/ThemeToggle', () => ({
  ThemeToggle: () => <button>tema</button>,
}));

import { SingleStepFormShell } from '../presentation/components/dashboard/SingleStepFormShell';

describe('SingleStepFormShell', () => {
  it('renderiza tag, título, subtítulo, aside e children', () => {
    render(
      <MemoryRouter>
        <SingleStepFormShell
          tag="Nova Equipe"
          title="Cadastrar time"
          subtitle="Preencha os dados"
          asideTitle="Dicas"
          asideDescription="Leia antes de enviar"
          asideTips={['Use sigla curta', 'Confira a modalidade']}
        >
          <form>campo do formulário</form>
        </SingleStepFormShell>
      </MemoryRouter>,
    );
    expect(screen.getByText('Nova Equipe')).toBeInTheDocument();
    expect(screen.getByText('Cadastrar time')).toBeInTheDocument();
    expect(screen.getByText('Preencha os dados')).toBeInTheDocument();
    expect(screen.getByText('Dicas')).toBeInTheDocument();
    expect(screen.getByText('Leia antes de enviar')).toBeInTheDocument();
    expect(screen.getByText('Use sigla curta')).toBeInTheDocument();
    expect(screen.getByText('Confira a modalidade')).toBeInTheDocument();
    expect(screen.getByText('campo do formulário')).toBeInTheDocument();
  });

  it('usa o backLabel padrão quando não informado', () => {
    render(
      <MemoryRouter>
        <SingleStepFormShell
          tag="t"
          title="x"
          subtitle="s"
          asideTitle="a"
          asideDescription="d"
          asideTips={[]}
        >
          <div />
        </SingleStepFormShell>
      </MemoryRouter>,
    );
    expect(screen.getByText('Voltar ao painel')).toBeInTheDocument();
  });
});
