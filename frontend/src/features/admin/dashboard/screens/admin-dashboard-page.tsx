"use client";

import { AdminPageHeader } from "@/features/admin/shared/components/AdminPageHeader";
import { useAdminDashboard } from "@/features/admin/dashboard/hooks/use-admin-dashboard";
import type { MetricValue, ServiceMetrics } from "@/features/admin/dashboard/types/metrics";

function formatBytes(value: number | null) {
  if (value === null) {
    return "N/A";
  }
  const units = ["B", "KB", "MB", "GB", "TB"];
  let unitIndex = 0;
  let currentValue = value;
  while (currentValue >= 1024 && unitIndex < units.length - 1) {
    currentValue /= 1024;
    unitIndex += 1;
  }
  return `${currentValue.toFixed(unitIndex === 0 ? 0 : 1)} ${units[unitIndex]}`;
}

function formatMetric(metric: MetricValue) {
  if (metric.value === null) {
    return "N/A";
  }
  if (metric.unit === "bytes") {
    return formatBytes(metric.value);
  }
  if (metric.unit === "seconds") {
    if (metric.value < 1) {
      return `${Math.round(metric.value * 1000)} ms`;
    }
    return `${metric.value.toFixed(1)}s`;
  }
  if (metric.unit === "boolean") {
    return metric.value > 0 ? "Yes" : "No";
  }
  return Number.isInteger(metric.value) ? metric.value.toLocaleString("vi-VN") : metric.value.toFixed(2);
}

function servicesByCategory(services: ServiceMetrics[]) {
  return services.reduce<Record<string, ServiceMetrics[]>>((groups, service) => {
    groups[service.category] = groups[service.category] ?? [];
    groups[service.category].push(service);
    return groups;
  }, {});
}

export function AdminDashboardView() {
  const { metrics, error } = useAdminDashboard();

  if (error) {
    return <p role="alert" className="rounded-[2rem] border border-red-200 bg-red-50 p-6 text-red-700">{error}</p>;
  }

  const groupedServices = metrics ? servicesByCategory(metrics.services) : {};

  return (
    <div className="space-y-8">
      <AdminPageHeader
        activeSection="dashboard"
        eyebrow="Operations"
        title="Admin dashboard"
        description="Prometheus giám sát frontend, NGINX, backend API, worker, MariaDB, Redis, Kafka, MinIO và các ops UI nội bộ."
      />

      {!metrics ? <p className="rounded-[2rem] border border-stone-950/10 bg-white/80 p-6 text-stone-600">Đang tải metrics...</p> : (
        <>
          <div className="grid gap-4 md:grid-cols-4">
            <div className="rounded-[2rem] border border-stone-950/10 bg-white/85 p-5 shadow-xl shadow-stone-950/5">
              <p className="text-xs font-bold uppercase tracking-[0.25em] text-stone-600">Services</p>
              <p className="mt-3 text-4xl font-black text-stone-950">{metrics.summary.totalServices}</p>
            </div>
            <div className="rounded-[2rem] border border-emerald-200 bg-emerald-50 p-5 shadow-xl shadow-emerald-950/5">
              <p className="text-xs font-bold uppercase tracking-[0.25em] text-emerald-700">Up</p>
              <p className="mt-3 text-4xl font-black text-emerald-900">{metrics.summary.upServices}</p>
            </div>
            <div className="rounded-[2rem] border border-red-200 bg-red-50 p-5 shadow-xl shadow-red-950/5">
              <p className="text-xs font-bold uppercase tracking-[0.25em] text-red-700">Down</p>
              <p className="mt-3 text-4xl font-black text-red-900">{metrics.summary.downServices}</p>
            </div>
            <div className="rounded-[2rem] border border-stone-950/10 bg-white/85 p-5 shadow-xl shadow-stone-950/5">
              <p className="text-xs font-bold uppercase tracking-[0.25em] text-stone-600">Prom reload</p>
              <p className="mt-3 text-2xl font-black text-stone-950">{metrics.summary.lastReloadSuccess === null ? "N/A" : metrics.summary.lastReloadSuccess > 0 ? "OK" : "FAILED"}</p>
            </div>
          </div>

          {Object.entries(groupedServices).map(([category, services]) => (
            <section key={category} className="space-y-4">
              <div>
                <p className="text-xs font-bold uppercase tracking-[0.3em] text-stone-600">{category}</p>
                <h2 className="mt-2 text-3xl font-black uppercase tracking-[-0.06em] text-stone-950">Service metrics</h2>
              </div>
              <div className="grid gap-5 md:grid-cols-2 xl:grid-cols-3">
                {services.map((service) => (
                  <div key={service.name} className="rounded-[2rem] border border-stone-950/10 bg-white/85 p-6 shadow-xl shadow-stone-950/5">
                    <div className="flex flex-wrap items-center justify-between gap-4">
                      <h3 className="min-w-0 text-2xl [overflow-wrap:anywhere] font-black uppercase tracking-[-0.06em] text-stone-950">{service.name}</h3>
                      <span className={service.up ? "rounded-full bg-emerald-100 px-4 py-2 text-xs font-black uppercase tracking-[0.2em] text-emerald-800" : "rounded-full bg-red-100 px-4 py-2 text-xs font-black uppercase tracking-[0.2em] text-red-800"}>{service.up ? "UP" : "DOWN"}</span>
                    </div>
                    <dl className="mt-6 grid gap-3 text-sm">
                      {service.metrics.map((metric) => (
                        <div key={metric.label} className="flex justify-between gap-4 rounded-2xl bg-stone-100 p-3">
                          <dt className="text-stone-600">{metric.label}</dt>
                          <dd className="min-w-0 text-right [overflow-wrap:anywhere] font-bold text-stone-900">{formatMetric(metric)}</dd>
                        </div>
                      ))}
                    </dl>
                  </div>
                ))}
              </div>
            </section>
          ))}
        </>
      )}
    </div>
  );
}
