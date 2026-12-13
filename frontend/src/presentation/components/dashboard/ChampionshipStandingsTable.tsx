import { Link } from "react-router";
import { FASE_PARTIDA_LABELS, type LinhaClassificacao, type Partida, type StatusPartida } from "../../../domain/sports.types";

interface ChampionshipStandingsTableProps {
  standings: LinhaClassificacao[];
  matches: Partida[];
  title?: string;
}

const MATCH_STATUS_BADGE: Record<StatusPartida, string> = {
  AGENDADA: "border-slate-200 bg-slate-100 text-slate-600 dark:border-slate-700 dark:bg-slate-800 dark:text-slate-300",
  EM_ANDAMENTO: "border-amber-200 bg-amber-50 text-amber-700 dark:border-amber-500/30 dark:bg-amber-500/10 dark:text-amber-400",
  FINALIZADA: "border-emerald-200 bg-emerald-50 text-emerald-700 dark:border-emerald-500/30 dark:bg-emerald-500/10 dark:text-emerald-400",
};

const MATCH_STATUS_LABEL: Record<StatusPartida, string> = {
  AGENDADA: "Agendada",
  EM_ANDAMENTO: "Em andamento",
  FINALIZADA: "Encerrada",
};

function formatMatchDate(iso?: string): string {
  if (!iso) return "Data a definir";
  const d = new Date(iso);
  if (Number.isNaN(d.getTime())) return iso;
  return d.toLocaleString("pt-BR", {
    day: "2-digit",
    month: "2-digit",
    hour: "2-digit",
    minute: "2-digit",
  });
}

export function ChampionshipStandingsTable({ standings, matches, title }: ChampionshipStandingsTableProps) {
  const leagueMatches = matches.filter((m) => m.fase === "PONTOS_CORRIDOS" || m.fase === "FASE_GRUPOS");

  if (standings.length === 0) {
    return (
      <div className="rounded-xl border border-dashed border-slate-300 bg-slate-50/50 p-10 text-center dark:border-slate-800 dark:bg-slate-950/40 space-y-2">
        <p className="text-sm font-semibold text-slate-800 dark:text-slate-200">Nenhuma partida ou classificação registrada ainda</p>
        <p className="text-xs text-slate-500 dark:text-slate-400 max-w-md mx-auto">
          Assim que as partidas da fase classificatória forem geradas e disputadas, a pontuação será exibida aqui.
        </p>
      </div>
    );
  }

  // Agrupa por grupo caso existam grupos (ex: "Grupo A", "Grupo B")
  const groupsMap = new Map<string, LinhaClassificacao[]>();
  for (const row of standings) {
    const groupKey = row.grupo ?? "Classificação Geral";
    const list = groupsMap.get(groupKey) ?? [];
    list.push(row);
    groupsMap.set(groupKey, list);
  }

  return (
    <div className="space-y-6">
      {Array.from(groupsMap.entries()).map(([groupName, rows]) => (
        <div key={groupName} className="space-y-3">
          <div className="flex items-center justify-between gap-2">
            <div>
              <span className="mono-meta text-[10px] font-semibold text-sky-600 dark:text-sky-400">{title ?? "Tabela Oficial"}</span>
              <h3 className="text-base font-bold tracking-tight text-slate-900 dark:text-white">{groupName}</h3>
            </div>
            <span className="mono-meta text-[10px] text-slate-400 dark:text-slate-500">
              {rows.length} {rows.length === 1 ? "equipe" : "equipes"}
            </span>
          </div>

          <div className="overflow-x-auto rounded-xl border border-slate-200 dark:border-slate-800">
            <table className="w-full min-w-[680px] border-collapse text-left">
              <thead>
                <tr className="border-b border-slate-200 bg-slate-50/80 dark:border-slate-800 dark:bg-slate-800/40">
                  <th className="py-3 pl-4 pr-2 mono-meta text-[10px] font-semibold text-slate-500 dark:text-slate-400 w-12">Pos</th>
                  <th className="px-3 py-3 mono-meta text-[10px] font-semibold text-slate-500 dark:text-slate-400">Equipe</th>
                  <th title="Partidas Jogadas" className="px-2.5 py-3 text-center mono-meta text-[10px] font-semibold text-slate-500 dark:text-slate-400">
                    PJ
                  </th>
                  <th title="Vitórias" className="px-2.5 py-3 text-center mono-meta text-[10px] font-semibold text-slate-500 dark:text-slate-400">
                    V
                  </th>
                  <th title="Empates" className="px-2.5 py-3 text-center mono-meta text-[10px] font-semibold text-slate-500 dark:text-slate-400">
                    E
                  </th>
                  <th title="Derrotas" className="px-2.5 py-3 text-center mono-meta text-[10px] font-semibold text-slate-500 dark:text-slate-400">
                    D
                  </th>
                  <th title="Saldo de Gols" className="px-2.5 py-3 text-center mono-meta text-[10px] font-semibold text-slate-500 dark:text-slate-400">
                    SG
                  </th>
                  <th title="Pontuação Total" className="py-3 pl-2.5 pr-4 text-right mono-meta text-[10px] font-bold text-sky-600 dark:text-sky-400">
                    PTS
                  </th>
                </tr>
              </thead>

              <tbody className="divide-y divide-slate-100 dark:divide-slate-800/80 text-sm">
                {rows.map((row, idx) => {
                  const isQualificationZone = idx < 2;
                  return (
                    <tr key={row.timeId} className="transition-colors hover:bg-slate-50/80 dark:hover:bg-slate-800/40">
                      {/* Posição */}
                      <td className="py-3 pl-4 pr-2">
                        <span
                          className={`inline-flex h-7 w-7 items-center justify-center rounded-lg border font-mono text-xs font-bold ${
                            isQualificationZone
                              ? "border-emerald-200 bg-emerald-50 text-emerald-700 dark:border-emerald-500/30 dark:bg-emerald-500/15 dark:text-emerald-400"
                              : "border-slate-200 bg-slate-50 text-slate-600 dark:border-slate-700 dark:bg-slate-800 dark:text-slate-300"
                          }`}
                        >
                          {idx + 1}º
                        </span>
                      </td>

                      {/* Equipe */}
                      <td className="px-3 py-3">
                        <div className="flex items-center gap-2.5">
                          <span className="inline-flex h-7 w-9 shrink-0 items-center justify-center rounded-md bg-sky-600 font-mono text-[10px] font-bold text-white dark:bg-sky-500 dark:text-slate-950">
                            {row.timeSigla.slice(0, 4)}
                          </span>
                          <span className="font-semibold text-slate-900 dark:text-white">{row.timeNome}</span>
                        </div>
                      </td>

                      {/* Partidas Jogadas */}
                      <td className="px-2.5 py-3 text-center font-mono text-xs font-medium text-slate-700 dark:text-slate-300">{row.partidasJogadas}</td>

                      {/* Vitórias */}
                      <td className="px-2.5 py-3 text-center font-mono text-xs font-semibold text-emerald-600 dark:text-emerald-400">{row.vitorias}</td>

                      {/* Empates */}
                      <td className="px-2.5 py-3 text-center font-mono text-xs text-slate-600 dark:text-slate-400">{row.empates}</td>

                      {/* Derrotas */}
                      <td className="px-2.5 py-3 text-center font-mono text-xs text-red-600 dark:text-red-400">{row.derrotas}</td>

                      {/* Saldo de Gols */}
                      <td className="px-2.5 py-3 text-center font-mono text-xs text-slate-600 dark:text-slate-300">{row.saldoGols > 0 ? `+${row.saldoGols}` : row.saldoGols}</td>

                      {/* Pontos */}
                      <td className="py-3 pl-2.5 pr-4 text-right">
                        <span className="inline-block rounded-md bg-sky-50 px-2.5 py-1 font-mono text-xs font-bold text-sky-700 dark:bg-sky-500/15 dark:text-sky-300">
                          {row.pontos}
                        </span>
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        </div>
      ))}

      {/* Lista Compacta de Partidas da Fase */}
      {leagueMatches.length > 0 && (
        <div className="space-y-3 pt-4 border-t border-slate-100 dark:border-slate-800">
          <div className="flex items-center justify-between">
            <h4 className="mono-meta text-[11px] font-semibold text-slate-500 dark:text-slate-400">Jogos da Fase ({leagueMatches.length})</h4>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 gap-3">
            {leagueMatches.map((match) => (
              <div key={match.id} className="rounded-xl border border-slate-200 bg-slate-50/60 p-3.5 dark:border-slate-800 dark:bg-slate-950/40 space-y-2.5">
                <div className="flex items-center justify-between gap-2 text-[10px]">
                  <span className="mono-meta font-semibold text-sky-600 dark:text-sky-400">
                    {match.grupo ? `${match.grupo} • ` : ""}
                    {match.rodada ? `Rodada ${match.rodada}` : FASE_PARTIDA_LABELS[match.fase]}
                  </span>
                  <span className={`rounded border px-2 py-0.5 mono-meta font-bold ${MATCH_STATUS_BADGE[match.status]}`}>{MATCH_STATUS_LABEL[match.status]}</span>
                </div>

                <div className="flex items-center justify-between gap-2">
                  <div className="flex items-center gap-2 min-w-0 flex-1">
                    <span className="rounded bg-slate-200/80 px-1.5 py-0.5 font-mono text-[10px] font-bold text-slate-800 dark:bg-slate-800 dark:text-slate-200">
                      {match.timeCasaSigla}
                    </span>
                    <span className="truncate text-xs font-semibold text-slate-900 dark:text-white">{match.timeCasaNome}</span>
                  </div>

                  <div className="flex items-center gap-1.5 rounded-lg border border-slate-200 bg-white px-2.5 py-1 font-mono text-xs font-bold text-slate-900 dark:border-slate-700 dark:bg-slate-900 dark:text-white shrink-0">
                    <span>{match.status === "FINALIZADA" ? match.placarCasa : "—"}</span>
                    <span className="text-slate-400">×</span>
                    <span>{match.status === "FINALIZADA" ? match.placarVisitante : "—"}</span>
                  </div>

                  <div className="flex items-center justify-end gap-2 min-w-0 flex-1 text-right">
                    <span className="truncate text-xs font-semibold text-slate-900 dark:text-white">{match.timeVisitanteNome}</span>
                    <span className="rounded bg-slate-200/80 px-1.5 py-0.5 font-mono text-[10px] font-bold text-slate-800 dark:bg-slate-800 dark:text-slate-200">
                      {match.timeVisitanteSigla}
                    </span>
                  </div>
                </div>

                <div className="flex items-center justify-between text-[11px] text-slate-500 dark:text-slate-400 pt-1 border-t border-slate-200/60 dark:border-slate-800/80">
                  <span>{formatMatchDate(match.dataHora)}</span>
                  <span className="truncate max-w-[180px]">{match.localNome ?? "Local a definir"}</span>
                </div>

                <Link to={`/partidas/${match.id}/sumula`} state={{ match }} className="mono-meta text-[10px] font-bold text-sky-600 hover:underline dark:text-sky-400">
                  {match.status === "FINALIZADA" ? "Ver Súmula →" : "Abrir Súmula →"}
                </Link>
              </div>
            ))}
          </div>
        </div>
      )}
    </div>
  );
}
