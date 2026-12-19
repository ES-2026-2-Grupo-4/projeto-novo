import type { ReactNode } from 'react';
import { Link } from 'react-router';
import { useAuth } from '../../../application/contexts/AuthContext';
import type { UserRole } from '../../../domain/auth.types';
import { Button } from '../ui/Button';
import { ThemeToggle } from '../ui/ThemeToggle';

interface DashboardLayoutProps {
  actions?: ReactNode;
  children: ReactNode;
}

const ROLE_HEADLINE_MAP: Record<UserRole, string> = {
  ORGANIZADOR: 'Painel do Organizador',
  DIRIGENTE: 'Dirigente de Times',
  ARBITRO: 'Painel de Arbitragem',
  ESPECTADOR: 'Área do Torcedor',
};

export function DashboardLayout({ actions, children }: DashboardLayoutProps) {
  const { user, signOut } = useAuth();

  const roleHeadline = user?.perfil ? ROLE_HEADLINE_MAP[user.perfil] : 'Área Logada';

  return (
    <div className="min-h-screen bg-slate-100 text-slate-900 transition-colors dark:bg-slate-950 dark:text-slate-100 flex flex-col">
      {/* Navbar Global */}
      <header className="border-b border-slate-200 bg-white/90 backdrop-blur-xs dark:border-slate-800 dark:bg-slate-900/90 sticky top-0 z-20">
        <div className="mx-auto flex max-w-6xl items-center justify-between gap-4 px-4 sm:px-6 py-3.5">
          <Link to="/dashboard" className="flex items-center gap-2.5">
            <div className="h-8 w-8 rounded-lg bg-sky-600 dark:bg-sky-500 flex items-center justify-center font-mono font-bold text-white dark:text-slate-950">
              AU
            </div>
            <div className="flex items-baseline gap-2">
              <span className="font-bold tracking-tight text-lg text-slate-900 dark:text-white">
                Arena<span className="text-sky-600 dark:text-sky-400">Uni</span>
              </span>
              <span className="hidden sm:inline-block mono-meta text-[10px] font-semibold text-slate-400 dark:text-slate-500">
                Temporada 2026
              </span>
            </div>
          </Link>

          <div className="flex items-center gap-2.5 sm:gap-3">
            <ThemeToggle />
            <Button variant="secondary" onClick={signOut} className="px-3 py-1.5 text-xs">
              <svg
                className="mr-1.5 h-3.5 w-3.5"
                fill="none"
                viewBox="0 0 24 24"
                stroke="currentColor"
                strokeWidth={2}
              >
                <path
                  strokeLinecap="round"
                  strokeLinejoin="round"
                  d="M15.75 9V5.25A2.25 2.25 0 0013.5 3h-6a2.25 2.25 0 00-2.25 2.25v13.5A2.25 2.25 0 007.5 21h6a2.25 2.25 0 002.25-2.25V15m3 0l3-3m0 0l-3-3m3 3H9"
                />
              </svg>
              Sair
            </Button>
          </div>
        </div>
      </header>

      {/* Container Principal em Grid */}
      <main className="mx-auto w-full max-w-6xl flex-1 px-4 sm:px-6 py-6 sm:py-8 space-y-6">
        {/* Linha Superior: Dados do Usuário + Botões de Ação por Papel */}
        <section className="rounded-2xl border border-slate-200 bg-white p-5 sm:p-6 shadow-xs dark:border-slate-800 dark:bg-slate-900">
          <div className="flex flex-col gap-4 md:flex-row md:items-center md:justify-between">
            <div className="flex items-start sm:items-center gap-3.5">
              <div className="flex h-11 w-11 shrink-0 items-center justify-center rounded-xl bg-sky-100 text-sky-700 dark:bg-sky-500/10 dark:text-sky-400 font-bold text-base">
                {user?.nome?.charAt(0).toUpperCase() ?? 'U'}
              </div>
              <div className="min-w-0">
                <span className="inline-flex items-center gap-1.5 mono-meta text-[11px] font-semibold text-sky-600 dark:text-sky-400">
                  <span className="h-1.5 w-1.5 rounded-full bg-sky-500" />
                  {roleHeadline}
                </span>
                <h1 className="truncate text-xl sm:text-2xl font-bold tracking-tight text-slate-900 dark:text-white">
                  {user?.nome ?? 'Usuário'}
                </h1>
                <p className="mono-meta text-[10px] text-slate-400 dark:text-slate-500 mt-0.5 truncate">
                  {user?.email}
                </p>
              </div>
            </div>

            {actions && (
              <div className="flex flex-col sm:flex-row items-stretch sm:items-center gap-2.5 pt-2 md:pt-0 border-t md:border-t-0 border-slate-100 dark:border-slate-800">
                {actions}
              </div>
            )}
          </div>
        </section>

        {/* Conteúdo Específico da Tela */}
        {children}
      </main>
    </div>
  );
}