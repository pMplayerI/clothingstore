import type { LoyaltyAccount } from "@/features/loyalty/types/loyalty";

const apiBaseUrl = typeof window === "undefined" ? process.env.NEXT_PUBLIC_API_BASE_URL ?? "http://localhost:8080/api" : "/api";

export async function getLoyaltyAccount(): Promise<LoyaltyAccount | null> {
  const response = await fetch(`${apiBaseUrl}/loyalty/me`, { cache: "no-store", credentials: "include" });

  if (response.status === 401 || response.status === 403) {
    return null;
  }

  if (!response.ok) {
    throw new Error("Loyalty request failed");
  }

  return response.json();
}
