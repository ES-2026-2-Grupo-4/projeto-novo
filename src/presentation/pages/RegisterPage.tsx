import { useState, type FormEvent } from 'react';
import { Link, useNavigate } from 'react-router';
import { authService } from '../../application/services/authService';
import type { SportModality, UserRole } from '../../domain/auth.types';
import { AuthSplitLayout } from '../components/auth/AuthSplitLayout';
import { Button } from '../components/ui/Button';
import { Input } from '../components/ui/Input';
import { PasswordInput } from '../components/ui/PasswordInput';
import { PasswordStrengthMeter } from '../components/ui/PasswordStrengthMeter';
import { SelectableCard } from '../components/ui/SelectableCard';

const ROLE_OPTIONS: {
  value: UserRole;
  badge: string;
  title: string;
  description: string;
}[] = [
  {
    value: 'ORGANIZADOR',
    badge: 'Gestão de Torneios',
    title: 'Organizador',
    description:
      'Cria campeonatos, define regulamentos, gera tabelas de jogos e gerencia inscrições de equipes.',
  },
  {
    value: 'DIRIGENTE',
    badge: 'Gestão de Equipes',
    title: 'Dirigente de Time',
    description:
      'Cadastra atléticas ou times amadores, inscreve elencos em torneios e acompanha partidas.',
  },
  {
    value: 'ARBITRO',
    badge: 'Arbitragem & Súmula',
    title: 'Árbitro',
    description:
      'Atua nas partidas escaladas, registra placares oficiais, cartões e ocorrências na súmula digital.',
  },
  {
    value: 'ESPECTADOR',
    badge: 'Torcida & Comunidade',
    title: 'Espectador',
    description:
      'Acompanha classificações, horários de jogos, estatísticas de atletas e resultados ao vivo.',
  },
];

const MODALITY_OPTIONS: { value: SportModality; label: string; category: string }[] = [
  { value: 'FUTSAL', label: 'Futsal', category: 'Quadra' },
  { value: 'FUTEBOL_CAMPO', label: 'Futebol de Campo', category: 'Campo' },
  { value: 'VOLEI', label: 'Voleibol', category: 'Quadra' },
  { value: 'BASQUETE', label: 'Basquete', category: 'Quadra' },
  { value: 'HANDEBOL', label: 'Handebol', category: 'Quadra' },
  { value: 'TENIS_MESA', label: 'Tênis de Mesa', category: 'Individual' },
  { value: 'XADREZ', label: 'Xadrez', category: 'Tabuleiro' },
  { value: 'E_SPORTS', label: 'E-Sports', category: 'Digital' },
];

const MODALITY_PROMPT_BY_ROLE: Record<UserRole, string> = {
  ORGANIZADOR: 'Quais modalidades você pretende organizar torneios?',
  DIRIGENTE: 'Em quais modalidades suas equipes costumam competir?',
  ARBITRO: 'Em quais modalidades você possui habilitação ou interesse para arbitrar?',
  ESPECTADOR: 'Quais modalidades você mais gosta de acompanhar?',
};

const EMAIL_REGEX = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/;
const PASSWORD_REGEX = /^(?=.*[A-Za-z])(?=.*\d).+$/;

export function RegisterPage() {
  const navigate = useNavigate();

  const [step, setStep] = useState<1 | 2 | 3>(1);

  // Etapa 1: Credenciais (RegisterRequestDTO)
  const [nome, setNome] = useState('');
  const [email, setEmail] = useState('');
  const [senha, setSenha] = useState('');
  const [confirmaSenha, setConfirmaSenha] = useState('');

  // Etapa 2: Perfil (UserRole)
  const [perfil, setPerfil] = useState<UserRole | null>(null);

  // Etapa 3: Modalidades, dados opcionais de Dirigente e aceiteTermos
  const [modalidades, setModalidades] = useState<SportModality[]>([]);
  const [nomeEquipe, setNomeEquipe] = useState('');
  const [cidade, setCidade] = useState('');
  const [estado, setEstado] = useState('');
  const [bairro, setBairro] = useState('');
  const [localMandoJogos, setLocalMandoJogos] = useState('');
  const [aceiteTermos, setAceiteTermos] = useState(false);

  const [error, setError] = useState<string | null>(null);
  const [isLoading, setIsLoading] = useState(false);

  function validateStep1(): boolean {
    const trimmedName = nome.trim();
    const normalizedEmail = email.trim().toLowerCase();

    if (!trimmedName) {
      setError('O nome é obrigatório.');
      return false;
    }
    if (trimmedName.length > 120) {
      setError('O nome deve ter no máximo 120 caracteres.');
      return false;
    }
    if (!normalizedEmail || !EMAIL_REGEX.test(normalizedEmail) || normalizedEmail.length > 180) {
      setError('Informe um endereço de e-mail válido.');
      return false;
    }
    if (senha.length < 8 || senha.length > 72) {
      setError('A senha deve ter entre 8 e 72 caracteres.');
      return false;
    }
    if (!PASSWORD_REGEX.test(senha)) {
      setError('A senha deve conter letras e números.');
      return false;
    }
    if (senha !== confirmaSenha) {
      setError('As senhas não conferem.');
      return false;
    }
    return true;
  }

  function handleNextStep() {
    setError(null);
    if (step === 1) {
      if (!validateStep1()) return;
      setStep(2);
    } else if (step === 2) {
      if (!perfil) {
        setError('Selecione um perfil para continuar.');
        return;
      }
      setStep(3);
    }
  }

  function toggleModality(modality: SportModality) {
    setModalidades((prev) =>
      prev.includes(modality) ? prev.filter((item) => item !== modality) : [...prev, modality]
    );
  }

  async function handleSubmit(event: FormEvent) {
    event.preventDefault();
    setError(null);

    if (!perfil) {
      setError('O perfil é obrigatório.');
      return;
    }
    if (modalidades.length === 0) {
      setError('Selecione pelo menos uma modalidade esportiva.');
      return;
    }
    if (!aceiteTermos) {
      setError('É necessário aceitar os Termos de Uso e a Política de Privacidade.');
      return;
    }

    const normalizedEmail = email.trim().toLowerCase();
    const hasTeamData =
      perfil === 'DIRIGENTE' &&
      Boolean(
        nomeEquipe.trim() ||
          cidade.trim() ||
          estado.trim() ||
          bairro.trim() ||
          localMandoJogos.trim()
      );

    setIsLoading(true);
    try {
      await authService.register(
        {
          nome: nome.trim(),
          email: normalizedEmail,
          senha,
          confirmaSenha,
          perfil,
          aceiteTermos,
        },
        {
          modalidades,
          ...(hasTeamData && {
            equipeInicial: {
              nomeEquipe: nomeEquipe.trim(),
              cidade: cidade.trim(),
              estado: estado.trim(),
              bairro: bairro.trim(),
              localMandoJogos: localMandoJogos.trim(),
            },
          }),
        }
      );

      navigate(`/verificar-conta?email=${encodeURIComponent(normalizedEmail)}`);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Não foi possível concluir o cadastro.');
    } finally {
      setIsLoading(false);
    }
  }

  const stepMeta: Record<1 | 2 | 3, { title: string; subtitle: string }> = {
    1: {
      title: 'Dados de acesso',
      subtitle: 'Preencha sua identificação e crie uma senha segura.',
    },
    2: {
      title: 'Escolha seu perfil',
      subtitle: 'Selecione como você vai atuar na plataforma esportiva.',
    },
    3: {
      title: 'Preferências esportivas',
      subtitle: 'Personalize sua experiência de acordo com suas modalidades.',
    },
  };

  return (
    <AuthSplitLayout
      formTag={`Cadastro • Etapa 0${step} de 03`}
      formTitle={stepMeta[step].title}
      formSubtitle={stepMeta[step].subtitle}
    >
      {/* Indicador de progresso das etapas */}
      <div className="mb-5 grid grid-cols-3 gap-2">
        {[1, 2, 3].map((item) => (
          <div
            key={item}
            className={`h-1.5 rounded-full transition-colors ${
              step >= item ? 'bg-sky-600 dark:bg-sky-400' : 'bg-slate-200 dark:bg-slate-800'
            }`}
          />
        ))}
      </div>

      {error && (
        <div className="mb-4 rounded-lg border border-red-200 bg-red-50 p-3 text-xs text-red-700 dark:border-red-900/50 dark:bg-red-950/50 dark:text-red-300">
          {error}
        </div>
      )}

      {/* ETAPA 1: Nome, E-mail e Senhas */}
      {step === 1 && (
        <div className="space-y-4">
          <Input
            label="Nome completo"
            helperText="Máx. 120 chars"
            type="text"
            required
            maxLength={120}
            placeholder="Ex: Lucas Andrade"
            value={nome}
            onChange={(e) => setNome(e.target.value)}
          />

          <Input
            label="E-mail"
            type="email"
            required
            maxLength={180}
            placeholder="nome@estudante.edu.br"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
          />

          <div className="space-y-2">
            <PasswordInput
              label="Senha"
              required
              maxLength={72}
              placeholder="Mínimo 8 caracteres"
              value={senha}
              onChange={(e) => setSenha(e.target.value)}
            />
            <PasswordStrengthMeter password={senha} />
          </div>

          <PasswordInput
            label="Confirmar senha"
            required
            maxLength={72}
            placeholder="Repita a senha digitada"
            value={confirmaSenha}
            onChange={(e) => setConfirmaSenha(e.target.value)}
          />

          <Button type="button" onClick={handleNextStep} className="w-full mt-2">
            Continuar para perfil
          </Button>
        </div>
      )}

      {/* ETAPA 2: Seleção de UserRole */}
      {step === 2 && (
        <div className="space-y-4">
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
            {ROLE_OPTIONS.map((role) => (
              <SelectableCard
                key={role.value}
                badge={role.badge}
                title={role.title}
                description={role.description}
                selected={perfil === role.value}
                onClick={() => setPerfil(role.value)}
              />
            ))}
          </div>

          <div className="flex items-center gap-3 pt-2">
            <Button
              type="button"
              variant="secondary"
              onClick={() => {
                setError(null);
                setStep(1);
              }}
              className="w-1/3"
            >
              Voltar
            </Button>
            <Button type="button" onClick={handleNextStep} className="w-2/3">
              Continuar
            </Button>
          </div>
        </div>
      )}

      {/* ETAPA 3: Modalidades + Campos opcionais de Dirigente + Aceite dos Termos */}
      {step === 3 && perfil && (
        <form onSubmit={handleSubmit} className="space-y-4">
          <div className="space-y-2">
            <div className="flex items-baseline justify-between gap-2">
              <label className="text-sm font-medium text-slate-700 dark:text-slate-300">
                {MODALITY_PROMPT_BY_ROLE[perfil]}
              </label>
              <span className="mono-meta text-[10px] font-medium text-sky-600 dark:text-sky-400">
                Múltipla escolha
              </span>
            </div>

            <div className="grid grid-cols-2 gap-2.5">
              {MODALITY_OPTIONS.map((mod) => (
                <SelectableCard
                  key={mod.value}
                  compact
                  badge={mod.category}
                  title={mod.label}
                  selected={modalidades.includes(mod.value)}
                  onClick={() => toggleModality(mod.value)}
                />
              ))}
            </div>
          </div>

          {/* Seção específica e opcional para DIRIGENTE */}
          {perfil === 'DIRIGENTE' && (
            <div className="space-y-3 rounded-xl border border-slate-200 bg-slate-50/70 p-4 dark:border-slate-800 dark:bg-slate-950/50">
              <div className="space-y-1">
                <div className="flex items-center justify-between gap-2">
                  <span className="mono-meta text-[10px] font-semibold text-sky-600 dark:text-sky-400">
                    Primeira Equipe • Opcional
                  </span>
                </div>
                <p className="text-xs leading-relaxed text-slate-600 dark:text-slate-400">
                  Você pode preencher os dados da sua equipe agora ou pular esta etapa — como{' '}
                  <strong className="font-semibold text-slate-800 dark:text-slate-200">
                    Dirigente
                  </strong>
                  , você poderá cadastrar e editar quantos times quiser diretamente no seu painel.
                </p>
              </div>

              <Input
                label="Nome da equipe ou atlética"
                type="text"
                placeholder="Ex: Atlética Computação UFCG"
                value={nomeEquipe}
                onChange={(e) => setNomeEquipe(e.target.value)}
              />

              <div className="grid grid-cols-1 sm:grid-cols-3 gap-2.5">
                <Input
                  label="Cidade"
                  type="text"
                  placeholder="Campina Grande"
                  value={cidade}
                  onChange={(e) => setCidade(e.target.value)}
                />
                <Input
                  label="Estado (UF)"
                  type="text"
                  maxLength={2}
                  placeholder="PB"
                  className="uppercase"
                  value={estado}
                  onChange={(e) => setEstado(e.target.value)}
                />
                <Input
                  label="Bairro"
                  type="text"
                  placeholder="Universitário"
                  value={bairro}
                  onChange={(e) => setBairro(e.target.value)}
                />
              </div>

              <Input
                label="Local de mando de jogos"
                helperText="Opcional"
                type="text"
                placeholder="Ex: Ginásio Poliesportivo da UFCG"
                value={localMandoJogos}
                onChange={(e) => setLocalMandoJogos(e.target.value)}
              />
            </div>
          )}

          {/* Checkbox obrigatório (@AssertTrue aceiteTermos) */}
          <label className="flex items-start gap-2.5 pt-1 cursor-pointer select-none">
            <input
              type="checkbox"
              checked={aceiteTermos}
              onChange={(e) => setAceiteTermos(e.target.checked)}
              className="mt-0.5 h-4 w-4 rounded border-slate-300 text-sky-600 focus:ring-sky-500 dark:border-slate-700 dark:bg-slate-900"
            />
            <span className="text-xs leading-relaxed text-slate-600 dark:text-slate-400">
              Li e concordo com os{' '}
              <span className="font-medium text-sky-600 dark:text-sky-400">Termos de Uso</span> e a{' '}
              <span className="font-medium text-sky-600 dark:text-sky-400">
                Política de Privacidade
              </span>{' '}
              da plataforma.
            </span>
          </label>

          <div className="flex items-center gap-3 pt-1">
            <Button
              type="button"
              variant="secondary"
              disabled={isLoading}
              onClick={() => {
                setError(null);
                setStep(2);
              }}
              className="w-1/3"
            >
              Voltar
            </Button>
            <Button type="submit" isLoading={isLoading} className="w-2/3">
              Finalizar cadastro
            </Button>
          </div>
        </form>
      )}

      <p className="pt-4 text-center text-sm text-slate-600 dark:text-slate-400">
        Já possui uma conta?{' '}
        <Link
          to="/login"
          className="font-semibold text-sky-600 hover:text-sky-500 dark:text-sky-400"
        >
          Fazer login
        </Link>
      </p>
    </AuthSplitLayout>
  );
}