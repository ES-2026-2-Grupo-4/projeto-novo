import { render, screen, fireEvent } from '@testing-library/react';
import { describe, it, expect, vi } from 'vitest';
import { Modal } from '../presentation/components/ui/Modal';

describe('Modal', () => {
  it('nao renderiza nada quando fechado', () => {
    const { container } = render(
      <Modal isOpen={false} onClose={() => {}} title="X" />,
    );
    expect(container).toBeEmptyDOMElement();
  });

  it('renderiza titulo, tag, descricao, children e footer quando aberto', () => {
    render(
      <Modal
        isOpen
        onClose={() => {}}
        tag="AVISO"
        title="Confirmar"
        description="Tem certeza?"
        footer={<button>Confirmar acao</button>}
      >
        <p>corpo do modal</p>
      </Modal>,
    );
    expect(screen.getByRole('dialog')).toBeInTheDocument();
    expect(screen.getByText('AVISO')).toBeInTheDocument();
    expect(screen.getByRole('heading', { name: 'Confirmar' })).toBeInTheDocument();
    expect(screen.getByText('Tem certeza?')).toBeInTheDocument();
    expect(screen.getByText('corpo do modal')).toBeInTheDocument();
    expect(screen.getByRole('button', { name: 'Confirmar acao' })).toBeInTheDocument();
  });

  it('fecha pelo botao X', () => {
    const onClose = vi.fn();
    render(<Modal isOpen onClose={onClose} title="X" />);
    fireEvent.click(screen.getByRole('button', { name: 'Fechar modal' }));
    expect(onClose).toHaveBeenCalledTimes(1);
  });

  it('fecha ao apertar Escape', () => {
    const onClose = vi.fn();
    render(<Modal isOpen onClose={onClose} title="X" />);
    fireEvent.keyDown(document, { key: 'Escape' });
    expect(onClose).toHaveBeenCalledTimes(1);
  });
});
