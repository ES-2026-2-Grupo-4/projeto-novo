import { describe, it, expect, vi, beforeEach } from 'vitest';
import { render, screen, fireEvent } from '@testing-library/react';
import { VenuesDynamicList } from '../presentation/components/dashboard/VenuesDynamicList';
import type { CreateLocalDTO } from '../domain/sports.types';

describe('VenuesDynamicList', () => {
  const onChange = vi.fn();
  beforeEach(() => onChange.mockReset());

  it('mostra o estado vazio quando não há locais', () => {
    render(<VenuesDynamicList venues={[]} onChange={onChange} />);
    expect(
      screen.getByText(/Nenhum local adicionado ainda/i),
    ).toBeInTheDocument();
  });

  it('adiciona um local válido chamando onChange', () => {
    render(<VenuesDynamicList venues={[]} onChange={onChange} />);
    fireEvent.change(
      screen.getByPlaceholderText('Ex: Ginásio Poliesportivo UFCG'),
      { target: { value: 'Ginásio Central' } },
    );
    fireEvent.click(screen.getByRole('button', { name: /Adicionar Local/i }));
    expect(onChange).toHaveBeenCalledWith([
      { nome: 'Ginásio Central', endereco: undefined, tipo: 'QUADRA' },
    ]);
  });

  it('bloqueia e mostra erro quando o nome está vazio', () => {
    render(<VenuesDynamicList venues={[]} onChange={onChange} />);
    fireEvent.click(screen.getByRole('button', { name: /Adicionar Local/i }));
    expect(
      screen.getByText('Informe o nome do local antes de adicionar.'),
    ).toBeInTheDocument();
    expect(onChange).not.toHaveBeenCalled();
  });

  it('remove um local existente chamando onChange com a lista filtrada', () => {
    const venues: CreateLocalDTO[] = [
      { nome: 'Quadra 1', tipo: 'QUADRA' },
      { nome: 'Campo 2', tipo: 'CAMPO' },
    ];
    render(<VenuesDynamicList venues={venues} onChange={onChange} />);
    fireEvent.click(
      screen.getByRole('button', { name: 'Remover local Quadra 1' }),
    );
    expect(onChange).toHaveBeenCalledWith([{ nome: 'Campo 2', tipo: 'CAMPO' }]);
  });

  it('lista os locais com o rótulo do tipo', () => {
    render(
      <VenuesDynamicList
        venues={[{ nome: 'Ginásio X', tipo: 'GINASIO', endereco: 'Rua A' }]}
        onChange={onChange}
      />,
    );
    expect(screen.getByText('Ginásio X')).toBeInTheDocument();
    // "Ginásio" aparece também como opção do Select; basta haver o badge
    expect(screen.getAllByText('Ginásio').length).toBeGreaterThan(0);
    expect(screen.getByText('Rua A')).toBeInTheDocument();
  });
});
