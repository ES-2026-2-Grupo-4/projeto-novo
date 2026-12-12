import { useState, type FormEvent } from "react";
import { Link, useLocation, useNavigate } from "react-router";
import { useAuth } from "../../application/contexts/AuthContext";
import { HttpError } from "../../infrastructure/http/apiClient";
import { AuthSplitLayout } from "../components/auth/AuthSplitLayout";
import { Button } from "../components/ui/Button";
import { Input } from "../components/ui/Input";
import { PasswordInput } from "../components/ui/PasswordInput";

export function LoginPage() {
  const { signIn } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const verifiedMessage = (location.state as { verifiedMessage?: string } | null)?.verifiedMessage;

  const [email, setEmail] = useState("");
  const [senha, setSenha] = useState("");
  const [error, setError] = useState<string | null>(null);
  const [isLoading, setIsLoading] = useState(false);

  async function handleSubmit(event: FormEvent) {
    event.preventDefault();
    setError(null);
    setIsLoading(true);

    try {
      await signIn({ email: email.trim().toLowerCase(), senha });
      navigate("/dashboard");
    } catch (err) {
      if (err instanceof HttpError && err.status === 403 && err.code === "CONTA_NAO_VERIFICADA") {
        navigate(`/verificar-conta?email=${encodeURIComponent(email.trim().toLowerCase())}`);
        return;
      }
      setError(err instanceof Error ? err.message : "Não foi possível realizar o login.");
    } finally {
      setIsLoading(false);
    }
  }

  return (
    <AuthSplitLayout formTag="Autenticação" formTitle="Entrar na plataforma" formSubtitle="Acesse sua conta de organizador, dirigente, árbitro ou espectador.">
      <form onSubmit={handleSubmit} className="space-y-4">
        {verifiedMessage && !error && (
          <div className="rounded-lg border border-emerald-200 bg-emerald-50 p-3 text-xs text-emerald-700 dark:border-emerald-900/50 dark:bg-emerald-950/50 dark:text-emerald-300">
            {verifiedMessage}
          </div>
        )}
        {error && <div className="rounded-lg border border-red-200 bg-red-50 p-3 text-xs text-red-700 dark:border-red-900/50 dark:bg-red-950/50 dark:text-red-300">{error}</div>}

        <Input label="E-mail" type="email" required placeholder="nome@estudante.edu.br" value={email} onChange={(e) => setEmail(e.target.value)} />

        <div>
          <PasswordInput label="Senha" required placeholder="Digite sua senha" value={senha} onChange={(e) => setSenha(e.target.value)} />
          <div className="mt-2 flex justify-end">
            <Link to="/redefinir-senha" className="mono-meta text-[11px] font-medium text-sky-600 hover:text-sky-500 dark:text-sky-400">
              Esqueceu sua senha?
            </Link>
          </div>
        </div>

        <Button type="submit" isLoading={isLoading} className="w-full mt-2">
          Entrar
        </Button>

        <p className="pt-4 text-center text-sm text-slate-600 dark:text-slate-400">
          Ainda não possui cadastro?{" "}
          <Link to="/cadastro" className="font-semibold text-sky-600 hover:text-sky-500 dark:text-sky-400">
            Criar conta
          </Link>
        </p>
      </form>
    </AuthSplitLayout>
  );
}
