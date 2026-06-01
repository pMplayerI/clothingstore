"use client";

import { useEffect, useState } from "react";
import { getAdminMetrics } from "@/features/admin/dashboard/api/admin-metrics-api";
import { requireAdmin } from "@/features/auth/hooks/use-admin-auth";
import type { AdminMetrics } from "@/features/admin/dashboard/types/metrics";

const REFRESH_INTERVAL_MS = 30000;

export function useAdminDashboard() {
  const [metrics, setMetrics] = useState<AdminMetrics | null>(null);
  const [error, setError] = useState("");

  useEffect(() => {
    let isMounted = true;

    async function loadMetrics() {
      try {
        await requireAdmin();
        const nextMetrics = await getAdminMetrics();
        if (!isMounted) {
          return;
        }
        setMetrics(nextMetrics);
        setError("");
      } catch (exception) {
        if (!isMounted) {
          return;
        }
        setError(exception instanceof Error ? exception.message : "Không tải được dashboard metrics.");
      }
    }

    loadMetrics();
    const refreshInterval = window.setInterval(loadMetrics, REFRESH_INTERVAL_MS);

    return () => {
      isMounted = false;
      window.clearInterval(refreshInterval);
    };
  }, []);

  return { metrics, error };
}
