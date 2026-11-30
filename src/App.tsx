import { BrowserRouter, Navigate, Route, Routes } from "react-router-dom";
import { AuthProvider } from "./application/contexts/AuthContext";
import { ThemeProvider } from "./application/contexts/ThemeContext";
import { DashboardPlaceholder } from "./presentation/pages/DashboardPlaceholder";
import { ForgotPasswordPage } from "./presentation/pages/ForgotPasswordPage";
import { LoginPage } from "./presentation/pages/LoginPage";
import { RegisterPage } from "./presentation/pages/RegisterPage";
import { VerifyAccountPage } from "./presentation/pages/VerifyAccountPage";
import { ProtectedRoute } from "./presentation/routes/ProtectedRoute";

export function App() {
  return (
    <ThemeProvider>
      <AuthProvider>
        <BrowserRouter>
          <Routes>
            {/* Rotas Públicas */}
            <Route path="/login" element={<LoginPage />} />
            <Route path="/cadastro" element={<RegisterPage />} />
            <Route path="/verificar-conta" element={<VerifyAccountPage />} />
            <Route path="/redefinir-senha" element={<ForgotPasswordPage />} />

            {/* Rotas Protegidas */}
            <Route element={<ProtectedRoute />}>
              <Route path="/dashboard" element={<DashboardPlaceholder />} />
            </Route>

            {/* Fallback */}
            <Route path="*" element={<Navigate to="/login" replace />} />
          </Routes>
        </BrowserRouter>
      </AuthProvider>
    </ThemeProvider>
  );
}

export default App;
