import { useEffect, useState } from "react";
import { Link, /*useNavigate,*/ useParams, useSearchParams } from "react-router";
import { useAuth } from "../../application/contexts/AuthContext";
import { managerService } from "../../application/services/managerService";
import { organizerService } from "../../application/services/organizerService";
import {
  FUNCAO_STAFF_LABELS,
  MODALIDADE_LABELS,
  STATUS_INSCRICAO_LABELS,
  type Atleta,
  type InscricaoCampeonato,
  type MembroStaff,
  type StatusInscricao,
  type Time,
} from "../../domain/sports.types";
import { AthletesTable } from "../components/dashboard/AthletesTable";
import { DashboardLayout } from "../components/dashboard/DashboardLayout";
import { Button } from "../components/ui/Button";
import { Modal } from "../components/ui/Modal";

const REGISTRATION_BADGE_STYLES: Record<StatusInscricao, string> = {
  PENDENTE:
    "border-amber-200 bg-amber-50 text-amber-700 dark:border-amber-500/30 dark:bg-amber-500/10 dark:text-amber-300",
  APROVADA:
    "border-emerald-200 bg-emerald-50 text-emerald-700 dark:border-emerald-500/30 dark:bg-emerald-500/10 dark:text-emerald-400",
  REPROVADA: "border-red-200 bg-red-50 text-red-700 dark:border-red-500/30 dark:bg-red-500/10 dark:text-red-400",
};

function formatDateBR(isoDate?: string): string {
  if (!isoDate) return "2026";
  const date = new Date(isoDate);
  if (Number.isNaN(date.getTime())) return isoDate;
  return date.toLocaleDateString("pt-BR", { day: "2-digit", month: "short", year: "numeric" });
}

export function TeamDetailsPage() {
  const { id } = useParams<{ id: string }>();
  const [searchParams] = useSearchParams();
  const registrationId = searchParams.get("registrationId");
  //const navigate = useNavigate();
  const { user } = useAuth();

  const [team, setTeam] = useState<Time | null>(null);
  const [athletes, setAthletes] = useState<Atleta[]>([]);
  const [staff, setStaff] = useState<MembroStaff[]>([]);
  const [managerName, setManagerName] = useState("");
  const [registrations, setRegistrations] = useState<InscricaoCampeonato[]>([]);
  const [reviewRegistration, setReviewRegistration] = useState<InscricaoCampeonato | null>(null);

  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [feedback, setFeedback] = useState<string | null>(null);

  // Modal de Aprovação / Reprovação pelo Organizador
  const [decisionModal, setDecisionModal] = useState<"APROVADA" | "REPROVADA" | null>(null);
  const [motivoRecusa, setMotivoRecusa] = useState("");
  const [isSubmittingDecision, setIsSubmittingDecision] = useState(false);

  useEffect(() => {
    let isMounted = true;

    async function loadTeamPage() {
      if (!id) {
        setError("Identificador da equipe inválido.");
        setIsLoading(false);
        return;
      }

      try {
        const [details, regData] = await Promise.all([
          managerService.getTeamDetails(id),
          registrationId ? organizerService.getRegistrationById(registrationId) : Promise.resolve(null),
        ]);

        if (isMounted) {
          setTeam(details.team);
          setAthletes(details.athletes);
          setStaff(details.staff);
          setManagerName(details.managerName);
          setRegistrations(details.registrations);
          setReviewRegistration(regData);
        }
      } catch (err) {
        if (isMounted) {
          setError(err instanceof Error ? err.message : "Não foi possível carregar os dados do time.");
        }
      } finally {
        if (isMounted) setIsLoading(false);
      }
    }

    loadTeamPage();
    return () => {
      isMounted = false;
    };
  }, [id, registrationId]);

  const isOwnerManager = Boolean(team && user?.id === team.dirigenteId);
  const isOrganizerReviewing = Boolean(user?.perfil === "ORGANIZADOR" && reviewRegistration);

  async function handleConfirmDecision() {
    if (!reviewRegistration || !decisionModal) return;
    setIsSubmittingDecision(true);
    setError(null);

    try {
      const updated = await organizerService.reviewRegistration(reviewRegistration.id, decisionModal, motivoRecusa);
      setReviewRegistration(updated);
      setRegistrations((prev) => prev.map((r) => (r.id === updated.id ? updated : r)));
      setDecisionModal(null);
      setMotivoRecusa("");
      setFeedback(
        decisionModal === "APROVADA"
          ? `Inscrição aprovada! A equipe agora consta na lista oficial de "${updated.campeonatoNome}".`
          : "Solicitação de inscrição reprovada e notificada ao dirigente.",
      );
    } catch (err) {
      setError(err instanceof Error ? err.message : "Não foi possível processar a avaliação.");
      setDecisionModal(null);
    } finally {
      setIsSubmittingDecision(false);
    }
  }

  return (
    <DashboardLayout
      actions={
        <div className="flex flex-wrap items-center gap-2.5">
          <Link
            to="/dashboard"
            className="inline-flex items-center justify-center gap-2 rounded-lg border border-slate-300 bg-white px-4 py-2.5 text-sm font-semibold text-slate-700 transition-colors hover:bg-slate-50 dark:border-slate-700 dark:bg-slate-800 dark:text-slate-200 dark:hover:bg-slate-700"
          >
            <svg className="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={2}>
              <path strokeLinecap="round" strokeLinejoin="round" d="M10.5 19.5L3 12m0 0l7.5-7.5M3 12h18" />
            </svg>
            Voltar ao painel
          </Link>

          {isOwnerManager && team && (
            <Link
              to={`/times/${team.id}/inscrever`}
              className="inline-flex items-center justify-center gap-2 rounded-lg bg-sky-600 px-4 py-2.5 text-sm font-semibold text-white transition-colors hover:bg-sky-500 dark:bg-sky-500 dark:text-slate-950 dark:hover:bg-sky-400"
            >
              <svg className="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={2}>
                <path
                  strokeLinecap="round"
                  strokeLinejoin="round"
                  d="M16.5 18.75h-9m9 0a3 3 0 013 3h-15a3 3 0 013-3m9 0v-3.375c0-.621-.503-1.125-1.125-1.125h-.871M7.5 18.75v-3.375c0-.621.504-1.125 1.125-1.125h.872m5.007 0H9.497m5.007 0a7.454 7.454 0 01-.982-3.172M9.497 14.25a7.454 7.454 0 00.981-3.172M5.25 4.236c-.982.143-1.954.317-2.916.52A6.003 6.003 0 007.73 9.728M5.25 4.236V4.5c0 2.108.966 3.99 2.48 5.228M5.25 4.236V2.721C7.456 2.41 9.71 2.25 12 2.25c2.291 0 4.545.16 6.75.47v1.516M7.73 9.728a6.726 6.726 0 002.748 1.35m8.272-6.842V4.5c0 2.108-.966 3.99-2.48 5.228m2.48-5.492a46.32 46.32 0 012.916.52 6.003 6.003 0 01-5.395 4.972m0 0a6.726 6.726 0 01-2.749 1.35m0 0a6.772 6.772 0 01-3.044 0"
                />
              </svg>
              Inscrever em Campeonato
            </Link>
          )}
        </div>
      }
    >
      {isLoading ? (
        <div className="h-72 animate-pulse rounded-2xl border border-slate-200 bg-white dark:border-slate-800 dark:bg-slate-900" />
      ) : !team ? (
        <div className="rounded-2xl border border-red-200 bg-red-50 p-8 text-center text-sm text-red-700 dark:border-red-500/30 dark:bg-red-500/10 dark:text-red-300">
          {error ?? "Equipe não encontrada."}
        </div>
      ) : (
        <div className="space-y-6">
          {/* Banner de Análise para o Organizador (quando acessado via solicitação pendente) */}
          {isOrganizerReviewing && reviewRegistration && (
            <section className="rounded-2xl border border-sky-200 bg-sky-50/80 p-5 sm:p-6 dark:border-sky-500/30 dark:bg-sky-500/10">
              <div className="flex flex-col gap-4 lg:flex-row lg:items-center lg:justify-between">
                <div className="space-y-1">
                  <div className="flex flex-wrap items-center gap-2">
                    <span className="mono-meta text-[10px] font-bold text-sky-700 dark:text-sky-400">
                      Análise de Solicitação de Inscrição
                    </span>
                    <span
                      className={`rounded-md border px-2 py-0.5 mono-meta text-[10px] font-bold ${
                        REGISTRATION_BADGE_STYLES[reviewRegistration.status]
                      }`}
                    >
                      {STATUS_INSCRICAO_LABELS[reviewRegistration.status]}
                    </span>
                  </div>
                  <h2 className="text-base sm:text-lg font-bold text-slate-900 dark:text-white">
                    Campeonato: {reviewRegistration.campeonatoNome}
                  </h2>
                  <p className="text-xs text-slate-600 dark:text-slate-300">
                    Solicitado em {formatDateBR(reviewRegistration.solicitadoEm)} por{" "}
                    <strong>{reviewRegistration.dirigenteNome}</strong>
                    {reviewRegistration.observacao ? ` — "${reviewRegistration.observacao}"` : ""}
                  </p>
                </div>

                {reviewRegistration.status === "PENDENTE" ? (
                  <div className="flex flex-col sm:flex-row items-stretch sm:items-center gap-2.5 shrink-0">
                    <Button
                      type="button"
                      variant="secondary"
                      onClick={() => setDecisionModal("REPROVADA")}
                      className="border-red-300 text-red-700 hover:bg-red-50 dark:border-red-500/40 dark:text-red-300 dark:hover:bg-red-500/15"
                    >
                      Reprovar Inscrição
                    </Button>
                    <Button
                      type="button"
                      onClick={() => setDecisionModal("APROVADA")}
                      className="bg-emerald-600 hover:bg-emerald-500 dark:bg-emerald-500 dark:text-slate-950 dark:hover:bg-emerald-400"
                    >
                      Aprovar Equipe no Torneio
                    </Button>
                  </div>
                ) : (
                  <Link
                    to={`/campeonatos/${reviewRegistration.campeonatoId}`}
                    className="inline-flex items-center justify-center rounded-lg border border-sky-300 bg-white px-4 py-2 text-xs font-semibold text-sky-700 hover:bg-sky-50 dark:border-sky-500/30 dark:bg-slate-900 dark:text-sky-300"
                  >
                    Ver Campeonato
                  </Link>
                )}
              </div>
            </section>
          )}

          {error && (
            <div className="rounded-xl border border-red-200 bg-red-50 p-3.5 text-xs text-red-700 dark:border-red-500/30 dark:bg-red-500/10 dark:text-red-300">
              {error}
            </div>
          )}

          {feedback && (
            <div className="rounded-xl border border-emerald-200 bg-emerald-50 p-3.5 text-xs text-emerald-700 dark:border-emerald-500/30 dark:bg-emerald-500/10 dark:text-emerald-300">
              {feedback}
            </div>
          )}

          {/* Grid Principal: 8 colunas à esquerda + 4 colunas laterais à direita */}
          <div className="grid grid-cols-1 lg:grid-cols-12 gap-6 items-start">
            {/* Seção Principal (8 colunas) */}
            <div className="lg:col-span-8 space-y-6">
              {/* Cabeçalho da Equipe */}
              <section className="rounded-2xl border border-slate-200 bg-white p-6 sm:p-8 shadow-xs dark:border-slate-800 dark:bg-slate-900">
                <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
                  <div className="flex items-center gap-4 min-w-0">
                    <div className="flex h-14 w-14 shrink-0 items-center justify-center rounded-2xl bg-sky-600 font-mono text-base font-bold text-white dark:bg-sky-500 dark:text-slate-950">
                      {team.sigla.slice(0, 4)}
                    </div>
                    <div className="min-w-0">
                      <span className="inline-block rounded-full bg-sky-100 px-2.5 py-0.5 mono-meta text-[10px] font-semibold text-sky-700 dark:bg-sky-500/15 dark:text-sky-400">
                        {MODALIDADE_LABELS[team.modalidade]}
                      </span>
                      <h2 className="mt-1.5 truncate text-xl sm:text-2xl font-bold tracking-tight text-slate-900 dark:text-white">
                        {team.nome}
                      </h2>
                    </div>
                  </div>

                  <span
                    className={`self-start sm:self-center rounded-md border px-2.5 py-1 mono-meta text-[10px] font-bold ${
                      team.ativo
                        ? "border-emerald-200 bg-emerald-50 text-emerald-700 dark:border-emerald-500/30 dark:bg-emerald-500/10 dark:text-emerald-400"
                        : "border-slate-200 bg-slate-100 text-slate-600 dark:border-slate-700 dark:bg-slate-800 dark:text-slate-400"
                    }`}
                  >
                    {team.ativo ? "Equipe Ativa" : "Inativa"}
                  </span>
                </div>

                {/* Atalhos rápidos do dirigente dono */}
                {isOwnerManager && (
                  <div className="mt-6 flex flex-wrap items-center gap-2.5 border-t border-slate-100 pt-5 dark:border-slate-800">
                    <Link
                      to={`/atletas/novo?teamId=${encodeURIComponent(team.id)}`}
                      className="inline-flex items-center gap-1.5 rounded-lg border border-slate-300 bg-white px-3.5 py-2 text-xs font-semibold text-slate-700 transition-colors hover:bg-slate-50 dark:border-slate-700 dark:bg-slate-800 dark:text-slate-200 dark:hover:bg-slate-700"
                    >
                      + Adicionar Atleta ao Elenco
                    </Link>
                    <Link
                      to={`/staff/novo?teamId=${encodeURIComponent(team.id)}`}
                      className="inline-flex items-center gap-1.5 rounded-lg border border-slate-300 bg-white px-3.5 py-2 text-xs font-semibold text-slate-700 transition-colors hover:bg-slate-50 dark:border-slate-700 dark:bg-slate-800 dark:text-slate-200 dark:hover:bg-slate-700"
                    >
                      + Adicionar Membro da Staff
                    </Link>
                  </div>
                )}
              </section>

              {/* Elenco em Tabela Detalhada (mesmo componente da seção principal do dashboard) */}
              <section className="rounded-2xl border border-slate-200 bg-white p-6 sm:p-8 shadow-xs dark:border-slate-800 dark:bg-slate-900">
                <AthletesTable
                  athletes={athletes}
                  teams={[team]}
                  showCreateButton={isOwnerManager}
                  createLink={`/atletas/novo?teamId=${encodeURIComponent(team.id)}`}
                />
              </section>

              {/* Histórico de Participações / Solicitações em Campeonatos */}
              <section className="rounded-2xl border border-slate-200 bg-white p-6 sm:p-8 shadow-xs dark:border-slate-800 dark:bg-slate-900 space-y-4">
                <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-2">
                  <div>
                    <span className="mono-meta text-[10px] font-semibold text-sky-600 dark:text-sky-400">
                      Competições
                    </span>
                    <h3 className="text-lg font-bold tracking-tight text-slate-900 dark:text-white">
                      Inscrições em Campeonatos
                    </h3>
                  </div>
                  {isOwnerManager && (
                    <Link
                      to={`/times/${team.id}/inscrever`}
                      className="mono-meta text-[11px] font-semibold text-sky-600 hover:text-sky-500 dark:text-sky-400"
                    >
                      + Nova Inscrição →
                    </Link>
                  )}
                </div>

                {registrations.length === 0 ? (
                  <div className="rounded-xl border border-dashed border-slate-300 bg-slate-50/50 p-6 text-center dark:border-slate-800 dark:bg-slate-950/40">
                    <p className="text-xs text-slate-500 dark:text-slate-400">
                      Esta equipe ainda não possui inscrições registradas em campeonatos.
                    </p>
                  </div>
                ) : (
                  <ul className="space-y-2.5">
                    {registrations.map((reg) => (
                      <li
                        key={reg.id}
                        className="flex flex-col sm:flex-row sm:items-center justify-between gap-3 rounded-xl border border-slate-200 bg-slate-50/60 p-4 dark:border-slate-800 dark:bg-slate-950/40"
                      >
                        <div className="min-w-0">
                          <p className="truncate text-sm font-semibold text-slate-900 dark:text-white">
                            {reg.campeonatoNome}
                          </p>
                          <p className="mono-meta text-[10px] text-slate-500 dark:text-slate-400 mt-0.5">
                            Solicitado em {formatDateBR(reg.solicitadoEm)}
                          </p>
                          {reg.motivoRecusa && (
                            <p className="mt-1 text-xs text-red-600 dark:text-red-400">Motivo: {reg.motivoRecusa}</p>
                          )}
                        </div>
                        <span
                          className={`self-start sm:self-center shrink-0 rounded-md border px-2.5 py-1 mono-meta text-[10px] font-bold ${
                            REGISTRATION_BADGE_STYLES[reg.status]
                          }`}
                        >
                          {STATUS_INSCRICAO_LABELS[reg.status]}
                        </span>
                      </li>
                    ))}
                  </ul>
                )}
              </section>
            </div>

            {/* Bloco Lateral à Direita: Dados Gerais do Time (4 colunas) */}
            <aside className="lg:col-span-4 space-y-6">
              <div className="rounded-2xl border border-slate-200 bg-white p-6 shadow-xs dark:border-slate-800 dark:bg-slate-900 space-y-4">
                <div>
                  <span className="mono-meta text-[10px] font-semibold text-sky-600 dark:text-sky-400">
                    Dados Gerais
                  </span>
                  <h3 className="text-base font-bold text-slate-900 dark:text-white">Ficha da Equipe</h3>
                </div>

                <dl className="space-y-3 border-t border-slate-100 pt-4 text-xs dark:border-slate-800">
                  <div className="flex items-center justify-between gap-2">
                    <dt className="text-slate-500 dark:text-slate-400">Sigla oficial:</dt>
                    <dd className="mono-meta font-bold text-slate-800 dark:text-slate-200">{team.sigla}</dd>
                  </div>
                  <div className="flex items-center justify-between gap-2">
                    <dt className="text-slate-500 dark:text-slate-400">Modalidade:</dt>
                    <dd className="font-semibold text-slate-800 dark:text-slate-200">
                      {MODALIDADE_LABELS[team.modalidade]}
                    </dd>
                  </div>
                  <div className="flex items-center justify-between gap-2">
                    <dt className="text-slate-500 dark:text-slate-400">Dirigente:</dt>
                    <dd className="truncate font-medium text-slate-800 dark:text-slate-200">{managerName}</dd>
                  </div>
                  <div className="flex items-center justify-between gap-2">
                    <dt className="text-slate-500 dark:text-slate-400">Atletas no elenco:</dt>
                    <dd className="mono-meta font-semibold text-sky-600 dark:text-sky-400">
                      {athletes.length} ({athletes.filter((a) => a.ativo).length} ativos)
                    </dd>
                  </div>
                  <div className="flex items-center justify-between gap-2">
                    <dt className="text-slate-500 dark:text-slate-400">Comissão técnica:</dt>
                    <dd className="mono-meta font-semibold text-slate-800 dark:text-slate-200">
                      {staff.length} {staff.length === 1 ? "membro" : "membros"}
                    </dd>
                  </div>
                  <div className="flex items-center justify-between gap-2">
                    <dt className="text-slate-500 dark:text-slate-400">Criada em:</dt>
                    <dd className="mono-meta font-medium text-slate-700 dark:text-slate-300">
                      {formatDateBR(team.createdAt)}
                    </dd>
                  </div>
                </dl>
              </div>

              {/* Resumo da Comissão Técnica na lateral */}
              <div className="rounded-2xl border border-slate-200 bg-white p-6 shadow-xs dark:border-slate-800 dark:bg-slate-900 space-y-4">
                <div>
                  <span className="mono-meta text-[10px] font-semibold text-sky-600 dark:text-sky-400">
                    Banco de Reservas
                  </span>
                  <h3 className="text-base font-bold text-slate-900 dark:text-white">Comissão & Staff</h3>
                </div>

                {staff.length === 0 ? (
                  <p className="border-t border-slate-100 pt-3 text-xs text-slate-500 dark:border-slate-800 dark:text-slate-400">
                    Nenhum membro da staff vinculado a esta equipe.
                  </p>
                ) : (
                  <ul className="divide-y divide-slate-100 border-t border-slate-100 dark:divide-slate-800 dark:border-slate-800">
                    {staff.map((member) => (
                      <li key={member.id} className="py-2.5 flex items-center justify-between gap-2">
                        <div className="min-w-0">
                          <p className="truncate text-xs font-semibold text-slate-900 dark:text-white">{member.nome}</p>
                          <p className="mono-meta text-[10px] text-slate-500 dark:text-slate-400">
                            {FUNCAO_STAFF_LABELS[member.funcao]}
                          </p>
                        </div>
                        <span className="rounded bg-emerald-50 px-2 py-0.5 mono-meta text-[9px] font-bold text-emerald-700 dark:bg-emerald-500/10 dark:text-emerald-400">
                          {member.ativo ? "Ativo" : "Inativo"}
                        </span>
                      </li>
                    ))}
                  </ul>
                )}
              </div>
            </aside>
          </div>
        </div>
      )}

      {/* Modal de Confirmação de Aprovação ou Reprovação pelo Organizador */}
      <Modal
        isOpen={Boolean(decisionModal)}
        onClose={() => !isSubmittingDecision && setDecisionModal(null)}
        tag={decisionModal === "APROVADA" ? "Homologação de Vaga" : "Recusa de Solicitação"}
        title={decisionModal === "APROVADA" ? "Aprovar inscrição da equipe?" : "Reprovar inscrição da equipe?"}
        description={
          decisionModal === "APROVADA"
            ? `Ao confirmar, "${team?.nome ?? ""}" ocupará 1 vaga oficial no campeonato "${reviewRegistration?.campeonatoNome ?? ""}".`
            : `A solicitação de "${team?.nome ?? ""}" será marcada como reprovada e nenhuma vaga será consumida.`
        }
        footer={
          <>
            <Button
              type="button"
              variant="secondary"
              disabled={isSubmittingDecision}
              onClick={() => setDecisionModal(null)}
            >
              Cancelar
            </Button>
            <Button
              type="button"
              isLoading={isSubmittingDecision}
              onClick={handleConfirmDecision}
              className={
                decisionModal === "APROVADA"
                  ? "bg-emerald-600 hover:bg-emerald-500 dark:bg-emerald-500 dark:text-slate-950 dark:hover:bg-emerald-400"
                  : "bg-red-600 hover:bg-red-500 dark:bg-red-600 dark:text-white dark:hover:bg-red-500"
              }
            >
              {decisionModal === "APROVADA" ? "Confirmar Aprovação" : "Confirmar Reprovação"}
            </Button>
          </>
        }
      >
        {decisionModal === "REPROVADA" && (
          <div className="flex flex-col gap-1.5">
            <label htmlFor="motivo-recusa" className="text-xs font-medium text-slate-700 dark:text-slate-300">
              Motivo ou observação para o dirigente (opcional)
            </label>
            <textarea
              id="motivo-recusa"
              rows={3}
              maxLength={300}
              placeholder="Ex: Elenco abaixo do número mínimo exigido pelo regulamento..."
              value={motivoRecusa}
              onChange={(e) => setMotivoRecusa(e.target.value)}
              className="w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-xs text-slate-900 placeholder-slate-400 focus:border-sky-500 focus:outline-hidden dark:border-slate-700 dark:bg-slate-950 dark:text-slate-100"
            />
          </div>
        )}
      </Modal>
    </DashboardLayout>
  );
}
