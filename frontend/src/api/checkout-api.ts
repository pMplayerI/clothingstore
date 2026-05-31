import type { Order } from "@/types/order";

const apiBaseUrl = typeof window === "undefined" ? process.env.NEXT_PUBLIC_API_BASE_URL ?? "http://localhost:8080/api" : "/api";

export async function checkout(): Promise<Order> {
  const response = await fetch(`${apiBaseUrl}/checkout`, { method: "POST", credentials: "include" });

  if (!response.ok) {
    throw new Error("Checkout failed");
  }

  return response.json();
}

export async function listOrders(): Promise<Order[]> {
  const response = await fetch(`${apiBaseUrl}/orders`, { cache: "no-store", credentials: "include" });

  if (!response.ok) {
    throw new Error("Orders request failed");
  }

  return response.json();
}

export async function getOrder(orderCode: string): Promise<Order> {
  const response = await fetch(`${apiBaseUrl}/orders/${orderCode}`, { cache: "no-store", credentials: "include" });

  if (!response.ok) {
    throw new Error("Order request failed");
  }

  return response.json();
}
