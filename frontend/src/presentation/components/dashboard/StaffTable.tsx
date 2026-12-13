import { Link } from "react-router";
import { FUNCAO_STAFF_LABELS, MODALIDADE_LABELS, type MembroStaff, type Time } from "../../../domain/sports.types";

interface StaffTableProps {
  staffMembers: MembroStaff[];
  teams: Time[];
}

export function StaffTable({ staffMembers, teams }: StaffTableProps) {
  const teamsById = new Map(teams.map((t) => [t.id, t]));

  return (
    <div className="space-y-5">
      {/* Cabeçalho da Seção */}
      <div className="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
        <div>
          <h2 className="text-lg font-bold tracking-tight text-slate-900 dark:text-white">Comissão Técnica & Staff Inscritos</h2>
          <p className="text-xs text-slate-500 dark:text-slate-400 mt-0.5">Profissionais habilitados para atuar no banco de reservas e assinar súmulas.</p>
        </div>

        <Link
          to="/staff/novo"
          className="inline-flex items-center justify-center gap-2 rounded-lg bg-sky-600 px-4 py-2 text-xs font-semibold text-white transition-colors hover:bg-sky-500 dark:bg-sky-500 dark:text-slate-950 dark:hover:bg-sky-400 shrink-0"
        >
          <span>+ Novo Membro da Staff</span>
        </Link>
      </div>

      {staffMembers.length === 0 ? (
        <div className="rounded-xl border border-dashed border-slate-300 bg-slate-50/50 p-10 text-center dark:border-slate-700 dark:bg-slate-950/30 space-y-2">
          <p className="text-sm font-semibold text-slate-800 dark:text-slate-200">Nenhum membro de staff cadastrado</p>
          <p className="text-xs text-slate-500 dark:text-slate-400">Cadastre técnicos, preparadores físicos ou profissionais de saúde vinculados às suas equipes.</p>
        </div>
      ) : (
        <div className="overflow-x-auto rounded-xl border border-slate-200 dark:border-slate-800">
          <table className="w-full min-w-[700px] border-collapse text-left">
            <thead>
              <tr className="border-b border-slate-200 bg-slate-50/80 dark:border-slate-800 dark:bg-slate-950/60">
                <th className="py-3.5 pl-4 pr-3 mono-meta text-[10px] font-semibold text-slate-500 dark:text-slate-400">#</th>
                <th className="px-3 py-3.5 mono-meta text-[10px] font-semibold text-slate-500 dark:text-slate-400">Membro da Staff</th>
                <th className="px-3 py-3.5 mono-meta text-[10px] font-semibold text-slate-500 dark:text-slate-400">Equipe</th>
                <th className="px-3 py-3.5 mono-meta text-[10px] font-semibold text-slate-500 dark:text-slate-400">Função / Cargo</th>
                <th className="py-3.5 pl-3 pr-4 text-right mono-meta text-[10px] font-semibold text-slate-500 dark:text-slate-400">Situação</th>
              </tr>
            </thead>

            <tbody className="divide-y divide-slate-100 dark:divide-slate-800/80 text-sm">
              {staffMembers.map((member, index) => {
                const team = teamsById.get(member.timeId);
                const teamDisplayName = team?.nome ?? member.timeNome ?? "Equipe removida";

                return (
                  <tr key={member.id} className="transition-colors hover:bg-slate-50/80 dark:hover:bg-slate-800/40">
                    <td className="py-3.5 pl-4 pr-3">
                      <span className="inline-flex h-8 w-8 items-center justify-center rounded-lg border border-slate-200 bg-slate-100 font-mono text-xs font-bold text-sky-600 dark:border-slate-700 dark:bg-slate-800 dark:text-sky-400">
                        {String(index + 1).padStart(2, "0")}
                      </span>
                    </td>

                    <td className="px-3 py-3.5">
                      <p className="font-semibold text-slate-900 dark:text-white">{member.nome}</p>
                      <p className="mono-meta text-[10px] text-slate-400 dark:text-slate-500 mt-0.5">ID: {member.id.slice(-6)}</p>
                    </td>

                    <td className="px-3 py-3.5">
                      <span className="inline-flex items-center gap-1.5 rounded-lg border border-slate-200 bg-slate-100 px-3 py-1 text-xs font-semibold text-slate-800 dark:border-slate-700 dark:bg-slate-800/90 dark:text-slate-200">
                        {team?.sigla && <span className="mono-meta text-[10px] text-sky-600 dark:text-sky-400">{team.sigla}</span>}
                        <span>{teamDisplayName}</span>
                      </span>
                    </td>

                    <td className="px-3 py-3.5">
                      <p className="font-semibold text-slate-800 dark:text-slate-200">{FUNCAO_STAFF_LABELS[member.funcao]}</p>
                      <p className="mono-meta text-[10px] text-slate-500 dark:text-slate-400 mt-0.5">{team ? MODALIDADE_LABELS[team.modalidade] : "Modalidade N/D"}</p>
                    </td>

                    <td className="py-3.5 pl-3 pr-4 text-right">
                      <span
                        className={`inline-block rounded-md px-2.5 py-1 mono-meta text-[10px] font-bold ${
                          member.ativo
                            ? "border border-emerald-200 bg-emerald-50 text-emerald-700 dark:border-emerald-500/30 dark:bg-emerald-500/10 dark:text-emerald-400"
                            : "border border-amber-200 bg-amber-50 text-amber-700 dark:border-amber-500/30 dark:bg-amber-500/10 dark:text-amber-400"
                        }`}
                      >
                        {member.ativo ? "Ativo" : "Inativo"}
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
