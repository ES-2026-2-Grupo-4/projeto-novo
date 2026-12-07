import { FASE_PARTIDA_LABELS, type FasePartida, type Partida } from "../../../domain/sports.types";

interface KnockoutBracketViewProps {
  matches: Partida[];
}

const KNOCKOUT_PHASE_ORDER: FasePartida[] = ["OITAVAS", "QUARTAS", "SEMIFINAL", "FINAL"];

function formatShortDateTime(iso?: string): string {
  if (!iso) return "A definir";
  const d = new Date(iso);
  if (Number.isNaN(d.getTime())) return iso;
  return d.toLocaleString("pt-BR", {
    day: "2-digit",
    month: "2-digit",
    hour: "2-digit",
    minute: "2-digit",
  });
}

export function KnockoutBracketView({ matches }: KnockoutBracketViewProps) {
  const knockoutMatches = matches.filter((m) => KNOCKOUT_PHASE_ORDER.includes(m.fase));

  if (knockoutMatches.length === 0) {
    return (
      <div className="rounded-xl border border-dashed border-slate-300 bg-slate-50/50 p-10 text-center dark:border-slate-800 dark:bg-slate-950/40 space-y-2">
        <p className="text-sm font-semibold text-slate-800 dark:text-slate-200">Chaveamento eliminatório ainda não gerado</p>
        <p className="text-xs text-slate-500 dark:text-slate-400 max-w-md mx-auto">Os confrontos de mata-mata aparecerão aqui organizados por fase assim que forem definidos.</p>
      </div>
    );
  }

  // Agrupa partidas pelas fases presentes na ordem cronológica do chaveamento
  const phasesWithMatches = KNOCKOUT_PHASE_ORDER.map((fase) => ({
    fase,
    label: FASE_PARTIDA_LABELS[fase],
    items: knockoutMatches.filter((m) => m.fase === fase).sort((a, b) => (a.ordemChave ?? 0) - (b.ordemChave ?? 0)),
  })).filter((group) => group.items.length > 0);

  return (
    <div className="space-y-4">
      <div className="flex flex-wrap items-center justify-between gap-2">
        <div>
          <span className="mono-meta text-[10px] font-semibold text-sky-600 dark:text-sky-400">Eliminatória Direta</span>
          <h3 className="text-base font-bold tracking-tight text-slate-900 dark:text-white">Chaveamento do Torneio</h3>
        </div>
        <span className="mono-meta text-[10px] text-slate-400 dark:text-slate-500">
          {phasesWithMatches.length} {phasesWithMatches.length === 1 ? "fase" : "fases"}
        </span>
      </div>

      {/* Container Horizontal do Chaveamento */}
      <div className="overflow-x-auto pb-2">
        <div className="inline-flex min-w-full items-stretch gap-6">
          {phasesWithMatches.map((phaseGroup, colIndex) => {
            const isFinalColumn = phaseGroup.fase === "FINAL";

            return (
              <div key={phaseGroup.fase} className="flex min-w-[270px] flex-1 flex-col">
                {/* Cabeçalho da Coluna / Fase */}
                <div
                  className={`mb-4 rounded-xl border px-3.5 py-2.5 text-center ${
                    isFinalColumn
                      ? "border-amber-200 bg-amber-50/80 dark:border-amber-500/30 dark:bg-amber-500/10"
                      : "border-slate-200 bg-slate-50/80 dark:border-slate-800 dark:bg-slate-800/50"
                  }`}
                >
                  <span className={`mono-meta text-[11px] font-bold ${isFinalColumn ? "text-amber-700 dark:text-amber-300" : "text-slate-700 dark:text-slate-200"}`}>
                    {phaseGroup.label}
                  </span>
                </div>

                {/* Cards de Confronto distribuídos verticalmente para alinhar o chaveamento */}
                <div className="flex flex-1 flex-col justify-around gap-4">
                  {phaseGroup.items.map((match, matchIdx) => {
                    const isFinished = match.status === "FINALIZADA" && typeof match.placarCasa === "number" && typeof match.placarVisitante === "number";

                    const homeWon = isFinished && match.placarCasa! > match.placarVisitante!;
                    const awayWon = isFinished && match.placarVisitante! > match.placarCasa!;

                    return (
                      <div key={match.id} className="relative flex items-center">
                        <article
                          className={`w-full rounded-xl border bg-white p-3.5 shadow-2xs transition-colors dark:bg-slate-900 ${
                            isFinalColumn ? "border-amber-300/80 dark:border-amber-500/40" : "border-slate-200 dark:border-slate-800"
                          }`}
                        >
                          {/* Metadados do confronto */}
                          <div className="mb-2.5 flex items-center justify-between gap-2 text-[10px]">
                            <span className="mono-meta font-semibold text-slate-400 dark:text-slate-500">
                              Jogo {String(matchIdx + 1).padStart(2, "0")} • {formatShortDateTime(match.dataHora)}
                            </span>
                            <span
                              className={`rounded px-1.5 py-0.5 mono-meta font-bold ${
                                isFinished
                                  ? "bg-emerald-50 text-emerald-700 dark:bg-emerald-500/15 dark:text-emerald-400"
                                  : "bg-sky-50 text-sky-700 dark:bg-sky-500/15 dark:text-sky-300"
                              }`}
                            >
                              {isFinished ? "Finalizado" : "Agendado"}
                            </span>
                          </div>

                          {/* Par de Times (Mandante vs Visitante) */}
                          <div className="divide-y divide-slate-100 rounded-lg border border-slate-100 dark:divide-slate-800 dark:border-slate-800 overflow-hidden">
                            {/* Time 1 */}
                            <div
                              className={`flex items-center justify-between gap-2 px-2.5 py-2 ${
                                homeWon ? "bg-emerald-50/70 dark:bg-emerald-500/10" : "bg-slate-50/40 dark:bg-slate-950/30"
                              }`}
                            >
                              <div className="flex items-center gap-2 min-w-0">
                                <span className="inline-flex h-6 w-8 shrink-0 items-center justify-center rounded bg-sky-600 font-mono text-[9px] font-bold text-white dark:bg-sky-500 dark:text-slate-950">
                                  {match.timeCasaSigla.slice(0, 4)}
                                </span>
                                <span className={`truncate text-xs ${homeWon ? "font-bold text-slate-950 dark:text-white" : "font-medium text-slate-700 dark:text-slate-300"}`}>
                                  {match.timeCasaNome}
                                </span>
                              </div>
                              <span className={`font-mono text-xs font-bold ${homeWon ? "text-emerald-700 dark:text-emerald-400" : "text-slate-600 dark:text-slate-400"}`}>
                                {isFinished ? match.placarCasa : "—"}
                              </span>
                            </div>

                            {/* Time 2 */}
                            <div
                              className={`flex items-center justify-between gap-2 px-2.5 py-2 ${
                                awayWon ? "bg-emerald-50/70 dark:bg-emerald-500/10" : "bg-slate-50/40 dark:bg-slate-950/30"
                              }`}
                            >
                              <div className="flex items-center gap-2 min-w-0">
                                <span className="inline-flex h-6 w-8 shrink-0 items-center justify-center rounded bg-slate-700 font-mono text-[9px] font-bold text-white dark:bg-slate-700 dark:text-slate-200">
                                  {match.timeVisitanteSigla.slice(0, 4)}
                                </span>
                                <span className={`truncate text-xs ${awayWon ? "font-bold text-slate-950 dark:text-white" : "font-medium text-slate-700 dark:text-slate-300"}`}>
                                  {match.timeVisitanteNome}
                                </span>
                              </div>
                              <span className={`font-mono text-xs font-bold ${awayWon ? "text-emerald-700 dark:text-emerald-400" : "text-slate-600 dark:text-slate-400"}`}>
                                {isFinished ? match.placarVisitante : "—"}
                              </span>
                            </div>
                          </div>

                          {/* Local da partida */}
                          {match.localNome && <p className="mt-2 truncate text-[11px] text-slate-400 dark:text-slate-500">Local: {match.localNome}</p>}
                        </article>

                        {/* Conector horizontal visual entre fases */}
                        {colIndex < phasesWithMatches.length - 1 && <div aria-hidden="true" className="hidden sm:block h-px w-6 shrink-0 bg-slate-300 dark:bg-slate-700 -mr-6" />}
                      </div>
                    );
                  })}
                </div>
              </div>
            );
          })}
        </div>
      </div>
    </div>
  );
}
