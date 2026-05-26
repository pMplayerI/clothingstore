"use client";

import { useEffect, useState } from "react";
import Link from "next/link";
import { getCurrentUser } from "@/services/auth-service";
import { getAdminMetrics } from "@/services/admin-metrics-service";
import type { AdminMetrics } from "@/types/metrics";

function formatBytes(value: number | null) {
  if (value === null) {
    return "N/A";
  }
  return `${(value / 1024 / 1024).toFixed(1)} MB`;
}

function formatSeconds(value: number | null) {
  if (value === null) {
    return "N/A";
  }
  return `${Math.floor(value)}s`;
}

export function AdminDashboardView() {
  const [metrics, setMetrics] = useState<AdminMetrics | null>(null);
  const [error, setError] = useState("");

  useEffect(() => {
    getCurrentUser()
      .then((user) => {
        if (!user) {
          setError("Bạn cần đăng nhập admin.");
          return;
        }
        if (user.role !== "ADMIN") {
          setError("Tài khoản không có quyền admin.");
          return;
        }
        return getAdminMetrics().then(setMetrics);
      })
      .catch(() => setError("Không tải được dashboard metrics."));
  }, []);

  if (error) {
    return <p className="rounded-3xl border border-red-200 bg-red-50 p-6 text-red-700">{error}</p>;
  }

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between gap-4">
        <div>
          <h1 className="text-4xl font-semibold tracking-tight text-stone-950">Admin dashboard</h1>
          <p className="mt-2 text-stone-600">Metrics backend và worker từ Prometheus.</p>
        </div>
        <div className="flex gap-3">
          <Link href="/admin/orders" className="rounded-2xl border border-stone-200 px-4 py-3 font-semibold text-stone-950">Admin đơn hàng</Link>
          <Link href="/admin/products" className="rounded-2xl bg-stone-950 px-4 py-3 font-semibold text-white">Admin sản phẩm</Link>
        </div>
      </div>
      {!metrics ? <p className="text-stone-500">Đang tải metrics...</p> : (
        <div className="grid gap-4 md:grid-cols-2">
          {metrics.services.map((service) => (
            <div key={service.name} className="rounded-3xl border border-stone-200 bg-white p-6 shadow-sm">
              <div className="flex items-center justify-between">
                <h2 className="text-2xl font-semibold capitalize text-stone-950">{service.name}</h2>
                <span className={service.up ? "font-semibold text-emerald-700" : "font-semibold text-red-700"}>{service.up ? "UP" : "DOWN"}</span>
              </div>
              <dl className="mt-5 space-y-3 text-sm">
                <div className="flex justify-between gap-4"><dt className="text-stone-500">Uptime</dt><dd className="font-semibold text-stone-900">{formatSeconds(service.uptimeSeconds)}</dd></div>
                <div className="flex justify-between gap-4"><dt className="text-stone-500">Memory used</dt><dd className="font-semibold text-stone-900">{formatBytes(service.memoryUsedBytes)}</dd></div>
                <div className="flex justify-between gap-4"><dt className="text-stone-500">Memory max</dt><dd className="font-semibold text-stone-900">{formatBytes(service.memoryMaxBytes)}</dd></div>
                <div className="flex justify-between gap-4"><dt className="text-stone-500">HTTP requests</dt><dd className="font-semibold text-stone-900">{service.requestCount ?? "N/A"}</dd></div>
              </dl>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
