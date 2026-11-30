import { useState, type FormEvent } from 'react';
import { Link, useNavigate } from 'react-router';
import { authService } from '../../application/services/authService';
import { AuthSplitLayout } from '../components/auth/AuthSplitLayout';
import { Button } from '../components/ui/Button';
import { Input } from '../components/ui/Input';

export function RegisterPage() {
  const navigate = useNavigate();

  const [name, setName] = useState('');
  const [institution, setInstitution] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [confirmPassword, setConfirmPassword] = useState('');
  const [error, setError] = useState<string | null>(null);
  const [isLoading, setIsLoading] = useState(false);

  async function handleSubmit(event: FormEvent) {
    event.preventDefault();
    setError(null);

    if (password !== confirmPassword) {
      setError('As senhas informadas não coincidem.');
      return;
    }

    setIsLoading(true);
    try {
      await authService.register({ name, email, institution, password });
      navigate(`/verificar-conta?email=${encodeURIComponent(email)}`);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Erro ao criar conta.');
    } finally {
      setIsLoading(false);
    }
  }

  return (
    <AuthSplitLayout
      formTag="Novo Registro"
      formTitle="Criar nova conta"
      formSubtitle="Cadastre-se para participar de torneios universitários e amadores."
    >
      <form onSubmit={handleSubmit} className="space-y-3.5">
        {error && (
          <div className="rounded-lg border border-red-200 bg-red-50 p-3 text-xs text-red-700 dark:border-red-900/50 dark:bg-red-950/50 dark:text-red-300">
            {error}
          </div>
        )}

        <Input
          label="Nome completo"
          type="text"
          required
          placeholder="Ex: Lucas Andrade"
          value={name}
          onChange={(e) => setName(e.target.value)}
        />

        <Input
          label="Instituição ou Atlética"
          helperText="Opcional para amadores"
          type="text"
          required
          placeholder="Ex: UFCG / Atlética Computação"
          value={institution}
          onChange={(e) => setInstitution(e.target.value)}
        />

        <Input
          label="E-mail"
          type="email"
          required
          placeholder="nome@estudante.edu.br"
          value={email}
          onChange={(e) => setEmail(e.target.value)}
        />

        <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
          <Input
            label="Senha"
            helperText="Mín. 6 chars"
            type="password"
            required
            minLength={6}
            placeholder="••••••"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
          />
          <Input
            label="Confirmar senha"
            type="password"
            required
            placeholder="••••••"
            value={confirmPassword}
            onChange={(e) => setConfirmPassword(e.target.value)}
          />
        </div>

        <Button type="submit" isLoading={isLoading} className="w-full mt-2">
          Cadastrar e verificar e-mail
        </Button>

        <p className="pt-3 text-center text-sm text-slate-600 dark:text-slate-400">
          Já possui uma conta?{' '}
          <Link
            to="/login"
            className="font-semibold text-sky-600 hover:text-sky-500 dark:text-sky-400"
          >
            Fazer login
          </Link>
        </p>
      </form>
    </AuthSplitLayout>
  );
}