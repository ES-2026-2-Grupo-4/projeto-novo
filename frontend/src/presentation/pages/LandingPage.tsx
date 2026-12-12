import { useEffect, useState } from "react";
import { Link } from "react-router";
import { useAuth } from "../../application/contexts/AuthContext";
import { publicChampionshipService, type PublicChampionshipOverview } from "../../application/services/publicChampionshipService";
import { LandingCtaSection } from "../components/landing/LandingCtaSection";
import { LandingHeroSection } from "../components/landing/LandingHeroSection";
import { PublicChampionshipsSection } from "../components/landing/PublicChampionshipsSection";
import { ThemeToggle } from "../components/ui/ThemeToggle";

export function LandingPage() {
  const { isAuthenticated, user } = useAuth();
  const [championshipsOverview, setChampionshipsOverview] = useState<PublicChampionshipOverview[]>([]);
  const [isLoading, setIsLoading] = useState(true);

  useEffect(() => {
    let isMounted = true;

    async function loadPublicData() {
      try {
        const data = await publicChampionshipService.listActiveChampionshipsOverview();
        if (isMounted) setChampionshipsOverview(data);
      } catch {
        // Mantém a landing page acessível mesmo se a consulta falhar
      } finally {
        if (isMounted) setIsLoading(false);
      }
    }

    loadPublicData();
    return () => {
      isMounted = false;
    };
  }, []);

  const totalMatchesCount = championshipsOverview.reduce((acc, item) => acc + item.competition.partidas.length, 0);

  return (
    <div className="min-h-screen flex flex-col bg-slate-50 text-slate-900 dark:bg-slate-950 dark:text-slate-100">
      {/* Navbar Pública */}
      <header className="sticky top-0 z-30 border-b border-slate-200/80 bg-white/90 backdrop-blur-md dark:border-slate-800/80 dark:bg-slate-900/90">
        <div className="mx-auto flex h-16 max-w-7xl items-center justify-between px-4 sm:px-6 lg:px-8">
          <Link to="/" className="flex items-center gap-2.5">
            <span className="flex h-9 w-9 items-center justify-center rounded-xl bg-sky-600 font-mono text-sm font-black text-white dark:bg-sky-500 dark:text-slate-950">SG</span>
            <div className="leading-tight">
              <span className="block text-sm font-extrabold tracking-tight text-slate-900 dark:text-white">
                Arena<span className="text-sky-600 dark:text-sky-400">UFCG</span>
              </span>
              <span className="block mono-meta text-[9px] text-slate-400">Gestão Esportiva</span>
            </div>
          </Link>

          <nav aria-label="Navegação principal" className="hidden md:flex items-center gap-6 text-xs font-semibold">
            <a href="#campeonatos-ativos" className="text-slate-600 transition-colors hover:text-sky-600 dark:text-slate-300 dark:hover:text-sky-400">
              Campeonatos Ativos
            </a>
            <a href="#participe" className="text-slate-600 transition-colors hover:text-sky-600 dark:text-slate-300 dark:hover:text-sky-400">
              Como Participar
            </a>
          </nav>

          <div className="flex items-center gap-2.5">
            <ThemeToggle />

            {isAuthenticated ? (
              <Link
                to="/dashboard"
                className="inline-flex items-center gap-2 rounded-lg bg-sky-600 px-3.5 py-2 text-xs font-semibold text-white transition-colors hover:bg-sky-500 dark:bg-sky-500 dark:text-slate-950 dark:hover:bg-sky-400"
              >
                <span>Painel ({user?.nome.split(" ")[0] ?? "Conta"})</span>
              </Link>
            ) : (
              <>
                <Link
                  to="/login"
                  className="rounded-lg border border-slate-300 bg-white px-3.5 py-2 text-xs font-semibold text-slate-700 transition-colors hover:bg-slate-50 dark:border-slate-700 dark:bg-slate-800 dark:text-slate-200 dark:hover:bg-slate-700"
                >
                  Entrar
                </Link>
                <Link
                  to="/register"
                  className="rounded-lg bg-sky-600 px-3.5 py-2 text-xs font-semibold text-white transition-colors hover:bg-sky-500 dark:bg-sky-500 dark:text-slate-950 dark:hover:bg-sky-400"
                >
                  Cadastrar
                </Link>
              </>
            )}
          </div>
        </div>
      </header>

      {/* Conteúdo Principal */}
      <main className="flex-1">
        <LandingHeroSection activeCount={championshipsOverview.length} totalMatchesCount={totalMatchesCount} />

        <PublicChampionshipsSection items={championshipsOverview} isLoading={isLoading} />

        <LandingCtaSection />
      </main>

      {/* Rodapé Institucional */}
      <footer className="border-t border-slate-200 bg-slate-100/70 py-8 dark:border-slate-800 dark:bg-slate-950">
        <div className="mx-auto flex max-w-7xl flex-col sm:flex-row items-center justify-between gap-4 px-4 sm:px-6 lg:px-8 text-xs text-slate-500 dark:text-slate-400">
          <p className="font-medium">ArenaUFCG — Sistema de Gestão para Campeonatos Amadores e Universitários</p>
          <div className="flex items-center gap-4">
            <a href="#campeonatos-ativos" className="hover:text-sky-600 dark:hover:text-sky-400">
              Classificações
            </a>
            <a href="#participe" className="hover:text-sky-600 dark:hover:text-sky-400">
              Perfis de Acesso
            </a>
            <Link to="/login" className="hover:text-sky-600 dark:hover:text-sky-400">
              Acesso Restrito
            </Link>
          </div>
        </div>
      </footer>
    </div>
  );
}
