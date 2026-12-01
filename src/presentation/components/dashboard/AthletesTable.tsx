import { Link } from "react-router";
import { MODALIDADE_LABELS, POSICOES_CATALOGO, type Atleta, type Time } from "../../../domain/sports.types";

interface AthletesTableProps {
  athletes: Atleta[];
  teams: Time[];
  showCreateButton?: boolean;
  createLink?: string;
}

function getPosicaoLabel(value?: Atleta["posicaoPreferida"]): string {
  if (!value) return "Não definida";
  return POSICOES_CATALOGO.find((p) => p.value === value)?.label ?? value;
}

function formatBirthDate(isoDate?: string): string {
  if (!isoDate) return "Não informada";
  const [year, month, day] = isoDate.split("-");
  if (!year || !month || !day) return isoDate;
  return `${day}/${month}/${year}`;
}

export function AthletesTable({
  athletes,
  teams,
  showCreateButton = true,
  createLink = "/atletas/novo",
}: AthletesTableProps) {
  const teamsById = new Map(teams.map((t) => [t.id, t]));

  return (
    <div className="space-y-5">
      {/* Cabeçalho da Seção da Tabela */}
      <div className="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
        <div>
          <h2 className="text-lg font-bold tracking-tight text-slate-900 dark:text-white">
            Relação Oficial de Atletas Inscritos
          </h2>
          <p className="text-xs text-slate-500 dark:text-slate-400 mt-0.5">
            Dados conferidos para registro na súmula digital e acompanhamento de partidas.
          </p>
        </div>

        {showCreateButton && (
          <Link
            to={createLink}
            className="inline-flex items-center justify-center gap-2 rounded-lg bg-sky-600 px-4 py-2 text-xs font-semibold text-white transition-colors hover:bg-sky-500 dark:bg-sky-500 dark:text-slate-950 dark:hover:bg-sky-400"
          >
            <span>+ Inscrever Novo Atleta</span>
          </Link>
        )}
      </div>

      {athletes.length === 0 ? (
        <div className="rounded-xl border border-dashed border-slate-300 bg-slate-50/50 p-10 text-center dark:border-slate-700 dark:bg-slate-950/30 space-y-2">
          <p className="text-sm font-semibold text-slate-800 dark:text-slate-200">Nenhum atleta inscrito ainda</p>
          <p className="text-xs text-slate-500 dark:text-slate-400">
            Cadastre atletas nas suas equipes para visualizar o elenco completo aqui.
          </p>
        </div>
      ) : (
        <div className="overflow-x-auto rounded-xl border border-slate-200 dark:border-slate-800">
          <table className="w-full min-w-[760px] border-collapse text-left">
            <thead>
              <tr className="border-b border-slate-200 bg-slate-50/80 dark:border-slate-800 dark:bg-slate-950/60">
                <th className="py-3.5 pl-4 pr-3 mono-meta text-[10px] font-semibold text-slate-500 dark:text-slate-400">
                  #
                </th>
                <th className="px-3 py-3.5 mono-meta text-[10px] font-semibold text-slate-500 dark:text-slate-400">
                  Atleta / Apelido
                </th>
                <th className="px-3 py-3.5 mono-meta text-[10px] font-semibold text-slate-500 dark:text-slate-400">
                  Equipe
                </th>
                <th className="px-3 py-3.5 mono-meta text-[10px] font-semibold text-slate-500 dark:text-slate-400">
                  Posição & Modalidade
                </th>
                <th className="px-3 py-3.5 mono-meta text-[10px] font-semibold text-slate-500 dark:text-slate-400">
                  Nascimento
                </th>
                <th className="py-3.5 pl-3 pr-4 text-right mono-meta text-[10px] font-semibold text-slate-500 dark:text-slate-400">
                  Situação
                </th>
              </tr>
            </thead>

            <tbody className="divide-y divide-slate-100 dark:divide-slate-800/80 text-sm">
              {athletes.map((athlete, index) => {
                const team = teamsById.get(athlete.timeId);
                const teamDisplayName = team?.nome ?? athlete.timeNome ?? "Equipe removida";

                return (
                  <tr key={athlete.id} className="transition-colors hover:bg-slate-50/80 dark:hover:bg-slate-800/40">
                    {/* Badge Numérico */}
                    <td className="py-3.5 pl-4 pr-3">
                      <span className="inline-flex h-8 w-8 items-center justify-center rounded-lg border border-slate-200 bg-slate-100 font-mono text-xs font-bold text-sky-600 dark:border-slate-700 dark:bg-slate-800 dark:text-sky-400">
                        {String(index + 1).padStart(2, "0")}
                      </span>
                    </td>

                    {/* Atleta / Apelido */}
                    <td className="px-3 py-3.5">
                      <p className="font-semibold text-slate-900 dark:text-white">{athlete.nome}</p>
                      <p className="text-xs text-slate-500 dark:text-slate-400 mt-0.5">
                        {athlete.apelido ? `Apelido: ${athlete.apelido}` : "Sem apelido cadastrado"}
                      </p>
                    </td>

                    {/* Pill da Equipe */}
                    <td className="px-3 py-3.5">
                      <span className="inline-flex items-center gap-1.5 rounded-lg border border-slate-200 bg-slate-100 px-3 py-1 text-xs font-semibold text-slate-800 dark:border-slate-700 dark:bg-slate-800/90 dark:text-slate-200">
                        {team?.sigla && (
                          <span className="mono-meta text-[10px] text-sky-600 dark:text-sky-400">{team.sigla}</span>
                        )}
                        <span>{teamDisplayName}</span>
                      </span>
                    </td>

                    {/* Posição & Modalidade */}
                    <td className="px-3 py-3.5">
                      <p className="font-semibold text-slate-800 dark:text-slate-200">
                        {getPosicaoLabel(athlete.posicaoPreferida)}
                      </p>
                      <p className="mono-meta text-[10px] text-slate-500 dark:text-slate-400 mt-0.5">
                        {team ? MODALIDADE_LABELS[team.modalidade] : "Modalidade N/D"}
                      </p>
                    </td>

                    {/* Data de Nascimento */}
                    <td className="px-3 py-3.5">
                      <span className="mono-meta text-xs text-slate-600 dark:text-slate-300">
                        {formatBirthDate(athlete.dataNascimento)}
                      </span>
                    </td>

                    {/* Status Ativo / Inativo */}
                    <td className="py-3.5 pl-3 pr-4 text-right">
                      <span
                        className={`inline-block rounded-md px-2.5 py-1 mono-meta text-[10px] font-bold ${
                          athlete.ativo
                            ? "border border-emerald-200 bg-emerald-50 text-emerald-700 dark:border-emerald-500/30 dark:bg-emerald-500/10 dark:text-emerald-400"
                            : "border border-amber-200 bg-amber-50 text-amber-700 dark:border-amber-500/30 dark:bg-amber-500/10 dark:text-amber-400"
                        }`}
                      >
                        {athlete.ativo ? "Ativo" : "Inativo"}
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
