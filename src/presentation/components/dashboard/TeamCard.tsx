import { Link, useNavigate } from "react-router";
import { MODALIDADE_LABELS, type Time } from "../../../domain/sports.types";

interface TeamCardProps {
  team: Time;
  athletesCount: number;
  staffCount: number;
  managerName: string;
  onDeleteRequest: (team: Time) => void;
}

function formatShortDate(isoDate?: string): string {
  if (!isoDate) return "2026";
  const date = new Date(isoDate);
  if (Number.isNaN(date.getTime())) return "2026";
  return date.toLocaleDateString("pt-BR", { day: "2-digit", month: "short", year: "numeric" });
}

export function TeamCard({ team, athletesCount, staffCount, managerName, onDeleteRequest }: TeamCardProps) {
  const navigate = useNavigate();

  return (
    <article
      role="link"
      tabIndex={0}
      onClick={() => navigate(`/times/${team.id}`)}
      onKeyDown={(e) => {
        if (e.key === "Enter" || e.key === " ") {
          e.preventDefault();
          navigate(`/times/${team.id}`);
        }
      }}
      className="group cursor-pointer rounded-2xl border border-slate-200 bg-white p-5 sm:p-6 shadow-xs transition-all hover:border-sky-300 hover:shadow-md dark:border-slate-800 dark:bg-slate-900 dark:hover:border-sky-500/40 flex flex-col justify-between"
    >
      {" "}
      {/* Cabeçalho do Card */}
      <div>
        <div className="flex items-start justify-between gap-3">
          <div className="flex items-center gap-3.5 min-w-0">
            {/* Avatar com a Sigla */}
            <div className="flex h-12 w-12 shrink-0 items-center justify-center rounded-xl bg-sky-600 font-mono text-sm font-bold tracking-wider text-white shadow-xs dark:bg-sky-500 dark:text-slate-950">
              {team.sigla.slice(0, 4)}
            </div>

            <div className="min-w-0">
              <h3 className="truncate text-base font-bold tracking-tight text-slate-900 dark:text-white">
                {team.nome}
              </h3>
              <p className="mono-meta text-[11px] font-medium text-slate-500 dark:text-slate-400 mt-0.5">
                {team.sigla} • Criado em {formatShortDate(team.createdAt)}
              </p>
            </div>
          </div>

          {/* Status + Botão de Deletar */}
          <div className="flex items-center gap-1.5 shrink-0">
            <span
              className={`rounded-md px-2.5 py-1 mono-meta text-[10px] font-bold ${
                team.ativo
                  ? "border border-emerald-200 bg-emerald-50 text-emerald-700 dark:border-emerald-500/30 dark:bg-emerald-500/10 dark:text-emerald-400"
                  : "border border-slate-200 bg-slate-100 text-slate-600 dark:border-slate-700 dark:bg-slate-800 dark:text-slate-400"
              }`}
            >
              {team.ativo ? "Ativa" : "Inativa"}
            </span>

            <button
              type="button"
              onClick={(e) => {
                e.stopPropagation();
                onDeleteRequest(team);
              }}
              title="Excluir equipe"
              aria-label={`Excluir equipe ${team.nome}`}
              className="rounded-lg p-1.5 text-slate-400 transition-colors hover:bg-red-50 hover:text-red-600 dark:text-slate-500 dark:hover:bg-red-950/50 dark:hover:text-red-400"
            >
              <svg className="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={2}>
                <path
                  strokeLinecap="round"
                  strokeLinejoin="round"
                  d="M14.74 9l-.346 9m-4.788 0L9.26 9m9.968-3.21c.342.052.682.107 1.022.166m-1.022-.165L18.16 19.673a2.25 2.25 0 01-2.244 2.077H8.084a2.25 2.25 0 01-2.244-2.077L4.772 5.79m14.456 0a48.108 48.108 0 00-3.478-.397m-12 .562c.34-.059.68-.114 1.022-.165m0 0a48.11 48.11 0 013.478-.397m7.5 0v-.916c0-1.18-.91-2.164-2.09-2.201a51.964 51.964 0 00-3.32 0c-1.18.037-2.09 1.022-2.09 2.201v.916m7.5 0a48.667 48.667 0 00-7.5 0"
                />
              </svg>
            </button>
          </div>
        </div>

        {/* Lista de Atributos Alinhados */}
        <dl className="mt-5 space-y-2.5 border-y border-slate-100 py-4 text-xs dark:border-slate-800">
          <div className="flex items-center justify-between gap-4">
            <dt className="text-slate-500 dark:text-slate-400">Modalidade:</dt>
            <dd className="font-semibold text-slate-900 dark:text-slate-100">{MODALIDADE_LABELS[team.modalidade]}</dd>
          </div>

          <div className="flex items-center justify-between gap-4">
            <dt className="text-slate-500 dark:text-slate-400">Código / Sigla:</dt>
            <dd className="mono-meta font-semibold text-slate-800 dark:text-slate-200">{team.sigla}</dd>
          </div>

          <div className="flex items-center justify-between gap-4">
            <dt className="text-slate-500 dark:text-slate-400">Responsável:</dt>
            <dd className="truncate font-medium text-slate-800 dark:text-slate-200">{managerName}</dd>
          </div>
        </dl>
      </div>
      {/* Rodapé do Card */}
      <div className="mt-4 flex flex-wrap items-center justify-between gap-2.5">
        <div className="flex items-center gap-3.5 text-xs font-semibold text-slate-700 dark:text-slate-300">
          <span className="inline-flex items-center gap-1.5">
            <svg
              className="h-4 w-4 text-sky-600 dark:text-sky-400"
              fill="none"
              viewBox="0 0 24 24"
              stroke="currentColor"
              strokeWidth={2}
            >
              <path
                strokeLinecap="round"
                strokeLinejoin="round"
                d="M15 19.128a9.38 9.38 0 002.625.372 9.337 9.337 0 004.121-.952 4.125 4.125 0 00-7.533-2.493M15 19.128v-.003c0-1.113-.285-2.16-.786-3.07M15 19.128v.106A12.318 12.318 0 018.624 21c-2.331 0-4.512-.645-6.374-1.766l-.001-.109a6.375 6.375 0 0111.964-3.07M12 6.375a3.375 3.375 0 11-6.75 0 3.375 3.375 0 016.75 0zm8.25 2.25a2.625 2.625 0 11-5.25 0 2.625 2.625 0 015.25 0z"
              />
            </svg>
            <span className="mono-meta text-[11px]">
              {athletesCount} {athletesCount === 1 ? "Atleta" : "Atletas"}
            </span>
          </span>

          <span className="text-slate-300 dark:text-slate-700">•</span>

          <span className="inline-flex items-center gap-1.5">
            <svg
              className="h-4 w-4 text-sky-600 dark:text-sky-400"
              fill="none"
              viewBox="0 0 24 24"
              stroke="currentColor"
              strokeWidth={2}
            >
              <path
                strokeLinecap="round"
                strokeLinejoin="round"
                d="M9 12h3.75M9 15h3.75M9 18h3.75m3 .75H18a2.25 2.25 0 002.25-2.25V6.108c0-1.135-.845-2.098-1.976-2.192a48.424 48.424 0 00-1.123-.08m-5.801 0c-.065.21-.1.433-.1.664 0 .414.336.75.75.75h4.5a.75.75 0 00.75-.75 2.25 2.25 0 00-.1-.664m-5.8 0A2.251 2.251 0 0113.5 2.25H15c1.012 0 1.867.668 2.15 1.586m-5.8 0c-.376.023-.75.05-1.124.08C9.095 4.01 8.25 4.973 8.25 6.108V8.25m0 0H4.875c-.621 0-1.125.504-1.125 1.125v11.25c0 .621.504 1.125 1.125 1.125h9.75c.621 0 1.125-.504 1.125-1.125V9.375c0-.621-.504-1.125-1.125-1.125H8.25z"
              />
            </svg>
            <span className="mono-meta text-[11px]">{staffCount} Staff</span>
          </span>
        </div>

        <Link
          to={`/atletas/novo?teamId=${encodeURIComponent(team.id)}`}
          onClick={(e) => e.stopPropagation()}
          className="inline-flex items-center gap-1.5 rounded-full border border-slate-200 bg-slate-100 px-3 py-1 text-xs font-semibold text-slate-700 transition-colors hover:border-sky-300 hover:bg-sky-50 hover:text-sky-700 dark:border-slate-700 dark:bg-slate-800 dark:text-slate-200 dark:hover:border-sky-500/40 dark:hover:bg-sky-500/10 dark:hover:text-sky-300"
        >
          <span>+ Atleta</span>
        </Link>
      </div>
    </article>
  );
}
