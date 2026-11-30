import { useAuth } from "../../application/contexts/AuthContext";
import { Button } from "../components/ui/Button";
import { ThemeToggle } from "../components/ui/ThemeToggle";

export function DashboardPlaceholder() {
  const { user, signOut } = useAuth();

  return (
    <div className="min-h-screen bg-slate-100 text-slate-900 dark:bg-slate-950 dark:text-slate-100">
      <header className="border-b border-slate-200 bg-white dark:border-slate-800 dark:bg-slate-900">
        <div className="mx-auto flex max-w-6xl items-center justify-between px-6 py-4">
          <span className="font-bold text-lg">
            Arena<span className="text-sky-600 dark:text-sky-400">Uni</span> — Área Logada
          </span>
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
          <span className="inline-block rounded-full bg-sky-100 px-3 py-1 text-xs font-semibold text-sky-700 dark:bg-sky-500/10 dark:text-sky-400">
            Rota Protegida Ativa
          </span>
          <h1 className="mt-4 text-2xl font-bold">Olá, {user?.name ?? "Atleta"}!</h1>
          <p className="mt-2 text-sm text-slate-600 dark:text-slate-400">
            Autenticação concluída com sucesso. Esta tela placeholder valida que o token JWT e a proteção de rotas estão
            operando corretamente.
          </p>

          <div className="mt-6 rounded-xl bg-slate-50 p-4 font-mono text-xs text-slate-700 dark:bg-slate-950 dark:text-slate-300">
            <pre>{JSON.stringify(user, null, 2)}</pre>
          </div>
        </div>
      </main>
    </div>
  );
}
