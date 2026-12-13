import { useEffect, useState } from "react";
import { Link } from "react-router";
import { useAuth } from "../../../application/contexts/AuthContext";
import { scoresheetService } from "../../../application/services/scoresheetService";
import { FASE_PARTIDA_LABELS, MODALIDADE_LABELS, type Partida } from "../../../domain/sports.types";
import { DashboardLayout } from "./DashboardLayout";
import { StatCard } from "./StatCard";

type RefereeTab = "ESCALAS" | "SUMULAS_PENDENTES" | "HISTORICO";

function formatDateTimeBR(iso?: string): string {
  if (!iso) return "Data a definir";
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

export function RefereeDashboardView() {
  const { user } = useAuth();
  const [activeTab, setActiveTab] = useState<RefereeTab>("ESCALAS");
  const [matches, setMatches] = useState<Partida[]>([]);
  const [isLoading, setIsLoading] = useState(true);

  useEffect(() => {
    let isMounted = true;

    if (!user?.id) {
      setIsLoading(false);
      return;
    }

    setIsLoading(true);
    scoresheetService
      .listRefereeMatches(user.id)
      .then((data) => {
        if (isMounted) setMatches(data);
      })
      .catch(() => {
        if (isMounted) setMatches([]);
      })
      .finally(() => {
        if (isMounted) setIsLoading(false);
      });

    return () => {
      isMounted = false;
    };
  }, [user?.id]);

  // Todas as partidas em que o árbitro foi escalado (ordenadas por data)
  const assignedMatches = [...matches].sort((a, b) => {
    if (!a.dataHora) return 1;
    if (!b.dataHora) return -1;
    return new Date(a.dataHora).getTime() - new Date(b.dataHora).getTime();
  });

  const scheduledMatches = matches.filter((m) => m.status === "AGENDADA");
  const upcomingMatches = assignedMatches.filter((m) => m.status === "AGENDADA");
  const pendingScoresheets = assignedMatches.filter((m) => m.status === "EM_ANDAMENTO" || m.status === "AGENDADA");
  const finishedMatches = assignedMatches.filter((m) => m.status === "FINALIZADA");

  const nextMatch = upcomingMatches[0];

  const tabs: { id: RefereeTab; label: string; count: number }[] = [
    { id: "ESCALAS", label: "Partidas Escaladas", count: assignedMatches.length },
    { id: "SUMULAS_PENDENTES", label: "Súmulas Pendentes", count: pendingScoresheets.length },
    { id: "HISTORICO", label: "Histórico de Jogos", count: finishedMatches.length },
  ];

  const currentList = activeTab === "ESCALAS" ? assignedMatches : activeTab === "SUMULAS_PENDENTES" ? pendingScoresheets : finishedMatches;
  const headerActions = (
    <>
      <Link
        to="/sumulas/nova"
        className="inline-flex items-center justify-center gap-2 rounded-lg bg-sky-600 px-4 py-2 text-xs font-semibold text-white transition-colors hover:bg-sky-500 dark:bg-sky-500 dark:text-slate-950 dark:hover:bg-sky-400"
      >
        <span>+ Cadastrar Súmula</span>
      </Link>
    </>
  );

  return (
    <DashboardLayout actions={headerActions}>
      {/* Indicadores do Árbitro */}
      <section aria-label="Indicadores do árbitro" className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
        <StatCard
          label="Partidas Escaladas"
          value={scheduledMatches.length}
          meta="Designadas"
          accent="sky"
          icon={
            <svg className="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={2}>
              <path
                strokeLinecap="round"
                strokeLinejoin="round"
                d="M6.75 3v2.25M17.25 3v2.25M3 18.75V7.5a2.25 2.25 0 012.25-2.25h13.5A2.25 2.25 0 0121 7.5v11.25m-18 0A2.25 2.25 0 005.25 21h13.5A2.25 2.25 0 0021 18.75m-18 0v-7.5A2.25 2.25 0 015.25 9h13.5A2.25 2.25 0 0121 11.25v7.5"
              />
            </svg>
          }
        />

        <StatCard
          label="Súmulas Pendentes"
          value={pendingScoresheets.length}
          meta="Aguardando encerramento"
          accent="amber"
          icon={
            <svg className="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={2}>
              <path
                strokeLinecap="round"
                strokeLinejoin="round"
                d="M9 12h3.75M9 15h3.75M9 18h3.75m3 .75H18a2.25 2.25 0 002.25-2.25V6.108c0-1.135-.845-2.098-1.976-2.192a48.424 48.424 0 00-1.123-.08m-5.801 0c-.065.21-.1.433-.1.664 0 .414.336.75.75.75h4.5a.75.75 0 00.75-.75 2.25 2.25 0 00-.1-.664m-5.8 0A2.251 2.251 0 0113.5 2.25H15c1.012 0 1.867.668 2.15 1.586m-5.8 0c-.376.023-.75.05-1.124.08C9.095 4.01 8.25 4.973 8.25 6.108V8.25m0 0H4.875c-.621 0-1.125.504-1.125 1.125v11.25c0 .621.504 1.125 1.125 1.125h9.75c.621 0 1.125-.504 1.125-1.125V9.375c0-.621-.504-1.125-1.125-1.125H8.25z"
              />
            </svg>
          }
        />

        <StatCard
          label="Jogos Apitados"
          value={finishedMatches.length}
          meta="Súmulas encerradas"
          accent="emerald"
          icon={
            <svg className="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={2}>
              <path strokeLinecap="round" strokeLinejoin="round" d="M9 12.75L11.25 15 15 9.75M21 12a9 9 0 11-18 0 9 9 0 0118 0z" />
            </svg>
          }
        />

        <StatCard
          label="Próxima Escala"
          value={nextMatch ? `${nextMatch.timeCasaSigla} × ${nextMatch.timeVisitanteSigla}` : "—"}
          meta={nextMatch ? formatDateTimeBR(nextMatch.dataHora) : "Sem jogos agendados"}
          accent="slate"
          icon={
            <svg className="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={2}>
              <path strokeLinecap="round" strokeLinejoin="round" d="M12 6v6h4.5m4.5 0a9 9 0 11-18 0 9 9 0 0118 0z" />
            </svg>
          }
        />
      </section>

      {/* Seção Principal em Abas */}
      <section className="rounded-2xl border border-slate-200 bg-white shadow-xs dark:border-slate-800 dark:bg-slate-900 overflow-hidden">
        <div
          role="tablist"
          aria-label="Seções de arbitragem"
          className="flex flex-col sm:flex-row border-b border-slate-200 dark:border-slate-800 bg-slate-50/60 dark:bg-slate-950/40"
        >
          {tabs.map((tab) => {
            const isActive = activeTab === tab.id;
            return (
              <button
                key={tab.id}
                role="tab"
                type="button"
                aria-selected={isActive}
                onClick={() => setActiveTab(tab.id)}
                className={`flex items-center justify-between sm:justify-center gap-2 px-5 py-3.5 text-sm font-semibold border-b-2 transition-colors ${
                  isActive
                    ? "border-sky-600 bg-white text-sky-600 dark:border-sky-400 dark:bg-slate-900 dark:text-sky-400"
                    : "border-transparent text-slate-600 hover:text-slate-900 hover:bg-white/60 dark:text-slate-400 dark:hover:text-slate-200 dark:hover:bg-slate-900/40"
                }`}
              >
                <span>{tab.label}</span>
                <span className="rounded-full bg-slate-200/80 px-2 py-0.5 mono-meta text-[10px] font-bold text-slate-700 dark:bg-slate-800 dark:text-slate-300">{tab.count}</span>
              </button>
            );
          })}
        </div>

        <div role="tabpanel" className="p-5 sm:p-6">
          {isLoading ? (
            <div className="h-40 animate-pulse rounded-xl bg-slate-100 dark:bg-slate-800" />
          ) : currentList.length === 0 ? (
            <div className="rounded-xl border border-dashed border-slate-300 bg-slate-50/50 p-8 text-center dark:border-slate-800 dark:bg-slate-950/40">
              <h2 className="text-base font-bold text-slate-900 dark:text-white">Nenhuma partida nesta categoria</h2>
              <p className="mx-auto mt-1 max-w-md text-xs text-slate-500 dark:text-slate-400">
                Quando você for designado para apitar partidas em campeonatos, elas aparecerão aqui com acesso direto à súmula.
              </p>
            </div>
          ) : (
            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              {currentList.map((match) => {
                const isFinished = match.status === "FINALIZADA";
                return (
                  <article key={match.id} className="rounded-xl border border-slate-200 bg-slate-50/60 p-4 dark:border-slate-800 dark:bg-slate-950/40 space-y-3">
                    <div className="flex items-center justify-between gap-2 text-[10px]">
                      <span className="mono-meta font-semibold text-sky-600 dark:text-sky-400">
                        {match.modalidade ? `${MODALIDADE_LABELS[match.modalidade]} • ` : ""}
                        {FASE_PARTIDA_LABELS[match.fase]}
                      </span>
                      <span
                        className={`rounded border px-2 py-0.5 mono-meta font-bold ${
                          isFinished
                            ? "border-emerald-200 bg-emerald-50 text-emerald-700 dark:border-emerald-500/30 dark:bg-emerald-500/10 dark:text-emerald-400"
                            : "border-amber-200 bg-amber-50 text-amber-700 dark:border-amber-500/30 dark:bg-amber-500/10 dark:text-amber-400"
                        }`}
                      >
                        {isFinished ? "Encerrada" : match.status === "EM_ANDAMENTO" ? "Rascunho em aberto" : "Agendada"}
                      </span>
                    </div>

                    {match.campeonatoNome && <p className="truncate text-xs font-medium text-slate-500 dark:text-slate-400">{match.campeonatoNome}</p>}

                    <div className="flex items-center justify-between gap-2">
                      <span className="truncate text-sm font-bold text-slate-900 dark:text-white">{match.timeCasaNome}</span>

                      <span className="rounded-lg border border-slate-200 bg-white px-2.5 py-1 font-mono text-xs font-bold text-slate-900 dark:border-slate-700 dark:bg-slate-900 dark:text-white shrink-0">
                        {isFinished ? `${match.placarCasa ?? 0} × ${match.placarVisitante ?? 0}` : "VS"}
                      </span>

                      <span className="truncate text-sm font-bold text-slate-900 dark:text-white text-right">{match.timeVisitanteNome}</span>
                    </div>

                    <div className="flex items-center justify-between gap-2 pt-2 border-t border-slate-200/60 dark:border-slate-800">
                      <div className="text-[11px] text-slate-500 dark:text-slate-400">
                        <p>{formatDateTimeBR(match.dataHora)}</p>
                        <p className="truncate max-w-[180px]">{match.localNome ?? "Local a definir"}</p>
                      </div>

                      <Link
                        to={`/partidas/${match.id}/sumula`}
                        state={{ match }}
                        className="inline-flex items-center justify-center rounded-lg bg-sky-600 px-3.5 py-2 text-xs font-semibold text-white transition-colors hover:bg-sky-500 dark:bg-sky-500 dark:text-slate-950 dark:hover:bg-sky-400"
                      >
                        {isFinished ? "Ver Súmula" : "Preencher Súmula"}
                      </Link>
                    </div>
                  </article>
                );
              })}
            </div>
          )}
        </div>
      </section>
    </DashboardLayout>
  );
}
