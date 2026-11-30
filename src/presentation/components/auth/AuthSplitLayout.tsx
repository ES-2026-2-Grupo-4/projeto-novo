import type { ReactNode } from "react";
import { ThemeToggle } from "../ui/ThemeToggle";

interface AuthSplitLayoutProps {
  formTitle: string;
  formSubtitle: string;
  children: ReactNode;
}

const PLATFORM_STATS = [
  { label: "Atletas Inscritos", value: "1.420+" },
  { label: "Equipes Universitárias", value: "68" },
  { label: "Modalidades Ativas", value: "12" },
  { label: "Partidas Registradas", value: "340" },
];

export function AuthSplitLayout({ formTitle, formSubtitle, children }: AuthSplitLayoutProps) {
  return (
    <div className="min-h-screen bg-slate-100 text-slate-900 transition-colors dark:bg-slate-950 dark:text-slate-100 flex flex-col">
      {/* Barra superior com switch de tema */}
      <header className="w-full max-w-6xl mx-auto px-6 py-5 flex items-center justify-between">
        <div className="flex items-center gap-2.5">
          <div className="h-8 w-8 rounded-lg bg-sky-600 dark:bg-sky-500 flex items-center justify-center font-bold text-white dark:text-slate-950">
            A
          </div>
          <span className="font-bold tracking-tight text-lg text-slate-900 dark:text-white">
            Arena<span className="text-sky-600 dark:text-sky-400">Uni</span>
          </span>
        </div>

        <ThemeToggle />
      </header>

      {/* Container Central com os 2 Cards */}
      <main className="flex-1 flex items-center justify-center px-4 py-8">
        <div className="w-full max-w-5xl grid grid-cols-1 lg:grid-cols-2 gap-6 items-stretch">
          {/* Card Esquerdo: Boas-vindas e Estatísticas */}
          <section className="rounded-2xl border border-sky-200/70 bg-gradient-to-br from-sky-600 to-sky-800 p-8 sm:p-10 text-white shadow-lg dark:border-slate-800 dark:from-slate-900 dark:to-slate-900 flex flex-col justify-between">
            <div className="space-y-4">
              <span className="inline-block rounded-full bg-white/15 px-3 py-1 text-xs font-semibold uppercase tracking-wider text-sky-100 dark:bg-sky-500/10 dark:text-sky-400">
                Esportes Amadores & Universitários
              </span>
              <h1 className="text-2xl sm:text-3xl font-bold leading-tight">
                Organize campeonatos, gerencie atléticas e acompanhe resultados em tempo real.
              </h1>
              <p className="text-sm sm:text-base text-sky-100/90 dark:text-slate-400 leading-relaxed">
                Bem-vindo à plataforma experimental de gestão esportiva acadêmica. Conecte equipes, reserve horários de
                quadra e centralize súmulas digitais.
              </p>
            </div>

            <div className="mt-8 pt-6 border-t border-white/15 dark:border-slate-800">
              <p className="text-xs font-medium uppercase tracking-wider text-sky-200 dark:text-slate-500 mb-4">
                Indicadores da Temporada (Ambiente Experimental)
              </p>
              <div className="grid grid-cols-2 gap-4">
                {PLATFORM_STATS.map((stat) => (
                  <div key={stat.label} className="rounded-xl bg-white/10 p-3.5 backdrop-blur-xs dark:bg-slate-800/60">
                    <p className="text-xl sm:text-2xl font-bold text-white dark:text-sky-400">{stat.value}</p>
                    <p className="text-xs text-sky-100 dark:text-slate-400 mt-0.5">{stat.label}</p>
                  </div>
                ))}
              </div>
            </div>
          </section>

          {/* Card Direito: Formulário Web */}
          <section className="rounded-2xl border border-slate-200 bg-white p-8 sm:p-10 shadow-lg dark:border-slate-800 dark:bg-slate-900 flex flex-col justify-center">
            <div className="mb-6">
              <h2 className="text-2xl font-bold text-slate-900 dark:text-white">{formTitle}</h2>
              <p className="text-sm text-slate-500 dark:text-slate-400 mt-1">{formSubtitle}</p>
            </div>

            {children}
          </section>
        </div>
      </main>
    </div>
  );
}
