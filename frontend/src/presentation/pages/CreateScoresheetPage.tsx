import { useEffect, useMemo, useState, type FormEvent } from "react";
import { useNavigate } from "react-router";
import { useAuth } from "../../application/contexts/AuthContext";
import { scoresheetService } from "../../application/services/scoresheetService";
import { MODALIDADE_LABELS, type Campeonato, type Partida } from "../../domain/sports.types";
import { HttpError } from "../../infrastructure/http/apiClient";
import { SingleStepFormShell } from "../components/dashboard/SingleStepFormShell";
import { Button } from "../components/ui/Button";
import { Input } from "../components/ui/Input";
import { Select } from "../components/ui/Select";

export function CreateScoresheetPage() {
  const navigate = useNavigate();
  const { user } = useAuth();

  const [championships, setChampionships] = useState<Campeonato[]>([]);
  const [matches, setMatches] = useState<Partida[]>([]);
  const [selectedChampionshipId, setSelectedChampionshipId] = useState("");
  const [selectedMatchId, setSelectedMatchId] = useState("");

  const [golsMandante, setGolsMandante] = useState("0");
  const [golsVisitante, setGolsVisitante] = useState("0");
  const [observacoes, setObservacoes] = useState("");
  const [finalizarImediatamente, setFinalizarImediatamente] = useState(false);

  const [isLoadingData, setIsLoadingData] = useState(true);
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [errorMessage, setErrorMessage] = useState("");

  useEffect(() => {
    let active = true;
    async function loadData() {
      if (!user?.id) return;
      try {
        setIsLoadingData(true);
        const { championships: loadedChamps, matches: loadedMatches } = await scoresheetService.listAssignedMatchesByChampionship(user.id);

        if (!active) return;
        setChampionships(loadedChamps);
        setMatches(loadedMatches);

        if (loadedChamps.length === 1) {
          setSelectedChampionshipId(loadedChamps[0].id);
        }
      } catch (err) {
        if (!active) return;
        setErrorMessage(err instanceof HttpError ? err.message : "Não foi possível carregar os campeonatos e partidas.");
      } finally {
        if (active) setIsLoadingData(false);
      }
    }

    loadData();
    return () => {
      active = false;
    };
  }, [user?.id]);

  const filteredMatches = useMemo(() => {
    if (!selectedChampionshipId) return [];
    return matches.filter((m) => m.campeonatoId === selectedChampionshipId && m.status !== "FINALIZADA");
  }, [matches, selectedChampionshipId]);

  const selectedMatch = useMemo(() => filteredMatches.find((m) => m.id === selectedMatchId) ?? null, [filteredMatches, selectedMatchId]);

  function handleChampionshipChange(championshipId: string) {
    setSelectedChampionshipId(championshipId);
    setSelectedMatchId("");
    setGolsMandante("0");
    setGolsVisitante("0");
    setObservacoes("");
    setErrorMessage("");
  }

  async function handleMatchChange(matchId: string) {
    setSelectedMatchId(matchId);
    setErrorMessage("");
    const found = filteredMatches.find((m) => m.id === matchId);
    if (!found) return;

    setGolsMandante(String(found.placarCasa ?? 0));
    setGolsVisitante(String(found.placarVisitante ?? 0));
    setObservacoes("");

    try {
      const existing = await scoresheetService.getScoresheet(matchId);
      if (existing) {
        setGolsMandante(String(existing.golsMandante));
        setGolsVisitante(String(existing.golsVisitante));
        setObservacoes(existing.observacoes ?? "");
      }
    } catch {
      // Súmula ainda não iniciada
    }
  }

  async function handleSubmit(e: FormEvent) {
    e.preventDefault();
    setErrorMessage("");

    if (!selectedChampionshipId) {
      setErrorMessage("Selecione o campeonato referente à súmula.");
      return;
    }
    if (!selectedMatchId) {
      setErrorMessage("Selecione a partida referente à súmula.");
      return;
    }

    try {
      setIsSubmitting(true);

      await scoresheetService.saveDraft(selectedMatchId, {
        golsMandante: Math.min(32767, Math.max(0, Number(golsMandante) || 0)),
        golsVisitante: Math.min(32767, Math.max(0, Number(golsVisitante) || 0)),
        parciais: [],
        observacoes: observacoes.trim() ? observacoes.trim().slice(0, 1000) : null,
        eventos: [],
      });

      if (finalizarImediatamente) {
        await scoresheetService.finalize(selectedMatchId);
        navigate("/dashboard");
        return;
      }

      navigate(`/partidas/${selectedMatchId}/sumula`);
    } catch (err) {
      setErrorMessage(err instanceof HttpError ? err.message : "Erro ao salvar a súmula da partida.");
    } finally {
      setIsSubmitting(false);
    }
  }

  const championshipOptions = championships.map((c) => ({
    value: c.id,
    label: `${c.nome} (${MODALIDADE_LABELS[c.modalidade] ?? c.modalidade})`,
  }));

  const matchOptions = filteredMatches.map((m) => {
    const dateLabel = m.dataHora ? new Date(m.dataHora).toLocaleDateString("pt-BR", { day: "2-digit", month: "2-digit" }) : "Data a definir";
    return {
      value: m.id,
      label: `Rodada ${m.rodada} • ${m.timeCasaSigla} x ${m.timeVisitanteSigla} (${dateLabel})`,
    };
  });

  return (
    <SingleStepFormShell
      backTo="/dashboard"
      backLabel="Voltar ao Painel do Árbitro"
      tag="Arbitragem • Registro Oficial"
      title="Cadastrar Súmula de Partida"
      subtitle="Selecione o campeonato e a partida escalada para registrar ou encerrar a súmula."
      asideTitle="Como funciona"
      asideDescription="Você pode registrar o placar parcial da partida e observações da arbitragem. Caso queira encerrar a súmula imediatamente, marque a opção de finalizar."
      asideTips={[
        "Se a partida ainda não tiver sido gerada no sistema, aguarde o início do campeonato ou entre em contato com a organização.",
        "Se a partida já tiver sido gerada, mas você não estiver escalado como árbitro, entre em contato com a organização para solicitar a escalação.",
      ]}
    >
      {isLoadingData ? (
        <div className="py-10 text-center text-sm text-slate-500 dark:text-slate-400">Carregando campeonatos e partidas...</div>
      ) : championships.length === 0 ? (
        <div className="space-y-4 py-4">
          <div className="rounded-xl border border-amber-200 bg-amber-50 px-4 py-3 text-xs text-amber-800 dark:border-amber-500/30 dark:bg-amber-500/10 dark:text-amber-300">
            Você ainda não possui partidas designadas como árbitro. Solicite ao organizador do campeonato a sua vinculação na escala da partida.
          </div>
          <div className="flex justify-end">
            <Button type="button" variant="secondary" onClick={() => navigate("/dashboard")}>
              Voltar ao Painel
            </Button>
          </div>
        </div>
      ) : (
        <form onSubmit={handleSubmit} className="space-y-5">
          {errorMessage && (
            <div className="rounded-xl border border-red-200 bg-red-50 px-4 py-3 text-xs font-medium text-red-700 dark:border-red-500/30 dark:bg-red-500/10 dark:text-red-300">
              {errorMessage}
            </div>
          )}

          <Select
            label="Campeonato"
            placeholder={championshipOptions.length > 0 ? "Selecione o campeonato" : "Nenhum campeonato encontrado"}
            options={championshipOptions}
            value={selectedChampionshipId}
            onChange={(e) => handleChampionshipChange(e.target.value)}
            required
          />

          <Select
            label="Partida"
            placeholder={
              !selectedChampionshipId ? "Selecione primeiro um campeonato" : matchOptions.length > 0 ? "Selecione a partida" : "Nenhuma partida pendente neste campeonato"
            }
            options={matchOptions}
            value={selectedMatchId}
            onChange={(e) => handleMatchChange(e.target.value)}
            disabled={!selectedChampionshipId || matchOptions.length === 0}
            required
          />

          {selectedMatch && (
            <div className="rounded-xl border border-slate-200 bg-slate-50/70 p-4 dark:border-slate-800 dark:bg-slate-950/50 space-y-4">
              <div className="flex items-center justify-between text-xs">
                <span className="font-semibold text-slate-800 dark:text-slate-200">
                  {selectedMatch.timeCasaNome} vs {selectedMatch.timeVisitanteNome}
                </span>
                <span className="mono-meta text-[10px] text-sky-600 dark:text-sky-400">
                  Rodada {selectedMatch.rodada} • {selectedMatch.status}
                </span>
              </div>

              <div className="grid grid-cols-2 gap-4">
                <Input
                  label={`Placar ${selectedMatch.timeCasaSigla} (Mandante)`}
                  type="number"
                  min={0}
                  max={32767}
                  value={golsMandante}
                  onChange={(e) => setGolsMandante(e.target.value)}
                  required
                />
                <Input
                  label={`Placar ${selectedMatch.timeVisitanteSigla} (Visitante)`}
                  type="number"
                  min={0}
                  max={32767}
                  value={golsVisitante}
                  onChange={(e) => setGolsVisitante(e.target.value)}
                  required
                />
              </div>
            </div>
          )}

          <div className="space-y-1.5">
            <div className="flex items-center justify-between">
              <label className="block mono-meta text-[11px] font-semibold text-slate-600 dark:text-slate-400">Observações da Arbitragem (Opcional)</label>
              <span className="mono-meta text-[10px] text-slate-400">{observacoes.length}/1000</span>
            </div>
            <textarea
              rows={3}
              maxLength={1000}
              value={observacoes}
              onChange={(e) => setObservacoes(e.target.value)}
              placeholder="Registre ocorrências, atrasos ou observações gerais da partida..."
              className="w-full rounded-xl border border-slate-200 bg-slate-50/60 px-3.5 py-2.5 text-sm text-slate-900 placeholder:text-slate-400 focus:border-sky-500 focus:bg-white focus:outline-none dark:border-slate-700 dark:bg-slate-950/60 dark:text-slate-100 dark:focus:border-sky-400"
            />
          </div>

          <label className="flex items-center gap-2.5 text-xs text-slate-600 dark:text-slate-300 cursor-pointer">
            <input
              type="checkbox"
              checked={finalizarImediatamente}
              onChange={(e) => setFinalizarImediatamente(e.target.checked)}
              className="h-4 w-4 rounded border-slate-300 text-sky-600 focus:ring-sky-500"
            />
            <span>Encerrar súmula imediatamente com este placar</span>
          </label>

          <div className="flex flex-col-reverse sm:flex-row sm:justify-end gap-3 pt-2">
            <Button type="button" variant="secondary" onClick={() => navigate("/dashboard")}>
              Cancelar
            </Button>
            <Button type="submit" isLoading={isSubmitting} disabled={!selectedMatchId}>
              {finalizarImediatamente ? "Salvar e Encerrar Súmula" : "Salvar Rascunho e Detalhar Eventos"}
            </Button>
          </div>
        </form>
      )}
    </SingleStepFormShell>
  );
}
