import { useEffect, useMemo, useState, type FormEvent } from "react";
import { Link, useLocation, useParams } from "react-router";
import { useAuth } from "../../application/contexts/AuthContext";
import { managerService } from "../../application/services/managerService";
import { organizerService, type ArbitroResumo } from "../../application/services/organizerService";
import { scoresheetService, type MatchScoresheetContext } from "../../application/services/scoresheetService";
import {
  EVENTOS_PARTIDA_CATALOGO,
  getEventosPermitidosPorModalidade,
  getPosicoesPorModalidade,
  MODALIDADE_LABELS,
  POSICOES_CATALOGO,
  type AtletaElegivel,
  type AtletaEscalado,
  type EscalacaoPartida,
  type EventoPartida,
  type Parcial,
  type Partida,
  type TipoEventoPartida,
} from "../../domain/sports.types";
import { DashboardLayout } from "../components/dashboard/DashboardLayout";
import { Button } from "../components/ui/Button";
import { Input } from "../components/ui/Input";
import { Modal } from "../components/ui/Modal";
import { Select } from "../components/ui/Select";

function formatDateTimeBR(iso?: string | null): string {
  if (!iso) return "Data não informada";
  const d = new Date(iso);
  if (Number.isNaN(d.getTime())) return iso;
  return d.toLocaleString("pt-BR", {
    day: "2-digit",
    month: "2-digit",
    year: "numeric",
    hour: "2-digit",
    minute: "2-digit",
  });
}

function getPosicaoLabel(posicao?: string | null): string {
  if (!posicao) return "—";
  const found = POSICOES_CATALOGO[posicao as keyof typeof POSICOES_CATALOGO];
  return found ? found.label : posicao;
}

export function MatchScoresheetPage() {
  const { matchId } = useParams<{ matchId: string }>();
  const location = useLocation();
  const fallbackMatch = (location.state as { match?: Partida } | null)?.match;
  const { user, role } = useAuth();

  const [context, setContext] = useState<MatchScoresheetContext | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  const [loadError, setLoadError] = useState<string | null>(null);

  // Estado do formulário de cadastro único da súmula pelo árbitro
  const [golsMandante, setGolsMandante] = useState<number>(0);
  const [golsVisitante, setGolsVisitante] = useState<number>(0);
  const [parciais, setParciais] = useState<Parcial[]>([]);
  const [eventos, setEventos] = useState<EventoPartida[]>([]);
  const [observacoes, setObservacoes] = useState<string>("");

  // Estado do formulário de adição de evento
  const [eventoTipo, setEventoTipo] = useState<TipoEventoPartida>("GOL");
  const [eventoEquipeId, setEventoEquipeId] = useState<string>("");
  const [eventoJogadorId, setEventoJogadorId] = useState<string>("");
  const [eventoSecundarioId, setEventoSecundarioId] = useState<string>("");
  const [eventoPeriodo, setEventoPeriodo] = useState<string>("1");
  const [eventoMinuto, setEventoMinuto] = useState<string>("");
  const [eventoValor, setEventoValor] = useState<string>("1");
  const [eventoObs, setEventoObs] = useState<string>("");
  const [eventError, setEventError] = useState<string | null>(null);

  // Estado de submissão definitiva da súmula
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [isConfirmModalOpen, setIsConfirmModalOpen] = useState(false);
  const [feedback, setFeedback] = useState<string | null>(null);
  const [submitError, setSubmitError] = useState<string | null>(null);

  // Estado de designação de árbitro (Organizador)
  const [referees, setReferees] = useState<ArbitroResumo[]>([]);
  const [selectedRefereeId, setSelectedRefereeId] = useState<string>("");
  const [isAssigningReferee, setIsAssigningReferee] = useState(false);
  const [refereeFeedback, setRefereeFeedback] = useState<string | null>(null);
  const [refereeError, setRefereeError] = useState<string | null>(null);

  // Estado de definição de escalação (Dirigente)
  const [managedTeamId, setManagedTeamId] = useState<string | null>(null);
  const [eligibleAthletes, setEligibleAthletes] = useState<AtletaElegivel[]>([]);
  const [isLoadingLineupEditor, setIsLoadingLineupEditor] = useState(false);
  const [savingAthleteId, setSavingAthleteId] = useState<string | null>(null);
  const [lineupError, setLineupError] = useState<string | null>(null);
  const [lineupFeedback, setLineupFeedback] = useState<string | null>(null);
  const [selectedPositionByAthlete, setSelectedPositionByAthlete] = useState<Record<string, string>>({});

  const isChampionshipOrganizer = useMemo(() => {
    if (!context || !user || role !== "ORGANIZADOR") return false;
    return !context.championship?.organizadorId || context.championship.organizadorId === user.id;
  }, [context, user, role]);

  useEffect(() => {
    if (!context) return;
    setSelectedRefereeId(context.match.arbitroId ?? "");
  }, [context?.match.arbitroId]);

  useEffect(() => {
    let active = true;
    async function loadReferees() {
      if (!isChampionshipOrganizer) return;
      try {
        const list = await organizerService.listReferees();
        if (active) setReferees(list);
      } catch {
        // Falha silenciosa caso não haja árbitros carregados
      }
    }
    loadReferees();
    return () => {
      active = false;
    };
  }, [isChampionshipOrganizer]);

  // Identifica qual time da partida pertence ao dirigente autenticado e carrega os atletas elegíveis
  useEffect(() => {
    let active = true;

    async function loadManagerLineupData() {
      if (!context || !matchId || role !== "DIRIGENTE") {
        setManagedTeamId(null);
        return;
      }

      setIsLoadingLineupEditor(true);
      setLineupError(null);

      try {
        const myTeams = await managerService.listMyTeams();
        const homeId = context.lineups.mandante?.time.id ?? context.match.timeCasaId;
        const awayId = context.lineups.visitante?.time.id ?? context.match.timeVisitanteId;

        const matchingTeam = myTeams.find((t) => t.id === homeId || t.id === awayId);
        if (!active) return;

        if (!matchingTeam) {
          setManagedTeamId(null);
          return;
        }

        setManagedTeamId(matchingTeam.id);

        const eligible = await scoresheetService.listEligibleAthletes(matchId, matchingTeam.id);
        if (!active) return;

        setEligibleAthletes(eligible);

        const currentLineup = matchingTeam.id === homeId ? context.lineups.mandante : context.lineups.visitante;

        const initialPositions: Record<string, string> = {};
        for (const el of eligible) {
          const escalado = currentLineup?.atletas.find((a) => a.atletaId === el.atletaId);
          initialPositions[el.atletaId] = escalado?.posicaoNaPartida ?? (el.posicao ? String(el.posicao) : "ATLETA");
        }
        setSelectedPositionByAthlete(initialPositions);
      } catch (err) {
        if (active) {
          setLineupError(err instanceof Error ? err.message : "Não foi possível carregar os atletas elegíveis para escalação.");
        }
      } finally {
        if (active) setIsLoadingLineupEditor(false);
      }
    }

    loadManagerLineupData();
    return () => {
      active = false;
    };
  }, [context?.match.id, role, matchId]);

  async function handleAssignReferee() {
    if (!matchId || !selectedRefereeId || !isChampionshipOrganizer) return;

    setIsAssigningReferee(true);
    setRefereeError(null);
    setRefereeFeedback(null);

    try {
      const updatedMatch = await organizerService.assignMatchReferee(matchId, selectedRefereeId);
      setContext((prev) =>
        prev
          ? {
              ...prev,
              match: {
                ...prev.match,
                arbitroId: updatedMatch.arbitroId,
              },
            }
          : prev,
      );
      setRefereeFeedback("Árbitro atribuído à partida com sucesso!");
    } catch (err) {
      setRefereeError(err instanceof Error ? err.message : "Não foi possível atribuir o árbitro.");
    } finally {
      setIsAssigningReferee(false);
    }
  }

  useEffect(() => {
    let isMounted = true;

    async function load() {
      if (!matchId) {
        setLoadError("Identificador da partida inválido.");
        setIsLoading(false);
        return;
      }

      try {
        const data = await scoresheetService.loadMatchScoresheetContext(matchId, fallbackMatch);
        if (!isMounted) return;

        setContext(data);

        const modalidade = data.championship?.modalidade ?? data.match.modalidade;
        const allowedEvents = getEventosPermitidosPorModalidade(modalidade);
        if (allowedEvents.length > 0) {
          setEventoTipo(allowedEvents[0].value);
        }

        const defaultTeamId = data.lineups.mandante?.time.id ?? data.match.timeCasaId ?? "";
        setEventoEquipeId(defaultTeamId);

        if (data.scoresheet) {
          setGolsMandante(data.scoresheet.golsMandante);
          setGolsVisitante(data.scoresheet.golsVisitante);
          setParciais(data.scoresheet.parciais ?? []);
          setEventos(data.scoresheet.eventos ?? []);
          setObservacoes(data.scoresheet.observacoes ?? "");
        } else {
          setGolsMandante(data.match.placarCasa ?? 0);
          setGolsVisitante(data.match.placarVisitante ?? 0);
        }
      } catch (err) {
        if (isMounted) {
          setLoadError(err instanceof Error ? err.message : "Erro ao carregar os dados da súmula.");
        }
      } finally {
        if (isMounted) setIsLoading(false);
      }
    }

    load();
    return () => {
      isMounted = false;
    };
  }, [matchId, fallbackMatch]);

  const modalidade = context?.championship?.modalidade ?? context?.match.modalidade;
  const allowedEventConfigs = useMemo(() => getEventosPermitidosPorModalidade(modalidade), [modalidade]);
  const modalityPositions = useMemo(() => {
    if (!modalidade) return Object.values(POSICOES_CATALOGO);
    return getPosicoesPorModalidade(modalidade);
  }, [modalidade]);

  // Súmula já cadastrada (bloqueia qualquer edição posterior)
  const hasScoresheet = Boolean(context?.scoresheet);
  const isMatchFinished = context?.match.status === "FINALIZADA";

  // Somente o árbitro designado pode cadastrar a súmula, e apenas se ela ainda não foi cadastrada
  const canRegisterScoresheet = useMemo(() => {
    if (!context || hasScoresheet || isMatchFinished || !user) return false;
    if (role !== "ARBITRO") return false;
    return !context.match.arbitroId || context.match.arbitroId === user.id;
  }, [context, hasScoresheet, isMatchFinished, user, role]);

  // Escalação do time gerenciado pelo dirigente logado
  const isManagedHomeTeam = useMemo(() => {
    if (!context || !managedTeamId) return false;
    const homeId = context.lineups.mandante?.time.id ?? context.match.timeCasaId;
    return managedTeamId === homeId;
  }, [context, managedTeamId]);

  const managedLineup: EscalacaoPartida | null = useMemo(() => {
    if (!context || !managedTeamId) return null;
    return isManagedHomeTeam ? context.lineups.mandante : context.lineups.visitante;
  }, [context, managedTeamId, isManagedHomeTeam]);

  const canManageLineup = useMemo(() => {
    if (!context || !managedTeamId || role !== "DIRIGENTE") return false;
    if (hasScoresheet || isMatchFinished) return false;
    if (managedLineup?.fechada) return false;
    return true;
  }, [context, managedTeamId, role, hasScoresheet, isMatchFinished, managedLineup?.fechada]);

  function applyUpdatedLineup(updated: EscalacaoPartida) {
    setContext((prev) => {
      if (!prev) return prev;
      const homeId = prev.lineups.mandante?.time.id ?? prev.match.timeCasaId;
      const isHome = updated.time.id === homeId;
      const nextMandante = isHome ? updated : prev.lineups.mandante;
      const nextVisitante = !isHome ? updated : prev.lineups.visitante;
      return {
        ...prev,
        lineups: {
          ...prev.lineups,
          fechada: Boolean(nextMandante?.fechada && nextVisitante?.fechada),
          mandante: nextMandante,
          visitante: nextVisitante,
        },
      };
    });
  }

  async function handleSetAthleteStatus(athlete: AtletaElegivel, status: "TITULAR" | "RESERVA" | "FORA") {
    if (!matchId || !managedTeamId || !canManageLineup) return;

    setSavingAthleteId(athlete.atletaId);
    setLineupError(null);
    setLineupFeedback(null);

    try {
      if (status === "FORA") {
        const updated = await scoresheetService.removeLineupPlayer(matchId, managedTeamId, athlete.atletaId);
        applyUpdatedLineup(updated);
        setLineupFeedback(`${athlete.nome} removido dos relacionados.`);
      } else {
        const posicaoNaPartida = selectedPositionByAthlete[athlete.atletaId] || (athlete.posicao ? String(athlete.posicao) : "ATLETA");

        const updated = await scoresheetService.upsertLineupPlayer(matchId, managedTeamId, athlete.atletaId, {
          titular: status === "TITULAR",
          posicaoNaPartida,
        });
        applyUpdatedLineup(updated);
        setLineupFeedback(`${athlete.nome} definido como ${status === "TITULAR" ? "Titular" : "Reserva"}.`);
      }
    } catch (err) {
      setLineupError(err instanceof Error ? err.message : "Não foi possível atualizar a escalação do atleta.");
    } finally {
      setSavingAthleteId(null);
    }
  }

  async function handleChangeAthleteMatchPosition(athlete: AtletaElegivel, nextPosition: string) {
    setSelectedPositionByAthlete((prev) => ({ ...prev, [athlete.atletaId]: nextPosition }));

    const alreadySelected = managedLineup?.atletas.find((a) => a.atletaId === athlete.atletaId);
    if (!alreadySelected || !matchId || !managedTeamId || !canManageLineup) return;

    setSavingAthleteId(athlete.atletaId);
    setLineupError(null);
    setLineupFeedback(null);

    try {
      const updated = await scoresheetService.upsertLineupPlayer(matchId, managedTeamId, athlete.atletaId, {
        titular: alreadySelected.titular,
        posicaoNaPartida: nextPosition,
      });
      applyUpdatedLineup(updated);
      setLineupFeedback(`Posição de ${athlete.nome} atualizada.`);
    } catch (err) {
      setLineupError(err instanceof Error ? err.message : "Não foi possível atualizar a posição do atleta.");
    } finally {
      setSavingAthleteId(null);
    }
  }

  const athletesByTeam = useMemo(() => {
    const map = new Map<string, { id: string; label: string }[]>();
    const mandante = context?.lineups.mandante;
    const visitante = context?.lineups.visitante;

    if (mandante) {
      map.set(
        mandante.time.id,
        mandante.atletas.map((a: AtletaEscalado) => ({
          id: a.atletaId,
          label: `${a.numero != null ? `#${a.numero} ` : ""}${a.nome}${a.titular ? " (Titular)" : ""}`,
        })),
      );
    }

    if (visitante) {
      map.set(
        visitante.time.id,
        visitante.atletas.map((a: AtletaEscalado) => ({
          id: a.atletaId,
          label: `${a.numero != null ? `#${a.numero} ` : ""}${a.nome}${a.titular ? " (Titular)" : ""}`,
        })),
      );
    }

    return map;
  }, [context]);

  const athleteNameLookup = useMemo(() => {
    const lookup = new Map<string, string>();
    for (const list of athletesByTeam.values()) {
      for (const item of list) {
        lookup.set(item.id, item.label);
      }
    }
    return lookup;
  }, [athletesByTeam]);

  const currentTeamAthletes = athletesByTeam.get(eventoEquipeId) ?? [];
  const selectedEventConfig = EVENTOS_PARTIDA_CATALOGO[eventoTipo];

  function handleAddParcial() {
    const nextPeriodo = parciais.length + 1;
    setParciais((prev) => [...prev, { periodo: nextPeriodo, casa: 0, visitante: 0 }]);
  }

  function handleUpdateParcial(index: number, field: "casa" | "visitante", value: number) {
    setParciais((prev) => prev.map((item, idx) => (idx === index ? { ...item, [field]: Math.max(0, Number.isNaN(value) ? 0 : value) } : item)));
  }

  function handleRemoveParcial(index: number) {
    setParciais((prev) => prev.filter((_, idx) => idx !== index).map((item, idx) => ({ ...item, periodo: idx + 1 })));
  }

  function handleAddEvento() {
    setEventError(null);

    if (!eventoEquipeId) {
      setEventError("Selecione a equipe envolvida no evento.");
      return;
    }

    if (!eventoJogadorId) {
      setEventError("Selecione o atleta principal relacionado na escalação.");
      return;
    }

    if (selectedEventConfig.exigeSecundario && !eventoSecundarioId) {
      setEventError("Para substituições, informe o atleta que entra em quadra/campo.");
      return;
    }

    if (eventoSecundarioId && eventoSecundarioId === eventoJogadorId) {
      setEventError("O atleta secundário deve ser diferente do atleta principal.");
      return;
    }

    const parsedMinuto = eventoMinuto.trim() !== "" ? Number(eventoMinuto) : null;
    const parsedPeriodo = eventoPeriodo.trim() !== "" ? Number(eventoPeriodo) : null;
    const parsedValor = selectedEventConfig.pontua && eventoValor.trim() !== "" ? Math.max(1, Number(eventoValor)) : null;

    const novoEvento: EventoPartida = {
      tipo: eventoTipo,
      equipeId: eventoEquipeId,
      jogadorId: eventoJogadorId,
      atletaSecundarioId: selectedEventConfig.aceitaSecundario && eventoSecundarioId ? eventoSecundarioId : null,
      minuto: parsedMinuto,
      periodo: parsedPeriodo,
      valor: parsedValor,
      observacao: eventoObs.trim() || null,
    };

    setEventos((prev) => [...prev, novoEvento]);

    if (selectedEventConfig.pontua) {
      const increment = parsedValor ?? 1;
      const homeId = context?.lineups.mandante?.time.id ?? context?.match.timeCasaId;
      if (eventoEquipeId === homeId) {
        setGolsMandante((prev) => prev + increment);
      } else {
        setGolsVisitante((prev) => prev + increment);
      }
    }

    setEventoJogadorId("");
    setEventoSecundarioId("");
    setEventoMinuto("");
    setEventoObs("");
  }

  function handleRemoveEvento(index: number) {
    setEventos((prev) => prev.filter((_, idx) => idx !== index));
  }

  function handleOpenConfirmModal(e: FormEvent) {
    e.preventDefault();
    if (!canRegisterScoresheet) return;
    setSubmitError(null);
    setIsConfirmModalOpen(true);
  }

  async function handleRegisterScoresheet() {
    if (!matchId || !canRegisterScoresheet) return;

    setIsSubmitting(true);
    setSubmitError(null);
    setFeedback(null);

    try {
      await scoresheetService.saveDraft(matchId, {
        golsMandante: Math.max(0, golsMandante),
        golsVisitante: Math.max(0, golsVisitante),
        parciais,
        observacoes: observacoes.trim() || null,
        eventos,
      });

      const finalized = await scoresheetService.finalize(matchId);

      setContext((prev) =>
        prev
          ? {
              ...prev,
              scoresheet: finalized,
              match: {
                ...prev.match,
                placarCasa: finalized.golsMandante,
                placarVisitante: finalized.golsVisitante,
                status: "FINALIZADA",
              },
            }
          : prev,
      );
      setGolsMandante(finalized.golsMandante);
      setGolsVisitante(finalized.golsVisitante);
      setParciais(finalized.parciais ?? []);
      setEventos(finalized.eventos ?? []);
      setObservacoes(finalized.observacoes ?? "");
      setIsConfirmModalOpen(false);
      setFeedback("Súmula cadastrada com sucesso! Os dados foram homologados em modo somente leitura.");
    } catch (err) {
      setIsConfirmModalOpen(false);
      setSubmitError(err instanceof Error ? err.message : "Não foi possível cadastrar a súmula.");
    } finally {
      setIsSubmitting(false);
    }
  }

  const managedTeamName = isManagedHomeTeam ? context?.match.timeCasaNome : context?.match.timeVisitanteNome;

  return (
    <DashboardLayout
      actions={
        <Link
          to="/dashboard"
          className="inline-flex items-center justify-center gap-2 rounded-lg border border-slate-300 bg-white px-4 py-2 text-xs font-semibold text-slate-700 transition-colors hover:bg-slate-50 dark:border-slate-700 dark:bg-slate-800 dark:text-slate-200 dark:hover:bg-slate-700"
        >
          <svg className="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={2}>
            <path strokeLinecap="round" strokeLinejoin="round" d="M10.5 19.5L3 12m0 0l7.5-7.5M3 12h18" />
          </svg>
          Voltar
        </Link>
      }
    >
      {isLoading ? (
        <div className="h-72 animate-pulse rounded-2xl border border-slate-200 bg-white dark:border-slate-800 dark:bg-slate-900" />
      ) : loadError || !context ? (
        <div className="rounded-2xl border border-red-200 bg-red-50 p-8 text-center text-sm text-red-700 dark:border-red-500/30 dark:bg-red-500/10 dark:text-red-300">
          {loadError ?? "Não foi possível carregar a partida."}
        </div>
      ) : (
        <div className="grid grid-cols-1 lg:grid-cols-12 gap-6 items-start">
          {/* Coluna Principal (8 colunas) */}
          <div className="lg:col-span-8 space-y-6">
            {/* PAINEL DE ESCALAÇÃO DO DIRIGENTE (quando o usuário logado é dirigente de um dos times e a partida ainda não possui súmula) */}
            {role === "DIRIGENTE" && managedTeamId && !hasScoresheet && (
              <section className="rounded-2xl border border-slate-200 bg-white p-6 sm:p-8 shadow-xs dark:border-slate-800 dark:bg-slate-900 space-y-5">
                <div className="flex flex-wrap items-start justify-between gap-3 border-b border-slate-100 pb-4 dark:border-slate-800">
                  <div>
                    <span className="mono-meta text-[10px] font-semibold text-sky-600 dark:text-sky-400">Pré-Jogo • {managedTeamName}</span>
                    <h2 className="mt-1 text-lg font-bold tracking-tight text-slate-900 dark:text-white">Escalação da Partida</h2>
                    <p className="mt-0.5 text-xs text-slate-500 dark:text-slate-400">
                      Selecione os titulares e reservas aptos do elenco aprovado. A escalação ficará disponível automaticamente para a arbitragem.
                    </p>
                  </div>

                  <div className="flex items-center gap-2">
                    <span className="rounded-lg border border-slate-200 bg-slate-50 px-3 py-1.5 mono-meta text-[11px] font-bold text-slate-700 dark:border-slate-700 dark:bg-slate-950 dark:text-slate-300">
                      Titulares: {managedLineup?.titulares ?? 0}
                    </span>
                    <span className="rounded-lg border border-sky-200 bg-sky-50 px-3 py-1.5 mono-meta text-[11px] font-bold text-sky-700 dark:border-sky-500/30 dark:bg-sky-500/10 dark:text-sky-300">
                      Relacionados: {managedLineup?.relacionados ?? 0}
                    </span>
                  </div>
                </div>

                {managedLineup?.fechada && (
                  <div className="rounded-xl border border-amber-200 bg-amber-50 p-3.5 text-xs text-amber-800 dark:border-amber-500/30 dark:bg-amber-500/10 dark:text-amber-300">
                    O prazo para alteração da escalação foi encerrado no horário de início da partida.
                  </div>
                )}

                {lineupError && (
                  <div className="rounded-xl border border-red-200 bg-red-50 p-3.5 text-xs font-medium text-red-700 dark:border-red-500/30 dark:bg-red-500/10 dark:text-red-300">
                    {lineupError}
                  </div>
                )}

                {lineupFeedback && (
                  <div className="rounded-xl border border-emerald-200 bg-emerald-50 p-3 text-xs font-medium text-emerald-700 dark:border-emerald-500/30 dark:bg-emerald-500/10 dark:text-emerald-300">
                    {lineupFeedback}
                  </div>
                )}

                {isLoadingLineupEditor ? (
                  <div className="h-44 animate-pulse rounded-xl bg-slate-100 dark:bg-slate-800" />
                ) : eligibleAthletes.length === 0 ? (
                  <div className="rounded-xl border border-dashed border-slate-300 bg-slate-50/50 p-6 text-center dark:border-slate-800 dark:bg-slate-950/40 space-y-1">
                    <p className="text-sm font-bold text-slate-900 dark:text-white">Nenhum atleta elegível encontrado</p>
                    <p className="text-xs text-slate-500 dark:text-slate-400">
                      Certifique-se de que a inscrição da equipe neste campeonato esteja aprovada e possua atletas ativos e aptos no elenco.
                    </p>
                  </div>
                ) : (
                  <div className="overflow-x-auto rounded-xl border border-slate-200 dark:border-slate-800">
                    <table className="w-full text-left text-xs">
                      <thead className="border-b border-slate-200 bg-slate-50/80 text-[11px] font-semibold uppercase text-slate-500 dark:border-slate-800 dark:bg-slate-950/60 dark:text-slate-400">
                        <tr>
                          <th className="px-3.5 py-3">Camisa</th>
                          <th className="px-3.5 py-3">Atleta</th>
                          <th className="px-3.5 py-3">Posição na Partida</th>
                          <th className="px-3.5 py-3 text-right">Situação</th>
                        </tr>
                      </thead>
                      <tbody className="divide-y divide-slate-100 dark:divide-slate-800">
                        {eligibleAthletes.map((athlete) => {
                          const currentEntry = managedLineup?.atletas.find((a) => a.atletaId === athlete.atletaId);
                          const currentStatus: "TITULAR" | "RESERVA" | "FORA" = !currentEntry ? "FORA" : currentEntry.titular ? "TITULAR" : "RESERVA";
                          const isBusy = savingAthleteId === athlete.atletaId;
                          const selectedPos = selectedPositionByAthlete[athlete.atletaId] ?? (athlete.posicao ? String(athlete.posicao) : "ATLETA");

                          return (
                            <tr
                              key={athlete.atletaId}
                              className={`transition-colors ${
                                currentStatus === "TITULAR"
                                  ? "bg-emerald-50/40 dark:bg-emerald-500/5"
                                  : currentStatus === "RESERVA"
                                    ? "bg-sky-50/40 dark:bg-sky-500/5"
                                    : "hover:bg-slate-50/60 dark:hover:bg-slate-950/40"
                              }`}
                            >
                              <td className="px-3.5 py-3 font-mono font-bold text-slate-700 dark:text-slate-300">#{athlete.numero}</td>

                              <td className="px-3.5 py-3">
                                <p className="font-semibold text-slate-900 dark:text-white">{athlete.nome}</p>
                                <p className="text-[11px] text-slate-500 dark:text-slate-400">
                                  {athlete.idade != null ? `${athlete.idade} anos • ` : ""}
                                  Origem: {getPosicaoLabel(athlete.posicao ? String(athlete.posicao) : null)}
                                </p>
                              </td>

                              <td className="px-3.5 py-3">
                                <select
                                  aria-label={`Posição de ${athlete.nome}`}
                                  disabled={!canManageLineup || isBusy}
                                  value={selectedPos}
                                  onChange={(e) => handleChangeAthleteMatchPosition(athlete, e.target.value)}
                                  className="rounded-lg border border-slate-300 bg-white px-2.5 py-1.5 text-xs text-slate-800 focus:border-sky-500 focus:outline-none disabled:opacity-50 dark:border-slate-700 dark:bg-slate-900 dark:text-slate-200"
                                >
                                  {modalityPositions.map((pos) => (
                                    <option key={pos.value} value={pos.value}>
                                      {pos.label}
                                    </option>
                                  ))}
                                </select>
                              </td>

                              <td className="px-3.5 py-3">
                                <div className="flex items-center justify-end gap-1.5">
                                  <button
                                    type="button"
                                    disabled={!canManageLineup || isBusy || currentStatus === "TITULAR"}
                                    onClick={() => handleSetAthleteStatus(athlete, "TITULAR")}
                                    className={`rounded-lg px-2.5 py-1 text-[11px] font-semibold transition-colors ${
                                      currentStatus === "TITULAR"
                                        ? "bg-emerald-600 text-white dark:bg-emerald-500 dark:text-slate-950"
                                        : "border border-slate-200 bg-white text-slate-600 hover:bg-slate-100 disabled:opacity-50 dark:border-slate-700 dark:bg-slate-900 dark:text-slate-300"
                                    }`}
                                  >
                                    Titular
                                  </button>

                                  <button
                                    type="button"
                                    disabled={!canManageLineup || isBusy || currentStatus === "RESERVA"}
                                    onClick={() => handleSetAthleteStatus(athlete, "RESERVA")}
                                    className={`rounded-lg px-2.5 py-1 text-[11px] font-semibold transition-colors ${
                                      currentStatus === "RESERVA"
                                        ? "bg-sky-600 text-white dark:bg-sky-500 dark:text-slate-950"
                                        : "border border-slate-200 bg-white text-slate-600 hover:bg-slate-100 disabled:opacity-50 dark:border-slate-700 dark:bg-slate-900 dark:text-slate-300"
                                    }`}
                                  >
                                    Reserva
                                  </button>

                                  {currentStatus !== "FORA" && (
                                    <button
                                      type="button"
                                      disabled={!canManageLineup || isBusy}
                                      onClick={() => handleSetAthleteStatus(athlete, "FORA")}
                                      title="Remover dos relacionados"
                                      className="rounded-lg border border-red-200 bg-red-50 px-2 py-1 text-[11px] font-semibold text-red-600 hover:bg-red-100 disabled:opacity-50 dark:border-red-500/30 dark:bg-red-500/10 dark:text-red-400"
                                    >
                                      Remover
                                    </button>
                                  )}
                                </div>
                              </td>
                            </tr>
                          );
                        })}
                      </tbody>
                    </table>
                  </div>
                )}
              </section>
            )}

            {/* CASO 1: Partida ainda não possui súmula e usuário não é o árbitro apto a cadastrar */}
            {!hasScoresheet && !canRegisterScoresheet ? (
              <section className="rounded-2xl border border-slate-200 bg-white p-8 sm:p-10 shadow-xs dark:border-slate-800 dark:bg-slate-900 text-center space-y-4">
                <div className="mx-auto flex h-12 w-12 items-center justify-center rounded-full bg-slate-100 text-slate-500 dark:bg-slate-800 dark:text-slate-400">
                  <svg className="h-6 w-6" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={1.8}>
                    <path
                      strokeLinecap="round"
                      strokeLinejoin="round"
                      d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z"
                    />
                  </svg>
                </div>

                <div className="space-y-1.5">
                  <span className="mono-meta text-[10px] font-bold uppercase tracking-wider text-sky-600 dark:text-sky-400">
                    {context.match.timeCasaSigla} × {context.match.timeVisitanteSigla}
                  </span>
                  <h2 className="text-lg font-bold text-slate-900 dark:text-white">Súmula ainda não disponível</h2>
                  <p className="mx-auto max-w-md text-sm text-slate-500 dark:text-slate-400">
                    A súmula oficial desta partida ainda não foi cadastrada pelo árbitro responsável. Assim que o registro for concluído, o placar e a listagem de eventos serão
                    exibidos aqui.
                  </p>
                </div>
              </section>
            ) : canRegisterScoresheet ? (
              /* CASO 2: Árbitro responsável realizando o cadastro único da súmula */
              <form onSubmit={handleOpenConfirmModal} className="space-y-6">
                {/* Cabeçalho & Placar Oficial */}
                <section className="rounded-2xl border border-slate-200 bg-white p-6 sm:p-8 shadow-xs dark:border-slate-800 dark:bg-slate-900 space-y-6">
                  <div className="flex flex-wrap items-center justify-between gap-2">
                    <div className="flex items-center gap-2">
                      <span className="inline-block rounded-full bg-sky-100 px-3 py-1 mono-meta text-[10px] font-bold text-sky-700 dark:bg-sky-500/15 dark:text-sky-300">
                        {modalidade ? MODALIDADE_LABELS[modalidade] : "Súmula Oficial"}
                      </span>
                      {context.match.campeonatoNome && <span className="text-xs font-medium text-slate-500 dark:text-slate-400">{context.match.campeonatoNome}</span>}
                    </div>

                    <span className="rounded-md border border-sky-200 bg-sky-50 px-2.5 py-1 mono-meta text-[10px] font-bold text-sky-700 dark:border-sky-500/30 dark:bg-sky-500/10 dark:text-sky-400">
                      Cadastro da Arbitragem
                    </span>
                  </div>

                  {/* Placar Mandante vs Visitante */}
                  <div className="grid grid-cols-1 sm:grid-cols-11 items-center gap-4 rounded-2xl border border-slate-200 bg-slate-50/70 p-5 dark:border-slate-800 dark:bg-slate-950/50">
                    <div className="sm:col-span-4 flex flex-col items-center text-center gap-2">
                      <span className="inline-flex h-12 w-14 items-center justify-center rounded-xl bg-sky-600 font-mono text-sm font-bold text-white dark:bg-sky-500 dark:text-slate-950">
                        {context.match.timeCasaSigla.slice(0, 4)}
                      </span>
                      <div>
                        <p className="text-sm font-bold text-slate-900 dark:text-white">{context.match.timeCasaNome}</p>
                        <span className="mono-meta text-[10px] text-slate-400">Mandante</span>
                      </div>
                    </div>

                    <div className="sm:col-span-3 flex items-center justify-center gap-3">
                      <input
                        type="number"
                        min={0}
                        max={32767}
                        aria-label={`Placar ${context.match.timeCasaNome}`}
                        value={golsMandante}
                        onChange={(e) => setGolsMandante(Math.max(0, Number(e.target.value)))}
                        className="h-14 w-16 rounded-xl border border-slate-300 bg-white text-center font-mono text-2xl font-bold text-slate-900 focus:border-sky-500 focus:outline-none focus:ring-2 focus:ring-sky-500/20 dark:border-slate-700 dark:bg-slate-900 dark:text-white"
                      />
                      <span className="font-mono text-lg font-bold text-slate-400">×</span>
                      <input
                        type="number"
                        min={0}
                        max={32767}
                        aria-label={`Placar ${context.match.timeVisitanteNome}`}
                        value={golsVisitante}
                        onChange={(e) => setGolsVisitante(Math.max(0, Number(e.target.value)))}
                        className="h-14 w-16 rounded-xl border border-slate-300 bg-white text-center font-mono text-2xl font-bold text-slate-900 focus:border-sky-500 focus:outline-none focus:ring-2 focus:ring-sky-500/20 dark:border-slate-700 dark:bg-slate-900 dark:text-white"
                      />
                    </div>

                    <div className="sm:col-span-4 flex flex-col items-center text-center gap-2">
                      <span className="inline-flex h-12 w-14 items-center justify-center rounded-xl bg-slate-700 font-mono text-sm font-bold text-white dark:bg-slate-800 dark:text-slate-200">
                        {context.match.timeVisitanteSigla.slice(0, 4)}
                      </span>
                      <div>
                        <p className="text-sm font-bold text-slate-900 dark:text-white">{context.match.timeVisitanteNome}</p>
                        <span className="mono-meta text-[10px] text-slate-400">Visitante</span>
                      </div>
                    </div>
                  </div>

                  {/* Parciais / Sets / Quartos */}
                  <div className="space-y-3 border-t border-slate-100 pt-5 dark:border-slate-800">
                    <div className="flex items-center justify-between gap-2">
                      <div>
                        <span className="mono-meta text-[10px] font-semibold text-sky-600 dark:text-sky-400">Desdobramento por Período</span>
                        <h3 className="text-sm font-bold text-slate-900 dark:text-white">Parciais / Sets / Quartos ({parciais.length})</h3>
                      </div>

                      <Button type="button" variant="secondary" onClick={handleAddParcial} className="px-3 py-1.5 text-xs">
                        + Adicionar Período
                      </Button>
                    </div>

                    {parciais.length === 0 ? (
                      <p className="text-xs text-slate-500 dark:text-slate-400">Nenhuma parcial registrada (opcional para futebol/futsal; recomendado para vôlei e basquete).</p>
                    ) : (
                      <div className="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 gap-3">
                        {parciais.map((p, idx) => (
                          <div
                            key={p.periodo}
                            className="flex items-center justify-between gap-2 rounded-xl border border-slate-200 bg-slate-50/60 p-3 dark:border-slate-800 dark:bg-slate-950/40"
                          >
                            <span className="mono-meta text-xs font-bold text-slate-600 dark:text-slate-300">{p.periodo}º Per.</span>

                            <div className="flex items-center gap-1.5">
                              <input
                                type="number"
                                min={0}
                                value={p.casa}
                                onChange={(e) => handleUpdateParcial(idx, "casa", Number(e.target.value))}
                                className="w-12 rounded-md border border-slate-300 bg-white px-1.5 py-1 text-center font-mono text-xs font-bold dark:border-slate-700 dark:bg-slate-900 dark:text-white"
                              />
                              <span className="text-xs text-slate-400">×</span>
                              <input
                                type="number"
                                min={0}
                                value={p.visitante}
                                onChange={(e) => handleUpdateParcial(idx, "visitante", Number(e.target.value))}
                                className="w-12 rounded-md border border-slate-300 bg-white px-1.5 py-1 text-center font-mono text-xs font-bold dark:border-slate-700 dark:bg-slate-900 dark:text-white"
                              />
                            </div>

                            <button
                              type="button"
                              onClick={() => handleRemoveParcial(idx)}
                              aria-label={`Remover ${p.periodo}º período`}
                              className="text-xs text-slate-400 hover:text-red-500"
                            >
                              ✕
                            </button>
                          </div>
                        ))}
                      </div>
                    )}
                  </div>
                </section>

                {/* Inserção de Eventos e Observações (Restrito ao Árbitro) */}
                <section className="rounded-2xl border border-slate-200 bg-white p-6 sm:p-8 shadow-xs dark:border-slate-800 dark:bg-slate-900 space-y-6">
                  <div className="border-b border-slate-100 pb-4 dark:border-slate-800">
                    <span className="mono-meta text-[10px] font-semibold text-sky-600 dark:text-sky-400">Ocorrências Disciplinares e Técnicas</span>
                    <h3 className="mt-1 text-lg font-bold tracking-tight text-slate-900 dark:text-white">Eventos da Partida ({eventos.length})</h3>
                  </div>

                  <div className="rounded-xl border border-slate-200 bg-slate-50/70 p-4 sm:p-5 dark:border-slate-800 dark:bg-slate-950/40 space-y-4">
                    <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                      <Select
                        label="Tipo de Evento"
                        value={eventoTipo}
                        onChange={(e) => {
                          setEventoTipo(e.target.value as TipoEventoPartida);
                          setEventoSecundarioId("");
                        }}
                        options={allowedEventConfigs.map((cfg) => ({
                          value: cfg.value,
                          label: cfg.label,
                        }))}
                      />

                      <Select
                        label="Equipe"
                        value={eventoEquipeId}
                        onChange={(e) => {
                          setEventoEquipeId(e.target.value);
                          setEventoJogadorId("");
                          setEventoSecundarioId("");
                        }}
                        options={[
                          ...(context.lineups.mandante
                            ? [
                                {
                                  value: context.lineups.mandante.time.id,
                                  label: `${context.lineups.mandante.time.nome} (Mandante)`,
                                },
                              ]
                            : context.match.timeCasaId
                              ? [{ value: context.match.timeCasaId, label: context.match.timeCasaNome }]
                              : []),
                          ...(context.lineups.visitante
                            ? [
                                {
                                  value: context.lineups.visitante.time.id,
                                  label: `${context.lineups.visitante.time.nome} (Visitante)`,
                                },
                              ]
                            : context.match.timeVisitanteId
                              ? [{ value: context.match.timeVisitanteId, label: context.match.timeVisitanteNome }]
                              : []),
                        ]}
                      />
                    </div>

                    <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                      <Select
                        label={eventoTipo === "SUBSTITUICAO" ? "Atleta que Sai" : "Atleta Principal"}
                        placeholder="Selecione um atleta relacionado..."
                        value={eventoJogadorId}
                        onChange={(e) => setEventoJogadorId(e.target.value)}
                        options={currentTeamAthletes.map((a) => ({
                          value: a.id,
                          label: a.label,
                        }))}
                      />

                      {selectedEventConfig.aceitaSecundario && (
                        <Select
                          label={selectedEventConfig.secundarioLabel ?? "Atleta Secundário"}
                          placeholder="Selecione o atleta..."
                          value={eventoSecundarioId}
                          onChange={(e) => setEventoSecundarioId(e.target.value)}
                          options={[
                            ...(!selectedEventConfig.exigeSecundario ? [{ value: "", label: "Nenhum" }] : []),
                            ...currentTeamAthletes.filter((a) => a.id !== eventoJogadorId).map((a) => ({ value: a.id, label: a.label })),
                          ]}
                        />
                      )}
                    </div>

                    <div className="grid grid-cols-2 sm:grid-cols-4 gap-3">
                      <Input label="Período" type="number" min={1} max={20} placeholder="1" value={eventoPeriodo} onChange={(e) => setEventoPeriodo(e.target.value)} />
                      <Input label="Minuto" type="number" min={0} max={300} placeholder="Ex: 18" value={eventoMinuto} onChange={(e) => setEventoMinuto(e.target.value)} />
                      {selectedEventConfig.pontua && (
                        <Input label="Pontos / Gols" type="number" min={1} max={10} value={eventoValor} onChange={(e) => setEventoValor(e.target.value)} />
                      )}
                      <div className={selectedEventConfig.pontua ? "col-span-2 sm:col-span-1" : "col-span-2"}>
                        <Input label="Observação" maxLength={255} placeholder="Opcional" value={eventoObs} onChange={(e) => setEventoObs(e.target.value)} />
                      </div>
                    </div>

                    {currentTeamAthletes.length === 0 && (
                      <p className="text-xs text-amber-600 dark:text-amber-400">Atenção: esta equipe ainda não possui atletas relacionados na escalação da partida.</p>
                    )}

                    {eventError && <p className="text-xs font-medium text-red-600 dark:text-red-400">{eventError}</p>}

                    <div className="flex justify-end">
                      <Button type="button" variant="secondary" onClick={handleAddEvento} className="px-4 py-2 text-xs">
                        + Inserir Evento
                      </Button>
                    </div>
                  </div>

                  {/* Pré-visualização dos Eventos Inseridos */}
                  {eventos.length === 0 ? (
                    <div className="rounded-xl border border-dashed border-slate-300 bg-slate-50/50 p-8 text-center dark:border-slate-800 dark:bg-slate-950/40">
                      <p className="text-xs text-slate-500 dark:text-slate-400">Nenhum evento inserido ainda.</p>
                    </div>
                  ) : (
                    <ul className="divide-y divide-slate-100 rounded-xl border border-slate-200 dark:divide-slate-800 dark:border-slate-800">
                      {eventos.map((ev, index) => {
                        const isHome = ev.equipeId === (context.lineups.mandante?.time.id ?? context.match.timeCasaId);
                        const teamSigla = isHome ? context.match.timeCasaSigla : context.match.timeVisitanteSigla;
                        const cfg = EVENTOS_PARTIDA_CATALOGO[ev.tipo];
                        const mainAthlete = athleteNameLookup.get(ev.jogadorId) ?? ev.jogadorId;
                        const secAthlete = ev.atletaSecundarioId ? (athleteNameLookup.get(ev.atletaSecundarioId) ?? ev.atletaSecundarioId) : null;

                        return (
                          <li key={`${ev.tipo}-${ev.jogadorId}-${index}`} className="flex flex-col sm:flex-row sm:items-center justify-between gap-3 p-3.5 text-sm">
                            <div className="flex items-start sm:items-center gap-3 min-w-0">
                              <span className="inline-flex h-7 w-12 shrink-0 items-center justify-center rounded-md bg-slate-100 font-mono text-[11px] font-bold text-slate-700 dark:bg-slate-800 dark:text-slate-300">
                                {ev.minuto != null ? `${ev.minuto}'` : ev.periodo != null ? `${ev.periodo}ºP` : "—"}
                              </span>

                              <div className="min-w-0">
                                <div className="flex flex-wrap items-center gap-2">
                                  <span className="rounded bg-sky-50 px-2 py-0.5 mono-meta text-[10px] font-bold text-sky-700 dark:bg-sky-500/15 dark:text-sky-300">
                                    {cfg?.label ?? ev.tipo}
                                    {ev.valor && ev.valor > 1 ? ` (+${ev.valor})` : ""}
                                  </span>
                                  <span className="mono-meta text-[10px] font-semibold text-slate-500">[{teamSigla}]</span>
                                  <span className="font-semibold text-slate-900 dark:text-white truncate">{mainAthlete}</span>
                                </div>

                                {secAthlete && (
                                  <p className="text-xs text-slate-500 dark:text-slate-400 mt-0.5">
                                    {ev.tipo === "SUBSTITUICAO" ? `Entra: ${secAthlete}` : `Assistência: ${secAthlete}`}
                                  </p>
                                )}

                                {ev.observacao && <p className="text-xs italic text-slate-500 dark:text-slate-400 mt-0.5">"{ev.observacao}"</p>}
                              </div>
                            </div>

                            <button
                              type="button"
                              onClick={() => handleRemoveEvento(index)}
                              className="self-end sm:self-center rounded-lg px-2.5 py-1 text-xs font-medium text-red-600 hover:bg-red-50 dark:text-red-400 dark:hover:bg-red-500/10"
                            >
                              Remover
                            </button>
                          </li>
                        );
                      })}
                    </ul>
                  )}

                  {/* Observações Gerais do Árbitro */}
                  <div className="space-y-1.5 pt-2 border-t border-slate-100 dark:border-slate-800">
                    <label htmlFor="sumula-observacoes" className="text-sm font-medium text-slate-700 dark:text-slate-300">
                      Observações da Arbitragem (máx. 1000 caracteres)
                    </label>
                    <textarea
                      id="sumula-observacoes"
                      rows={3}
                      maxLength={1000}
                      value={observacoes}
                      onChange={(e) => setObservacoes(e.target.value)}
                      placeholder="Relate ocorrências relevantes, atrasos, condições da quadra/campo ou observações disciplinares..."
                      className="w-full rounded-lg border border-slate-300 bg-white px-3.5 py-2.5 text-sm text-slate-900 placeholder-slate-400 focus:border-sky-500 focus:outline-none focus:ring-2 focus:ring-sky-500/20 dark:border-slate-700 dark:bg-slate-900 dark:text-slate-100"
                    />
                  </div>

                  {submitError && (
                    <div className="rounded-lg border border-red-200 bg-red-50 p-3 text-xs text-red-700 dark:border-red-500/30 dark:bg-red-500/10 dark:text-red-300">
                      {submitError}
                    </div>
                  )}

                  <div className="flex justify-end pt-4 border-t border-slate-100 dark:border-slate-800">
                    <Button type="submit" isLoading={isSubmitting}>
                      Cadastrar Súmula Oficial
                    </Button>
                  </div>
                </section>
              </form>
            ) : (
              /* CASO 3: Modo de Exibição Somente Leitura (Placar + Listagem de Eventos) */
              <div className="space-y-6">
                {feedback && (
                  <div className="rounded-lg border border-emerald-200 bg-emerald-50 p-3 text-xs text-emerald-700 dark:border-emerald-500/30 dark:bg-emerald-500/10 dark:text-emerald-300">
                    {feedback}
                  </div>
                )}

                {/* Placar Oficial Homologado */}
                <section className="rounded-2xl border border-slate-200 bg-white p-6 sm:p-8 shadow-xs dark:border-slate-800 dark:bg-slate-900 space-y-6">
                  <div className="flex flex-wrap items-center justify-between gap-2">
                    <div className="flex items-center gap-2">
                      <span className="inline-block rounded-full bg-sky-100 px-3 py-1 mono-meta text-[10px] font-bold text-sky-700 dark:bg-sky-500/15 dark:text-sky-300">
                        {modalidade ? MODALIDADE_LABELS[modalidade] : "Súmula Oficial"}
                      </span>
                      {context.match.campeonatoNome && <span className="text-xs font-medium text-slate-500 dark:text-slate-400">{context.match.campeonatoNome}</span>}
                    </div>

                    <span className="rounded-md border border-emerald-200 bg-emerald-50 px-2.5 py-1 mono-meta text-[10px] font-bold text-emerald-700 dark:border-emerald-500/30 dark:bg-emerald-500/10 dark:text-emerald-400">
                      Súmula Oficial
                    </span>
                  </div>

                  <div className="grid grid-cols-1 sm:grid-cols-11 items-center gap-4 rounded-2xl border border-slate-200 bg-slate-50/70 p-5 dark:border-slate-800 dark:bg-slate-950/50">
                    <div className="sm:col-span-4 flex flex-col items-center text-center gap-2">
                      <span className="inline-flex h-12 w-14 items-center justify-center rounded-xl bg-sky-600 font-mono text-sm font-bold text-white dark:bg-sky-500 dark:text-slate-950">
                        {context.match.timeCasaSigla.slice(0, 4)}
                      </span>
                      <div>
                        <p className="text-sm font-bold text-slate-900 dark:text-white">{context.match.timeCasaNome}</p>
                        <span className="mono-meta text-[10px] text-slate-400">Mandante</span>
                      </div>
                    </div>

                    <div className="sm:col-span-3 flex items-center justify-center gap-4">
                      <span className="font-mono text-3xl font-extrabold text-slate-900 dark:text-white">{golsMandante}</span>
                      <span className="font-mono text-lg font-bold text-slate-400">×</span>
                      <span className="font-mono text-3xl font-extrabold text-slate-900 dark:text-white">{golsVisitante}</span>
                    </div>

                    <div className="sm:col-span-4 flex flex-col items-center text-center gap-2">
                      <span className="inline-flex h-12 w-14 items-center justify-center rounded-xl bg-slate-700 font-mono text-sm font-bold text-white dark:bg-slate-800 dark:text-slate-200">
                        {context.match.timeVisitanteSigla.slice(0, 4)}
                      </span>
                      <div>
                        <p className="text-sm font-bold text-slate-900 dark:text-white">{context.match.timeVisitanteNome}</p>
                        <span className="mono-meta text-[10px] text-slate-400">Visitante</span>
                      </div>
                    </div>
                  </div>

                  {parciais.length > 0 && (
                    <div className="space-y-3 border-t border-slate-100 pt-5 dark:border-slate-800">
                      <span className="mono-meta text-[10px] font-semibold text-sky-600 dark:text-sky-400">Parciais Registradas</span>
                      <div className="grid grid-cols-2 sm:grid-cols-3 md:grid-cols-4 gap-3">
                        {parciais.map((p) => (
                          <div
                            key={p.periodo}
                            className="flex items-center justify-between rounded-xl border border-slate-200 bg-slate-50/60 px-3.5 py-2.5 dark:border-slate-800 dark:bg-slate-950/40"
                          >
                            <span className="mono-meta text-xs font-bold text-slate-500 dark:text-slate-400">{p.periodo}º Per.</span>
                            <span className="font-mono text-xs font-bold text-slate-900 dark:text-white">
                              {p.casa} × {p.visitante}
                            </span>
                          </div>
                        ))}
                      </div>
                    </div>
                  )}
                </section>

                {/* Listagem Somente Leitura dos Eventos */}
                <section className="rounded-2xl border border-slate-200 bg-white p-6 sm:p-8 shadow-xs dark:border-slate-800 dark:bg-slate-900 space-y-5">
                  <div className="border-b border-slate-100 pb-4 dark:border-slate-800">
                    <span className="mono-meta text-[10px] font-semibold text-sky-600 dark:text-sky-400">Relatório da Partida</span>
                    <h3 className="mt-1 text-lg font-bold tracking-tight text-slate-900 dark:text-white">Eventos Registrados ({eventos.length})</h3>
                  </div>

                  {eventos.length === 0 ? (
                    <div className="rounded-xl border border-dashed border-slate-300 bg-slate-50/50 p-8 text-center dark:border-slate-800 dark:bg-slate-950/40">
                      <p className="text-xs text-slate-500 dark:text-slate-400">Nenhum evento registrado nesta partida.</p>
                    </div>
                  ) : (
                    <ul className="divide-y divide-slate-100 rounded-xl border border-slate-200 dark:divide-slate-800 dark:border-slate-800">
                      {eventos.map((ev, index) => {
                        const isHome = ev.equipeId === (context.lineups.mandante?.time.id ?? context.match.timeCasaId);
                        const teamSigla = isHome ? context.match.timeCasaSigla : context.match.timeVisitanteSigla;
                        const cfg = EVENTOS_PARTIDA_CATALOGO[ev.tipo];
                        const mainAthlete = athleteNameLookup.get(ev.jogadorId) ?? ev.jogadorId;
                        const secAthlete = ev.atletaSecundarioId ? (athleteNameLookup.get(ev.atletaSecundarioId) ?? ev.atletaSecundarioId) : null;

                        return (
                          <li key={`${ev.tipo}-${ev.jogadorId}-${index}`} className="flex items-start sm:items-center gap-3 p-3.5 text-sm">
                            <span className="inline-flex h-7 w-12 shrink-0 items-center justify-center rounded-md bg-slate-100 font-mono text-[11px] font-bold text-slate-700 dark:bg-slate-800 dark:text-slate-300">
                              {ev.minuto != null ? `${ev.minuto}'` : ev.periodo != null ? `${ev.periodo}ºP` : "—"}
                            </span>

                            <div className="min-w-0">
                              <div className="flex flex-wrap items-center gap-2">
                                <span className="rounded bg-sky-50 px-2 py-0.5 mono-meta text-[10px] font-bold text-sky-700 dark:bg-sky-500/15 dark:text-sky-300">
                                  {cfg?.label ?? ev.tipo}
                                  {ev.valor && ev.valor > 1 ? ` (+${ev.valor})` : ""}
                                </span>
                                <span className="mono-meta text-[10px] font-semibold text-slate-500">[{teamSigla}]</span>
                                <span className="font-semibold text-slate-900 dark:text-white truncate">{mainAthlete}</span>
                              </div>

                              {secAthlete && (
                                <p className="text-xs text-slate-500 dark:text-slate-400 mt-0.5">
                                  {ev.tipo === "SUBSTITUICAO" ? `Entra: ${secAthlete}` : `Assistência: ${secAthlete}`}
                                </p>
                              )}

                              {ev.observacao && <p className="text-xs italic text-slate-500 dark:text-slate-400 mt-0.5">"{ev.observacao}"</p>}
                            </div>
                          </li>
                        );
                      })}
                    </ul>
                  )}

                  {observacoes && (
                    <div className="space-y-1.5 pt-3 border-t border-slate-100 dark:border-slate-800">
                      <span className="mono-meta text-[10px] font-semibold text-slate-500 dark:text-slate-400">Observações da Arbitragem</span>
                      <p className="rounded-xl border border-slate-200 bg-slate-50/60 p-3.5 text-sm text-slate-700 dark:border-slate-800 dark:bg-slate-950/40 dark:text-slate-300">
                        {observacoes}
                      </p>
                    </div>
                  )}
                </section>
              </div>
            )}
          </div>

          {/* Coluna Lateral: Ficha da Partida e Escalações (4 colunas) */}
          <aside className="lg:col-span-4 space-y-6">
            <div className="rounded-2xl border border-slate-200 bg-white p-6 shadow-xs dark:border-slate-800 dark:bg-slate-900 space-y-4">
              <span className="mono-meta text-[10px] font-semibold text-sky-600 dark:text-sky-400">Dados da Partida</span>
              <h3 className="text-base font-bold text-slate-900 dark:text-white">Informações Oficiais</h3>

              <dl className="space-y-3 border-t border-slate-100 pt-4 text-xs dark:border-slate-800">
                <div className="flex items-center justify-between gap-2">
                  <dt className="text-slate-500 dark:text-slate-400">Data e Horário:</dt>
                  <dd className="mono-meta font-semibold text-slate-800 dark:text-slate-200">{formatDateTimeBR(context.match.dataHora)}</dd>
                </div>
                <div className="flex items-center justify-between gap-2">
                  <dt className="text-slate-500 dark:text-slate-400">Local:</dt>
                  <dd className="font-semibold text-slate-800 dark:text-slate-200 text-right">{context.match.localNome ?? "A definir"}</dd>
                </div>
                {context.scoresheet?.registradaEm && (
                  <div className="flex items-center justify-between gap-2">
                    <dt className="text-slate-500 dark:text-slate-400">Registrada em:</dt>
                    <dd className="mono-meta font-semibold text-slate-800 dark:text-slate-200">{formatDateTimeBR(context.scoresheet.registradaEm)}</dd>
                  </div>
                )}
                {context.scoresheet?.encerradaEm && (
                  <div className="flex items-center justify-between gap-2">
                    <dt className="text-slate-500 dark:text-slate-400">Homologada em:</dt>
                    <dd className="mono-meta font-semibold text-emerald-600 dark:text-emerald-400">{formatDateTimeBR(context.scoresheet.encerradaEm)}</dd>
                  </div>
                )}
              </dl>
            </div>

            {/* Atribuição de Árbitro (exclusivo para o Organizador deste campeonato enquanto a partida está AGENDADA) */}
            {isChampionshipOrganizer && (
              <div className="space-y-3 border-t border-slate-100 pt-4 dark:border-slate-800">
                <div>
                  <span className="mono-meta text-[10px] font-semibold text-sky-600 dark:text-sky-400">Escala de Arbitragem</span>
                  <h4 className="text-xs font-bold text-slate-900 dark:text-white mt-0.5">Árbitro da Partida</h4>
                </div>

                {referees.length === 0 ? (
                  <p className="text-xs text-slate-500 dark:text-slate-400">Nenhum árbitro ativo cadastrado no sistema.</p>
                ) : (
                  <>
                    <Select
                      label="Selecionar Árbitro"
                      placeholder="Escolha um árbitro cadastrado..."
                      disabled={context.match.status !== "AGENDADA" || isAssigningReferee}
                      value={selectedRefereeId}
                      onChange={(e) => {
                        setSelectedRefereeId(e.target.value);
                        setRefereeFeedback(null);
                        setRefereeError(null);
                      }}
                      options={referees.map((ref) => ({
                        value: ref.id,
                        label: ref.email ? `${ref.nome} (${ref.email})` : ref.nome,
                      }))}
                    />

                    {refereeError && <p className="text-xs font-medium text-red-600 dark:text-red-400">{refereeError}</p>}

                    {refereeFeedback && <p className="text-xs font-medium text-emerald-600 dark:text-emerald-400">{refereeFeedback}</p>}

                    {context.match.status === "AGENDADA" && (
                      <Button
                        type="button"
                        variant="secondary"
                        isLoading={isAssigningReferee}
                        disabled={!selectedRefereeId || selectedRefereeId === (context.match.arbitroId ?? "")}
                        onClick={handleAssignReferee}
                        className="w-full py-2 text-xs"
                      >
                        {context.match.arbitroId ? "Atualizar Árbitro" : "Atribuir Árbitro"}
                      </Button>
                    )}
                  </>
                )}
              </div>
            )}

            {/* Resumo das Escalações */}
            <div className="rounded-2xl border border-slate-200 bg-white p-6 shadow-xs dark:border-slate-800 dark:bg-slate-900 space-y-4">
              <span className="mono-meta text-[10px] font-semibold text-sky-600 dark:text-sky-400">Relacionados</span>
              <h3 className="text-base font-bold text-slate-900 dark:text-white">Escalações da Partida</h3>

              {[context.lineups.mandante, context.lineups.visitante].map((lineup, idx) => (
                <div key={idx} className="border-t border-slate-100 pt-3 dark:border-slate-800 space-y-2">
                  <p className="text-xs font-bold text-slate-800 dark:text-slate-200">
                    {lineup
                      ? `${lineup.time.nome} (${lineup.relacionados} atletas)`
                      : idx === 0
                        ? `${context.match.timeCasaNome} (escalação não visível/pendente)`
                        : `${context.match.timeVisitanteNome} (escalação não visível/pendente)`}
                  </p>
                  {lineup && lineup.atletas.length > 0 && (
                    <ul className="space-y-1 text-xs text-slate-600 dark:text-slate-400">
                      {lineup.atletas.map((a: AtletaEscalado) => (
                        <li key={a.atletaId} className="flex items-center justify-between">
                          <span>
                            {a.numero != null ? `#${a.numero} ` : ""}
                            {a.nome}
                          </span>
                          <span className="mono-meta text-[10px] text-slate-400">{a.titular ? "TIT" : "RES"}</span>
                        </li>
                      ))}
                    </ul>
                  )}
                </div>
              ))}
            </div>
          </aside>
        </div>
      )}

      {/* Modal de Confirmação de Cadastro Definitivo */}
      <Modal
        isOpen={isConfirmModalOpen}
        onClose={() => setIsConfirmModalOpen(false)}
        tag="Cadastro Definitivo"
        title="Confirmar Cadastro da Súmula?"
        description="A súmula não poderá ser editada após o envio. Os cartões aplicados, estatísticas individuais e a classificação do campeonato serão atualizados imediatamente."
        footer={
          <>
            <Button type="button" variant="secondary" onClick={() => setIsConfirmModalOpen(false)}>
              Voltar e Revisar
            </Button>
            <Button type="button" isLoading={isSubmitting} onClick={handleRegisterScoresheet}>
              Confirmar Cadastro
            </Button>
          </>
        }
      >
        <div className="rounded-xl border border-slate-200 bg-slate-50 p-4 text-center dark:border-slate-800 dark:bg-slate-950">
          <p className="mono-meta text-[10px] text-slate-500">Placar Oficial a Registrar</p>
          <p className="mt-1 font-mono text-lg font-bold text-slate-900 dark:text-white">
            {context?.match.timeCasaSigla} {golsMandante} × {golsVisitante} {context?.match.timeVisitanteSigla}
          </p>
          <p className="mt-1 text-xs text-slate-500">{eventos.length} evento(s) registrado(s)</p>
        </div>
      </Modal>
    </DashboardLayout>
  );
}
