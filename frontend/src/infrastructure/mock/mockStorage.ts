import { DEFAULT_STORE } from "./mockSeed";
import type { MockStore } from "./mockTypes";

const STORAGE_KEY = "@arena:mock_db_v1";

export const delay = (ms = 350) => new Promise((res) => setTimeout(res, ms));

export function readStore(): MockStore {
  const raw = localStorage.getItem(STORAGE_KEY);
  if (!raw) {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(DEFAULT_STORE));
    return structuredClone(DEFAULT_STORE);
  }
  try {
    const parsed = JSON.parse(raw) as Partial<MockStore>;
    return {
      users: parsed.users ?? structuredClone(DEFAULT_STORE.users),
      teams: parsed.teams ?? structuredClone(DEFAULT_STORE.teams),
      athletes: parsed.athletes ?? structuredClone(DEFAULT_STORE.athletes),
      staff: parsed.staff ?? structuredClone(DEFAULT_STORE.staff),
      championships: parsed.championships ?? structuredClone(DEFAULT_STORE.championships),
      registrations: parsed.registrations ?? structuredClone(DEFAULT_STORE.registrations),
      matches: parsed.matches ?? structuredClone(DEFAULT_STORE.matches),
      scoresheets: parsed.scoresheets ?? [],
    };
  } catch {
    return structuredClone(DEFAULT_STORE);
  }
}

export function writeStore(store: MockStore): void {
  localStorage.setItem(STORAGE_KEY, JSON.stringify(store));
}

export function getCurrentUserIdFromToken(): string {
  const token = localStorage.getItem("@arena:token") ?? "";
  // Formato do token mock: "mock-token::<userId>"
  const parts = token.split("::");
  return parts[1] || "usr-dirigente-01";
}