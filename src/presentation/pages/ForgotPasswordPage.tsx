import { useState, type FormEvent } from "react";
import { Link, useNavigate } from "react-router-dom";
import { authService } from "../../application/services/authService";
import { ThemeToggle } from "../components/ui/ThemeToggle";
import { Button } from "../components/ui/Button";
import { Input } from "../components/ui/Input";

export function ForgotPasswordPage() {
  const navigate = useNavigate();

  const [step, setStep] = useState<"request" | "confirm">("request");
  const [email, setEmail] = useState("");
  const [code, setCode] = useState("");
  const [newPassword, setNewPassword] = useState("");
  const [feedback, setFeedback] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [isLoading, setIsLoading] = useState(false);

  async function handleRequestCode(event: FormEvent) {
    event.preventDefault();
    setError(null);
    setIsLoading(true);

    try {
      const res = await authService.requestPasswordReset({ email });
      setFeedback(res.message);
      setStep("confirm");
    } catch (err) {
      setError(err instanceof Error ? err.message : "Erro ao solicitar código.");
    } finally {
      setIsLoading(false);
    }
  }

  async function handleConfirmReset(event: FormEvent) {
    event.preventDefault();
    setError(null);
    setIsLoading(true);

    try {
      await authService.confirmPasswordReset({ email, code: code.trim(), newPassword });
      navigate("/login");
    } catch (err) {
      setError(err instanceof Error ? err.message : "Não foi possível redefinir a senha.");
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
            <h1 className="text-2xl font-bold text-slate-900 dark:text-white">Redefinir senha</h1>
            <p className="mt-1 text-sm text-slate-500 dark:text-slate-400">
              {step === "request"
                ? "Informe seu e-mail para receber um código de recuperação."
                : "Digite o código recebido e defina sua nova senha."}
            </p>
          </div>

          {error && (
            <div className="mb-4 rounded-lg border border-red-200 bg-red-50 p-3 text-xs text-red-700 dark:border-red-900/50 dark:bg-red-950/50 dark:text-red-300">
              {error}
            </div>
          )}

          {feedback && step === "confirm" && (
            <div className="mb-4 rounded-lg border border-sky-200 bg-sky-50 p-3 text-xs text-sky-800 dark:border-sky-900/50 dark:bg-sky-950/50 dark:text-sky-300">
              {feedback}
            </div>
          )}

          {step === "request" ? (
            <form onSubmit={handleRequestCode} className="space-y-4">
              <Input
                label="E-mail da conta"
                type="email"
                required
                placeholder="nome@estudante.edu.br"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
              />
              <Button type="submit" isLoading={isLoading} className="w-full">
                Enviar código de recuperação
              </Button>
            </form>
          ) : (
            <form onSubmit={handleConfirmReset} className="space-y-4">
              <Input
                label="Código recebido"
                type="text"
                required
                placeholder="Código de verificação"
                className="font-mono"
                value={code}
                onChange={(e) => setCode(e.target.value)}
              />
              <Input
                label="Nova senha"
                type="password"
                required
                minLength={6}
                placeholder="Mínimo 6 caracteres"
                value={newPassword}
                onChange={(e) => setNewPassword(e.target.value)}
              />
              <Button type="submit" isLoading={isLoading} className="w-full">
                Salvar nova senha
              </Button>
            </form>
          )}

          <div className="mt-6 text-center">
            <Link to="/login" className="text-xs font-medium text-sky-600 hover:text-sky-500 dark:text-sky-400">
              Voltar para o login
            </Link>
          </div>
        </div>
      </main>
    </div>
  );
}
