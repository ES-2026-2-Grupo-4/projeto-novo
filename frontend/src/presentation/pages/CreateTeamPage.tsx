import { useState, type FormEvent } from 'react';
import { useNavigate } from 'react-router';
import { managerService } from '../../application/services/managerService';
import { MODALIDADE_LABELS, type Modalidade } from '../../domain/sports.types';
import { SingleStepFormShell } from '../components/dashboard/SingleStepFormShell';
import { Button } from '../components/ui/Button';
import { Input } from '../components/ui/Input';
import { SelectableCard } from '../components/ui/SelectableCard';

const MODALIDADES_LIST: { value: Modalidade; title: string; subtitle: string }[] = [
  { value: 'FUTEBOL', title: MODALIDADE_LABELS.FUTEBOL, subtitle: '11 jogadores • Campo oficial' },
  { value: 'FUTSAL', title: MODALIDADE_LABELS.FUTSAL, subtitle: '5 jogadores • Quadra poliesportiva' },
  { value: 'VOLEI', title: MODALIDADE_LABELS.VOLEI, subtitle: '6 jogadores • Quadra com rede' },
  { value: 'BASQUETE', title: MODALIDADE_LABELS.BASQUETE, subtitle: '5 jogadores • Quadra de basquete' },
];

export function CreateTeamPage() {
  const navigate = useNavigate();

  const [nome, setNome] = useState('');
  const [sigla, setSigla] = useState('');
  const [modalidade, setModalidade] = useState<Modalidade | null>(null);

  const [error, setError] = useState<string | null>(null);
  const [isLoading, setIsLoading] = useState(false);

  async function handleSubmit(event: FormEvent) {
    event.preventDefault();
    setError(null);

    const trimmedNome = nome.trim();
    const normalizedSigla = sigla.trim().toUpperCase();

    if (!trimmedNome || trimmedNome.length > 80) {
      setError('O nome da equipe é obrigatório e deve ter no máximo 80 caracteres.');
      return;
    }
    if (!normalizedSigla || normalizedSigla.length > 5) {
      setError('A sigla é obrigatória e deve ter entre 1 e 5 caracteres.');
      return;
    }
    if (!modalidade) {
      setError('Selecione a modalidade esportiva da equipe.');
      return;
    }

    setIsLoading(true);
    try {
      await managerService.createTeam({
        nome: trimmedNome,
        sigla: normalizedSigla,
        modalidade,
      });
      navigate('/dashboard');
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Não foi possível cadastrar a equipe.');
    } finally {
      setIsLoading(false);
    }
  }

  return (
    <SingleStepFormShell
      tag="Gestão de Equipes • Etapa Única"
      title="Cadastrar nova equipe"
      subtitle="Defina a identidade visual básica e a modalidade oficial do seu time."
      asideTitle="Sobre o cadastro de equipes"
      asideDescription="Cada equipe cadastrada fica vinculada ao seu perfil de dirigente e pode ser inscrita em campeonatos compatíveis com sua modalidade."
      asideTips={[
        'A sigla (até 5 letras) aparece nos placares e tabelas de classificação.',
        'A modalidade selecionada determina automaticamente as posições disponíveis ao cadastrar atletas.',
        'Novas equipes já iniciam com status ativo para inscrição.',
      ]}
    >
      <form onSubmit={handleSubmit} className="space-y-6">
        {error && (
          <div className="rounded-lg border border-red-200 bg-red-50 p-3 text-xs text-red-700 dark:border-red-900/50 dark:bg-red-950/50 dark:text-red-300">
            {error}
          </div>
        )}

        {/* Seção 1: Identificação da Equipe */}
        <div className="space-y-4">
          <div className="flex items-center gap-2 text-slate-900 dark:text-white">
            <span className="flex h-6 w-6 items-center justify-center rounded-md bg-sky-100 mono-meta text-xs font-bold text-sky-700 dark:bg-sky-500/10 dark:text-sky-400">
              01
            </span>
            <h3 className="font-bold text-base">Identificação da Equipe</h3>
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-12 gap-4">
            <div className="sm:col-span-8">
              <Input
                label="Nome do time ou atlética"
                helperText="Máx. 80 chars"
                type="text"
                required
                maxLength={80}
                placeholder="Ex: Atlética Computação UFCG"
                value={nome}
                onChange={(e) => setNome(e.target.value)}
              />
            </div>

            <div className="sm:col-span-4">
              <Input
                label="Sigla"
                helperText="Máx. 5 chars"
                type="text"
                required
                maxLength={5}
                placeholder="ACOMP"
                className="mono-meta font-semibold"
                value={sigla}
                onChange={(e) => setSigla(e.target.value.toUpperCase())}
              />
            </div>
          </div>
        </div>

        {/* Seção 2: Modalidade Esportiva */}
        <div className="space-y-4 pt-5 border-t border-slate-100 dark:border-slate-800">
          <div className="flex items-center gap-2 text-slate-900 dark:text-white">
            <span className="flex h-6 w-6 items-center justify-center rounded-md bg-sky-100 mono-meta text-xs font-bold text-sky-700 dark:bg-sky-500/10 dark:text-sky-400">
              02
            </span>
            <h3 className="font-bold text-base">Modalidade Esportiva</h3>
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
            {MODALIDADES_LIST.map((item) => (
              <SelectableCard
                key={item.value}
                badge={item.value}
                title={item.title}
                description={item.subtitle}
                selected={modalidade === item.value}
                onClick={() => setModalidade(item.value)}
              />
            ))}
          </div>
        </div>

        {/* Ações do Formulário */}
        <div className="flex flex-col-reverse sm:flex-row sm:justify-end gap-3 pt-4 border-t border-slate-100 dark:border-slate-800">
          <Button
            type="button"
            variant="secondary"
            disabled={isLoading}
            onClick={() => navigate('/dashboard')}
          >
            Cancelar
          </Button>
          <Button type="submit" isLoading={isLoading}>
            Salvar Equipe
          </Button>
        </div>
      </form>
    </SingleStepFormShell>
  );
}