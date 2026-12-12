import { Link } from "react-router";
import { useAuth } from "../../../application/contexts/AuthContext";

interface LandingHeroSectionProps {
  activeCount: number;
  totalMatchesCount: number;
}

export function LandingHeroSection({ activeCount, totalMatchesCount }: LandingHeroSectionProps) {
  const { isAuthenticated } = useAuth();

  return (
    <section className="relative overflow-hidden border-b border-slate-200 bg-white dark:border-slate-800 dark:bg-slate-900">
      {/* Grade decorativa sutil no plano de fundo */}
      <div
        aria-hidden="true"
        className="pointer-events-none absolute inset-0 bg-[radial-gradient(#0284c7_1px,transparent_1px)] [background-size:24px_24px] opacity-[0.06] dark:opacity-[0.12]"
      />

      <div className="relative mx-auto max-w-7xl px-4 py-14 sm:px-6 sm:py-20 lg:px-8">
        <div className="grid grid-cols-1 lg:grid-cols-12 gap-10 items-center">
          {/* Coluna de Texto Principal */}
          <div className="lg:col-span-7 space-y-6">
            <div className="inline-flex items-center gap-2 rounded-full border border-sky-200 bg-sky-50 px-3.5 py-1 dark:border-sky-500/30 dark:bg-sky-500/10">
              <span className="h-2 w-2 rounded-full bg-emerald-500 animate-pulse" />
              <span className="mono-meta text-[10px] font-bold text-sky-700 dark:text-sky-300">Plataforma Oficial de Competições Amadoras & Universitárias</span>
            </div>

            <h1 className="text-3xl sm:text-5xl font-extrabold tracking-tight text-slate-900 dark:text-white leading-[1.12]">
              Organize campeonatos, gerencie elencos e acompanhe cada lance em tempo real.
            </h1>

            <p className="max-w-2xl text-base sm:text-lg leading-relaxed text-slate-600 dark:text-slate-400">
              Centralize inscrições de equipes, tabelas de pontos corridos, chaveamentos eliminatórios e súmulas em um único ecossistema pensado para ligas universitárias, torneios
              regionais e torcedores.
            </p>

            <div className="flex flex-wrap items-center gap-3 pt-2">
              <a
                href="#campeonatos-ativos"
                className="inline-flex items-center justify-center gap-2 rounded-xl bg-sky-600 px-6 py-3.5 text-sm font-semibold text-white shadow-xs transition-colors hover:bg-sky-500 dark:bg-sky-500 dark:text-slate-950 dark:hover:bg-sky-400"
              >
                <span>Ver Campeonatos Ativos</span>
                <svg className="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={2}>
                  <path strokeLinecap="round" strokeLinejoin="round" d="M19.5 13.5L12 21m0 0l-7.5-7.5M12 21V3" />
                </svg>
              </a>

              {isAuthenticated ? (
                <Link
                  to="/dashboard"
                  className="inline-flex items-center justify-center gap-2 rounded-xl border border-slate-300 bg-white px-6 py-3.5 text-sm font-semibold text-slate-800 transition-colors hover:bg-slate-50 dark:border-slate-700 dark:bg-slate-800 dark:text-slate-100 dark:hover:bg-slate-700"
                >
                  Acessar Meu Painel
                </Link>
              ) : (
                <a
                  href="#participe"
                  className="inline-flex items-center justify-center gap-2 rounded-xl border border-slate-300 bg-white px-6 py-3.5 text-sm font-semibold text-slate-800 transition-colors hover:bg-slate-50 dark:border-slate-700 dark:bg-slate-800 dark:text-slate-100 dark:hover:bg-slate-700"
                >
                  Criar Conta Gratuita
                </a>
              )}
            </div>
          </div>

          {/* Card de Métricas e Pilares do Ecossistema */}
          <div className="lg:col-span-5">
            <div className="rounded-2xl border border-slate-200 bg-slate-50/80 p-6 sm:p-7 shadow-xs dark:border-slate-800 dark:bg-slate-950/60 space-y-5">
              <div className="flex items-center justify-between border-b border-slate-200 pb-4 dark:border-slate-800">
                <div>
                  <span className="mono-meta text-[10px] font-semibold text-sky-600 dark:text-sky-400">Panorama ao Vivo</span>
                  <h2 className="text-base font-bold text-slate-900 dark:text-white">Temporada 2026</h2>
                </div>
                <span className="rounded-md border border-emerald-200 bg-emerald-50 px-2.5 py-1 mono-meta text-[10px] font-bold text-emerald-700 dark:border-emerald-500/30 dark:bg-emerald-500/10 dark:text-emerald-400">
                  Sistema Ativo
                </span>
              </div>

              <div className="grid grid-cols-2 gap-3.5">
                <div className="rounded-xl border border-slate-200 bg-white p-4 dark:border-slate-800 dark:bg-slate-900">
                  <span className="mono-meta text-[10px] text-slate-400">Torneios Ativos</span>
                  <p className="mt-1 font-mono text-2xl font-extrabold text-sky-600 dark:text-sky-400">{String(activeCount).padStart(2, "0")}</p>
                </div>
                <div className="rounded-xl border border-slate-200 bg-white p-4 dark:border-slate-800 dark:bg-slate-900">
                  <span className="mono-meta text-[10px] text-slate-400">Partidas Registradas</span>
                  <p className="mt-1 font-mono text-2xl font-extrabold text-emerald-600 dark:text-emerald-400">{String(totalMatchesCount).padStart(2, "0")}</p>
                </div>
              </div>

              <ul className="space-y-2.5 pt-1 text-xs text-slate-600 dark:text-slate-300">
                <li className="flex items-center gap-2.5">
                  <span className="h-1.5 w-1.5 rounded-full bg-sky-500 shrink-0" />
                  <span>Classificação automatizada para Pontos Corridos e Fase de Grupos</span>
                </li>
                <li className="flex items-center gap-2.5">
                  <span className="h-1.5 w-1.5 rounded-full bg-sky-500 shrink-0" />
                  <span>Chaveamento visual progressivo das oitavas até a grande final</span>
                </li>
                <li className="flex items-center gap-2.5">
                  <span className="h-1.5 w-1.5 rounded-full bg-sky-500 shrink-0" />
                  <span>Homologação de elencos, locais de jogo e súmulas digitais</span>
                </li>
              </ul>
            </div>
          </div>
        </div>
      </div>
    </section>
  );
}
