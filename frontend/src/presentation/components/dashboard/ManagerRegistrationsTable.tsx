import { Link, useNavigate } from "react-router";
import { MODALIDADE_LABELS, STATUS_INSCRICAO_LABELS, type InscricaoCampeonato, type StatusInscricao, type Time } from "../../../domain/sports.types";

interface ManagerRegistrationsTableProps {
  registrations: InscricaoCampeonato[];
  teams: Time[];
}

const REGISTRATION_STATUS_STYLES: Record<StatusInscricao, string> = {
  PENDENTE: "border-amber-200 bg-amber-50 text-amber-700 dark:border-amber-500/30 dark:bg-amber-500/10 dark:text-amber-400",
  APROVADA: "border-emerald-200 bg-emerald-50 text-emerald-700 dark:border-emerald-500/30 dark:bg-emerald-500/10 dark:text-emerald-400",
  REPROVADA: "border-red-200 bg-red-50 text-red-700 dark:border-red-500/30 dark:bg-red-500/10 dark:text-red-400",
};

function formatDateTimeBR(isoDate?: string): string {
  if (!isoDate) return "—";
  const date = new Date(isoDate);
  if (Number.isNaN(date.getTime())) return isoDate;
  return date.toLocaleDateString("pt-BR", {
    day: "2-digit",
    month: "2-digit",
    year: "numeric",
  });
}

export function ManagerRegistrationsTable({ registrations, teams }: ManagerRegistrationsTableProps) {
  const navigate = useNavigate();
  const defaultTeamForRegistration = teams.find((t) => t.ativo) ?? teams[0];

  return (
    <div className="space-y-5">
      {/* Cabeçalho da Seção */}
      <div className="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
        <div>
          <h2 className="text-lg font-bold tracking-tight text-slate-900 dark:text-white">Solicitações de Inscrição em Torneios</h2>
          <p className="text-xs text-slate-500 dark:text-slate-400 mt-0.5">Acompanhe o andamento das inscrições submetidas pelas suas equipes e o retorno dos organizadores.</p>
        </div>

        {defaultTeamForRegistration && (
          <Link
            to={`/times/${defaultTeamForRegistration.id}/inscrever`}
            className="inline-flex items-center justify-center gap-2 rounded-lg bg-sky-600 px-4 py-2 text-xs font-semibold text-white transition-colors hover:bg-sky-500 dark:bg-sky-500 dark:text-slate-950 dark:hover:bg-sky-400 shrink-0"
          >
            <span>+ Nova Inscrição</span>
          </Link>
        )}
      </div>

      {registrations.length === 0 ? (
        <div className="rounded-xl border border-dashed border-slate-300 bg-slate-50/50 p-10 text-center dark:border-slate-700 dark:bg-slate-950/30 space-y-3">
          <p className="text-sm font-semibold text-slate-800 dark:text-slate-200">Nenhuma inscrição submetida ainda</p>
          <p className="text-xs text-slate-500 dark:text-slate-400 max-w-md mx-auto">
            {teams.length > 0
              ? "Inscreva uma de suas equipes em campeonatos abertos para acompanhar o status de homologação aqui."
              : "Cadastre uma equipe primeiro para poder inscrevê-la nos torneios disponíveis."}
          </p>
          <div className="pt-1">
            {defaultTeamForRegistration ? (
              <Link
                to={`/times/${defaultTeamForRegistration.id}/inscrever`}
                className="inline-flex items-center justify-center rounded-lg bg-sky-600 px-4 py-2 text-xs font-semibold text-white hover:bg-sky-500 dark:bg-sky-500 dark:text-slate-950"
              >
                Inscrever Equipe em Torneio
              </Link>
            ) : (
              <Link
                to="/times/novo"
                className="inline-flex items-center justify-center rounded-lg bg-sky-600 px-4 py-2 text-xs font-semibold text-white hover:bg-sky-500 dark:bg-sky-500 dark:text-slate-950"
              >
                + Adicionar Time
              </Link>
            )}
          </div>
        </div>
      ) : (
        <div className="overflow-x-auto rounded-xl border border-slate-200 dark:border-slate-800">
          <table className="w-full min-w-[820px] border-collapse text-left">
            <thead>
              <tr className="border-b border-slate-200 bg-slate-50/80 dark:border-slate-800 dark:bg-slate-950/60">
                <th className="py-3.5 pl-4 pr-3 mono-meta text-[10px] font-semibold text-slate-500 dark:text-slate-400">#</th>
                <th className="px-3 py-3.5 mono-meta text-[10px] font-semibold text-slate-500 dark:text-slate-400">Campeonato & Modalidade</th>
                <th className="px-3 py-3.5 mono-meta text-[10px] font-semibold text-slate-500 dark:text-slate-400">Equipe Inscrita</th>
                <th className="px-3 py-3.5 mono-meta text-[10px] font-semibold text-slate-500 dark:text-slate-400">Solicitado em</th>
                <th className="px-3 py-3.5 mono-meta text-[10px] font-semibold text-slate-500 dark:text-slate-400">Parecer / Observação</th>
                <th className="px-3 py-3.5 mono-meta text-[10px] font-semibold text-slate-500 dark:text-slate-400">Status</th>
                <th className="py-3.5 pl-3 pr-4 text-right mono-meta text-[10px] font-semibold text-slate-500 dark:text-slate-400">Acesso</th>
              </tr>
            </thead>

            <tbody className="divide-y divide-slate-100 dark:divide-slate-800/80 text-sm">
              {registrations.map((reg, index) => (
                <tr
                  key={reg.id}
                  tabIndex={0}
                  role="link"
                  aria-label={`Abrir detalhes da equipe ${reg.timeNome}`}
                  onClick={() => navigate(`/times/${reg.timeId}`)}
                  onKeyDown={(e) => {
                    if (e.key === "Enter" || e.key === " ") {
                      e.preventDefault();
                      navigate(`/times/${reg.timeId}`);
                    }
                  }}
                  className="group cursor-pointer transition-colors hover:bg-sky-50/60 focus:bg-sky-50/60 focus:outline-none dark:hover:bg-slate-800/60 dark:focus:bg-slate-800/60"
                >
                  {/* Índice */}
                  <td className="py-3.5 pl-4 pr-3">
                    <span className="inline-flex h-8 w-8 items-center justify-center rounded-lg border border-slate-200 bg-slate-100 font-mono text-xs font-bold text-sky-600 group-hover:border-sky-300 dark:border-slate-700 dark:bg-slate-800 dark:text-sky-400 dark:group-hover:border-sky-500/40">
                      {String(index + 1).padStart(2, "0")}
                    </span>
                  </td>

                  {/* Campeonato e Modalidade */}
                  <td className="px-3 py-3.5">
                    <p className="font-semibold text-slate-900 group-hover:text-sky-600 dark:text-white dark:group-hover:text-sky-400 transition-colors">{reg.campeonatoNome}</p>
                    <span className="mt-1 inline-block rounded bg-sky-100/80 px-1.5 py-0.5 mono-meta text-[10px] font-semibold text-sky-700 dark:bg-sky-500/15 dark:text-sky-300">
                      {MODALIDADE_LABELS[reg.campeonatoModalidade]}
                    </span>
                  </td>

                  {/* Equipe */}
                  <td className="px-3 py-3.5">
                    <span className="inline-flex items-center gap-1.5 rounded-lg border border-slate-200 bg-slate-100 px-3 py-1 text-xs font-semibold text-slate-800 dark:border-slate-700 dark:bg-slate-800/90 dark:text-slate-200">
                      <span className="mono-meta text-[10px] text-sky-600 dark:text-sky-400">{reg.timeSigla}</span>
                      <span>{reg.timeNome}</span>
                    </span>
                  </td>

                  {/* Data da Solicitação */}
                  <td className="px-3 py-3.5">
                    <span className="mono-meta text-xs font-medium text-slate-700 dark:text-slate-300 whitespace-nowrap">{formatDateTimeBR(reg.solicitadoEm)}</span>
                    {reg.avaliadoEm && <p className="mono-meta text-[10px] text-slate-400 dark:text-slate-500 mt-0.5">Avaliado: {formatDateTimeBR(reg.avaliadoEm)}</p>}
                  </td>

                  {/* Observação ou Motivo de Recusa */}
                  <td className="px-3 py-3.5 max-w-xs">
                    {reg.status === "REPROVADA" && reg.motivoRecusa ? (
                      <p className="text-xs font-medium text-red-600 dark:text-red-400 line-clamp-2">Motivo: {reg.motivoRecusa}</p>
                    ) : reg.observacao ? (
                      <p className="text-xs text-slate-600 dark:text-slate-400 line-clamp-2">"{reg.observacao}"</p>
                    ) : (
                      <span className="mono-meta text-[10px] text-slate-400 dark:text-slate-500">Sem observações</span>
                    )}
                  </td>

                  {/* Status da Inscrição */}
                  <td className="px-3 py-3.5">
                    <span className={`inline-block whitespace-nowrap rounded-md border px-2.5 py-1 mono-meta text-[10px] font-bold ${REGISTRATION_STATUS_STYLES[reg.status]}`}>
                      {STATUS_INSCRICAO_LABELS[reg.status]}
                    </span>
                  </td>

                  {/* Ação / Navegação */}
                  <td className="py-3.5 pl-3 pr-4 text-right">
                    <span className="inline-flex items-center gap-1 mono-meta text-[10px] font-semibold text-sky-600 group-hover:translate-x-0.5 transition-transform dark:text-sky-400">
                      Ver Equipe
                      <svg className="h-3.5 w-3.5" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={2}>
                        <path strokeLinecap="round" strokeLinejoin="round" d="M8.25 4.5l7.5 7.5-7.5 7.5" />
                      </svg>
                    </span>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
