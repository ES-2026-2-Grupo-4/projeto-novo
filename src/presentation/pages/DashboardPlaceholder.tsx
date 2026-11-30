import { useAuth } from '../../application/contexts/AuthContext';
import { authService } from '../../application/services/authService';
import { Button } from '../components/ui/Button';
import { ThemeToggle } from '../components/ui/ThemeToggle';

export function DashboardPlaceholder() {
  const { user, signOut } = useAuth();
  const onboardingData = authService.getPendingOnboarding();

  return (
    <div className="min-h-screen bg-slate-100 text-slate-900 dark:bg-slate-950 dark:text-slate-100">
      <header className="border-b border-slate-200 bg-white dark:border-slate-800 dark:bg-slate-900">
        <div className="mx-auto flex max-w-6xl items-center justify-between px-6 py-4">
          <div className="flex items-center gap-3">
            <span className="font-bold text-lg tracking-tight">
              Arena<span className="text-sky-600 dark:text-sky-400">Uni</span>
            </span>
            <span className="rounded-md bg-slate-100 px-2 py-0.5 mono-meta text-[10px] font-semibold text-slate-600 dark:bg-slate-800 dark:text-slate-400">
              Área Logada
            </span>
          </div>
          <div className="flex items-center gap-3">
            <ThemeToggle />
            <Button variant="secondary" onClick={signOut}>
              Sair
            </Button>
          </div>
        </div>
      </header>

      <main className="mx-auto max-w-4xl px-6 py-12">
        <div className="rounded-2xl border border-slate-200 bg-white p-8 shadow-sm dark:border-slate-800 dark:bg-slate-900">
          <div className="flex flex-wrap items-center justify-between gap-2">
            <span className="inline-block rounded-full bg-sky-100 px-3 py-1 mono-meta text-[11px] font-semibold text-sky-700 dark:bg-sky-500/10 dark:text-sky-400">
              Perfil: {user?.perfil ?? 'N/A'}
            </span>
            <span className="mono-meta text-[11px] text-slate-400 dark:text-slate-500">
              30 NOV 2026 • SESSÃO ATIVA
            </span>
          </div>

          <h1 className="mt-4 text-2xl font-bold tracking-tight">
            Olá, {user?.nome ?? 'Usuário'}!
          </h1>
          <p className="mt-2 text-sm text-slate-600 dark:text-slate-400">
            Autenticação concluída com sucesso. Abaixo estão os dados da sessão e as preferências
            capturadas na etapa de onboarding.
          </p>

          <div className="mt-6 grid grid-cols-1 md:grid-cols-2 gap-4">
            <div className="rounded-xl border border-slate-200 bg-slate-50 p-4 font-mono text-xs text-slate-700 dark:border-slate-800 dark:bg-slate-950 dark:text-slate-300">
              <p className="mono-meta text-[10px] font-semibold text-slate-400 mb-2">
                Usuário Autenticado
              </p>
              <pre className="overflow-x-auto">{JSON.stringify(user, null, 2)}</pre>
            </div>

            <div className="rounded-xl border border-slate-200 bg-slate-50 p-4 font-mono text-xs text-slate-700 dark:border-slate-800 dark:bg-slate-950 dark:text-slate-300">
              <p className="mono-meta text-[10px] font-semibold text-slate-400 mb-2">
                Preferências da Etapa 03
              </p>
              <pre className="overflow-x-auto">
                {JSON.stringify(onboardingData ?? { info: 'Nenhum dado pendente' }, null, 2)}
              </pre>
            </div>
          </div>
        </div>
      </main>
    </div>
  );
}