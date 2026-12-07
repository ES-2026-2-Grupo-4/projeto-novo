import { useState } from "react";
import { Link } from "react-router";
import type { PublicChampionshipOverview } from "../../../application/services/publicChampionshipService";
import { FORMATO_DISPUTA_OPTIONS, MODALIDADE_LABELS, STATUS_CAMPEONATO_LABELS } from "../../../domain/sports.types";
import { ChampionshipCompetitionSection } from "../dashboard/ChampionshipCompetitionSection";

interface PublicChampionshipsSectionProps {
  items: PublicChampionshipOverview[];
  isLoading: boolean;
}

function formatDateBR(isoDate: string): string {
  const [year, month, day] = isoDate.split("-");
  if (!year || !month || !day) return isoDate;
  return `${day}/${month}/${year}`;
}

export function PublicChampionshipsSection({ items, isLoading }: PublicChampionshipsSectionProps) {
  const [selectedIndex, setSelectedIndex] = useState(0);

  const safeIndex = selectedIndex < items.length ? selectedIndex : 0;
  const current = items[safeIndex];

  return (
    <section id="campeonatos-ativos" className="mx-auto max-w-7xl px-4 py-14 sm:px-6 sm:py-16 lg:px-8 space-y-8">
      {/* Cabeçalho da Seção */}
      <div className="flex flex-col md:flex-row md:items-end justify-between gap-4">
        <div className="space-y-1.5">
          <span className="mono-meta text-[11px] font-bold text-sky-600 dark:text-sky-400">Competições em Andamento</span>
          <h2 className="text-2xl sm:text-3xl font-bold tracking-tight text-slate-900 dark:text-white">Campeonatos Ativos & Classificações</h2>
          <p className="text-sm text-slate-600 dark:text-slate-400 max-w-2xl">
            Selecione um campeonato abaixo para conferir a tabela atualizada, resultados das rodadas e o chaveamento eliminatório.
          </p>
        </div>
      </div>

      {isLoading ? (
        <div className="space-y-4">
          <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
            {[1, 2, 3].map((n) => (
              <div key={n} className="h-28 animate-pulse rounded-2xl border border-slate-200 bg-white dark:border-slate-800 dark:bg-slate-900" />
            ))}
          </div>
          <div className="h-80 animate-pulse rounded-2xl border border-slate-200 bg-white dark:border-slate-800 dark:bg-slate-900" />
        </div>
      ) : items.length === 0 ? (
        <div className="rounded-2xl border border-dashed border-slate-300 bg-white p-12 text-center dark:border-slate-800 dark:bg-slate-900 space-y-2">
          <p className="text-base font-bold text-slate-900 dark:text-white">Nenhum campeonato ativo no momento</p>
          <p className="text-xs text-slate-500 dark:text-slate-400 max-w-md mx-auto">Novas competições serão publicadas em breve pelos organizadores credenciados.</p>
        </div>
      ) : (
        <div className="space-y-6">
          {/* Cards Seletores dos Campeonatos Ativos */}
          <div role="tablist" aria-label="Selecionar campeonato ativo" className="grid grid-cols-1 md:grid-cols-3 gap-4">
            {items.map((item, idx) => {
              const isSelected = idx === safeIndex;
              const formatTitle = FORMATO_DISPUTA_OPTIONS.find((f) => f.value === item.championship.formato)?.title ?? item.championship.formato;

              return (
                <button
                  key={item.championship.id}
                  type="button"
                  role="tab"
                  aria-selected={isSelected}
                  onClick={() => setSelectedIndex(idx)}
                  className={`text-left rounded-2xl border p-5 transition-all ${
                    isSelected
                      ? "border-sky-600 bg-white ring-2 ring-sky-500/20 shadow-sm dark:border-sky-400 dark:bg-slate-900"
                      : "border-slate-200 bg-white/80 hover:border-slate-300 hover:bg-white dark:border-slate-800 dark:bg-slate-900/60 dark:hover:border-slate-700 dark:hover:bg-slate-900"
                  }`}
                >
                  <div className="flex items-center justify-between gap-2">
                    <span className="rounded bg-sky-100 px-2 py-0.5 mono-meta text-[10px] font-bold text-sky-700 dark:bg-sky-500/15 dark:text-sky-300">
                      {MODALIDADE_LABELS[item.championship.modalidade]}
                    </span>
                    <span className="mono-meta text-[10px] font-semibold text-emerald-600 dark:text-emerald-400">{STATUS_CAMPEONATO_LABELS[item.championship.status]}</span>
                  </div>

                  <h3 className="mt-3 text-base font-bold text-slate-900 dark:text-white line-clamp-1">{item.championship.nome}</h3>

                  <div className="mt-3 flex items-center justify-between text-xs text-slate-500 dark:text-slate-400 border-t border-slate-100 pt-2.5 dark:border-slate-800">
                    <span>{formatTitle}</span>
                    <span className="mono-meta text-[10px] font-semibold text-slate-700 dark:text-slate-300">
                      {item.championship.vagasOcupadas}/{item.championship.maxTimes} equipes
                    </span>
                  </div>
                </button>
              );
            })}
          </div>

          {/* Painel de Visualização do Campeonato Selecionado */}
          {current && (
            <div className="rounded-2xl border border-slate-200 bg-white p-6 sm:p-8 shadow-xs dark:border-slate-800 dark:bg-slate-900 space-y-6">
              {/* Cabeçalho Contextual do Torneio Selecionado */}
              <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 border-b border-slate-100 pb-5 dark:border-slate-800">
                <div className="space-y-1">
                  <div className="flex flex-wrap items-center gap-2">
                    <span className="mono-meta text-[10px] font-bold text-sky-600 dark:text-sky-400">{MODALIDADE_LABELS[current.championship.modalidade]}</span>
                    <span className="text-slate-300 dark:text-slate-700">•</span>
                    <span className="mono-meta text-[10px] text-slate-500 dark:text-slate-400">
                      {formatDateBR(current.championship.dataInicio)} até {formatDateBR(current.championship.dataFim)}
                    </span>
                  </div>
                  <h3 className="text-xl font-bold tracking-tight text-slate-900 dark:text-white">{current.championship.nome}</h3>
                  {current.championship.descricao && <p className="text-xs sm:text-sm text-slate-600 dark:text-slate-400 max-w-3xl">{current.championship.descricao}</p>}
                </div>

                {current.championship.premiacao && (
                  <div className="rounded-xl border border-amber-200/80 bg-amber-50/70 px-4 py-2.5 dark:border-amber-500/30 dark:bg-amber-500/10 shrink-0">
                    <span className="block mono-meta text-[9px] font-bold text-amber-700 dark:text-amber-300">Premiação Oficial</span>
                    <span className="text-xs font-bold text-slate-900 dark:text-white">{current.championship.premiacao}</span>
                  </div>
                )}
              </div>

              {/* Tabela de Classificação / Chaveamento / Abas Híbridas */}
              <ChampionshipCompetitionSection formato={current.championship.formato} competition={current.competition} />

              {/* Rodapé discreto com link de participação */}
              <div className="flex flex-col sm:flex-row items-center justify-between gap-3 border-t border-slate-100 pt-4 text-xs text-slate-500 dark:border-slate-800 dark:text-slate-400">
                <span>Deseja inscrever uma equipe ou acompanhar detalhes completos da competição?</span>
                <Link to="/register" className="inline-flex items-center gap-1 font-semibold text-sky-600 hover:text-sky-500 dark:text-sky-400">
                  <span>Participar desta temporada</span>
                  <svg className="h-3.5 w-3.5" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={2}>
                    <path strokeLinecap="round" strokeLinejoin="round" d="M13.5 4.5L21 12m0 0l-7.5 7.5M21 12H3" />
                  </svg>
                </Link>
              </div>
            </div>
          )}
        </div>
      )}
    </section>
  );
}
