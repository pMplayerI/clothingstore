"use client";

import { useEffect, useState } from "react";
import { getAdminMetrics } from "@/api/admin-metrics-api";
import { requireAdmin } from "@/hooks/use-admin-auth";
import type { AdminMetrics } from "@/types/metrics";

export function useAdminDashboard() {
  const [metrics, setMetrics] = useState<AdminMetrics | null>(null);
  const [error, setError] = useState("");

  useEffect(() => {
    requireAdmin()
      .then(() => getAdminMetrics())
      .then(setMetrics)
      .catch((exception) => setError(exception instanceof Error ? exception.message : "Không tải được dashboard metrics."));
  }, []);

  return { metrics, error };
}
