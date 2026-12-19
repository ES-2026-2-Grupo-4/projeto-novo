import { useEffect, useState, type FormEvent } from "react";
import { useNavigate, useParams } from "react-router";
import { managerService } from "../../application/services/managerService";
import { FORMATO_DISPUTA_OPTIONS, MODALIDADE_LABELS, type Campeonato, type Time } from "../../domain/sports.types";
import { SingleStepFormShell } from "../components/dashboard/SingleStepFormShell";
import { Button } from "../components/ui/Button";
import { SelectableCard } from "../components/ui/SelectableCard";

function formatShortDateBR(isoDate: string): string {
  const [year, month, day] = isoDate.split("-");
  if (!year || !month || !day) return isoDate;
  return `${day}/${month}/${year}`;
}

export function TeamChampionshipRegistrationPage() {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();

  const [team, setTeam] = useState<Time | null>(null);
  const [athletesCount, setAthletesCount] = useState(0);
  const [championships, setChampionships] = useState<Campeonato[]>([]);
  const [selectedChampId, setSelectedChampId] = useState("");
  const [observacao, setObservacao] = useState("");

  const [isLoading, setIsLoading] = useState(true);
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    let isMounted = true;

    async function loadRegistrationContext() {
      if (!id) {
        setError("Identificador da equipe inválido.");
        setIsLoading(false);
        return;
      }

      try {
        const details = await managerService.getTeamDetails(id);
        const openChamps = await managerService.listAvailableChampionships(details.team.modalidade);

        if (isMounted) {
          setTeam(details.team);
          setAthletesCount(details.athletes.length);
          setChampionships(openChamps);
          if (openChamps.length === 1) {
            setSelectedChampId(openChamps[0].id);
          }
        }
      } catch (err) {
        if (isMounted) {
          setError(err instanceof Error ? err.message : "Erro ao carregar campeonatos disponíveis.");
        }
      } finally {
        if (isMounted) setIsLoading(false);
      }
    }

    loadRegistrationContext();
    return () => {
      isMounted = false;
    };
  }, [id]);

  async function handleSubmit(event: FormEvent) {
    event.preventDefault();
    if (!team) return;
    setError(null);

    if (!selectedChampId) {
      setError("Selecione um campeonato disponível para solicitar a inscrição.");
      return;
    }

    setIsSubmitting(true);
    try {
      await managerService.requestRegistration({
        campeonatoId: selectedChampId,
        timeId: team.id,
        observacao,
      });
      navigate(`/times/${team.id}`);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Não foi possível enviar a solicitação.");
    } finally {
      setIsSubmitting(false);
    }
  }

  return (
    <SingleStepFormShell
      tag="Inscrição em Torneio • Etapa Única"
      title={team ? `Inscrever ${team.nome}` : "Inscrever equipe em campeonato"}
      subtitle="Escolha um campeonato aberto da mesma modalidade e envie a solicitação para análise do organizador."
      backTo={team ? `/times/${team.id}` : "/dashboard"}
      backLabel="Voltar à equipe"
      asideTitle="Fluxo de Homologação"
      asideDescription="As validações de elegibilidade, limite de vagas e duplicidade são conferidas pelo servidor."
      asideTips={[
        "Somente campeonatos com inscrições abertas e da mesma modalidade são exibidos.",
        "Após o envio, a solicitação segue para aprovação do organizador responsável.",
        "Você pode acompanhar o status da inscrição diretamente na página da equipe.",
      ]}
    >
      {isLoading ? (
        <div className="h-56 animate-pulse rounded-xl bg-slate-100 dark:bg-slate-800/50" />
      ) : !team ? (
        <div className="rounded-xl border border-red-200 bg-red-50 p-4 text-xs text-red-700 dark:border-red-500/30 dark:bg-red-500/10 dark:text-red-300">
          {error ?? "Equipe não encontrada."}
        </div>
      ) : (
        <form onSubmit={handleSubmit} className="space-y-6">
          {error && (
            <div className="rounded-lg border border-red-200 bg-red-50 p-3 text-xs text-red-700 dark:border-red-500/30 dark:bg-red-500/10 dark:text-red-300">
              {error}
            </div>
          )}

          {/* Resumo da Equipe Solicitante */}
          <div className="rounded-xl border border-slate-200 bg-slate-50/70 p-4 dark:border-slate-800 dark:bg-slate-950/40 flex flex-wrap items-center justify-between gap-3">
            <div>
              <span className="mono-meta text-[10px] font-semibold text-sky-600 dark:text-sky-400">
                Equipe Solicitante
              </span>
              <p className="text-sm font-bold text-slate-900 dark:text-white">
                [{team.sigla}] {team.nome}
              </p>
            </div>
            <div className="flex items-center gap-2">
              <span className="rounded-md bg-sky-100 px-2.5 py-1 mono-meta text-[10px] font-semibold text-sky-700 dark:bg-sky-500/15 dark:text-sky-400">
                {MODALIDADE_LABELS[team.modalidade]}
              </span>
              <span className="rounded-md border border-slate-200 bg-white px-2.5 py-1 mono-meta text-[10px] font-semibold text-slate-600 dark:border-slate-700 dark:bg-slate-900 dark:text-slate-300">
                {athletesCount} {athletesCount === 1 ? "Atleta" : "Atletas"}
              </span>
            </div>
          </div>

          {/* Seção 01: Seleção do Campeonato */}
          <div className="space-y-4">
            <div className="flex items-center gap-2 text-slate-900 dark:text-white">
              <span className="flex h-6 w-6 items-center justify-center rounded-md bg-sky-100 mono-meta text-xs font-bold text-sky-700 dark:bg-sky-500/15 dark:text-sky-400">
                01
              </span>
              <h3 className="font-bold text-base">Campeonatos Disponíveis</h3>
            </div>

            {championships.length === 0 ? (
              <div className="rounded-xl border border-dashed border-slate-300 bg-slate-50/50 p-8 text-center dark:border-slate-700 dark:bg-slate-950/30">
                <p className="text-sm font-semibold text-slate-800 dark:text-slate-200">
                  Nenhum campeonato aberto para {MODALIDADE_LABELS[team.modalidade]}
                </p>
                <p className="mt-1 text-xs text-slate-500 dark:text-slate-400">
                  Aguarde a abertura de novas competições pelos organizadores na plataforma.
                </p>
              </div>
            ) : (
              <div className="grid grid-cols-1 gap-3">
                {championships.map((champ) => {
                  const formatLabel =
                    FORMATO_DISPUTA_OPTIONS.find((f) => f.value === champ.formato)?.title ?? champ.formato;
                  const remainingSlots = Math.max(0, champ.maxTimes - champ.vagasOcupadas);
                  return (
                    <SelectableCard
                      key={champ.id}
                      badge={`${formatShortDateBR(champ.dataInicio)} → ${formatShortDateBR(champ.dataFim)} • ${remainingSlots} vagas restantes`}
                      title={champ.nome}
                      description={`${formatLabel}${champ.premiacao ? ` • Premiação: ${champ.premiacao}` : ""}`}
                      selected={selectedChampId === champ.id}
                      onClick={() => setSelectedChampId(champ.id)}
                    />
                  );
                })}
              </div>
            )}
          </div>

          {/* Seção 02: Observação Opcional */}
          <div className="space-y-3 pt-5 border-t border-slate-100 dark:border-slate-800">
            <div className="flex items-baseline justify-between gap-2">
              <label htmlFor="observacao-inscricao" className="text-sm font-medium text-slate-700 dark:text-slate-300">
                Observação para o organizador
              </label>
              <span className="mono-meta text-[10px] font-medium text-slate-400 dark:text-slate-500">
                Opcional • {observacao.length}/300
              </span>
            </div>
            <textarea
              id="observacao-inscricao"
              rows={3}
              maxLength={300}
              placeholder="Ex: Solicitação de preferência de horário noturno ou informações adicionais..."
              value={observacao}
              onChange={(e) => setObservacao(e.target.value)}
              className="w-full rounded-lg border border-slate-300 bg-white px-3.5 py-2.5 text-sm text-slate-900 placeholder-slate-400 focus:border-sky-500 focus:outline-hidden focus:ring-2 focus:ring-sky-500/20 dark:border-slate-700 dark:bg-slate-950 dark:text-slate-100"
            />
          </div>

          <div className="flex flex-col-reverse sm:flex-row sm:justify-end gap-3 pt-4 border-t border-slate-100 dark:border-slate-800">
            <Button
              type="button"
              variant="secondary"
              disabled={isSubmitting}
              onClick={() => navigate(`/times/${team.id}`)}
            >
              Cancelar
            </Button>
            <Button type="submit" isLoading={isSubmitting} disabled={championships.length === 0}>
              Enviar Solicitação de Inscrição
            </Button>
          </div>
        </form>
      )}
    </SingleStepFormShell>
  );
}
