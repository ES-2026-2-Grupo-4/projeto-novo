import { Link } from "react-router";

interface RoleCtaCard {
  id: string;
  tag: string;
  title: string;
  description: string;
  ctaLabel: string;
  to: string;
  highlight?: boolean;
  icon: React.ReactNode;
}

const ROLE_CARDS: RoleCtaCard[] = [
  {
    id: "organizador",
    tag: "Organização",
    title: "Criador de Campeonatos",
    description: "Crie torneios de pontos corridos, mata-mata ou híbridos, homologue equipes inscritas, defina locais e publique tabelas automaticamente.",
    ctaLabel: "Criar meu campeonato",
    to: "/register?perfil=ORGANIZADOR",
    highlight: true,
    icon: (
      <svg className="h-6 w-6" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={1.8}>
        <path
          strokeLinecap="round"
          strokeLinejoin="round"
          d="M16.5 18.75h-9m9 0a3 3 0 013 3h-15a3 3 0 013-3m9 0v-3.375c0-.621-.503-1.125-1.125-1.125h-.871M7.5 18.75v-3.375c0-.621.504-1.125 1.125-1.125h.872m5.007 0H9.497m5.007 0a7.454 7.454 0 01-.982-3.172M9.497 14.25a7.454 7.454 0 00.981-3.172M5.25 4.236c-.982.143-1.954.317-2.916.52A6.003 6.003 0 007.73 9.728M5.25 4.236V4.5c0 2.108.966 3.99 2.48 5.228M5.25 4.236V2.721C7.456 2.41 9.71 2.25 12 2.25c2.291 0 4.545.16 6.75.47v1.516M7.73 9.728a6.726 6.726 0 002.748 1.35m8.272-6.842V4.5c0 2.108-.966 3.99-2.48 5.228m2.48-5.492a46.32 46.32 0 012.916.52 6.003 6.003 0 01-5.395 4.972"
        />
      </svg>
    ),
  },
  {
    id: "dirigente",
    tag: "Gestão Esportiva",
    title: "Dono de Times",
    description: "Cadastre suas equipes, gerencie o elenco de atletas e comissão técnica e solicite inscrição nas competições abertas com poucos cliques.",
    ctaLabel: "Cadastrar minha equipe",
    to: "/register?perfil=DIRIGENTE",
    icon: (
      <svg className="h-6 w-6" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={1.8}>
        <path
          strokeLinecap="round"
          strokeLinejoin="round"
          d="M9 12.75L11.25 15 15 9.75m-3-7.036A11.959 11.959 0 013.598 6 11.99 11.99 0 003 9.749c0 5.592 3.824 10.29 9 11.623 5.176-1.332 9-6.03 9-11.622 0-1.31-.21-2.571-.598-3.751h-.152c-3.196 0-6.1-1.248-8.25-3.285z"
        />
      </svg>
    ),
  },
  {
    id: "arbitro",
    tag: "Arbitragem & Súmulas",
    title: "Árbitro de Partidas",
    description: "Receba escalas de jogos, valide a relação de atletas em quadra e registre placares, cartões e ocorrências diretamente na súmula oficial.",
    ctaLabel: "Atuar como árbitro",
    to: "/register?perfil=ARBITRO",
    icon: (
      <svg className="h-6 w-6" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={1.8}>
        <path
          strokeLinecap="round"
          strokeLinejoin="round"
          d="M9 12h3.75M9 15h3.75M9 18h3.75m3 .75H18a2.25 2.25 0 002.25-2.25V6.108c0-1.135-.845-2.098-1.976-2.192a48.424 48.424 0 00-1.123-.08m-5.801 0c-.065.21-.1.433-.1.664 0 .414.336.75.75.75h4.5a.75.75 0 00.75-.75 2.25 2.25 0 00-.1-.664m-5.8 0A2.251 2.251 0 0113.5 2.25H15c1.012 0 1.867.668 2.15 1.586"
        />
      </svg>
    ),
  },
  {
    id: "fa",
    tag: "Comunidade & Torcida",
    title: "Fã & Torcedor",
    description: "Acompanhe notícias das rodadas, siga seus times preferidos, receba alertas de próximas partidas e vibre com cada classificação.",
    ctaLabel: "Seguir meus times",
    to: "/register?perfil=FA",
    icon: (
      <svg className="h-6 w-6" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={1.8}>
        <path
          strokeLinecap="round"
          strokeLinejoin="round"
          d="M11.48 3.499a.562.562 0 011.04 0l2.125 5.111a.563.563 0 00.475.345l5.518.442c.499.04.701.663.321.988l-4.204 3.602a.563.563 0 00-.182.557l1.285 5.385a.562.562 0 01-.84.61l-4.725-2.885a.563.563 0 00-.586 0L6.982 20.54a.562.562 0 01-.84-.61l1.285-5.386a.562.562 0 00-.182-.557l-4.204-3.602a.563.563 0 01.321-.988l5.518-.442a.563.563 0 00.475-.345L11.48 3.5z"
        />
      </svg>
    ),
  },
];

export function LandingCtaSection() {
  return (
    <section id="participe" className="border-t border-slate-200 bg-white py-16 sm:py-20 dark:border-slate-800 dark:bg-slate-900">
      <div className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8 space-y-12">
        {/* Cabeçalho do CTA */}
        <div className="mx-auto max-w-2xl text-center space-y-3">
          <span className="mono-meta text-[11px] font-bold text-sky-600 dark:text-sky-400">Faça Parte da Arena</span>
          <h2 className="text-2xl sm:text-4xl font-extrabold tracking-tight text-slate-900 dark:text-white">Escolha como você quer entrar em campo</h2>
          <p className="text-sm sm:text-base text-slate-600 dark:text-slate-400">
            Seja organizando torneios, comandando sua equipe, apitando partidas decisivas ou apoiando da arquibancada, há um espaço dedicado para você.
          </p>
        </div>

        {/* Grid de 4 Perfis */}
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-5">
          {ROLE_CARDS.map((card) => (
            <article
              key={card.id}
              className={`flex flex-col justify-between rounded-2xl border p-6 transition-all ${
                card.highlight
                  ? "border-sky-300 bg-sky-50/40 shadow-xs dark:border-sky-500/40 dark:bg-sky-500/5"
                  : "border-slate-200 bg-slate-50/50 hover:border-slate-300 dark:border-slate-800 dark:bg-slate-950/50 dark:hover:border-slate-700"
              }`}
            >
              <div className="space-y-4">
                <div className="flex items-center justify-between">
                  <div className="flex h-11 w-11 items-center justify-center rounded-xl bg-sky-600 text-white dark:bg-sky-500 dark:text-slate-950">{card.icon}</div>
                  <span className="mono-meta text-[10px] font-bold text-sky-600 dark:text-sky-400">{card.tag}</span>
                </div>

                <div className="space-y-2">
                  <h3 className="text-lg font-bold text-slate-900 dark:text-white">{card.title}</h3>
                  <p className="text-xs sm:text-sm leading-relaxed text-slate-600 dark:text-slate-400">{card.description}</p>
                </div>
              </div>

              <div className="pt-6 mt-6 border-t border-slate-200/70 dark:border-slate-800">
                <Link
                  to={card.to}
                  className={`inline-flex w-full items-center justify-center gap-2 rounded-xl px-4 py-2.5 text-xs font-semibold transition-colors ${
                    card.highlight
                      ? "bg-sky-600 text-white hover:bg-sky-500 dark:bg-sky-500 dark:text-slate-950 dark:hover:bg-sky-400"
                      : "border border-slate-300 bg-white text-slate-800 hover:bg-slate-100 dark:border-slate-700 dark:bg-slate-900 dark:text-slate-100 dark:hover:bg-slate-800"
                  }`}
                >
                  <span>{card.ctaLabel}</span>
                  <svg className="h-3.5 w-3.5" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={2}>
                    <path strokeLinecap="round" strokeLinejoin="round" d="M13.5 4.5L21 12m0 0l-7.5 7.5M21 12H3" />
                  </svg>
                </Link>
              </div>
            </article>
          ))}
        </div>

        {/* Banner Secundário de Acesso Rápido */}
        <div className="rounded-2xl border border-slate-200 bg-slate-900 p-6 sm:p-8 text-white dark:border-slate-800 dark:bg-slate-950 flex flex-col sm:flex-row items-center justify-between gap-6">
          <div className="space-y-1 text-center sm:text-left">
            <span className="mono-meta text-[10px] font-bold text-sky-400">Já possui credenciais?</span>
            <h3 className="text-lg sm:text-xl font-bold">Acesse seu painel de controle agora mesmo</h3>
            <p className="text-xs sm:text-sm text-slate-300">Gerencie suas competições, acompanhe solicitações de inscrição e atualize resultados em tempo real.</p>
          </div>

          <div className="flex flex-wrap items-center justify-center gap-3 shrink-0">
            <Link to="/login" className="rounded-xl bg-sky-500 px-5 py-3 text-xs sm:text-sm font-bold text-slate-950 transition-colors hover:bg-sky-400">
              Entrar na Plataforma
            </Link>
            <Link
              to="/register"
              className="rounded-xl border border-slate-700 bg-slate-800/80 px-5 py-3 text-xs sm:text-sm font-semibold text-white transition-colors hover:bg-slate-800"
            >
              Criar Nova Conta
            </Link>
          </div>
        </div>
      </div>
    </section>
  );
}
