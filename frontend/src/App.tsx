import { BrowserRouter, Navigate, Route, Routes } from "react-router";
import { AuthProvider } from "./application/contexts/AuthContext";
import { ThemeProvider } from "./application/contexts/ThemeContext";
import { CreateAthletePage } from "./presentation/pages/CreateAthletePage";
import { CreateTeamPage } from "./presentation/pages/CreateTeamPage";
import { CreateStaffPage } from "./presentation/pages/CreateStaffPage";
import { ChampionshipDetailsPage } from "./presentation/pages/ChampionshipDetailsPage";
import { CreateChampionshipPage } from "./presentation/pages/CreateChampionshipPage";
import { TeamChampionshipRegistrationPage } from "./presentation/pages/TeamChampionshipRegistrationPage";
import { TeamDetailsPage } from "./presentation/pages/TeamDetailsPage";
import { DashboardPage } from "./presentation/pages/DashboardPage";
import { ForgotPasswordPage } from "./presentation/pages/ForgotPasswordPage";
import { LoginPage } from "./presentation/pages/LoginPage";
import { RegisterPage } from "./presentation/pages/RegisterPage";
import { VerifyAccountPage } from "./presentation/pages/VerifyAccountPage";
import { ProtectedRoute } from "./presentation/routes/ProtectedRoute";
import { LandingPage } from "./presentation/pages/LandingPage";
import { MatchScoresheetPage } from "./presentation/pages/MatchScoresheetPage";
import { CreateScoresheetPage } from "./presentation/pages/CreateScoresheetPage";

export function App() {
  return (
    <ThemeProvider>
      <AuthProvider>
        <BrowserRouter>
          <Routes>
            {/* Nova página padrão disponível de forma pública */}
            <Route path="/" element={<LandingPage />} />

            {/* Rotas Públicas */}
            <Route path="/login" element={<LoginPage />} />
            <Route path="/cadastro" element={<RegisterPage />} />
            <Route path="/verificar-conta" element={<VerifyAccountPage />} />
            <Route path="/redefinir-senha" element={<ForgotPasswordPage />} />

            {/* Rotas Protegidas (qualquer usuário autenticado) */}
            <Route element={<ProtectedRoute />}>
              <Route path="/dashboard" element={<DashboardPage />} />
              <Route path="/campeonatos/:id" element={<ChampionshipDetailsPage />} />
              <Route path="/times/:id" element={<TeamDetailsPage />} />
              <Route path="/partidas/:matchId/sumula" element={<MatchScoresheetPage />} />

              {/* Rotas exclusivas de DIRIGENTE */}
              <Route element={<ProtectedRoute allowedRoles={["DIRIGENTE"]} />}>
                <Route path="/times/novo" element={<CreateTeamPage />} />
                <Route path="/atletas/novo" element={<CreateAthletePage />} />
                <Route path="/staff/novo" element={<CreateStaffPage />} />
                <Route path="/times/:id/inscrever" element={<TeamChampionshipRegistrationPage />} />
              </Route>

              {/* Rotas exclusivas de ORGANIZADOR */}
              <Route element={<ProtectedRoute allowedRoles={["ORGANIZADOR"]} />}>
                <Route path="/campeonatos/novo" element={<CreateChampionshipPage />} />
              </Route>

              {/* Rotas exclusivas de ARBITRO */}
              <Route element={<ProtectedRoute allowedRoles={["ARBITRO"]} />}>
                <Route path="/sumulas/nova" element={<CreateScoresheetPage />} />
              </Route>
            </Route>

            {/* Fallback */}
            <Route path="*" element={<Navigate to="/" replace />} />
          </Routes>
        </BrowserRouter>
      </AuthProvider>
    </ThemeProvider>
  );
}

export default App;
