import { useEffect, useState } from "react";
import { Link } from "react-router";
import { organizerService } from "../../../application/services/organizerService";
import { MODALIDADE_LABELS, type Campeonato, type InscricaoCampeonato } from "../../../domain/sports.types";
import { ChampionshipsTable } from "./ChampionshipsTable";
import { DashboardLayout } from "./DashboardLayout";
import { StatCard } from "./StatCard";

type OrganizerTab = "CAMPEONATOS" | "SOLICITACOES" | "AGENDA" | "SUMULAS";

const ORGANIZER_TABS: { id: OrganizerTab; label: string; badge?: string }[] = [
  { id: "CAMPEONATOS", label: "Campeonatos" },
  { id: "SOLICITACOES", label: "Solicitações Pendentes" },
  { id: "AGENDA", label: "Agenda de Jogos", badge: "Em breve" },
  { id: "SUMULAS", label: "Súmulas de Partidas", badge: "Em breve" },
];

export function OrganizerDashboardView() {
  const [championships, setChampionships] = useState<Campeonato[]>([]);
  const [registrations, setRegistrations] = useState<InscricaoCampeonato[]>([]);
  const [organizerTab, setOrganizerTab] = useState<OrganizerTab>("CAMPEONATOS");
  const [isLoadingData, setIsLoadingData] = useState(true);

  useEffect(() => {
    let isMounted = true;

    async function loadOrganizerOverview() {
      try {
        const [champsData, regsData] = await Promise.all([
          organizerService.listMyChampionships(),
          organizerService.listPendingRegistrations(),
        ]);
        if (isMounted) {
          setChampionships(champsData);
          setRegistrations(regsData);
        }
      } catch {
        // Falha silenciosa na carga inicial
      } finally {
        if (isMounted) setIsLoadingData(false);
      }
    }

    loadOrganizerOverview();
    return () => {
      isMounted = false;
    };
  }, []);

  const openChampionshipsCount = championships.filter(
    (c) => c.status === "INSCRICOES_ABERTAS" || c.status === "EM_ANDAMENTO",
  ).length;
  const totalOccupiedSlots = championships.reduce((acc, c) => acc + c.vagasOcupadas, 0);
  const totalMaxSlots = championships.reduce((acc, c) => acc + c.maxTimes, 0);
  const totalVenuesCount = championships.reduce((acc, c) => acc + c.locais.length, 0);
  const pendingRegistrations = registrations.filter((r) => r.status === "PENDENTE");

  const headerActions = (
    <>
      {championships[0] && (
        <Link
          to={`/campeonatos/${championships[0].id}`}
          className="inline-flex items-center justify-center gap-2 rounded-lg border border-slate-300 bg-white px-4 py-2.5 text-sm font-semibold text-slate-700 transition-colors hover:bg-slate-50 dark:border-slate-700 dark:bg-slate-800 dark:text-slate-200 dark:hover:bg-slate-700"
        >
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
              d="M2.036 12.322a1.012 1.012 0 010-.639C3.423 7.51 7.36 4.5 12 4.5c4.638 0 8.573 3.007 9.963 7.178.07.207.07.431 0 .639C20.577 16.49 16.64 19.5 12 19.5c-4.638 0-8.573-3.007-9.963-7.178z"
            />
            <path strokeLinecap="round" strokeLinejoin="round" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
          </svg>
          Ver Último Torneio
        </Link>
      )}
      <Link
        to="/campeonatos/novo"
        className="inline-flex items-center justify-center gap-2 rounded-lg bg-sky-600 px-4 py-2.5 text-sm font-semibold text-white transition-colors hover:bg-sky-500 dark:bg-sky-500 dark:text-slate-950 dark:hover:bg-sky-400"
      >
        <svg className="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={2}>
          <path strokeLinecap="round" strokeLinejoin="round" d="M12 4.5v15m7.5-7.5h-15" />
        </svg>
        Novo Campeonato
      </Link>
    </>
  );

  return (
    <DashboardLayout actions={headerActions}>
      {/* Grid de Cards com Indicadores Relevantes para o Organizador */}
      <section aria-label="Indicadores do organizador" className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
        <StatCard
          label="Campeonatos Criados"
          value={isLoadingData ? "—" : championships.length}
          meta={`${openChampionshipsCount} ativos`}
          accent="sky"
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
          label="Vagas Ocupadas"
          value={isLoadingData ? "—" : `${totalOccupiedSlots}/${totalMaxSlots}`}
          meta="Equipes inscritas"
          accent="emerald"
          icon={
            <svg className="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={2}>
              <path
                strokeLinecap="round"
                strokeLinejoin="round"
                d="M18 18.72a9.094 9.094 0 003.741-.479 3 3 0 00-4.682-2.72m.94 3.198l.001.031c0 .225-.012.447-.037.666A11.944 11.944 0 0112 21c-2.17 0-4.207-.576-5.963-1.584A6.062 6.062 0 016 18.719m12 0a5.971 5.971 0 00-.941-3.197m0 0A5.995 5.995 0 0012 12.75a5.995 5.995 0 00-5.058 2.772m0 0a3 3 0 00-4.681 2.72 8.986 8.986 0 003.74.477m.94-3.197a5.971 5.971 0 00-.94 3.197M15 6.75a3 3 0 11-6 0 3 3 0 016 0zm6 3a2.25 2.25 0 11-4.5 0 2.25 2.25 0 014.5 0zm-13.5 0a2.25 2.25 0 11-4.5 0 2.25 2.25 0 014.5 0z"
              />
            </svg>
          }
        />

        <StatCard
          label="Locais Cadastrados"
          value={isLoadingData ? "—" : totalVenuesCount}
          meta="Quadras & Campos"
          accent="amber"
          icon={
            <svg className="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={2}>
              <path strokeLinecap="round" strokeLinejoin="round" d="M15 10.5a3 3 0 11-6 0 3 3 0 016 0z" />
              <path
                strokeLinecap="round"
                strokeLinejoin="round"
                d="M19.5 10.5c0 7.142-7.5 11.25-7.5 11.25S4.5 17.642 4.5 10.5a7.5 7.5 0 1115 0z"
              />
            </svg>
          }
        />

        <StatCard
          label="Modalidades"
          value={isLoadingData ? "—" : new Set(championships.map((c) => c.modalidade)).size}
          meta="Em disputa"
          accent="slate"
          icon={
            <svg className="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={2}>
              <path
                strokeLinecap="round"
                strokeLinejoin="round"
                d="M3.75 6A2.25 2.25 0 016 3.75h2.25A2.25 2.25 0 0110.5 6v2.25a2.25 2.25 0 01-2.25 2.25H6a2.25 2.25 0 01-2.25-2.25V6zM3.75 15.75A2.25 2.25 0 016 13.5h2.25a2.25 2.25 0 012.25 2.25V18a2.25 2.25 0 01-2.25 2.25H6A2.25 2.25 0 013.75 18v-2.25zM13.5 6a2.25 2.25 0 012.25-2.25H18A2.25 2.25 0 0120.25 6v2.25A2.25 2.25 0 0118 10.5h-2.25a2.25 2.25 0 01-2.25-2.25V6zM13.5 15.75a2.25 2.25 0 012.25-2.25H18a2.25 2.25 0 012.25 2.25V18A2.25 2.25 0 0118 20.25h-2.25A2.25 2.25 0 0113.5 18v-2.25z"
              />
            </svg>
          }
        />
      </section>

      {/* Seção Principal do Organizador com Visualização em Abas */}
      <section className="rounded-2xl border border-slate-200 bg-white shadow-xs dark:border-slate-800 dark:bg-slate-900 overflow-hidden">
        <div
          role="tablist"
          aria-label="Seções de organização"
          className="flex flex-col sm:flex-row border-b border-slate-200 dark:border-slate-800 bg-slate-50/60 dark:bg-slate-900/60"
        >
          {ORGANIZER_TABS.map((tab) => {
            const isActive = organizerTab === tab.id;
            return (
              <button
                key={tab.id}
                role="tab"
                type="button"
                aria-selected={isActive}
                onClick={() => setOrganizerTab(tab.id)}
                className={`flex items-center justify-between sm:justify-center gap-2 px-5 py-3.5 text-sm font-semibold border-b-2 transition-colors ${
                  isActive
                    ? "border-sky-600 bg-white text-sky-600 dark:border-sky-400 dark:bg-slate-900 dark:text-sky-400"
                    : "border-transparent text-slate-600 hover:text-slate-900 hover:bg-white/60 dark:text-slate-400 dark:hover:text-slate-200 dark:hover:bg-slate-800/40"
                }`}
              >
                <span>{tab.label}</span>
                {tab.id === "CAMPEONATOS" && (
                  <span className="rounded-full bg-slate-200/80 px-2 py-0.5 mono-meta text-[10px] font-bold text-slate-700 dark:bg-slate-800 dark:text-slate-300">
                    {championships.length}
                  </span>
                )}
                {tab.badge && (
                  <span className="rounded-md bg-sky-100 px-1.5 py-0.5 mono-meta text-[9px] font-semibold text-sky-700 dark:bg-sky-500/15 dark:text-sky-300">
                    {tab.badge}
                  </span>
                )}
                {tab.id === "SOLICITACOES" && (
                  <span className="rounded-full bg-amber-100 px-2 py-0.5 mono-meta text-[10px] font-bold text-amber-800 dark:bg-amber-500/20 dark:text-amber-300">
                    {pendingRegistrations.length}
                  </span>
                )}
              </button>
            );
          })}
        </div>

        <div role="tabpanel" className="p-5 sm:p-6">
          {organizerTab === "CAMPEONATOS" && (
            <>
              {isLoadingData ? (
                <div className="h-56 animate-pulse rounded-xl border border-slate-200 bg-slate-100/70 dark:border-slate-800 dark:bg-slate-800/40" />
              ) : (
                <ChampionshipsTable championships={championships} />
              )}
            </>
          )}

          {organizerTab === "SOLICITACOES" && (
            <div className="space-y-5">
              <div>
                <h2 className="text-lg font-bold tracking-tight text-slate-900 dark:text-white">
                  Solicitações de Inscrição Pendentes
                </h2>
                <p className="text-xs text-slate-500 dark:text-slate-400 mt-0.5">
                  Clique em uma solicitação para inspecionar o elenco completo do time e aprovar ou reprovar a
                  participação.
                </p>
              </div>

              {pendingRegistrations.length === 0 ? (
                <div className="rounded-xl border border-dashed border-slate-300 bg-slate-50/50 p-10 text-center dark:border-slate-800 dark:bg-slate-950/40">
                  <p className="text-sm font-semibold text-slate-800 dark:text-slate-200">
                    Nenhuma solicitação pendente no momento
                  </p>
                  <p className="mt-1 text-xs text-slate-500 dark:text-slate-400">
                    Novos pedidos enviados pelos dirigentes aparecerão automaticamente aqui.
                  </p>
                </div>
              ) : (
                <div className="overflow-x-auto rounded-xl border border-slate-200 dark:border-slate-800">
                  <table className="w-full min-w-[720px] border-collapse text-left">
                    <thead>
                      <tr className="border-b border-slate-200 bg-slate-50/80 dark:border-slate-800 dark:bg-slate-950/60">
                        <th className="py-3.5 pl-4 pr-3 mono-meta text-[10px] font-semibold text-slate-500 dark:text-slate-400">
                          Equipe
                        </th>
                        <th className="px-3 py-3.5 mono-meta text-[10px] font-semibold text-slate-500 dark:text-slate-400">
                          Campeonato Pretendido
                        </th>
                        <th className="px-3 py-3.5 mono-meta text-[10px] font-semibold text-slate-500 dark:text-slate-400">
                          Dirigente
                        </th>
                        <th className="py-3.5 pl-3 pr-4 text-right mono-meta text-[10px] font-semibold text-slate-500 dark:text-slate-400">
                          Análise
                        </th>
                      </tr>
                    </thead>
                    <tbody className="divide-y divide-slate-100 dark:divide-slate-800/80 text-sm">
                      {pendingRegistrations.map((reg) => (
                        <tr key={reg.id} className="transition-colors hover:bg-sky-50/60 dark:hover:bg-slate-800/40">
                          <td className="py-3.5 pl-4 pr-3">
                            <div className="flex items-center gap-2.5">
                              <span className="inline-flex h-8 w-8 shrink-0 items-center justify-center rounded-lg bg-sky-600 font-mono text-[10px] font-bold text-white dark:bg-sky-500 dark:text-slate-950">
                                {reg.timeSigla.slice(0, 4)}
                              </span>
                              <div>
                                <p className="font-semibold text-slate-900 dark:text-white">{reg.timeNome}</p>
                                <span className="mono-meta text-[10px] text-sky-600 dark:text-sky-400">
                                  {MODALIDADE_LABELS[reg.campeonatoModalidade]}
                                </span>
                              </div>
                            </div>
                          </td>
                          <td className="px-3 py-3.5">
                            <p className="font-medium text-slate-800 dark:text-slate-200">{reg.campeonatoNome}</p>
                            {reg.observacao && (
                              <p className="truncate max-w-xs text-xs text-slate-500 dark:text-slate-400">
                                "{reg.observacao}"
                              </p>
                            )}
                          </td>
                          <td className="px-3 py-3.5 text-xs text-slate-600 dark:text-slate-300">
                            {reg.dirigenteNome}
                          </td>
                          <td className="py-3.5 pl-3 pr-4 text-right">
                            <Link
                              to={`/times/${reg.timeId}?registrationId=${encodeURIComponent(reg.id)}`}
                              className="inline-flex items-center gap-1.5 rounded-lg bg-sky-600 px-3 py-1.5 text-xs font-semibold text-white transition-colors hover:bg-sky-500 dark:bg-sky-500 dark:text-slate-950 dark:hover:bg-sky-400"
                            >
                              Analisar Equipe
                            </Link>
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              )}
            </div>
          )}

          {organizerTab === "AGENDA" && (
            <div className="rounded-xl border border-dashed border-slate-300 bg-slate-50/50 p-8 text-center dark:border-slate-800 dark:bg-slate-950/40">
              <span className="mono-meta text-[11px] font-semibold text-sky-600 dark:text-sky-400">
                Módulo em Desenvolvimento • Agenda de Jogos
              </span>
              <h2 className="mt-2 text-lg font-bold text-slate-900 dark:text-white">
                Tabela de Partidas e Chaveamento
              </h2>
              <p className="mx-auto mt-1.5 max-w-md text-sm text-slate-500 dark:text-slate-400">
                Em breve você poderá gerar confrontos automaticamente, definir datas, horários, locais e escalar
                árbitros para cada rodada.
              </p>
            </div>
          )}

          {organizerTab === "SUMULAS" && (
            <div className="rounded-xl border border-dashed border-slate-300 bg-slate-50/50 p-8 text-center dark:border-slate-800 dark:bg-slate-950/40">
              <span className="mono-meta text-[11px] font-semibold text-sky-600 dark:text-sky-400">
                Módulo em Desenvolvimento • Súmulas de Partidas
              </span>
              <h2 className="mt-2 text-lg font-bold text-slate-900 dark:text-white">
                Homologação e Histórico de Súmulas
              </h2>
              <p className="mx-auto mt-1.5 max-w-md text-sm text-slate-500 dark:text-slate-400">
                Em breve você poderá consultar placares oficiais enviados pelos árbitros, ocorrências disciplinares e
                estatísticas consolidadas das partidas.
              </p>
            </div>
          )}
        </div>
      </section>
    </DashboardLayout>
  );
}
