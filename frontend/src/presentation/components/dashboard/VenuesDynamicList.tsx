import { useState } from "react";
import {
  TIPO_LOCAL_LABELS,
  TIPO_LOCAL_OPTIONS,
  type CreateLocalDTO,
  type TipoLocal,
} from "../../../domain/sports.types";
import { Button } from "../ui/Button";
import { Input } from "../ui/Input";
import { Select } from "../ui/Select";

interface VenuesDynamicListProps {
  venues: CreateLocalDTO[];
  onChange: (updatedVenues: CreateLocalDTO[]) => void;
  disabled?: boolean;
}

export function VenuesDynamicList({ venues, onChange, disabled = false }: VenuesDynamicListProps) {
  const [nome, setNome] = useState("");
  const [endereco, setEndereco] = useState("");
  const [tipo, setTipo] = useState<TipoLocal>("QUADRA");
  const [localError, setLocalError] = useState<string | null>(null);

  function handleAddVenue() {
    setLocalError(null);
    const trimmedNome = nome.trim();
    const trimmedEndereco = endereco.trim();

    if (!trimmedNome) {
      setLocalError("Informe o nome do local antes de adicionar.");
      return;
    }
    if (trimmedNome.length > 120) {
      setLocalError("O nome do local deve ter no máximo 120 caracteres.");
      return;
    }
    if (trimmedEndereco.length > 255) {
      setLocalError("O endereço deve ter no máximo 255 caracteres.");
      return;
    }

    onChange([
      ...venues,
      {
        nome: trimmedNome,
        endereco: trimmedEndereco || undefined,
        tipo,
      },
    ]);

    setNome("");
    setEndereco("");
    setTipo("QUADRA");
  }

  function handleRemoveVenue(indexToRemove: number) {
    onChange(venues.filter((_, index) => index !== indexToRemove));
  }

  return (
    <div className="space-y-4">
      {/* Caixa de inserção de novo local */}
      <div className="rounded-xl border border-slate-200 bg-slate-50/70 p-4 dark:border-slate-800 dark:bg-slate-800/40 space-y-3.5">
        <div className="flex items-center justify-between gap-2">
          <span className="mono-meta text-[10px] font-semibold text-sky-600 dark:text-sky-400">
            Adicionar Local de Jogo • Opcional
          </span>
          <span className="mono-meta text-[10px] text-slate-400 dark:text-slate-500">
            {venues.length} {venues.length === 1 ? "local vinculado" : "locais vinculados"}
          </span>
        </div>

        {localError && (
          <div className="rounded-lg border border-red-200 bg-red-50 p-2.5 text-xs text-red-700 dark:border-red-500/30 dark:bg-red-500/10 dark:text-red-300">
            {localError}
          </div>
        )}

        <div className="grid grid-cols-1 sm:grid-cols-12 gap-3">
          <div className="sm:col-span-8">
            <Input
              label="Nome do local"
              helperText="Máx. 120 chars"
              type="text"
              maxLength={120}
              disabled={disabled}
              placeholder="Ex: Ginásio Poliesportivo UFCG"
              value={nome}
              onChange={(e) => setNome(e.target.value)}
            />
          </div>

          <div className="sm:col-span-4">
            <Select
              label="Tipo"
              disabled={disabled}
              value={tipo}
              onChange={(e) => setTipo(e.target.value as TipoLocal)}
              options={TIPO_LOCAL_OPTIONS}
            />
          </div>
        </div>

        <div className="grid grid-cols-1 sm:grid-cols-12 gap-3 items-end">
          <div className="sm:col-span-8">
            <Input
              label="Endereço"
              helperText="Opcional • Máx. 255 chars"
              type="text"
              maxLength={255}
              disabled={disabled}
              placeholder="Ex: Rua Aprígio Veloso, 882 - Universitário"
              value={endereco}
              onChange={(e) => setEndereco(e.target.value)}
            />
          </div>

          <div className="sm:col-span-4">
            <Button type="button" variant="secondary" disabled={disabled} onClick={handleAddVenue} className="w-full">
              <svg
                className="mr-1.5 h-4 w-4 text-sky-600 dark:text-sky-400"
                fill="none"
                viewBox="0 0 24 24"
                stroke="currentColor"
                strokeWidth={2}
              >
                <path strokeLinecap="round" strokeLinejoin="round" d="M12 4.5v15m7.5-7.5h-15" />
              </svg>
              Adicionar Local
            </Button>
          </div>
        </div>
      </div>

      {/* Lista dinâmica de locais adicionados */}
      {venues.length === 0 ? (
        <div className="rounded-xl border border-dashed border-slate-300 bg-white/50 p-5 text-center dark:border-slate-800 dark:bg-slate-900/40">
          <p className="text-xs text-slate-500 dark:text-slate-400">
            Nenhum local adicionado ainda. Você pode cadastrar o campeonato sem locais e vinculá-los depois.
          </p>
        </div>
      ) : (
        <ul className="space-y-2.5">
          {venues.map((venue, index) => (
            <li
              key={`${venue.nome}-${index}`}
              className="flex flex-col sm:flex-row sm:items-center justify-between gap-3 rounded-xl border border-slate-200 bg-white p-3.5 dark:border-slate-800 dark:bg-slate-900"
            >
              <div className="flex items-start gap-3 min-w-0">
                <div className="flex h-9 w-9 shrink-0 items-center justify-center rounded-lg bg-sky-50 text-sky-600 dark:bg-sky-500/10 dark:text-sky-400">
                  <svg className="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={2}>
                    <path strokeLinecap="round" strokeLinejoin="round" d="M15 10.5a3 3 0 11-6 0 3 3 0 016 0z" />
                    <path
                      strokeLinecap="round"
                      strokeLinejoin="round"
                      d="M19.5 10.5c0 7.142-7.5 11.25-7.5 11.25S4.5 17.642 4.5 10.5a7.5 7.5 0 1115 0z"
                    />
                  </svg>
                </div>

                <div className="min-w-0">
                  <div className="flex flex-wrap items-center gap-2">
                    <p className="truncate text-sm font-semibold text-slate-900 dark:text-white">{venue.nome}</p>
                    <span className="rounded-md bg-sky-100 px-2 py-0.5 mono-meta text-[10px] font-semibold text-sky-700 dark:bg-sky-500/15 dark:text-sky-300">
                      {TIPO_LOCAL_LABELS[venue.tipo]}
                    </span>
                  </div>
                  <p className="truncate text-xs text-slate-500 dark:text-slate-400 mt-0.5">
                    {venue.endereco || "Endereço não informado"}
                  </p>
                </div>
              </div>

              <button
                type="button"
                disabled={disabled}
                onClick={() => handleRemoveVenue(index)}
                aria-label={`Remover local ${venue.nome}`}
                className="self-end sm:self-center inline-flex items-center gap-1.5 rounded-lg px-2.5 py-1.5 text-xs font-medium text-slate-500 transition-colors hover:bg-red-50 hover:text-red-600 dark:text-slate-400 dark:hover:bg-red-500/10 dark:hover:text-red-400"
              >
                <svg className="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={2}>
                  <path
                    strokeLinecap="round"
                    strokeLinejoin="round"
                    d="M14.74 9l-.346 9m-4.788 0L9.26 9m9.968-3.21c.342.052.682.107 1.022.166m-1.022-.165L18.16 19.673a2.25 2.25 0 01-2.244 2.077H8.084a2.25 2.25 0 01-2.244-2.077L4.772 5.79m14.456 0a48.108 48.108 0 00-3.478-.397m-12 .562c.34-.059.68-.114 1.022-.165m0 0a48.11 48.11 0 013.478-.397m7.5 0v-.916c0-1.18-.91-2.164-2.09-2.201a51.964 51.964 0 00-3.32 0c-1.18.037-2.09 1.022-2.09 2.201v.916m7.5 0a48.667 48.667 0 00-7.5 0"
                  />
                </svg>
                <span>Remover</span>
              </button>
            </li>
          ))}
        </ul>
      )}
    </div>
  );
}
