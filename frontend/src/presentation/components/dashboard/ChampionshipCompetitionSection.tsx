import { useState } from "react";
import type { CompeticaoCampeonato, FormatoDisputa } from "../../../domain/sports.types";
import { ChampionshipStandingsTable } from "./ChampionshipStandingsTable";
import { KnockoutBracketView } from "./KnockoutBracketView";

interface ChampionshipCompetitionSectionProps {
  formato: FormatoDisputa;
  competition: CompeticaoCampeonato;
}

type HybridSubTab = "PONTOS" | "MATA_MATA";

export function ChampionshipCompetitionSection({ formato, competition }: ChampionshipCompetitionSectionProps) {
  const [hybridTab, setHybridTab] = useState<HybridSubTab>("PONTOS");

  if (formato === "PONTOS_CORRIDOS") {
    return <ChampionshipStandingsTable standings={competition.classificacao} matches={competition.partidas} title="Sistema de Pontos Corridos" />;
  }

  if (formato === "MATA_MATA") {
    return <KnockoutBracketView matches={competition.partidas} />;
  }

  // Formato híbrido: FASE_DE_GRUPOS
  const groupMatches = competition.partidas.filter((m) => m.fase === "FASE_GRUPOS");
  const knockoutMatches = competition.partidas.filter((m) => m.fase !== "FASE_GRUPOS");

  return (
    <div className="space-y-5">
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3 border-b border-slate-100 pb-4 dark:border-slate-800">
        <div>
          <span className="mono-meta text-[10px] font-semibold text-sky-600 dark:text-sky-400">Formato Híbrido</span>
          <h3 className="text-base font-bold text-slate-900 dark:text-white">Fases da Competição</h3>
        </div>

        <div
          role="tablist"
          aria-label="Fases do campeonato híbrido"
          className="inline-flex rounded-xl border border-slate-200 bg-slate-100/80 p-1 dark:border-slate-800 dark:bg-slate-950/60"
        >
          <button
            type="button"
            role="tab"
            aria-selected={hybridTab === "PONTOS"}
            onClick={() => setHybridTab("PONTOS")}
            className={`rounded-lg px-3.5 py-1.5 text-xs font-semibold transition-colors ${
              hybridTab === "PONTOS"
                ? "bg-white text-sky-600 shadow-2xs dark:bg-slate-800 dark:text-sky-400"
                : "text-slate-600 hover:text-slate-900 dark:text-slate-400 dark:hover:text-slate-200"
            }`}
          >
            Fase de Pontos (Grupos)
          </button>

          <button
            type="button"
            role="tab"
            aria-selected={hybridTab === "MATA_MATA"}
            onClick={() => setHybridTab("MATA_MATA")}
            className={`rounded-lg px-3.5 py-1.5 text-xs font-semibold transition-colors ${
              hybridTab === "MATA_MATA"
                ? "bg-white text-sky-600 shadow-2xs dark:bg-slate-800 dark:text-sky-400"
                : "text-slate-600 hover:text-slate-900 dark:text-slate-400 dark:hover:text-slate-200"
            }`}
          >
            Fase Mata-Mata
          </button>
        </div>
      </div>

      {hybridTab === "PONTOS" ? (
        <ChampionshipStandingsTable standings={competition.classificacao} matches={groupMatches} title="Classificação por Grupos" />
      ) : (
        <KnockoutBracketView matches={knockoutMatches} />
      )}
    </div>
  );
}
