import { createContext, useContext, useEffect, useState, type ReactNode } from "react";
import type { LoginDTO, User, VerifyAccountDTO } from "../../domain/auth.types";
import { authService } from "../services/authService";

interface AuthContextData {
  user: User | null;
  isAuthenticated: boolean;
  isLoading: boolean;
  signIn: (credentials: LoginDTO) => Promise<void>;
  verifyAndSignIn: (payload: VerifyAccountDTO) => Promise<void>;
  signOut: () => void;
}

const AuthContext = createContext<AuthContextData | undefined>(undefined);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<User | null>(null);
  const [isLoading, setIsLoading] = useState(true);

  useEffect(() => {
    async function restoreSession() {
      const token = localStorage.getItem("@arena:token");
      if (!token) {
        setIsLoading(false);
        return;
      }

      try {
        const profile = await authService.getProfile();
        setUser(profile);
      } catch {
        localStorage.removeItem("@arena:token");
        setUser(null);
      } finally {
        setIsLoading(false);
      }
    }

    restoreSession();
  }, []);

  async function signIn(credentials: LoginDTO) {
    const { token, user: loggedUser } = await authService.login(credentials);
    localStorage.setItem("@arena:token", token);
    setUser(loggedUser);
  }

  async function verifyAndSignIn(payload: VerifyAccountDTO) {
    const { token, user: verifiedUser } = await authService.verifyAccount(payload);
    localStorage.setItem("@arena:token", token);
    setUser(verifiedUser);
  }

  function signOut() {
    localStorage.removeItem("@arena:token");
    setUser(null);
  }

  return (
    <AuthContext.Provider
      value={{
        user,
        isAuthenticated: Boolean(user),
        isLoading,
        signIn,
        verifyAndSignIn,
        signOut,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) throw new Error("useAuth deve ser usado dentro de AuthProvider");
  return context;
}
