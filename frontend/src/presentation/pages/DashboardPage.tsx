import { useAuth } from "../../application/contexts/AuthContext";
import { ManagerDashboardView } from "../components/dashboard/ManagerDashboardView";
import { OrganizerDashboardView } from "../components/dashboard/OrganizerDashboardView";
import { RefereeDashboardView } from "../components/dashboard/RefereeDashboardView";
import { DashboardPlaceholder } from "./DashboardPlaceholder";

export function DashboardPage() {
  const { role } = useAuth();

  if (role === "DIRIGENTE") {
    return <ManagerDashboardView />;
  }

  if (role === "ORGANIZADOR") {
    return <OrganizerDashboardView />;
  }

  if (role === "ARBITRO") {
    return <RefereeDashboardView />;
  }

  return <DashboardPlaceholder />;
}
