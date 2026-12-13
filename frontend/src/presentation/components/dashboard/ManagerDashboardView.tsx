// frontend/src/presentation/components/dashboard/ManagerDashboardView.tsx
import { useEffect, useMemo, useState } from "react";
import { Link } from "react-router";
import { useAuth } from "../../../application/contexts/AuthContext";
import { managerService } from "../../../application/services/managerService";
import { FASE_PARTIDA_LABELS, MODALIDADE_LABELS, type Atleta, type InscricaoCampeonato, type MembroStaff, type Partida, type Time } from "../../../domain/sports.types";
import { Button } from "../ui/Button";
import { Modal } from "../ui/Modal";
import { AthletesTable } from "./AthletesTable";
import { DashboardLayout } from "./DashboardLayout";
import { ManagerRegistrationsTable } from "./ManagerRegistrationsTable";
import { StaffTable } from "./StaffTable";
import { StatCard } from "./StatCard";
import { TeamCard } from "./TeamCard";

type ManagerTab = "EQUIPES" | "ATLETAS" | "STAFF" | "TORNEIOS" | "AGENDA";

const MANAGER_TABS: { id: ManagerTab; label: string }[] = [
  { id: "EQUIPES", label: "Minhas Equipes" },
  { id: "ATLETAS", label: "Elenco de Atletas" },
  { id: "STAFF", label: "Comissão & Staff" },
  { id: "TORNEIOS", label: "Torneios & Inscrições" },
  { id: "AGENDA", label: "Agenda de Jogos" },
];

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

function formatShortStatDate(iso?: string): string {
  if (!iso) return "—";
  const d = new Date(iso);
  if (Number.isNaN(d.getTime())) return "—";
  return d.toLocaleDateString("pt-BR", { day: "2-digit", month: "short" }).replace(".", "").toUpperCase();
}

function formatShortStatTime(iso?: string): string {
  if (!iso) return "Horário a definir";
  const d = new Date(iso);
  if (Number.isNaN(d.getTime())) return "Horário a definir";
  return d.toLocaleTimeString("pt-BR", { hour: "2-digit", minute: "2-digit" });
}

export function ManagerDashboardView() {
  const { user } = useAuth();

  const [teams, setTeams] = useState<Time[]>([]);
  const [athletes, setAthletes] = useState<Atleta[]>([]);
  const [staffMembers, setStaffMembers] = useState<MembroStaff[]>([]);
  const [registrations, setRegistrations] = useState<InscricaoCampeonato[]>([]);
  const [matches, setMatches] = useState<Partida[]>([]);
  const [selectedTeamFilter, setSelectedTeamFilter] = useState<string>("TODOS");
  const [activeTab, setActiveTab] = useState<ManagerTab>("EQUIPES");
  const [isLoadingData, setIsLoadingData] = useState(true);
  const [teamToDelete, setTeamToDelete] = useState<Time | null>(null);
  const [isDeletingTeam, setIsDeletingTeam] = useState(false);

  async function handleConfirmDeleteTeam() {
    if (!teamToDelete) return;
    setIsDeletingTeam(true);
    try {
      await managerService.deleteTeam(teamToDelete.id);
      setTeams((prev) => prev.filter((t) => t.id !== teamToDelete.id));
      setAthletes((prev) => prev.filter((a) => a.timeId !== teamToDelete.id));
      setStaffMembers((prev) => prev.filter((s) => s.timeId !== teamToDelete.id));
      setRegistrations((prev) => prev.filter((r) => r.timeId !== teamToDelete.id));
      setMatches((prev) => prev.filter((m) => m.timeCasaId !== teamToDelete.id && m.timeVisitanteId !== teamToDelete.id));
      setTeamToDelete(null);
    } finally {
      setIsDeletingTeam(false);
    }
  }

  useEffect(() => {
    let isMounted = true;

    async function loadManagerOverview() {
      try {
        const [teamsData, athletesData, staffData, registrationsData, matchesData] = await Promise.all([
          managerService.listMyTeams(),
          managerService.listMyAthletes(),
          managerService.listMyStaff(),
          managerService.listMyRegistrations(),
          managerService.listMyMatches().catch(() => []),
        ]);
        if (isMounted) {
          setTeams(teamsData);
          setAthletes(athletesData);
          setStaffMembers(staffData);
          setRegistrations(registrationsData);
          setMatches(matchesData);
        }
      } catch {
        // Falha silenciosa na carga inicial para manter o painel acessível
      } finally {
        if (isMounted) setIsLoadingData(false);
      }
    }

    loadManagerOverview();
    return () => {
      isMounted = false;
    };
  }, []);

  const activeTeamsCount = teams.filter((t) => t.ativo).length;
  const activeAthletesCount = athletes.filter((a) => a.ativo).length;
  const distinctModalitiesCount = new Set(teams.map((t) => t.modalidade)).size;

  const sortedMatches = useMemo(() => {
    return [...matches].sort((a, b) => {
      if (!a.dataHora) return 1;
      if (!b.dataHora) return -1;
      return new Date(a.dataHora).getTime() - new Date(b.dataHora).getTime();
    });
  }, [matches]);

  const filteredMatches = useMemo(() => {
    if (selectedTeamFilter === "TODOS") return sortedMatches;
    return sortedMatches.filter((m) => m.timeCasaId === selectedTeamFilter || m.timeVisitanteId === selectedTeamFilter);
  }, [sortedMatches, selectedTeamFilter]);

  const nextMatch = useMemo(() => sortedMatches.find((m) => m.status === "AGENDADA" || m.status === "EM_ANDAMENTO"), [sortedMatches]);

  const headerActions = (
    <>
      <Link
        to="/times/novo"
        className="inline-flex items-center justify-center gap-2 rounded-lg border border-slate-300 bg-white px-4 py-2.5 text-sm font-semibold text-slate-700 transition-colors hover:bg-slate-50 dark:border-slate-700 dark:bg-slate-800 dark:text-slate-200 dark:hover:bg-slate-700"
      >
        <svg className="h-4 w-4 text-sky-600 dark:text-sky-400" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={2}>
          <path
            strokeLinecap="round"
            strokeLinejoin="round"
            d="M9 12.75L11.25 15 15 9.75m-3-7.036A11.959 11.959 0 013.598 6 11.99 11.99 0 003 9.749c0 5.592 3.824 10.29 9 11.623 5.176-1.332 9-6.03 9-11.622 0-1.31-.21-2.571-.598-3.751h-.152c-3.196 0-6.1-1.248-8.25-3.285z"
          />
        </svg>
        Adicionar Time
      </Link>

      <Link
        to="/staff/novo"
        className="inline-flex items-center justify-center gap-2 rounded-lg border border-slate-300 bg-white px-4 py-2.5 text-sm font-semibold text-slate-700 transition-colors hover:bg-slate-50 dark:border-slate-700 dark:bg-slate-800 dark:text-slate-200 dark:hover:bg-slate-700"
      >
        <svg className="h-4 w-4 text-sky-600 dark:text-sky-400" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={2}>
          <path
            strokeLinecap="round"
            strokeLinejoin="round"
            d="M9 12h3.75M9 15h3.75M9 18h3.75m3 .75H18a2.25 2.25 0 002.25-2.25V6.108c0-1.135-.845-2.098-1.976-2.192a48.424 48.424 0 00-1.123-.08m-5.801 0c-.065.21-.1.433-.1.664 0 .414.336.75.75.75h4.5a.75.75 0 00.75-.75 2.25 2.25 0 00-.1-.664m-5.8 0A2.251 2.251 0 0113.5 2.25H15c1.012 0 1.867.668 2.15 1.586m-5.8 0c-.376.023-.75.05-1.124.08C9.095 4.01 8.25 4.973 8.25 6.108V8.25m0 0H4.875c-.621 0-1.125.504-1.125 1.125v11.25c0 .621.504 1.125 1.125 1.125h9.75c.621 0 1.125-.504 1.125-1.125V9.375c0-.621-.504-1.125-1.125-1.125H8.25z"
          />
        </svg>
        Adicionar Staff
      </Link>

      <Link
        to="/atletas/novo"
        className="inline-flex items-center justify-center gap-2 rounded-lg bg-sky-600 px-4 py-2.5 text-sm font-semibold text-white transition-colors hover:bg-sky-500 dark:bg-sky-500 dark:text-slate-950 dark:hover:bg-sky-400"
      >
        <svg className="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={2}>
          <path
            strokeLinecap="round"
            strokeLinejoin="round"
            d="M19 7.5v3m0 0v3m0-3h3m-3 0h-3m-2.25-4.125a3.375 3.375 0 11-6.75 0 3.375 3.375 0 016.75 0zM4 19.235v-.11a6.375 6.375 0 0112.75 0v.109A12.318 12.318 0 0110.374 21c-2.331 0-4.512-.645-6.374-1.766z"
          />
        </svg>
        Adicionar Atleta
      </Link>
    </>
  );

  return (
    <DashboardLayout actions={headerActions}>
      {/* Grid de Cards com Indicadores Relevantes para o Dirigente */}
      <section aria-label="Indicadores do dirigente" className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
        <StatCard
          label="Equipes Cadastradas"
          value={isLoadingData ? "—" : teams.length}
          meta={`${activeTeamsCount} ativas`}
          accent="sky"
          icon={
            <svg className="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={2}>
              <path
                strokeLinecap="round"
                strokeLinejoin="round"
                d="M9 12.75L11.25 15 15 9.75m-3-7.036A11.959 11.959 0 013.598 6 11.99 11.99 0 003 9.749c0 5.592 3.824 10.29 9 11.623 5.176-1.332 9-6.03 9-11.622 0-1.31-.21-2.571-.598-3.751h-.152c-3.196 0-6.1-1.248-8.25-3.285z"
              />
            </svg>
          }
        />

        <StatCard
          label="Atletas no Elenco"
          value={isLoadingData ? "—" : athletes.length}
          meta={`${activeAthletesCount} aptos`}
          accent="emerald"
          icon={
            <svg className="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={2}>
              <path
                strokeLinecap="round"
                strokeLinejoin="round"
                d="M15 19.128a9.38 9.38 0 002.625.372 9.337 9.337 0 004.121-.952 4.125 4.125 0 00-7.533-2.493M15 19.128v-.003c0-1.113-.285-2.16-.786-3.07M15 19.128v.106A12.318 12.318 0 018.624 21c-2.331 0-4.512-.645-6.374-1.766l-.001-.109a6.375 6.375 0 0111.964-3.07M12 6.375a3.375 3.375 0 11-6.75 0 3.375 3.375 0 016.75 0zm8.25 2.25a2.625 2.625 0 11-5.25 0 2.625 2.625 0 015.25 0z"
              />
            </svg>
          }
        />

        <StatCard
          label="Modalidades"
          value={isLoadingData ? "—" : distinctModalitiesCount}
          meta="Categorias"
          accent="amber"
          icon={
            <svg className="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={2}>
              <path
                strokeLinecap="round"
                strokeLinejoin="round"
                d="M16.5 18.75h-9m9 0a3 3 0 013 3h-15a3 3 0 013-3m9 0v-3.375c0-.621-.503-1.125-1.125-1.125h-.871M7.5 18.75v-3.375c0-.621.504-1.125 1.125-1.125h.872m5.007 0H9.497m5.007 0a7.454 7.454 0 01-.982-3.172M9.497 14.25a7.454 7.454 0 00.981-3.172M5.25 4.236c-.982.143-1.954.317-2.916.52A6.003 6.003 0 007.73 9.728M5.25 4.236V4.5c0 2.108.966 3.99 2.48 5.228M5.25 4.236V2.721C7.456 2.41 9.71 2.25 12 2.25c2.291 0 4.545.16 6.75.47v1.516M7.73 9.728a6.726 6.726 0 002.748 1.35m8.272-6.842V4.5c0 2.108-.966 3.99-2.48 5.228m2.48-5.492a46.32 46.32 0 012.916.52 6.003 6.003 0 01-5.395 4.972m0 0a6.726 6.726 0 01-2.749 1.35m0 0a6.772 6.772 0 01-3.044 0"
              />
            </svg>
          }
        />

        <StatCard
          label="Próximo Compromisso"
          value={isLoadingData ? "—" : nextMatch ? formatShortStatDate(nextMatch.dataHora) : "—"}
          meta={nextMatch ? `${nextMatch.timeCasaSigla} × ${nextMatch.timeVisitanteSigla} • ${formatShortStatTime(nextMatch.dataHora)}` : "Sem jogos agendados"}
          accent="slate"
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
      </section>

      {/* Seção Inferior com Visualização em Abas */}
      <section className="rounded-2xl border border-slate-200 bg-white shadow-xs dark:border-slate-800 dark:bg-slate-900 overflow-hidden">
        <div
          role="tablist"
          aria-label="Seções de gerenciamento"
          className="flex flex-col sm:flex-row border-b border-slate-200 dark:border-slate-800 bg-slate-50/60 dark:bg-slate-950/40"
        >
          {MANAGER_TABS.map((tab) => {
            const isActive = activeTab === tab.id;
            const count =
              tab.id === "EQUIPES"
                ? teams.length
                : tab.id === "ATLETAS"
                  ? athletes.length
                  : tab.id === "STAFF"
                    ? staffMembers.length
                    : tab.id === "TORNEIOS"
                      ? registrations.length
                      : matches.length;

            return (
              <button
                key={tab.id}
                role="tab"
                type="button"
                aria-selected={isActive}
                onClick={() => setActiveTab(tab.id)}
                className={`flex items-center justify-between sm:justify-center gap-2 px-5 py-3.5 text-sm font-semibold transition-colors border-b-2 ${
                  isActive
                    ? "border-sky-600 bg-white text-sky-600 dark:border-sky-400 dark:bg-slate-900 dark:text-sky-400"
                    : "border-transparent text-slate-600 hover:text-slate-900 hover:bg-white/60 dark:text-slate-400 dark:hover:text-slate-200 dark:hover:bg-slate-900/40"
                }`}
              >
                <span>{tab.label}</span>
                <span className="rounded-full bg-slate-200/80 px-2 py-0.5 mono-meta text-[10px] font-bold text-slate-700 dark:bg-slate-800 dark:text-slate-300">{count}</span>
              </button>
            );
          })}
        </div>

        <div role="tabpanel" className="p-5 sm:p-6">
          {activeTab === "EQUIPES" && (
            <>
              {isLoadingData ? (
                <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
                  {[1, 2, 3].map((n) => (
                    <div key={n} className="h-56 animate-pulse rounded-2xl border border-slate-200 bg-slate-100/70 dark:border-slate-800 dark:bg-slate-800/40" />
                  ))}
                </div>
              ) : teams.length === 0 ? (
                <div className="rounded-xl border border-dashed border-slate-300 bg-slate-50/50 p-10 text-center dark:border-slate-700 dark:bg-slate-950/30 space-y-3">
                  <span className="mono-meta text-[11px] font-semibold text-sky-600 dark:text-sky-400">Nenhuma equipe cadastrada</span>
                  <h2 className="text-lg font-bold text-slate-900 dark:text-white">Comece criando sua primeira equipe</h2>
                  <p className="mx-auto max-w-md text-xs text-slate-500 dark:text-slate-400">
                    Cadastre uma equipe para gerenciar seu elenco e inscrevê-la nos campeonatos universitários e amadores.
                  </p>
                  <div className="pt-2">
                    <Link
                      to="/times/novo"
                      className="inline-flex items-center justify-center rounded-lg bg-sky-600 px-4 py-2 text-xs font-semibold text-white hover:bg-sky-500 dark:bg-sky-500 dark:text-slate-950"
                    >
                      + Adicionar Time
                    </Link>
                  </div>
                </div>
              ) : (
                <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-5">
                  {teams.map((team) => (
                    <TeamCard
                      key={team.id}
                      team={team}
                      athletesCount={athletes.filter((a) => a.timeId === team.id).length}
                      staffCount={staffMembers.filter((s) => s.timeId === team.id).length}
                      managerName={user?.nome ?? "Dirigente"}
                      onDeleteRequest={setTeamToDelete}
                    />
                  ))}
                </div>
              )}
            </>
          )}

          {activeTab === "ATLETAS" && <AthletesTable athletes={athletes} teams={teams} />}

          {activeTab === "STAFF" && <StaffTable staffMembers={staffMembers} teams={teams} />}

          {activeTab === "TORNEIOS" && (
            <>
              {isLoadingData ? (
                <div className="h-56 animate-pulse rounded-xl border border-slate-200 bg-slate-100/70 dark:border-slate-800 dark:bg-slate-800/40" />
              ) : (
                <ManagerRegistrationsTable registrations={registrations} teams={teams} />
              )}
            </>
          )}

          {activeTab === "AGENDA" && (
            <div className="space-y-4">
              {teams.length > 1 && (
                <div className="flex flex-wrap items-center gap-2">
                  <button
                    type="button"
                    onClick={() => setSelectedTeamFilter("TODOS")}
                    className={`rounded-lg px-3 py-1.5 text-xs font-semibold transition-colors ${
                      selectedTeamFilter === "TODOS"
                        ? "bg-sky-600 text-white dark:bg-sky-500 dark:text-slate-950"
                        : "border border-slate-200 bg-slate-50 text-slate-600 hover:bg-slate-100 dark:border-slate-800 dark:bg-slate-950/40 dark:text-slate-300"
                    }`}
                  >
                    Todas as Equipes ({sortedMatches.length})
                  </button>
                  {teams.map((team) => (
                    <button
                      key={team.id}
                      type="button"
                      onClick={() => setSelectedTeamFilter(team.id)}
                      className={`rounded-lg px-3 py-1.5 text-xs font-semibold transition-colors ${
                        selectedTeamFilter === team.id
                          ? "bg-sky-600 text-white dark:bg-sky-500 dark:text-slate-950"
                          : "border border-slate-200 bg-slate-50 text-slate-600 hover:bg-slate-100 dark:border-slate-800 dark:bg-slate-950/40 dark:text-slate-300"
                      }`}
                    >
                      {team.sigla}
                    </button>
                  ))}
                </div>
              )}

              {isLoadingData ? (
                <div className="h-40 animate-pulse rounded-xl bg-slate-100 dark:bg-slate-800" />
              ) : filteredMatches.length === 0 ? (
                <div className="rounded-xl border border-dashed border-slate-300 bg-slate-50/50 p-8 text-center dark:border-slate-800 dark:bg-slate-950/40">
                  <h2 className="text-base font-bold text-slate-900 dark:text-white">Nenhuma partida agendada</h2>
                  <p className="mx-auto mt-1 max-w-md text-xs text-slate-500 dark:text-slate-400">
                    Quando suas equipes forem inscritas e as tabelas dos campeonatos forem geradas, os confrontos e súmulas aparecerão aqui.
                  </p>
                </div>
              ) : (
                <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                  {filteredMatches.map((match) => {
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
                            {isFinished ? "Encerrada" : match.status === "EM_ANDAMENTO" ? "Em andamento" : "Agendada"}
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
                            className="inline-flex items-center justify-center rounded-lg border border-slate-300 bg-white px-3.5 py-2 text-xs font-semibold text-slate-700 transition-colors hover:bg-slate-100 dark:border-slate-700 dark:bg-slate-900 dark:text-slate-200 dark:hover:bg-slate-800"
                          >
                            {isFinished ? "Ver Súmula" : "Detalhes & Súmula"}
                          </Link>
                        </div>
                      </article>
                    );
                  })}
                </div>
              )}
            </div>
          )}
        </div>
      </section>

      {/* Modal Reutilizável de Confirmação de Exclusão */}
      <Modal
        isOpen={Boolean(teamToDelete)}
        onClose={() => !isDeletingTeam && setTeamToDelete(null)}
        tag="Ação Irreversível"
        title="Excluir equipe"
        description={`Tem certeza que deseja excluir "${teamToDelete?.nome ?? ""}" (${teamToDelete?.sigla ?? ""})? Todos os atletas vinculados a esta equipe também serão removidos.`}
        footer={
          <>
            <Button type="button" variant="secondary" disabled={isDeletingTeam} onClick={() => setTeamToDelete(null)}>
              Cancelar
            </Button>
            <Button
              type="button"
              isLoading={isDeletingTeam}
              onClick={handleConfirmDeleteTeam}
              className="bg-red-600 hover:bg-red-500 dark:bg-red-600 dark:text-white dark:hover:bg-red-500"
            >
              Confirmar exclusão
            </Button>
          </>
        }
      />
    </DashboardLayout>
  );
}
