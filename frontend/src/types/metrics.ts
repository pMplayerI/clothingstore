export type ServiceMetrics = {
  name: string;
  up: boolean;
  uptimeSeconds: number | null;
  memoryUsedBytes: number | null;
  memoryMaxBytes: number | null;
  requestCount: number | null;
};

export type AdminMetrics = {
  services: ServiceMetrics[];
};
