import { useState, type FormEvent } from "react";
import { Link, useNavigate, useSearchParams } from "react-router";
import { authService } from "../../application/services/authService";
import { Button } from "../components/ui/Button";
import { Input } from "../components/ui/Input";
import { ThemeToggle } from "../components/ui/ThemeToggle";

export function VerifyAccountPage() {
  const [searchParams] = useSearchParams();
  const navigate = useNavigate();

  const [email, setEmail] = useState(searchParams.get("email") ?? "");
  const [code, setCode] = useState("");
  const [error, setError] = useState<string | null>(null);
  const [isLoading, setIsLoading] = useState(false);

  async function handleSubmit(event: FormEvent) {
    event.preventDefault();
    setError(null);
    setIsLoading(true);

    try {
      await authService.verifyAccount({ email, code: code.trim() });
      navigate("/login", {
        state: { verifiedMessage: "Conta ativada com sucesso! Faça login para continuar." },
      });
    } catch (err) {
      setError(err instanceof Error ? err.message : "Código de verificação inválido ou expirado.");
    } finally {
      setIsLoading(false);
    }
  }

  return (
    <div className="min-h-screen bg-slate-100 text-slate-900 dark:bg-slate-950 dark:text-slate-100 flex flex-col">
      <header className="w-full max-w-6xl mx-auto px-6 py-5 flex justify-end">
        <ThemeToggle />
      </header>

      <main className="flex-1 flex items-center justify-center px-4">
        <div className="w-full max-w-md rounded-2xl border border-slate-200 bg-white p-8 shadow-lg dark:border-slate-800 dark:bg-slate-900">
          <div className="mb-6">
            <span className="inline-block rounded-md bg-sky-100 px-2.5 py-1 mono-meta text-[11px] font-semibold text-sky-700 dark:bg-sky-500/10 dark:text-sky-400">
              Ativação de Conta
            </span>
            <h1 className="mt-3 text-2xl font-bold tracking-tight text-slate-900 dark:text-white">Verifique seu e-mail</h1>
            <p className="mt-1 text-sm text-slate-500 dark:text-slate-400">Insira o código numérico de 6 dígitos enviado para o seu endereço de e-mail.</p>
          </div>

          {/* <div className="mb-4 rounded-lg border border-sky-200 bg-sky-50/80 p-3 text-xs text-sky-800 dark:border-sky-900/50 dark:bg-sky-950/40 dark:text-sky-300">
            <span className="mono-meta font-bold">Ambiente Mock:</span> Utilize o código <code className="mono-meta font-bold underline">ARENA26</code> para ativar sua conta.
          </div> */}
          <form onSubmit={handleSubmit} className="space-y-4">
            {error && (
              <div className="rounded-lg border border-red-200 bg-red-50 p-3 text-xs text-red-700 dark:border-red-900/50 dark:bg-red-950/50 dark:text-red-300">{error}</div>
            )}

            <Input label="E-mail cadastrado" type="email" required value={email} onChange={(e) => setEmail(e.target.value)} />

            <Input
              label="Código de verificação"
              helperText="6 dígitos (veja o console do backend em dev)"
              type="text"
              required
              maxLength={6}
              placeholder="000000"
              className="mono-meta tracking-widest"
              value={code}
              onChange={(e) => setCode(e.target.value)}
            />

            <Button type="submit" isLoading={isLoading} className="w-full">
              Confirmar e acessar sistema
            </Button>
          </form>

          <div className="mt-6 text-center">
            <Link to="/login" className="mono-meta text-[11px] font-medium text-slate-500 hover:text-sky-600 dark:text-slate-400 dark:hover:text-sky-400">
              Voltar para o login
            </Link>
          </div>
        </div>
      </main>
    </div>
  );
}
