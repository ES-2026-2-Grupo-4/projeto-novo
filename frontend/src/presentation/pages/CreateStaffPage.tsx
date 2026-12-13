import { useEffect, useState, type FormEvent } from "react";
import { Link, useNavigate, useSearchParams } from "react-router";
import { managerService } from "../../application/services/managerService";
import { FUNCOES_STAFF_OPTIONS, MODALIDADE_LABELS, type FuncaoStaff, type Time } from "../../domain/sports.types";
import { SingleStepFormShell } from "../components/dashboard/SingleStepFormShell";
import { Button } from "../components/ui/Button";
import { Input } from "../components/ui/Input";
import { Select } from "../components/ui/Select";

export function CreateStaffPage() {
  const navigate = useNavigate();
  const [searchParams] = useSearchParams();
  const preselectedTeamId = searchParams.get("teamId") ?? "";

  const [teams, setTeams] = useState<Time[]>([]);
  const [isLoadingTeams, setIsLoadingTeams] = useState(true);

  const [timeId, setTimeId] = useState(preselectedTeamId);
  const [nome, setNome] = useState("");
  const [funcao, setFuncao] = useState<FuncaoStaff | "">("");

  const [error, setError] = useState<string | null>(null);
  const [isSubmitting, setIsSubmitting] = useState(false);

  useEffect(() => {
    let isMounted = true;

    async function loadTeams() {
      try {
        const data = await managerService.listMyTeams();
        if (isMounted) {
          setTeams(data);
          if (preselectedTeamId && data.some((t) => t.id === preselectedTeamId)) {
            setTimeId(preselectedTeamId);
          } else if (data.length === 1) {
            setTimeId(data[0].id);
          }
        }
      } catch {
        if (isMounted) setError("Não foi possível carregar suas equipes.");
      } finally {
        if (isMounted) setIsLoadingTeams(false);
      }
    }

    loadTeams();
    return () => {
      isMounted = false;
    };
  }, [preselectedTeamId]);

  const selectedTeam = teams.find((t) => t.id === timeId);

  async function handleSubmit(event: FormEvent) {
    event.preventDefault();
    setError(null);

    const trimmedNome = nome.trim();
    if (!timeId) {
      setError("Selecione a equipe do membro da comissão técnica.");
      return;
    }
    if (!trimmedNome || trimmedNome.length > 120) {
      setError("O nome é obrigatório e deve ter no máximo 120 caracteres.");
      return;
    }
    if (!funcao) {
      setError("Selecione a função desempenhada pelo membro da staff.");
      return;
    }

    setIsSubmitting(true);
    try {
      await managerService.createStaffMember({
        timeId,
        nome: trimmedNome,
        funcao,
      });
      navigate("/dashboard");
    } catch (err) {
      setError(err instanceof Error ? err.message : "Não foi possível cadastrar o membro da staff.");
    } finally {
      setIsSubmitting(false);
    }
  }

  return (
    <SingleStepFormShell
      tag="Comissão Técnica • Etapa Única"
      title="Cadastrar membro da staff"
      subtitle="Vincule treinadores, preparadores ou profissionais de apoio a uma de suas equipes."
      asideTitle="Sobre a Comissão Técnica"
      asideDescription="Os membros da staff cadastrados ficam autorizados a acompanhar a equipe na área técnica durante as partidas oficiais."
      asideTips={[
        "Cada membro da staff é vinculado diretamente a uma equipe.",
        "Novos cadastros iniciam automaticamente com situação ativa.",
        "Você pode cadastrar técnicos, auxiliares, médicos, fisioterapeutas e outros.",
      ]}
    >
      {!isLoadingTeams && teams.length === 0 ? (
        <div className="rounded-xl border border-amber-200 bg-amber-50/80 p-6 text-center dark:border-amber-900/50 dark:bg-amber-950/30 space-y-3">
          <span className="mono-meta text-[11px] font-semibold text-amber-700 dark:text-amber-400">Nenhuma equipe encontrada</span>
          <h3 className="text-base font-bold text-slate-900 dark:text-white">Cadastre uma equipe antes de adicionar membros da staff</h3>
          <p className="text-xs text-slate-600 dark:text-slate-400 max-w-md mx-auto">
            Para registrar um integrante da comissão técnica, é necessário vinculá-lo a um time sob sua gestão.
          </p>
          <div className="pt-2">
            <Link
              to="/times/novo"
              className="inline-flex items-center justify-center rounded-lg bg-sky-600 px-4 py-2 text-xs font-semibold text-white hover:bg-sky-500 dark:bg-sky-500 dark:text-slate-950"
            >
              Criar minha primeira equipe
            </Link>
          </div>
        </div>
      ) : (
        <form onSubmit={handleSubmit} className="space-y-6">
          {error && <div className="rounded-lg border border-red-200 bg-red-50 p-3 text-xs text-red-700 dark:border-red-900/50 dark:bg-red-950/50 dark:text-red-300">{error}</div>}

          {/* Seção 1: Vínculo com a Equipe */}
          <div className="space-y-4">
            <div className="flex items-center justify-between gap-2">
              <div className="flex items-center gap-2 text-slate-900 dark:text-white">
                <span className="flex h-6 w-6 items-center justify-center rounded-md bg-sky-100 mono-meta text-xs font-bold text-sky-700 dark:bg-sky-500/10 dark:text-sky-400">
                  01
                </span>
                <h3 className="font-bold text-base">Vínculo com a Equipe</h3>
              </div>

              {selectedTeam && (
                <span className="rounded-md bg-sky-100 px-2.5 py-0.5 mono-meta text-[10px] font-semibold text-sky-700 dark:bg-sky-500/10 dark:text-sky-400">
                  {MODALIDADE_LABELS[selectedTeam.modalidade]}
                </span>
              )}
            </div>

            <Select
              label="Equipe"
              helperText="Obrigatório"
              required
              disabled={isLoadingTeams}
              placeholder={isLoadingTeams ? "Carregando equipes..." : "Selecione uma equipe"}
              value={timeId}
              onChange={(e) => setTimeId(e.target.value)}
              options={teams.map((team) => ({
                value: team.id,
                label: `[${team.sigla}] ${team.nome} — ${MODALIDADE_LABELS[team.modalidade]}`,
              }))}
            />
          </div>

          {/* Seção 2: Identificação e Cargo */}
          <div className="space-y-4 pt-5 border-t border-slate-100 dark:border-slate-800">
            <div className="flex items-center gap-2 text-slate-900 dark:text-white">
              <span className="flex h-6 w-6 items-center justify-center rounded-md bg-sky-100 mono-meta text-xs font-bold text-sky-700 dark:bg-sky-500/10 dark:text-sky-400">
                02
              </span>
              <h3 className="font-bold text-base">Identificação e Função</h3>
            </div>

            <Input
              label="Nome completo"
              helperText="Máx. 120 chars"
              type="text"
              required
              maxLength={120}
              placeholder="Ex: Prof. Roberto Almeida"
              value={nome}
              onChange={(e) => setNome(e.target.value)}
            />

            <Select
              label="Função na comissão técnica"
              helperText="Obrigatório"
              required
              placeholder="Selecione a função"
              value={funcao}
              onChange={(e) => setFuncao(e.target.value as FuncaoStaff)}
              options={FUNCOES_STAFF_OPTIONS}
            />
          </div>

          {/* Ações */}
          <div className="flex flex-col-reverse sm:flex-row sm:justify-end gap-3 pt-4 border-t border-slate-100 dark:border-slate-800">
            <Button type="button" variant="secondary" disabled={isSubmitting} onClick={() => navigate("/dashboard")}>
              Cancelar
            </Button>
            <Button type="submit" isLoading={isSubmitting}>
              Salvar Membro da Staff
            </Button>
          </div>
        </form>
      )}
    </SingleStepFormShell>
  );
}
