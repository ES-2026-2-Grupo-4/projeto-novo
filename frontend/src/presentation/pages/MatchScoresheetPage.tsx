import { useEffect, useMemo, useState, type FormEvent } from "react";
import { Link, useLocation, useParams } from "react-router";
import { useAuth } from "../../application/contexts/AuthContext";
import { scoresheetService, type MatchScoresheetContext } from "../../application/services/scoresheetService";
import {
  EVENTOS_PARTIDA_CATALOGO,
  getEventosPermitidosPorModalidade,
  MODALIDADE_LABELS,
  type AtletaEscalado,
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

export function MatchScoresheetPage() {
  const { matchId } = useParams<{ matchId: string }>();
  const location = useLocation();
  const fallbackMatch = (location.state as { match?: Partida } | null)?.match;
  const { user, role } = useAuth();

  const [context, setContext] = useState<MatchScoresheetContext | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  const [loadError, setLoadError] = useState<string | null>(null);

  // Estado do formulário da súmula (espelha RegistrarSumulaRequestDTO)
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

  // Estado de persistência e encerramento
  const [isSaving, setIsSaving] = useState(false);
  const [isFinalizing, setIsFinalizing] = useState(false);
  const [isFinalizeModalOpen, setIsFinalizeModalOpen] = useState(false);
  const [feedback, setFeedback] = useState<string | null>(null);
  const [submitError, setSubmitError] = useState<string | null>(null);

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

  const isClosed = context?.scoresheet?.status === "ENCERRADA" || context?.match.status === "FINALIZADA";

  const canEdit = useMemo(() => {
    if (!context || isClosed || !user) return false;
    if (role === "ARBITRO") {
      return !context.match.arbitroId || context.match.arbitroId === user.id;
    }
    if (role === "ORGANIZADOR") {
      return !context.championship?.organizadorId || context.championship.organizadorId === user.id;
    }
    return false;
  }, [context, isClosed, user, role]);

  // Mapa rápido de atletas relacionados por equipe para exibir nomes e números
  const athletesByTeam = useMemo(() => {
    const map = new Map<string, { id: string; label: string }[]>();
    const mandante = context?.lineups.mandante;
    const visitante = context?.lineups.visitante;

    if (mandante) {
      map.set(
        mandante.time.id,
        mandante.atletas.map((a: any) => ({
          id: a.atletaId,
          label: `${a.numero != null ? `#${a.numero} ` : ""}${a.nome}${a.titular ? " (Titular)" : ""}`,
        })),
      );
    }

    if (visitante) {
      map.set(
        visitante.time.id,
        visitante.atletas.map((a: any) => ({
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

    // Incrementa automaticamente o placar quando o evento pontua (GOL / PONTO)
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

  async function handleSaveDraft(e?: FormEvent) {
    if (e) e.preventDefault();
    if (!matchId || !canEdit) return;

    setIsSaving(true);
    setSubmitError(null);
    setFeedback(null);

    try {
      const saved = await scoresheetService.saveDraft(matchId, {
        golsMandante: Math.max(0, golsMandante),
        golsVisitante: Math.max(0, golsVisitante),
        parciais,
        observacoes: observacoes.trim() || null,
        eventos,
      });

      setContext((prev: any) => (prev ? { ...prev, scoresheet: saved } : prev));
      setFeedback("Rascunho da súmula salvo com sucesso.");
    } catch (err) {
      setSubmitError(err instanceof Error ? err.message : "Erro ao salvar rascunho da súmula.");
    } finally {
      setIsSaving(false);
    }
  }

  async function handleFinalizeScoresheet() {
    if (!matchId || !canEdit) return;

    setIsFinalizing(true);
    setSubmitError(null);
    setFeedback(null);

    try {
      // Garante que os dados mais recentes da tela sejam persistidos antes de encerrar
      await scoresheetService.saveDraft(matchId, {
        golsMandante: Math.max(0, golsMandante),
        golsVisitante: Math.max(0, golsVisitante),
        parciais,
        observacoes: observacoes.trim() || null,
        eventos,
      });

      const finalized = await scoresheetService.finalize(matchId);
      setContext((prev: any) =>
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
      setIsFinalizeModalOpen(false);
      setFeedback("Súmula encerrada! O placar oficial, estatísticas e classificação foram atualizados.");
    } catch (err) {
      setIsFinalizeModalOpen(false);
      setSubmitError(err instanceof Error ? err.message : "Não foi possível finalizar a súmula.");
    } finally {
      setIsFinalizing(false);
    }
  }

  const backHref = context?.match.campeonatoId ? `/campeonatos/${context.match.campeonatoId}` : "/dashboard";

  return (
    <DashboardLayout
      actions={
        <Link
          to={backHref}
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
        <form onSubmit={handleSaveDraft} className="grid grid-cols-1 lg:grid-cols-12 gap-6 items-start">
          {/* Coluna Principal (8 colunas) */}
          <div className="lg:col-span-8 space-y-6">
            {/* Cabeçalho & Placar Oficial */}
            <section className="rounded-2xl border border-slate-200 bg-white p-6 sm:p-8 shadow-xs dark:border-slate-800 dark:bg-slate-900 space-y-6">
              <div className="flex flex-wrap items-center justify-between gap-2">
                <div className="flex items-center gap-2">
                  <span className="inline-block rounded-full bg-sky-100 px-3 py-1 mono-meta text-[10px] font-bold text-sky-700 dark:bg-sky-500/15 dark:text-sky-300">
                    {modalidade ? MODALIDADE_LABELS[modalidade] : "Súmula Oficial"}
                  </span>
                  {context.match.campeonatoNome && <span className="text-xs font-medium text-slate-500 dark:text-slate-400">{context.match.campeonatoNome}</span>}
                </div>

                <span
                  className={`rounded-md border px-2.5 py-1 mono-meta text-[10px] font-bold ${
                    isClosed
                      ? "border-emerald-200 bg-emerald-50 text-emerald-700 dark:border-emerald-500/30 dark:bg-emerald-500/10 dark:text-emerald-400"
                      : "border-amber-200 bg-amber-50 text-amber-700 dark:border-amber-500/30 dark:bg-amber-500/10 dark:text-amber-400"
                  }`}
                >
                  {isClosed ? "Súmula Encerrada" : "Rascunho Aberto"}
                </span>
              </div>

              {/* Placar Mandante vs Visitante */}
              <div className="grid grid-cols-1 sm:grid-cols-11 items-center gap-4 rounded-2xl border border-slate-200 bg-slate-50/70 p-5 dark:border-slate-800 dark:bg-slate-950/50">
                {/* Mandante */}
                <div className="sm:col-span-4 flex flex-col items-center text-center gap-2">
                  <span className="inline-flex h-12 w-14 items-center justify-center rounded-xl bg-sky-600 font-mono text-sm font-bold text-white dark:bg-sky-500 dark:text-slate-950">
                    {context.match.timeCasaSigla.slice(0, 4)}
                  </span>
                  <div>
                    <p className="text-sm font-bold text-slate-900 dark:text-white">{context.match.timeCasaNome}</p>
                    <span className="mono-meta text-[10px] text-slate-400">Mandante</span>
                  </div>
                </div>

                {/* Inputs de Placar */}
                <div className="sm:col-span-3 flex items-center justify-center gap-3">
                  <input
                    type="number"
                    min={0}
                    max={32767}
                    disabled={!canEdit}
                    aria-label={`Placar ${context.match.timeCasaNome}`}
                    value={golsMandante}
                    onChange={(e) => setGolsMandante(Math.max(0, Number(e.target.value)))}
                    className="h-14 w-16 rounded-xl border border-slate-300 bg-white text-center font-mono text-2xl font-bold text-slate-900 focus:border-sky-500 focus:outline-none focus:ring-2 focus:ring-sky-500/20 disabled:opacity-75 dark:border-slate-700 dark:bg-slate-900 dark:text-white"
                  />
                  <span className="font-mono text-lg font-bold text-slate-400">×</span>
                  <input
                    type="number"
                    min={0}
                    max={32767}
                    disabled={!canEdit}
                    aria-label={`Placar ${context.match.timeVisitanteNome}`}
                    value={golsVisitante}
                    onChange={(e) => setGolsVisitante(Math.max(0, Number(e.target.value)))}
                    className="h-14 w-16 rounded-xl border border-slate-300 bg-white text-center font-mono text-2xl font-bold text-slate-900 focus:border-sky-500 focus:outline-none focus:ring-2 focus:ring-sky-500/20 disabled:opacity-75 dark:border-slate-700 dark:bg-slate-900 dark:text-white"
                  />
                </div>

                {/* Visitante */}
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

                  {canEdit && (
                    <Button type="button" variant="secondary" onClick={handleAddParcial} className="px-3 py-1.5 text-xs">
                      + Adicionar Período
                    </Button>
                  )}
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
                            disabled={!canEdit}
                            value={p.casa}
                            onChange={(e) => handleUpdateParcial(idx, "casa", Number(e.target.value))}
                            className="w-12 rounded-md border border-slate-300 bg-white px-1.5 py-1 text-center font-mono text-xs font-bold dark:border-slate-700 dark:bg-slate-900 dark:text-white"
                          />
                          <span className="text-xs text-slate-400">×</span>
                          <input
                            type="number"
                            min={0}
                            disabled={!canEdit}
                            value={p.visitante}
                            onChange={(e) => handleUpdateParcial(idx, "visitante", Number(e.target.value))}
                            className="w-12 rounded-md border border-slate-300 bg-white px-1.5 py-1 text-center font-mono text-xs font-bold dark:border-slate-700 dark:bg-slate-900 dark:text-white"
                          />
                        </div>

                        {canEdit && (
                          <button
                            type="button"
                            onClick={() => handleRemoveParcial(idx)}
                            aria-label={`Remover ${p.periodo}º período`}
                            className="text-xs text-slate-400 hover:text-red-500"
                          >
                            ✕
                          </button>
                        )}
                      </div>
                    ))}
                  </div>
                )}
              </div>
            </section>

            {/* Registro e Linha do Tempo de Eventos da Partida */}
            <section className="rounded-2xl border border-slate-200 bg-white p-6 sm:p-8 shadow-xs dark:border-slate-800 dark:bg-slate-900 space-y-6">
              <div className="border-b border-slate-100 pb-4 dark:border-slate-800">
                <span className="mono-meta text-[10px] font-semibold text-sky-600 dark:text-sky-400">Ocorrências Disciplinares e Técnicas</span>
                <h3 className="mt-1 text-lg font-bold tracking-tight text-slate-900 dark:text-white">Eventos da Partida ({eventos.length})</h3>
              </div>

              {/* Formulário de Novo Evento (apenas quando editável) */}
              {canEdit && (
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
                      + Registrar Evento na Súmula
                    </Button>
                  </div>
                </div>
              )}

              {/* Lista de Eventos Registrados */}
              {eventos.length === 0 ? (
                <div className="rounded-xl border border-dashed border-slate-300 bg-slate-50/50 p-8 text-center dark:border-slate-800 dark:bg-slate-950/40">
                  <p className="text-xs text-slate-500 dark:text-slate-400">Nenhum evento registrado nesta súmula até o momento.</p>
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

                        {canEdit && (
                          <button
                            type="button"
                            onClick={() => handleRemoveEvento(index)}
                            className="self-end sm:self-center rounded-lg px-2.5 py-1 text-xs font-medium text-red-600 hover:bg-red-50 dark:text-red-400 dark:hover:bg-red-500/10"
                          >
                            Remover
                          </button>
                        )}
                      </li>
                    );
                  })}
                </ul>
              )}

              {/* Relatório / Observações Gerais do Árbitro */}
              <div className="space-y-1.5 pt-2 border-t border-slate-100 dark:border-slate-800">
                <label htmlFor="sumula-observacoes" className="text-sm font-medium text-slate-700 dark:text-slate-300">
                  Observações da Arbitragem (máx. 1000 caracteres)
                </label>
                <textarea
                  id="sumula-observacoes"
                  rows={3}
                  maxLength={1000}
                  disabled={!canEdit}
                  value={observacoes}
                  onChange={(e) => setObservacoes(e.target.value)}
                  placeholder="Relate ocorrências relevantes, atrasos, condições da quadra/campo ou observações disciplinares..."
                  className="w-full rounded-lg border border-slate-300 bg-white px-3.5 py-2.5 text-sm text-slate-900 placeholder-slate-400 focus:border-sky-500 focus:outline-none focus:ring-2 focus:ring-sky-500/20 disabled:opacity-75 dark:border-slate-700 dark:bg-slate-900 dark:text-slate-100"
                />
              </div>

              {submitError && (
                <div className="rounded-lg border border-red-200 bg-red-50 p-3 text-xs text-red-700 dark:border-red-500/30 dark:bg-red-500/10 dark:text-red-300">{submitError}</div>
              )}

              {feedback && (
                <div className="rounded-lg border border-emerald-200 bg-emerald-50 p-3 text-xs text-emerald-700 dark:border-emerald-500/30 dark:bg-emerald-500/10 dark:text-emerald-300">
                  {feedback}
                </div>
              )}

              {/* Barra de Ações da Súmula */}
              {canEdit && (
                <div className="flex flex-col-reverse sm:flex-row sm:justify-end gap-3 pt-4 border-t border-slate-100 dark:border-slate-800">
                  <Button type="submit" variant="secondary" isLoading={isSaving}>
                    Salvar Rascunho
                  </Button>
                  <Button type="button" isLoading={isFinalizing} onClick={() => setIsFinalizeModalOpen(true)}>
                    Encerrar Súmula Oficial
                  </Button>
                </div>
              )}
            </section>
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
                {context.scoresheet?.atualizadaEm && (
                  <div className="flex items-center justify-between gap-2">
                    <dt className="text-slate-500 dark:text-slate-400">Última atualização:</dt>
                    <dd className="mono-meta font-semibold text-slate-800 dark:text-slate-200">{formatDateTimeBR(context.scoresheet.atualizadaEm)}</dd>
                  </div>
                )}
                {context.scoresheet?.encerradaEm && (
                  <div className="flex items-center justify-between gap-2">
                    <dt className="text-slate-500 dark:text-slate-400">Encerrada em:</dt>
                    <dd className="mono-meta font-semibold text-emerald-600 dark:text-emerald-400">{formatDateTimeBR(context.scoresheet.encerradaEm)}</dd>
                  </div>
                )}
              </dl>
            </div>

            {/* Resumo das Escalações */}
            <div className="rounded-2xl border border-slate-200 bg-white p-6 shadow-xs dark:border-slate-800 dark:bg-slate-900 space-y-4">
              <span className="mono-meta text-[10px] font-semibold text-sky-600 dark:text-sky-400">Relacionados</span>
              <h3 className="text-base font-bold text-slate-900 dark:text-white">Escalações da Partida</h3>

              {[context.lineups.mandante, context.lineups.visitante].map((lineup, idx) => (
                <div key={idx} className="border-t border-slate-100 pt-3 dark:border-slate-800 space-y-2">
                  <p className="text-xs font-bold text-slate-800 dark:text-slate-200">
                    {lineup ? `${lineup.time.nome} (${lineup.relacionados} atletas)` : idx === 0 ? "Mandante sem escalação" : "Visitante sem escalação"}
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
        </form>
      )}

      {/* Modal de Confirmação de Encerramento */}
      <Modal
        isOpen={isFinalizeModalOpen}
        onClose={() => setIsFinalizeModalOpen(false)}
        tag="Ação Irreversível"
        title="Encerrar Súmula Oficial?"
        description="Após encerrada, a súmula não poderá mais ser editada. Os cartões aplicados, estatísticas individuais e a tabela de classificação do campeonato serão recalculados automaticamente."
        footer={
          <>
            <Button type="button" variant="secondary" onClick={() => setIsFinalizeModalOpen(false)}>
              Cancelar
            </Button>
            <Button type="button" isLoading={isFinalizing} onClick={handleFinalizeScoresheet}>
              Confirmar Encerramento
            </Button>
          </>
        }
      >
        <div className="rounded-xl border border-slate-200 bg-slate-50 p-4 text-center dark:border-slate-800 dark:bg-slate-950">
          <p className="mono-meta text-[10px] text-slate-500">Placar Final a Homologar</p>
          <p className="mt-1 font-mono text-lg font-bold text-slate-900 dark:text-white">
            {context?.match.timeCasaSigla} {golsMandante} × {golsVisitante} {context?.match.timeVisitanteSigla}
          </p>
          <p className="mt-1 text-xs text-slate-500">{eventos.length} evento(s) registrado(s)</p>
        </div>
      </Modal>
    </DashboardLayout>
  );
}
