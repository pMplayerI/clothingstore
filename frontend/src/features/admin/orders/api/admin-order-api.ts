import type { Order } from "@/features/orders/types/order";

const apiBaseUrl = typeof window === "undefined" ? process.env.NEXT_PUBLIC_API_BASE_URL ?? "http://localhost:8080/api" : "/api";

export async function listAdminOrders(): Promise<Order[]> {
  const response = await fetch(`${apiBaseUrl}/admin/orders`, { cache: "no-store", credentials: "include" });

  if (!response.ok) {
    throw new Error("Admin orders request failed");
  }

  return response.json();
}

export async function getAdminOrder(orderCode: string): Promise<Order> {
  const response = await fetch(`${apiBaseUrl}/admin/orders/${orderCode}`, { cache: "no-store", credentials: "include" });

  if (!response.ok) {
    throw new Error("Admin order request failed");
  }

  return response.json();
}
