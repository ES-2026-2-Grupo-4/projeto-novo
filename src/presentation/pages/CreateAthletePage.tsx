import { useEffect, useState, type FormEvent } from 'react';
import { Link, useNavigate } from 'react-router';
import { managerService } from '../../application/services/managerService';
import {
  getPosicoesPorModalidade,
  MODALIDADE_LABELS,
  type Posicao,
  type Time,
} from '../../domain/sports.types';
import { SingleStepFormShell } from '../components/dashboard/SingleStepFormShell';
import { Button } from '../components/ui/Button';
import { Input } from '../components/ui/Input';
import { Select } from '../components/ui/Select';

export function CreateAthletePage() {
  const navigate = useNavigate();

  const [teams, setTeams] = useState<Time[]>([]);
  const [isLoadingTeams, setIsLoadingTeams] = useState(true);

  // Campos da entidade Atleta.java
  const [timeId, setTimeId] = useState('');
  const [nome, setNome] = useState('');
  const [apelido, setApelido] = useState('');
  const [dataNascimento, setDataNascimento] = useState('');
  const [posicaoPreferida, setPosicaoPreferida] = useState<Posicao | ''>('');

  const [error, setError] = useState<string | null>(null);
  const [isSubmitting, setIsSubmitting] = useState(false);

  useEffect(() => {
    let isMounted = true;

    async function loadTeams() {
      try {
        const data = await managerService.listMyTeams();
        if (isMounted) {
          setTeams(data);
          if (data.length === 1) {
            setTimeId(data[0].id);
          }
        }
      } catch {
        if (isMounted) setError('Não foi possível carregar suas equipes.');
      } finally {
        if (isMounted) setIsLoadingTeams(false);
      }
    }

    loadTeams();
    return () => {
      isMounted = false;
    };
  }, []);

  // Equipe selecionada e posições filtradas automaticamente pela modalidade
  const selectedTeam = teams.find((t) => t.id === timeId);
  const availablePositions = selectedTeam
    ? getPosicoesPorModalidade(selectedTeam.modalidade)
    : [];

  function handleTeamChange(newTeamId: string) {
    setTimeId(newTeamId);
    // Limpa a posição anterior se não for compatível com a modalidade do novo time
    const nextTeam = teams.find((t) => t.id === newTeamId);
    if (nextTeam && posicaoPreferida) {
      const stillValid = getPosicoesPorModalidade(nextTeam.modalidade).some(
        (pos) => pos.value === posicaoPreferida
      );
      if (!stillValid) {
        setPosicaoPreferida('');
      }
    } else {
      setPosicaoPreferida('');
    }
  }

  async function handleSubmit(event: FormEvent) {
    event.preventDefault();
    setError(null);

    const trimmedNome = nome.trim();
    if (!timeId) {
      setError('Selecione a equipe em que o atleta será inscrito.');
      return;
    }
    if (!trimmedNome || trimmedNome.length > 120) {
      setError('O nome do atleta é obrigatório e deve ter no máximo 120 caracteres.');
      return;
    }
    if (apelido.trim().length > 60) {
      setError('O apelido deve ter no máximo 60 caracteres.');
      return;
    }

    setIsSubmitting(true);
    try {
      await managerService.createAthlete({
        timeId,
        nome: trimmedNome,
        apelido: apelido.trim() || undefined,
        dataNascimento: dataNascimento || undefined,
        posicaoPreferida: posicaoPreferida || undefined,
      });
      navigate('/dashboard');
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Não foi possível cadastrar o atleta.');
    } finally {
      setIsSubmitting(false);
    }
  }

  return (
    <SingleStepFormShell
      tag="Gestão de Elenco • Etapa Única"
      title="Cadastrar atleta"
      subtitle="Vincule um jogador a uma das suas equipes e defina sua posição em quadra ou campo."
      asideTitle="Vínculo e Posições"
      asideDescription="O catálogo de posições é ajustado automaticamente conforme a modalidade oficial da equipe selecionada."
      asideTips={[
        'Um atleta é vinculado diretamente a uma equipe no ato do cadastro.',
        'Apelido e data de nascimento auxiliam na identificação nas súmulas digitais.',
        'Atletas cadastrados já entram como ativos no elenco.',
      ]}
    >
      {!isLoadingTeams && teams.length === 0 ? (
        <div className="rounded-xl border border-amber-200 bg-amber-50/80 p-6 text-center dark:border-amber-900/50 dark:bg-amber-950/30 space-y-3">
          <span className="mono-meta text-[11px] font-semibold text-amber-700 dark:text-amber-400">
            Nenhuma equipe encontrada
          </span>
          <h3 className="text-base font-bold text-slate-900 dark:text-white">
            Cadastre uma equipe antes de adicionar atletas
          </h3>
          <p className="text-xs text-slate-600 dark:text-slate-400 max-w-md mx-auto">
            Para registrar um atleta, é obrigatório vinculá-lo a um time ativo sob sua gestão.
          </p>
          <div className="pt-2">
            <Link
              to="/times/novo"
              className="inline-flex items-center justify-center rounded-lg bg-sky-600 px-4 py-2 text-xs font-semibold text-white hover:bg-sky-500 dark:bg-sky-500 dark:text-slate-950"
            >
              Criar minha primeira equipe
            </Link>
          </div>
        </div>
      ) : (
        <form onSubmit={handleSubmit} className="space-y-6">
          {error && (
            <div className="rounded-lg border border-red-200 bg-red-50 p-3 text-xs text-red-700 dark:border-red-900/50 dark:bg-red-950/50 dark:text-red-300">
              {error}
            </div>
          )}

          {/* Seção 1: Vínculo com a Equipe */}
          <div className="space-y-4">
            <div className="flex items-center justify-between gap-2">
              <div className="flex items-center gap-2 text-slate-900 dark:text-white">
                <span className="flex h-6 w-6 items-center justify-center rounded-md bg-sky-100 mono-meta text-xs font-bold text-sky-700 dark:bg-sky-500/10 dark:text-sky-400">
                  01
                </span>
                <h3 className="font-bold text-base">Vínculo com a Equipe</h3>
              </div>

              {selectedTeam && (
                <span className="rounded-md bg-sky-100 px-2.5 py-0.5 mono-meta text-[10px] font-semibold text-sky-700 dark:bg-sky-500/10 dark:text-sky-400">
                  {MODALIDADE_LABELS[selectedTeam.modalidade]}
                </span>
              )}
            </div>

            <Select
              label="Equipe do atleta"
              helperText="Obrigatório"
              required
              disabled={isLoadingTeams}
              placeholder={isLoadingTeams ? 'Carregando equipes...' : 'Selecione uma equipe'}
              value={timeId}
              onChange={(e) => handleTeamChange(e.target.value)}
              options={teams.map((team) => ({
                value: team.id,
                label: `[${team.sigla}] ${team.nome} — ${MODALIDADE_LABELS[team.modalidade]}`,
              }))}
            />
          </div>

          {/* Seção 2: Dados Pessoais do Atleta */}
          <div className="space-y-4 pt-5 border-t border-slate-100 dark:border-slate-800">
            <div className="flex items-center gap-2 text-slate-900 dark:text-white">
              <span className="flex h-6 w-6 items-center justify-center rounded-md bg-sky-100 mono-meta text-xs font-bold text-sky-700 dark:bg-sky-500/10 dark:text-sky-400">
                02
              </span>
              <h3 className="font-bold text-base">Dados do Atleta</h3>
            </div>

            <Input
              label="Nome completo"
              helperText="Máx. 120 chars"
              type="text"
              required
              maxLength={120}
              placeholder="Ex: Gabriel Martins Costa"
              value={nome}
              onChange={(e) => setNome(e.target.value)}
            />

            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <Input
                label="Apelido esportivo"
                helperText="Opcional • Máx. 60 chars"
                type="text"
                maxLength={60}
                placeholder="Ex: Biel"
                value={apelido}
                onChange={(e) => setApelido(e.target.value)}
              />

              <Input
                label="Data de nascimento"
                helperText="Opcional"
                type="date"
                value={dataNascimento}
                onChange={(e) => setDataNascimento(e.target.value)}
              />
            </div>
          </div>

          {/* Seção 3: Atuação em Quadra / Campo (Dinâmica por Modalidade) */}
          <div className="space-y-4 pt-5 border-t border-slate-100 dark:border-slate-800">
            <div className="flex items-center gap-2 text-slate-900 dark:text-white">
              <span className="flex h-6 w-6 items-center justify-center rounded-md bg-sky-100 mono-meta text-xs font-bold text-sky-700 dark:bg-sky-500/10 dark:text-sky-400">
                03
              </span>
              <h3 className="font-bold text-base">Atuação Esportiva</h3>
            </div>

            <Select
              label="Posição preferida"
              helperText={
                selectedTeam
                  ? `Posições de ${MODALIDADE_LABELS[selectedTeam.modalidade]}`
                  : 'Selecione um time primeiro'
              }
              disabled={!selectedTeam}
              placeholder={
                selectedTeam
                  ? 'Selecione a posição (opcional)'
                  : 'Escolha a equipe acima para liberar as posições'
              }
              value={posicaoPreferida}
              onChange={(e) => setPosicaoPreferida(e.target.value as Posicao | '')}
              options={availablePositions.map((pos) => ({
                value: pos.value,
                label: pos.label,
              }))}
            />
          </div>

          {/* Ações do Formulário */}
          <div className="flex flex-col-reverse sm:flex-row sm:justify-end gap-3 pt-4 border-t border-slate-100 dark:border-slate-800">
            <Button
              type="button"
              variant="secondary"
              disabled={isSubmitting}
              onClick={() => navigate('/dashboard')}
            >
              Cancelar
            </Button>
            <Button type="submit" isLoading={isSubmitting}>
              Salvar Atleta
            </Button>
          </div>
        </form>
      )}
    </SingleStepFormShell>
  );
}