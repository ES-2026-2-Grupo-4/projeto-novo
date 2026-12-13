import { useEffect, useState } from "react";
import { Link, useParams } from "react-router";
import { organizerService } from "../../application/services/organizerService";
import {
  FORMATO_DISPUTA_OPTIONS,
  MODALIDADE_LABELS,
  STATUS_CAMPEONATO_LABELS,
  type Campeonato,
  type CompeticaoCampeonato,
  type CreateLocalDTO,
  type InscricaoCampeonato,
} from "../../domain/sports.types";
import { ChampionshipCompetitionSection } from "../components/dashboard/ChampionshipCompetitionSection";
import { DashboardLayout } from "../components/dashboard/DashboardLayout";
import { VenuesDynamicList } from "../components/dashboard/VenuesDynamicList";
import { Button } from "../components/ui/Button";

type ChampionshipViewTab = "CLASSIFICACAO" | "EQUIPES_LOCAIS";

function formatDateBR(isoDate: string): string {
  const [year, month, day] = isoDate.split("-");
  if (!year || !month || !day) return isoDate;
  return `${day}/${month}/${year}`;
}

export function ChampionshipDetailsPage() {
  const { id } = useParams<{ id: string }>();
  const [championship, setChampionship] = useState<Campeonato | null>(null);
  const [approvedTeams, setApprovedTeams] = useState<InscricaoCampeonato[]>([]);
  const [competition, setCompetition] = useState<CompeticaoCampeonato>({
    classificacao: [],
    partidas: [],
  });
  const [activeTab, setActiveTab] = useState<ChampionshipViewTab>("CLASSIFICACAO");

  const [draftVenues, setDraftVenues] = useState<CreateLocalDTO[]>([]);
  const [hasUnsavedVenues, setHasUnsavedVenues] = useState(false);

  const [isLoading, setIsLoading] = useState(true);
  const [isSavingVenues, setIsSavingVenues] = useState(false);
  const [feedback, setFeedback] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);

  const [isUpdatingStatus, setIsUpdatingStatus] = useState(false);
  const [isGeneratingMatches, setIsGeneratingMatches] = useState(false);
  const [showGenerateConfirm, setShowGenerateConfirm] = useState(false);
  const [seededTeamIds, setSeededTeamIds] = useState<string[]>([]);

  async function handleToggleRegistrations(action: "OPEN" | "CLOSE") {
    if (!championship) return;
    setIsUpdatingStatus(true);
    setError(null);
    setFeedback(null);

    try {
      const updated = action === "OPEN" ? await organizerService.openRegistrations(championship.id) : await organizerService.closeRegistrations(championship.id);
      setChampionship(updated);
      setFeedback(
        action === "OPEN" ? "Inscrições abertas! Dirigentes já podem solicitar participação." : "Inscrições encerradas com sucesso. Você já pode gerar a tabela de partidas.",
      );
    } catch (err) {
      setError(err instanceof Error ? err.message : "Não foi possível alterar o status das inscrições.");
    } finally {
      setIsUpdatingStatus(false);
    }
  }

  function toggleSeededTeam(teamId: string) {
    setSeededTeamIds((prev) => (prev.includes(teamId) ? prev.filter((idItem) => idItem !== teamId) : [...prev, teamId]));
  }

  async function handleGenerateMatches() {
    if (!championship) return;
    setIsGeneratingMatches(true);
    setError(null);
    setFeedback(null);

    try {
      const generatedMatches = await organizerService.generateMatches(championship.id, seededTeamIds.length > 0 ? seededTeamIds : undefined);

      const [updatedChamp, updatedCompetition] = await Promise.all([
        organizerService.getChampionshipById(championship.id),
        organizerService.getChampionshipCompetition(championship.id),
      ]);

      setChampionship(updatedChamp);
      setCompetition({
        classificacao: updatedCompetition.classificacao,
        partidas: updatedCompetition.partidas.length > 0 ? updatedCompetition.partidas : generatedMatches,
      });
      setShowGenerateConfirm(false);
      setSeededTeamIds([]);
      setActiveTab("CLASSIFICACAO");
      setFeedback(`Partidas geradas com sucesso (${generatedMatches.length} confrontos criados)! O campeonato agora está em andamento.`);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Não foi possível gerar as partidas do campeonato.");
    } finally {
      setIsGeneratingMatches(false);
    }
  }

  useEffect(() => {
    let isMounted = true;

    async function loadChampionship() {
      if (!id) {
        setError("Identificador do campeonato inválido.");
        setIsLoading(false);
        return;
      }

      try {
        const [data, approved, compData] = await Promise.all([
          organizerService.getChampionshipById(id),
          organizerService.listApprovedTeams(id),
          organizerService.getChampionshipCompetition(id),
        ]);
        if (isMounted) {
          setChampionship(data);
          setApprovedTeams(approved);
          setCompetition(compData);
          setDraftVenues(
            data.locais.map((l) => ({
              nome: l.nome,
              endereco: l.endereco,
              tipo: l.tipo,
            })),
          );
        }
      } catch (err) {
        if (isMounted) {
          setError(err instanceof Error ? err.message : "Não foi possível carregar o campeonato.");
        }
      } finally {
        if (isMounted) setIsLoading(false);
      }
    }

    loadChampionship();
    return () => {
      isMounted = false;
    };
  }, [id]);

  function handleVenuesChange(updated: CreateLocalDTO[]) {
    setDraftVenues(updated);
    setHasUnsavedVenues(true);
    setFeedback(null);
  }

  async function handleSaveVenues() {
    if (!championship) return;
    setIsSavingVenues(true);
    setError(null);
    setFeedback(null);

    try {
      const updated = await organizerService.updateChampionshipVenues(championship.id, draftVenues);
      setChampionship(updated);
      setHasUnsavedVenues(false);
      setFeedback("Lista de locais atualizada com sucesso.");
    } catch (err) {
      setError(err instanceof Error ? err.message : "Erro ao salvar locais do campeonato.");
    } finally {
      setIsSavingVenues(false);
    }
  }

  const formatLabel = championship ? (FORMATO_DISPUTA_OPTIONS.find((f) => f.value === championship.formato)?.title ?? championship.formato) : "";

  const primaryTabLabel =
    championship?.formato === "MATA_MATA" ? "Chaveamento & Partidas" : championship?.formato === "FASE_DE_GRUPOS" ? "Classificação & Chaveamento" : "Tabela de Classificação";

  const supportsSeeding = championship?.formato === "MATA_MATA" || championship?.formato === "FASE_DE_GRUPOS";

  return (
    <DashboardLayout
      actions={
        <Link
          to="/dashboard"
          className="inline-flex items-center justify-center gap-2 rounded-lg border border-slate-300 bg-white px-4 py-2 text-xs font-semibold text-slate-700 transition-colors hover:bg-slate-50 dark:border-slate-700 dark:bg-slate-800 dark:text-slate-200 dark:hover:bg-slate-700"
        >
          <svg className="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={2}>
            <path strokeLinecap="round" strokeLinejoin="round" d="M10.5 19.5L3 12m0 0l7.5-7.5M3 12h18" />
          </svg>
          Voltar ao painel
        </Link>
      }
    >
      {isLoading ? (
        <div className="h-64 animate-pulse rounded-2xl border border-slate-200 bg-white dark:border-slate-800 dark:bg-slate-900" />
      ) : !championship ? (
        <div className="rounded-2xl border border-red-200 bg-red-50 p-8 text-center text-sm text-red-700 dark:border-red-500/30 dark:bg-red-500/10 dark:text-red-300">
          {error ?? "Campeonato não encontrado."}
        </div>
      ) : (
        <div className="grid grid-cols-1 lg:grid-cols-12 gap-6 items-start">
          {/* Coluna Principal (8 colunas) */}
          <div className="lg:col-span-8 space-y-6">
            {/* Cabeçalho Detalhado do Torneio */}
            <section className="rounded-2xl border border-slate-200 bg-white p-6 sm:p-8 shadow-xs dark:border-slate-800 dark:bg-slate-900">
              <div className="flex flex-wrap items-center justify-between gap-2">
                <span className="inline-block rounded-full bg-sky-100 px-3 py-1 mono-meta text-[10px] font-bold text-sky-700 dark:bg-sky-500/15 dark:text-sky-300">
                  {MODALIDADE_LABELS[championship.modalidade]}
                </span>
                <span className="rounded-md border border-emerald-200 bg-emerald-50 px-2.5 py-1 mono-meta text-[10px] font-bold text-emerald-700 dark:border-emerald-500/30 dark:bg-emerald-500/10 dark:text-emerald-400">
                  {STATUS_CAMPEONATO_LABELS[championship.status]}
                </span>
              </div>

              <h2 className="mt-3 text-2xl font-bold tracking-tight text-slate-900 dark:text-white">{championship.nome}</h2>

              <p className="mt-2 text-sm leading-relaxed text-slate-600 dark:text-slate-400">
                {championship.descricao || "Nenhuma descrição adicional informada para este torneio."}
              </p>

              {/* Alertas globais de ação do organizador */}
              {error && (
                <div className="mt-4 rounded-lg border border-red-200 bg-red-50 p-3 text-xs text-red-700 dark:border-red-500/30 dark:bg-red-500/10 dark:text-red-300">{error}</div>
              )}

              {feedback && (
                <div className="mt-4 rounded-lg border border-emerald-200 bg-emerald-50 p-3 text-xs text-emerald-700 dark:border-emerald-500/30 dark:bg-emerald-500/10 dark:text-emerald-300">
                  {feedback}
                </div>
              )}

              {/* Ações de Ciclo de Vida do Campeonato */}
              {(championship.status === "RASCUNHO" || championship.status === "INSCRICOES_ABERTAS" || championship.status === "INSCRICOES_ENCERRADAS") && (
                <div className="mt-5 space-y-4 border-t border-slate-100 pt-4 dark:border-slate-800">
                  <div className="flex flex-wrap items-center gap-3">
                    {championship.status === "RASCUNHO" && (
                      <Button type="button" isLoading={isUpdatingStatus} onClick={() => handleToggleRegistrations("OPEN")} className="px-4 py-2 text-xs">
                        Abrir Inscrições
                      </Button>
                    )}

                    {championship.status === "INSCRICOES_ABERTAS" && (
                      <Button type="button" variant="secondary" isLoading={isUpdatingStatus} onClick={() => handleToggleRegistrations("CLOSE")} className="px-4 py-2 text-xs">
                        Encerrar Inscrições
                      </Button>
                    )}

                    {championship.status === "INSCRICOES_ENCERRADAS" && !showGenerateConfirm && (
                      <Button
                        type="button"
                        disabled={approvedTeams.length < 2}
                        onClick={() => {
                          setError(null);
                          setFeedback(null);
                          setShowGenerateConfirm(true);
                        }}
                        className="px-4 py-2 text-xs"
                      >
                        Gerar Partidas e Iniciar Campeonato
                      </Button>
                    )}

                    {championship.status === "RASCUNHO" && championship.locais.length === 0 && (
                      <span className="text-xs text-amber-600 dark:text-amber-400">Vincule ao menos 1 local na aba "Equipes & Locais" para poder abrir as inscrições.</span>
                    )}

                    {championship.status === "INSCRICOES_ENCERRADAS" && approvedTeams.length < 2 && (
                      <span className="text-xs text-amber-600 dark:text-amber-400">É necessário ter pelo menos 2 equipes aprovadas para gerar as partidas.</span>
                    )}
                  </div>

                  {/* Painel de Confirmação / Cabeças de Chave para Geração de Partidas */}
                  {championship.status === "INSCRICOES_ENCERRADAS" && showGenerateConfirm && (
                    <div className="rounded-xl border border-sky-200 bg-sky-50/70 p-4 dark:border-sky-500/30 dark:bg-sky-500/10 space-y-3">
                      <div>
                        <h3 className="text-xs font-bold uppercase tracking-wider text-sky-900 dark:text-sky-200">Confirmar Geração de Tabela</h3>
                        <p className="mt-1 text-xs text-slate-600 dark:text-slate-300">
                          O sistema irá sortear os confrontos entre as <strong>{approvedTeams.length} equipes homologadas</strong> e alterar o status do campeonato para{" "}
                          <strong>Em Andamento</strong>. Esta ação não pode ser desfeita.
                        </p>
                      </div>

                      {supportsSeeding && approvedTeams.length > 0 && (
                        <div className="space-y-2 pt-1">
                          <p className="text-xs font-semibold text-slate-700 dark:text-slate-200">Cabeças de Chave (opcional — clique na ordem de prioridade):</p>
                          <div className="flex flex-wrap gap-2">
                            {approvedTeams.map((team) => {
                              const seedIndex = seededTeamIds.indexOf(team.timeId);
                              const isSelected = seedIndex !== -1;
                              return (
                                <button
                                  key={team.timeId}
                                  type="button"
                                  onClick={() => toggleSeededTeam(team.timeId)}
                                  className={`inline-flex items-center gap-1.5 rounded-lg border px-2.5 py-1.5 text-xs font-semibold transition-colors ${
                                    isSelected
                                      ? "border-sky-600 bg-sky-600 text-white dark:border-sky-400 dark:bg-sky-500 dark:text-slate-950"
                                      : "border-slate-300 bg-white text-slate-700 hover:border-sky-400 dark:border-slate-700 dark:bg-slate-900 dark:text-slate-300"
                                  }`}
                                >
                                  {isSelected && <span className="rounded-full bg-white/20 px-1.5 py-0.2 font-mono text-[10px]">#{seedIndex + 1}</span>}
                                  <span>{team.timeSigla}</span>
                                </button>
                              );
                            })}
                          </div>
                        </div>
                      )}

                      <div className="flex flex-wrap items-center gap-2 pt-2">
                        <Button type="button" isLoading={isGeneratingMatches} onClick={handleGenerateMatches} className="px-4 py-2 text-xs">
                          Confirmar e Gerar Jogos
                        </Button>
                        <Button
                          type="button"
                          variant="secondary"
                          disabled={isGeneratingMatches}
                          onClick={() => {
                            setShowGenerateConfirm(false);
                            setSeededTeamIds([]);
                          }}
                          className="px-4 py-2 text-xs"
                        >
                          Cancelar
                        </Button>
                      </div>
                    </div>
                  )}
                </div>
              )}

              {/* Resumo de datas e ocupação */}
              <div className="mt-6 grid grid-cols-1 sm:grid-cols-3 gap-4 border-t border-slate-100 pt-5 dark:border-slate-800">
                <div>
                  <span className="mono-meta text-[10px] font-semibold text-slate-400">Período Oficial</span>
                  <p className="mono-meta text-xs font-bold text-slate-800 dark:text-slate-200 mt-1">
                    {formatDateBR(championship.dataInicio)} — {formatDateBR(championship.dataFim)}
                  </p>
                </div>

                <div>
                  <span className="mono-meta text-[10px] font-semibold text-slate-400">Formato</span>
                  <p className="text-xs font-semibold text-slate-800 dark:text-slate-200 mt-1">
                    {formatLabel}
                    {championship.quantidadeGrupos ? ` (${championship.quantidadeGrupos} grupos)` : ""}
                  </p>
                </div>

                <div>
                  <span className="mono-meta text-[10px] font-semibold text-slate-400">Equipes Inscritas</span>
                  <p className="mono-meta text-xs font-bold text-sky-600 dark:text-sky-400 mt-1">
                    {championship.vagasOcupadas} / {championship.maxTimes} Vagas
                  </p>
                </div>
              </div>
            </section>

            {/* Seção Principal em Abas (Padrão Dashboard) */}
            <section className="rounded-2xl border border-slate-200 bg-white shadow-xs dark:border-slate-800 dark:bg-slate-900 overflow-hidden">
              <div
                role="tablist"
                aria-label="Visualizações do campeonato"
                className="flex flex-col sm:flex-row border-b border-slate-200 dark:border-slate-800 bg-slate-50/60 dark:bg-slate-950/40"
              >
                <button
                  type="button"
                  role="tab"
                  aria-selected={activeTab === "CLASSIFICACAO"}
                  onClick={() => setActiveTab("CLASSIFICACAO")}
                  className={`flex items-center justify-between sm:justify-center gap-2 px-5 py-3.5 text-sm font-semibold border-b-2 transition-colors ${
                    activeTab === "CLASSIFICACAO"
                      ? "border-sky-600 bg-white text-sky-600 dark:border-sky-400 dark:bg-slate-900 dark:text-sky-400"
                      : "border-transparent text-slate-600 hover:text-slate-900 hover:bg-white/60 dark:text-slate-400 dark:hover:text-slate-200 dark:hover:bg-slate-900/40"
                  }`}
                >
                  <span>{primaryTabLabel}</span>
                  <span className="rounded-full bg-slate-200/80 px-2 py-0.5 mono-meta text-[10px] font-bold text-slate-700 dark:bg-slate-800 dark:text-slate-300">
                    {competition.partidas.length} jogos
                  </span>
                </button>

                <button
                  type="button"
                  role="tab"
                  aria-selected={activeTab === "EQUIPES_LOCAIS"}
                  onClick={() => setActiveTab("EQUIPES_LOCAIS")}
                  className={`flex items-center justify-between sm:justify-center gap-2 px-5 py-3.5 text-sm font-semibold border-b-2 transition-colors ${
                    activeTab === "EQUIPES_LOCAIS"
                      ? "border-sky-600 bg-white text-sky-600 dark:border-sky-400 dark:bg-slate-900 dark:text-sky-400"
                      : "border-transparent text-slate-600 hover:text-slate-900 hover:bg-white/60 dark:text-slate-400 dark:hover:text-slate-200 dark:hover:bg-slate-900/40"
                  }`}
                >
                  <span>Equipes & Locais</span>
                  <span className="rounded-full bg-slate-200/80 px-2 py-0.5 mono-meta text-[10px] font-bold text-slate-700 dark:bg-slate-800 dark:text-slate-300">
                    {approvedTeams.length}
                  </span>
                </button>
              </div>

              <div role="tabpanel" className="p-5 sm:p-6">
                {activeTab === "CLASSIFICACAO" && <ChampionshipCompetitionSection formato={championship.formato} competition={competition} />}

                {activeTab === "EQUIPES_LOCAIS" && (
                  <div className="space-y-8">
                    {/* Equipes Inscritas Homologadas */}
                    <div className="space-y-4">
                      <div className="flex items-center justify-between gap-2 border-b border-slate-100 pb-4 dark:border-slate-800">
                        <div>
                          <span className="mono-meta text-[10px] font-semibold text-sky-600 dark:text-sky-400">Participantes Confirmados</span>
                          <h3 className="text-lg font-bold tracking-tight text-slate-900 dark:text-white">
                            Equipes Inscritas ({approvedTeams.length}/{championship.maxTimes})
                          </h3>
                        </div>
                      </div>

                      {approvedTeams.length === 0 ? (
                        <div className="rounded-xl border border-dashed border-slate-300 bg-slate-50/50 p-6 text-center dark:border-slate-800 dark:bg-slate-950/40">
                          <p className="text-xs text-slate-500 dark:text-slate-400">Nenhuma equipe homologada diretamente pelo painel até o momento.</p>
                        </div>
                      ) : (
                        <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
                          {approvedTeams.map((reg) => (
                            <Link
                              key={reg.id}
                              to={`/times/${reg.timeId}`}
                              className="flex items-center justify-between gap-3 rounded-xl border border-slate-200 bg-slate-50/60 p-3.5 transition-colors hover:border-sky-300 hover:bg-sky-50/40 dark:border-slate-800 dark:bg-slate-950/40 dark:hover:border-sky-500/40"
                            >
                              <div className="flex items-center gap-3 min-w-0">
                                <span className="flex h-9 w-9 shrink-0 items-center justify-center rounded-lg bg-sky-600 font-mono text-xs font-bold text-white dark:bg-sky-500 dark:text-slate-950">
                                  {reg.timeSigla.slice(0, 4)}
                                </span>
                                <div className="min-w-0">
                                  <p className="truncate text-sm font-semibold text-slate-900 dark:text-white">{reg.timeNome}</p>
                                  <p className="truncate text-xs text-slate-500 dark:text-slate-400">Dirigente: {reg.dirigenteNome}</p>
                                </div>
                              </div>
                              <span className="rounded-md border border-emerald-200 bg-emerald-50 px-2 py-0.5 mono-meta text-[9px] font-bold text-emerald-700 dark:border-emerald-500/30 dark:bg-emerald-500/10 dark:text-emerald-400">
                                Confirmada
                              </span>
                            </Link>
                          ))}
                        </div>
                      )}
                    </div>

                    {/* Gerenciamento Dinâmico de Locais */}
                    <div className="space-y-5 pt-6 border-t border-slate-100 dark:border-slate-800">
                      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3">
                        <div>
                          <span className="mono-meta text-[10px] font-semibold text-sky-600 dark:text-sky-400">Infraestrutura Esportiva</span>
                          <h3 className="text-lg font-bold tracking-tight text-slate-900 dark:text-white">Locais Vinculados ao Campeonato</h3>
                        </div>

                        {hasUnsavedVenues && (
                          <Button type="button" isLoading={isSavingVenues} onClick={handleSaveVenues} className="px-4 py-2 text-xs">
                            Salvar Alterações nos Locais
                          </Button>
                        )}
                      </div>

                      <VenuesDynamicList venues={draftVenues} onChange={handleVenuesChange} disabled={isSavingVenues} />
                    </div>
                  </div>
                )}
              </div>
            </section>
          </div>

          {/* Coluna Lateral de Parâmetros Técnicos (4 colunas) */}
          <aside className="lg:col-span-4 rounded-2xl border border-slate-200 bg-white p-6 shadow-xs dark:border-slate-800 dark:bg-slate-900 space-y-4">
            <span className="mono-meta text-[10px] font-semibold text-sky-600 dark:text-sky-400">Ficha Técnica</span>
            <h3 className="text-base font-bold text-slate-900 dark:text-white">Parâmetros do Regulamento</h3>

            <dl className="space-y-3 border-t border-slate-100 pt-4 text-xs dark:border-slate-800">
              <div className="flex items-center justify-between gap-2">
                <dt className="text-slate-500 dark:text-slate-400">Numeração permitida:</dt>
                <dd className="mono-meta font-semibold text-slate-800 dark:text-slate-200">
                  #{championship.numeroMinimo} até #{championship.numeroMaximo}
                </dd>
              </div>
              <div className="flex items-center justify-between gap-2">
                <dt className="text-slate-500 dark:text-slate-400">Premiação:</dt>
                <dd className="font-semibold text-slate-800 dark:text-slate-200 text-right">{championship.premiacao || "Não informada"}</dd>
              </div>
              <div className="flex items-center justify-between gap-2">
                <dt className="text-slate-500 dark:text-slate-400">Vagas disponíveis:</dt>
                <dd className="mono-meta font-semibold text-slate-800 dark:text-slate-200">{Math.max(0, championship.maxTimes - championship.vagasOcupadas)} restantes</dd>
              </div>
              <div className="flex items-center justify-between gap-2">
                <dt className="text-slate-500 dark:text-slate-400">Locais ativos:</dt>
                <dd className="mono-meta font-semibold text-slate-800 dark:text-slate-200">{draftVenues.length}</dd>
              </div>
              <div className="flex items-center justify-between gap-2">
                <dt className="text-slate-500 dark:text-slate-400">Situação cadastral:</dt>
                <dd className="mono-meta font-semibold text-emerald-600 dark:text-emerald-400">{championship.ativo ? "Ativo" : "Arquivado"}</dd>
              </div>
            </dl>
          </aside>
        </div>
      )}
    </DashboardLayout>
  );
}
