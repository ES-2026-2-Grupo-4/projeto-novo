import { useAuth } from "../../application/contexts/AuthContext";
import { DashboardLayout } from "../components/dashboard/DashboardLayout";
import { ManagerDashboardView } from "../components/dashboard/ManagerDashboardView";
import { OrganizerDashboardView } from "../components/dashboard/OrganizerDashboardView";

export function DashboardPage() {
  const { user } = useAuth();

  if (user?.perfil === "ORGANIZADOR") {
    return <OrganizerDashboardView />;
  }

  if (user?.perfil === "DIRIGENTE") {
    return <ManagerDashboardView />;
  }

  return (
    <DashboardLayout>
      <section className="rounded-2xl border border-dashed border-slate-300 bg-white p-8 text-center dark:border-slate-800 dark:bg-slate-900">
        <span className="mono-meta text-[11px] font-semibold text-sky-600 dark:text-sky-400">Painel em Construção</span>
        <h2 className="mt-2 text-lg font-bold text-slate-900 dark:text-white">
          Área do perfil {user?.perfil ?? "Usuário"}
        </h2>
        <p className="mx-auto mt-1.5 max-w-md text-sm text-slate-500 dark:text-slate-400">
          As funcionalidades específicas deste perfil serão disponibilizadas nas próximas etapas.
        </p>
      </section>
    </DashboardLayout>
  );
}
