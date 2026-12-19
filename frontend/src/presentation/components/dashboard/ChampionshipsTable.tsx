import { Link, useNavigate } from "react-router";
import {
  FORMATO_DISPUTA_OPTIONS,
  MODALIDADE_LABELS,
  STATUS_CAMPEONATO_LABELS,
  type Campeonato,
  type StatusCampeonato,
} from "../../../domain/sports.types";

interface ChampionshipsTableProps {
  championships: Campeonato[];
}

const STATUS_BADGE_STYLES: Record<StatusCampeonato, string> = {
  RASCUNHO: "border-slate-200 bg-slate-100 text-slate-600 dark:border-slate-700 dark:bg-slate-800 dark:text-slate-300",
  INSCRICOES_ABERTAS:
    "border-emerald-200 bg-emerald-50 text-emerald-700 dark:border-emerald-500/30 dark:bg-emerald-500/10 dark:text-emerald-400",
  INSCRICOES_ENCERRADAS:
    "border-amber-200 bg-amber-50 text-amber-700 dark:border-amber-500/30 dark:bg-amber-500/10 dark:text-amber-400",
  EM_ANDAMENTO: "border-sky-200 bg-sky-50 text-sky-700 dark:border-sky-500/30 dark:bg-sky-500/10 dark:text-sky-400",
  FINALIZADO:
    "border-indigo-200 bg-indigo-50 text-indigo-700 dark:border-indigo-500/30 dark:bg-indigo-500/10 dark:text-indigo-400",
};

function formatShortDateBR(isoDate: string): string {
  const [year, month, day] = isoDate.split("-");
  if (!year || !month || !day) return isoDate;
  return `${day}/${month}/${year}`;
}

export function ChampionshipsTable({ championships }: ChampionshipsTableProps) {
  const navigate = useNavigate();

  return (
    <div className="space-y-5">
      {/* Cabeçalho da Seção */}
      <div className="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
        <div>
          <h2 className="text-lg font-bold tracking-tight text-slate-900 dark:text-white">
            Campeonatos Sob Sua Organização
          </h2>
          <p className="text-xs text-slate-500 dark:text-slate-400 mt-0.5">
            Selecione um campeonato na tabela para gerenciar locais, vagas e configurações.
          </p>
        </div>

        <Link
          to="/campeonatos/novo"
          className="inline-flex items-center justify-center gap-2 rounded-lg bg-sky-600 px-4 py-2 text-xs font-semibold text-white transition-colors hover:bg-sky-500 dark:bg-sky-500 dark:text-slate-950 dark:hover:bg-sky-400"
        >
          <span>+ Novo Campeonato</span>
        </Link>
      </div>

      {championships.length === 0 ? (
        <div className="rounded-xl border border-dashed border-slate-300 bg-slate-50/50 p-10 text-center dark:border-slate-800 dark:bg-slate-950/40 space-y-2">
          <p className="text-sm font-semibold text-slate-800 dark:text-slate-200">Nenhum campeonato cadastrado ainda</p>
          <p className="text-xs text-slate-500 dark:text-slate-400 max-w-md mx-auto">
            Crie seu primeiro torneio para abrir inscrições de equipes e vincular locais de disputa.
          </p>
        </div>
      ) : (
        <div className="overflow-x-auto rounded-xl border border-slate-200 dark:border-slate-800">
          <table className="w-full min-w-[840px] border-collapse text-left">
            <thead>
              <tr className="border-b border-slate-200 bg-slate-50/80 dark:border-slate-800 dark:bg-slate-800/40">
                <th className="py-3.5 pl-4 pr-3 mono-meta text-[10px] font-semibold text-slate-500 dark:text-slate-400">
                  #
                </th>
                <th className="px-3 py-3.5 mono-meta text-[10px] font-semibold text-slate-500 dark:text-slate-400">
                  Campeonato & Modalidade
                </th>
                <th className="px-3 py-3.5 mono-meta text-[10px] font-semibold text-slate-500 dark:text-slate-400">
                  Período (Início — Fim)
                </th>
                <th className="px-3 py-3.5 mono-meta text-[10px] font-semibold text-slate-500 dark:text-slate-400">
                  Vagas Preenchidas
                </th>
                <th className="px-3 py-3.5 mono-meta text-[10px] font-semibold text-slate-500 dark:text-slate-400">
                  Premiação
                </th>
                <th className="px-3 py-3.5 mono-meta text-[10px] font-semibold text-slate-500 dark:text-slate-400">
                  Status
                </th>
                <th className="py-3.5 pl-3 pr-4 text-right mono-meta text-[10px] font-semibold text-slate-500 dark:text-slate-400">
                  Acesso
                </th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100 dark:divide-slate-800/80 text-sm">
              {championships.map((champ, index) => {
                const occupancyPct =
                  champ.maxTimes > 0 ? Math.min(100, Math.round((champ.vagasOcupadas / champ.maxTimes) * 100)) : 0;
                const formatShort =
                  FORMATO_DISPUTA_OPTIONS.find((f) => f.value === champ.formato)?.title ?? champ.formato;

                return (
                  <tr
                    key={champ.id}
                    tabIndex={0}
                    role="link"
                    aria-label={`Abrir detalhes do campeonato ${champ.nome}`}
                    onClick={() => navigate(`/campeonatos/${champ.id}`)}
                    onKeyDown={(e) => {
                      if (e.key === "Enter" || e.key === " ") {
                        e.preventDefault();
                        navigate(`/campeonatos/${champ.id}`);
                      }
                    }}
                    className="group cursor-pointer transition-colors hover:bg-sky-50/60 focus:bg-sky-50/60 focus:outline-none dark:hover:bg-slate-800/60 dark:focus:bg-slate-800/60"
                  >
                    {/* Índice */}
                    <td className="py-3.5 pl-4 pr-3">
                      <span className="inline-flex h-8 w-8 items-center justify-center rounded-lg border border-slate-200 bg-slate-50 mono-meta text-xs font-bold text-slate-600 group-hover:border-sky-300 group-hover:text-sky-600 dark:border-slate-700 dark:bg-slate-800 dark:text-slate-300 dark:group-hover:border-sky-500/40 dark:group-hover:text-sky-400">
                        {String(index + 1).padStart(2, "0")}
                      </span>
                    </td>

                    {/* Nome, Modalidade e Formato */}
                    <td className="px-3 py-3.5">
                      <p className="font-semibold text-slate-900 group-hover:text-sky-600 dark:text-white dark:group-hover:text-sky-400 transition-colors">
                        {champ.nome}
                      </p>
                      <div className="mt-1 flex flex-wrap items-center gap-1.5">
                        <span className="rounded bg-sky-100/80 px-1.5 py-0.5 mono-meta text-[10px] font-semibold text-sky-700 dark:bg-sky-500/15 dark:text-sky-300">
                          {MODALIDADE_LABELS[champ.modalidade]}
                        </span>
                        <span className="text-xs text-slate-500 dark:text-slate-400">• {formatShort}</span>
                      </div>
                    </td>

                    {/* Data Início - Fim */}
                    <td className="px-3 py-3.5">
                      <span className="mono-meta text-xs font-medium text-slate-700 dark:text-slate-300 whitespace-nowrap">
                        {formatShortDateBR(champ.dataInicio)} — {formatShortDateBR(champ.dataFim)}
                      </span>
                    </td>

                    {/* Vagas Preenchidas */}
                    <td className="px-3 py-3.5">
                      <div className="w-32 space-y-1.5">
                        <div className="flex items-baseline justify-between gap-2">
                          <span className="mono-meta text-xs font-bold text-slate-800 dark:text-slate-200">
                            {champ.vagasOcupadas}/{champ.maxTimes}
                          </span>
                          <span className="mono-meta text-[10px] text-slate-400 dark:text-slate-500">
                            {occupancyPct}%
                          </span>
                        </div>
                        <div className="h-1.5 w-full overflow-hidden rounded-full bg-slate-100 dark:bg-slate-800">
                          <div
                            className="h-full rounded-full bg-sky-600 dark:bg-sky-400 transition-all"
                            style={{ width: `${occupancyPct}%` }}
                          />
                        </div>
                      </div>
                    </td>

                    {/* Premiação */}
                    <td className="px-3 py-3.5">
                      {champ.premiacao ? (
                        <span className="inline-flex items-center gap-1.5 rounded-md border border-amber-200/80 bg-amber-50/70 px-2 py-1 mono-meta text-[10px] font-semibold text-amber-800 dark:border-amber-500/25 dark:bg-amber-500/10 dark:text-amber-300">
                          {champ.premiacao}
                        </span>
                      ) : (
                        <span className="mono-meta text-[10px] text-slate-400 dark:text-slate-500">Não informada</span>
                      )}
                    </td>

                    {/* Status */}
                    <td className="px-3 py-3.5">
                      <span
                        className={`inline-block whitespace-nowrap rounded-md border px-2.5 py-1 mono-meta text-[10px] font-bold ${
                          STATUS_BADGE_STYLES[champ.status]
                        }`}
                      >
                        {STATUS_CAMPEONATO_LABELS[champ.status]}
                      </span>
                    </td>

                    {/* Indicador de Navegação */}
                    <td className="py-3.5 pl-3 pr-4 text-right">
                      <span className="inline-flex items-center gap-1 mono-meta text-[10px] font-semibold text-sky-600 group-hover:translate-x-0.5 transition-transform dark:text-sky-400">
                        Gerenciar
                        <svg
                          className="h-3.5 w-3.5"
                          fill="none"
                          viewBox="0 0 24 24"
                          stroke="currentColor"
                          strokeWidth={2}
                        >
                          <path strokeLinecap="round" strokeLinejoin="round" d="M8.25 4.5l7.5 7.5-7.5 7.5" />
                        </svg>
                      </span>
                    </td>
                  </tr>
                );
              })}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
