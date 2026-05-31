import type { AdminMetrics } from "@/features/admin/dashboard/types/metrics";

const apiBaseUrl = typeof window === "undefined" ? process.env.NEXT_PUBLIC_API_BASE_URL ?? "http://localhost:8080/api" : "/api";

export async function getAdminMetrics(): Promise<AdminMetrics> {
  const response = await fetch(`${apiBaseUrl}/admin/metrics`, { cache: "no-store", credentials: "include" });

  if (!response.ok) {
    throw new Error("Admin metrics request failed");
  }

  return response.json();
}
