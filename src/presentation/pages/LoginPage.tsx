import { useState, type FormEvent } from "react";
import { Link, useNavigate } from "react-router-dom";
import { useAuth } from "../../application/contexts/AuthContext";
import { HttpError } from "../../infrastructure/http/apiClient";
import { AuthSplitLayout } from "../components/auth/AuthSplitLayout";
import { Button } from "../components/ui/Button";
import { Input } from "../components/ui/Input";

export function LoginPage() {
  const { signIn } = useAuth();
  const navigate = useNavigate();

  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState<string | null>(null);
  const [isLoading, setIsLoading] = useState(false);

  async function handleSubmit(event: FormEvent) {
    event.preventDefault();
    setError(null);
    setIsLoading(true);

    try {
      await signIn({ email, password });
      navigate("/dashboard");
    } catch (err) {
      if (err instanceof HttpError && err.status === 403) {
        // Caso o backend indique conta não verificada, encaminha para verificação
        navigate(`/verificar-conta?email=${encodeURIComponent(email)}`);
        return;
      }
      setError(err instanceof Error ? err.message : "Não foi possível realizar o login.");
    } finally {
      setIsLoading(false);
    }
  }

  return (
    <AuthSplitLayout
      formTitle="Entrar na plataforma"
      formSubtitle="Acesse sua conta de atleta, capitão ou organizador."
    >
      <form onSubmit={handleSubmit} className="space-y-4">
        {error && (
          <div className="rounded-lg border border-red-200 bg-red-50 p-3 text-xs text-red-700 dark:border-red-900/50 dark:bg-red-950/50 dark:text-red-300">
            {error}
          </div>
        )}

        <Input
          label="E-mail institucional ou pessoal"
          type="email"
          required
          placeholder="nome@estudante.edu.br"
          value={email}
          onChange={(e) => setEmail(e.target.value)}
        />

        <div>
          <Input
            label="Senha"
            type="password"
            required
            placeholder="••••••••"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
          />
          <div className="mt-1.5 flex justify-end">
            <Link
              to="/redefinir-senha"
              className="text-xs font-medium text-sky-600 hover:text-sky-500 dark:text-sky-400"
            >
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
