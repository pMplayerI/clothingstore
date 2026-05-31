export type MetricValue = {
  label: string;
  value: number | null;
  unit: "boolean" | "bytes" | "count" | "seconds" | string;
};

export type ServiceMetrics = {
  name: string;
  category: string;
  up: boolean;
  metrics: MetricValue[];
};

export type AdminMetricsSummary = {
  totalServices: number;
  upServices: number;
  downServices: number;
  lastReloadSuccess: number | null;
};

export type AdminMetrics = {
  summary: AdminMetricsSummary;
  services: ServiceMetrics[];
};
