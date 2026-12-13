import { useState } from "react";
import { DashboardLayout } from "./DashboardLayout";
import { StatCard } from "./StatCard";

type RefereeTab = "ESCALAS" | "SUMULAS_PENDENTES" | "HISTORICO";

const REFEREE_TABS: { id: RefereeTab; label: string; badge?: string }[] = [
  { id: "ESCALAS", label: "Partidas Escaladas", badge: "Em breve" },
  { id: "SUMULAS_PENDENTES", label: "Súmulas Pendentes", badge: "Em breve" },
  { id: "HISTORICO", label: "Histórico de Jogos", badge: "Em breve" },
];

export function RefereeDashboardView() {
  const [activeTab, setActiveTab] = useState<RefereeTab>("ESCALAS");

  return (
    <DashboardLayout>
      {/* Grid de Cards com Indicadores Relevantes para o Árbitro */}
      <section aria-label="Indicadores do árbitro" className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
        <StatCard
          label="Partidas Escaladas"
          value={0}
          meta="Designadas"
          accent="sky"
          icon={
            <svg className="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={2}>
              <path
                strokeLinecap="round"
                strokeLinejoin="round"
                d="M6.75 3v2.25M17.25 3v2.25M3 18.75V7.5a2.25 2.25 0 012.25-2.25h13.5A2.25 2.25 0 0121 7.5v11.25m-18 0A2.25 2.25 0 005.25 21h13.5A2.25 2.25 0 0021 18.75m-18 0v-7.5A2.25 2.25 0 015.25 9h13.5A2.25 2.25 0 0121 11.25v7.5"
              />
            </svg>
          }
        />

        <StatCard
          label="Súmulas Pendentes"
          value={0}
          meta="Aguardando envio"
          accent="amber"
          icon={
            <svg className="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={2}>
              <path
                strokeLinecap="round"
                strokeLinejoin="round"
                d="M9 12h3.75M9 15h3.75M9 18h3.75m3 .75H18a2.25 2.25 0 002.25-2.25V6.108c0-1.135-.845-2.098-1.976-2.192a48.424 48.424 0 00-1.123-.08m-5.801 0c-.065.21-.1.433-.1.664 0 .414.336.75.75.75h4.5a.75.75 0 00.75-.75 2.25 2.25 0 00-.1-.664m-5.8 0A2.251 2.251 0 0113.5 2.25H15c1.012 0 1.867.668 2.15 1.586m-5.8 0c-.376.023-.75.05-1.124.08C9.095 4.01 8.25 4.973 8.25 6.108V8.25m0 0H4.875c-.621 0-1.125.504-1.125 1.125v11.25c0 .621.504 1.125 1.125 1.125h9.75c.621 0 1.125-.504 1.125-1.125V9.375c0-.621-.504-1.125-1.125-1.125H8.25z"
              />
            </svg>
          }
        />

        <StatCard
          label="Jogos Apitados"
          value={0}
          meta="Temporada 2026"
          accent="emerald"
          icon={
            <svg className="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={2}>
              <path strokeLinecap="round" strokeLinejoin="round" d="M9 12.75L11.25 15 15 9.75M21 12a9 9 0 11-18 0 9 9 0 0118 0z" />
            </svg>
          }
        />

        <StatCard
          label="Próxima Escala"
          value="—"
          meta="Sem jogos"
          accent="slate"
          icon={
            <svg className="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={2}>
              <path strokeLinecap="round" strokeLinejoin="round" d="M12 6v6h4.5m4.5 0a9 9 0 11-18 0 9 9 0 0118 0z" />
            </svg>
          }
        />
      </section>

      {/* Seção Principal do Árbitro com Visualização em Abas */}
      <section className="rounded-2xl border border-slate-200 bg-white shadow-xs dark:border-slate-800 dark:bg-slate-900 overflow-hidden">
        <div
          role="tablist"
          aria-label="Seções de arbitragem"
          className="flex flex-col sm:flex-row border-b border-slate-200 dark:border-slate-800 bg-slate-50/60 dark:bg-slate-950/40"
        >
          {REFEREE_TABS.map((tab) => {
            const isActive = activeTab === tab.id;
            return (
              <button
                key={tab.id}
                role="tab"
                type="button"
                aria-selected={isActive}
                onClick={() => setActiveTab(tab.id)}
                className={`flex items-center justify-between sm:justify-center gap-2 px-5 py-3.5 text-sm font-semibold border-b-2 transition-colors ${
                  isActive
                    ? "border-sky-600 bg-white text-sky-600 dark:border-sky-400 dark:bg-slate-900 dark:text-sky-400"
                    : "border-transparent text-slate-600 hover:text-slate-900 hover:bg-white/60 dark:text-slate-400 dark:hover:text-slate-200 dark:hover:bg-slate-900/40"
                }`}
              >
                <span>{tab.label}</span>
                {tab.badge && (
                  <span className="rounded-md bg-sky-100 px-1.5 py-0.5 mono-meta text-[9px] font-semibold text-sky-700 dark:bg-sky-500/15 dark:text-sky-300">{tab.badge}</span>
                )}
              </button>
            );
          })}
        </div>

        <div role="tabpanel" className="p-5 sm:p-6">
          <div className="rounded-xl border border-dashed border-slate-300 bg-slate-50/50 p-8 text-center dark:border-slate-800 dark:bg-slate-950/40">
            <span className="mono-meta text-[11px] font-semibold text-sky-600 dark:text-sky-400">
              Módulo em Desenvolvimento • {REFEREE_TABS.find((t) => t.id === activeTab)?.label}
            </span>
            <h2 className="mt-2 text-lg font-bold text-slate-900 dark:text-white">{REFEREE_TABS.find((t) => t.id === activeTab)?.label}</h2>
            <p className="mx-auto mt-1.5 max-w-md text-sm text-slate-500 dark:text-slate-400">
              A visualização detalhada desta aba será integrada assim que o fluxo de escalas e súmulas digitais for conectado.
            </p>
          </div>
        </div>
      </section>
    </DashboardLayout>
  );
}
