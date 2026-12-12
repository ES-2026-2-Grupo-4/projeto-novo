import { useState, type FormEvent } from "react";
import { useNavigate } from "react-router";
import { organizerService } from "../../application/services/organizerService";
import {
  FORMATO_DISPUTA_OPTIONS,
  MODALIDADE_LABELS,
  type CreateLocalDTO,
  type FormatoDisputa,
  type Modalidade,
} from "../../domain/sports.types";
import { SingleStepFormShell } from "../components/dashboard/SingleStepFormShell";
import { VenuesDynamicList } from "../components/dashboard/VenuesDynamicList";
import { Button } from "../components/ui/Button";
import { Input } from "../components/ui/Input";
import { SelectableCard } from "../components/ui/SelectableCard";

const MODALIDADES_LIST: { value: Modalidade; title: string; subtitle: string }[] = [
  { value: "FUTEBOL", title: MODALIDADE_LABELS.FUTEBOL, subtitle: "11 jogadores • Campo oficial" },
  { value: "FUTSAL", title: MODALIDADE_LABELS.FUTSAL, subtitle: "5 jogadores • Quadra poliesportiva" },
  { value: "VOLEI", title: MODALIDADE_LABELS.VOLEI, subtitle: "6 jogadores • Quadra com rede" },
  { value: "BASQUETE", title: MODALIDADE_LABELS.BASQUETE, subtitle: "5 jogadores • Quadra de basquete" },
];

export function CreateChampionshipPage() {
  const navigate = useNavigate();

  // Seção 1: Identificação e Cronograma
  const [nome, setNome] = useState("");
  const [descricao, setDescricao] = useState("");
  const [premiacao, setPremiacao] = useState("");
  const [dataInicio, setDataInicio] = useState("");
  const [dataFim, setDataFim] = useState("");

  // Seção 2: Modalidade e Formato (Cards selecionáveis)
  const [modalidade, setModalidade] = useState<Modalidade | null>(null);
  const [formato, setFormato] = useState<FormatoDisputa | null>(null);

  // Seção 3: Capacidade e Numeração de Atletas
  const [maxTimes, setMaxTimes] = useState("16");
  const [quantidadeGrupos, setQuantidadeGrupos] = useState("4");
  const [numeroMinimo, setNumeroMinimo] = useState("1");
  const [numeroMaximo, setNumeroMaximo] = useState("99");

  // Seção 4: Locais (0 ou mais)
  const [locais, setLocais] = useState<CreateLocalDTO[]>([]);

  const [error, setError] = useState<string | null>(null);
  const [isSubmitting, setIsSubmitting] = useState(false);

  const selectedFormatMeta = FORMATO_DISPUTA_OPTIONS.find((f) => f.value === formato);

  async function handleSubmit(event: FormEvent) {
    event.preventDefault();
    setError(null);

    const trimmedNome = nome.trim();
    if (!trimmedNome || trimmedNome.length > 120) {
      setError("O nome do campeonato é obrigatório e deve ter no máximo 120 caracteres.");
      return;
    }

    if (descricao.trim().length > 1000) {
      setError("A descrição deve ter no máximo 1000 caracteres.");
      return;
    }

    if (!dataInicio || !dataFim) {
      setError("Informe as datas de início e término do campeonato.");
      return;
    }

    if (dataFim < dataInicio) {
      setError("A data de término não pode ser anterior à data de início.");
      return;
    }

    if (!modalidade) {
      setError("Selecione a modalidade esportiva do campeonato.");
      return;
    }

    if (!formato) {
      setError("Selecione o formato de disputa do campeonato.");
      return;
    }

    const parsedMaxTimes = Number(maxTimes);
    if (!Number.isInteger(parsedMaxTimes) || parsedMaxTimes < 2 || parsedMaxTimes > 64) {
      setError("A quantidade máxima de equipes deve estar entre 2 e 64.");
      return;
    }

    const parsedGrupos = Number(quantidadeGrupos);
    if (selectedFormatMeta?.requiresGroups) {
      if (!Number.isInteger(parsedGrupos) || parsedGrupos < 2 || parsedGrupos > 16) {
        setError("Informe uma quantidade válida de grupos (entre 2 e 16).");
        return;
      }
    }

    const parsedNumMin = Number(numeroMinimo);
    const parsedNumMax = Number(numeroMaximo);
    if (
      !Number.isInteger(parsedNumMin) ||
      parsedNumMin < 0 ||
      parsedNumMin > 99 ||
      !Number.isInteger(parsedNumMax) ||
      parsedNumMax < 0 ||
      parsedNumMax > 99
    ) {
      setError("Os limites de numeração de camisa devem estar entre 0 e 99.");
      return;
    }

    if (parsedNumMin > parsedNumMax) {
      setError("O número mínimo de camisa não pode ser maior que o número máximo.");
      return;
    }

    setIsSubmitting(true);
    try {
      const created = await organizerService.createChampionship({
        nome: trimmedNome,
        descricao: descricao.trim() || undefined,
        premiacao: premiacao.trim() || undefined,
        modalidade,
        formato,
        quantidadeGrupos: selectedFormatMeta?.requiresGroups ? parsedGrupos : undefined,
        maxTimes: parsedMaxTimes,
        numeroMinimo: parsedNumMin,
        numeroMaximo: parsedNumMax,
        dataInicio,
        dataFim,
        locais,
      });

      navigate(`/campeonatos/${created.id}`);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Não foi possível criar o campeonato.");
    } finally {
      setIsSubmitting(false);
    }
  }

  return (
    <SingleStepFormShell
      tag="Gestão de Torneios • Etapa Única"
      title="Criar novo campeonato"
      subtitle="Configure regulamento, modalidade, formato de disputa e locais das partidas."
      asideTitle="Regras de Configuração"
      asideDescription="As definições abaixo seguem as regras oficiais do motor de competição do ArenaUni."
      asideTips={[
        "Capacidade permitida entre 2 e 64 equipes participantes.",
        "A faixa padrão de numeração dos atletas vai de 1 a 99 (limite 0 a 99).",
        "O cadastro de locais é opcional agora e pode ser editado na página do torneio.",
      ]}
    >
      <form onSubmit={handleSubmit} className="space-y-6">
        {error && (
          <div className="rounded-lg border border-red-200 bg-red-50 p-3 text-xs text-red-700 dark:border-red-500/30 dark:bg-red-500/10 dark:text-red-300">
            {error}
          </div>
        )}

        {/* Seção 01: Identificação e Período */}
        <div className="space-y-4">
          <div className="flex items-center gap-2 text-slate-900 dark:text-white">
            <span className="flex h-6 w-6 items-center justify-center rounded-md bg-sky-100 mono-meta text-xs font-bold text-sky-700 dark:bg-sky-500/15 dark:text-sky-400">
              01
            </span>
            <h3 className="font-bold text-base">Identificação e Período</h3>
          </div>

          <Input
            label="Nome do campeonato"
            helperText="Máx. 120 chars"
            type="text"
            required
            maxLength={120}
            placeholder="Ex: Jogos Universitários UFCG 2026"
            value={nome}
            onChange={(e) => setNome(e.target.value)}
          />

          <div className="flex flex-col gap-1.5">
            <div className="flex items-baseline justify-between gap-2">
              <label htmlFor="descricao-campeonato" className="text-sm font-medium text-slate-700 dark:text-slate-300">
                Descrição e observações do regulamento
              </label>
              <span className="mono-meta text-[10px] font-medium text-slate-400 dark:text-slate-500">
                Opcional • {descricao.length}/1000
              </span>
            </div>
            <textarea
              id="descricao-campeonato"
              rows={3}
              maxLength={1000}
              placeholder="Descreva critérios de inscrição, premiação ou regras específicas..."
              value={descricao}
              onChange={(e) => setDescricao(e.target.value)}
              className="w-full rounded-lg border border-slate-300 bg-white px-3.5 py-2.5 text-sm text-slate-900 placeholder-slate-400 transition-colors focus:border-sky-500 focus:outline-none focus:ring-2 focus:ring-sky-500/20 dark:border-slate-700 dark:bg-slate-900 dark:text-slate-100 dark:placeholder-slate-500"
            />
            <Input
              label="Premiação"
              helperText="Opcional"
              type="text"
              maxLength={120}
              placeholder="Ex: Troféu + Medalhas + R$ 1.000,00"
              value={premiacao}
              onChange={(e) => setPremiacao(e.target.value)}
            />
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <Input
              label="Data de início"
              helperText="Obrigatório"
              type="date"
              required
              value={dataInicio}
              onChange={(e) => setDataInicio(e.target.value)}
            />
            <Input
              label="Data de término"
              helperText="Obrigatório"
              type="date"
              required
              min={dataInicio || undefined}
              value={dataFim}
              onChange={(e) => setDataFim(e.target.value)}
            />
          </div>
        </div>

        {/* Seção 02: Modalidade Esportiva (Cards) */}
        <div className="space-y-4 pt-5 border-t border-slate-100 dark:border-slate-800">
          <div className="flex items-center gap-2 text-slate-900 dark:text-white">
            <span className="flex h-6 w-6 items-center justify-center rounded-md bg-sky-100 mono-meta text-xs font-bold text-sky-700 dark:bg-sky-500/15 dark:text-sky-400">
              02
            </span>
            <h3 className="font-bold text-base">Modalidade Esportiva</h3>
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
            {MODALIDADES_LIST.map((item) => (
              <SelectableCard
                key={item.value}
                badge={item.value}
                title={item.title}
                description={item.subtitle}
                selected={modalidade === item.value}
                onClick={() => setModalidade(item.value)}
              />
            ))}
          </div>
        </div>

        {/* Seção 03: Formato de Disputa (Cards) */}
        <div className="space-y-4 pt-5 border-t border-slate-100 dark:border-slate-800">
          <div className="flex items-center gap-2 text-slate-900 dark:text-white">
            <span className="flex h-6 w-6 items-center justify-center rounded-md bg-sky-100 mono-meta text-xs font-bold text-sky-700 dark:bg-sky-500/15 dark:text-sky-400">
              03
            </span>
            <h3 className="font-bold text-base">Formato de Disputa</h3>
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-3 gap-3">
            {FORMATO_DISPUTA_OPTIONS.map((item) => (
              <SelectableCard
                key={item.value}
                badge="Sistema"
                title={item.title}
                description={item.description}
                selected={formato === item.value}
                onClick={() => setFormato(item.value)}
              />
            ))}
          </div>

          {selectedFormatMeta?.requiresGroups && (
            <div className="pt-1">
              <Input
                label="Quantidade de grupos"
                helperText="Obrigatório para fase de grupos"
                type="number"
                required
                min={2}
                max={16}
                value={quantidadeGrupos}
                onChange={(e) => setQuantidadeGrupos(e.target.value)}
              />
            </div>
          )}
        </div>

        {/* Seção 04: Capacidade e Numeração */}
        <div className="space-y-4 pt-5 border-t border-slate-100 dark:border-slate-800">
          <div className="flex items-center gap-2 text-slate-900 dark:text-white">
            <span className="flex h-6 w-6 items-center justify-center rounded-md bg-sky-100 mono-meta text-xs font-bold text-sky-700 dark:bg-sky-500/15 dark:text-sky-400">
              04
            </span>
            <h3 className="font-bold text-base">Vagas e Numeração de Uniformes</h3>
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
            <Input
              label="Máximo de equipes"
              helperText="Entre 2 e 64"
              type="number"
              required
              min={2}
              max={64}
              value={maxTimes}
              onChange={(e) => setMaxTimes(e.target.value)}
            />
            <Input
              label="Número mínimo (camisa)"
              helperText="Limite 0 a 99"
              type="number"
              required
              min={0}
              max={99}
              value={numeroMinimo}
              onChange={(e) => setNumeroMinimo(e.target.value)}
            />
            <Input
              label="Número máximo (camisa)"
              helperText="Limite 0 a 99"
              type="number"
              required
              min={0}
              max={99}
              value={numeroMaximo}
              onChange={(e) => setNumeroMaximo(e.target.value)}
            />
          </div>
        </div>

        {/* Seção 05: Locais de Disputa (Lista Dinâmica Opcional) */}
        <div className="space-y-4 pt-5 border-t border-slate-100 dark:border-slate-800">
          <div className="flex items-center gap-2 text-slate-900 dark:text-white">
            <span className="flex h-6 w-6 items-center justify-center rounded-md bg-sky-100 mono-meta text-xs font-bold text-sky-700 dark:bg-sky-500/15 dark:text-sky-400">
              05
            </span>
            <h3 className="font-bold text-base">Locais de Realização</h3>
          </div>

          <VenuesDynamicList venues={locais} onChange={setLocais} disabled={isSubmitting} />
        </div>

        {/* Ações */}
        <div className="flex flex-col-reverse sm:flex-row sm:justify-end gap-3 pt-4 border-t border-slate-100 dark:border-slate-800">
          <Button type="button" variant="secondary" disabled={isSubmitting} onClick={() => navigate("/dashboard")}>
            Cancelar
          </Button>
          <Button type="submit" isLoading={isSubmitting}>
            Criar Campeonato
          </Button>
        </div>
      </form>
    </SingleStepFormShell>
  );
}
