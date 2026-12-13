import { createContext, useContext, useEffect, useState, type ReactNode } from "react";
import type { LoginDTO, User, UserRole, VerifyAccountDTO } from "../../domain/auth.types";
import { extractRoleFromJwt, isJwtExpired } from "../../infrastructure/auth/jwtDecoder";
import { authService } from "../services/authService";

export const TOKEN_SESSION_KEY = "@arena:token";
export const ROLE_SESSION_KEY = "@arena:role";

interface AuthContextData {
  user: User | null;
  role: UserRole | null;
  isAuthenticated: boolean;
  isLoading: boolean;
  signIn: (credentials: LoginDTO) => Promise<void>;
  verifyAndSignIn: (payload: VerifyAccountDTO) => Promise<void>;
  signOut: () => void;
}

const AuthContext = createContext<AuthContextData | undefined>(undefined);

function persistSession(token: string, fallbackRole?: UserRole): UserRole | null {
  const resolvedRole = extractRoleFromJwt(token) ?? fallbackRole ?? null;

  sessionStorage.setItem(TOKEN_SESSION_KEY, token);
  if (resolvedRole) {
    sessionStorage.setItem(ROLE_SESSION_KEY, resolvedRole);
  } else {
    sessionStorage.removeItem(ROLE_SESSION_KEY);
  }

  return resolvedRole;
}

function clearSession() {
  sessionStorage.removeItem(TOKEN_SESSION_KEY);
  sessionStorage.removeItem(ROLE_SESSION_KEY);
  localStorage.removeItem(TOKEN_SESSION_KEY);
}

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<User | null>(null);
  const [role, setRole] = useState<UserRole | null>(() => sessionStorage.getItem(ROLE_SESSION_KEY) as UserRole | null);
  const [isLoading, setIsLoading] = useState(true);

  useEffect(() => {
    async function restoreSession() {
      const token = sessionStorage.getItem(TOKEN_SESSION_KEY);
      if (!token || isJwtExpired(token)) {
        clearSession();
        setUser(null);
        setRole(null);
        setIsLoading(false);
        return;
      }

      const jwtRole = extractRoleFromJwt(token);
      if (jwtRole) {
        sessionStorage.setItem(ROLE_SESSION_KEY, jwtRole);
        setRole(jwtRole);
      }

      try {
        const profile = await authService.getProfile();
        const effectiveRole = jwtRole ?? profile.perfil;
        sessionStorage.setItem(ROLE_SESSION_KEY, effectiveRole);
        setRole(effectiveRole);
        setUser({ ...profile, perfil: effectiveRole });
      } catch {
        clearSession();
        setUser(null);
        setRole(null);
      } finally {
        setIsLoading(false);
      }
    }

    restoreSession();
  }, []);

  async function signIn(credentials: LoginDTO) {
    const { token, user: loggedUser } = await authService.login(credentials);
    const resolvedRole = persistSession(token, loggedUser.perfil);
    setRole(resolvedRole);
    setUser(resolvedRole ? { ...loggedUser, perfil: resolvedRole } : loggedUser);
  }

  async function verifyAndSignIn(payload: VerifyAccountDTO) {
    const { token, user: verifiedUser } = await authService.verifyAccount(payload);
    const resolvedRole = persistSession(token, verifiedUser.perfil);
    setRole(resolvedRole);
    setUser(resolvedRole ? { ...verifiedUser, perfil: resolvedRole } : verifiedUser);
  }

  function signOut() {
    clearSession();
    setUser(null);
    setRole(null);
  }

  return (
    <AuthContext.Provider
      value={{
        user,
        role,
        isAuthenticated: Boolean(user && role),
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
