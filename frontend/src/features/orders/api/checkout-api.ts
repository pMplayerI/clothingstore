import type { Order } from "@/features/orders/types/order";

const apiBaseUrl = typeof window === "undefined" ? process.env.NEXT_PUBLIC_API_BASE_URL ?? "http://localhost:8080/api" : "/api";

export async function checkout(): Promise<Order> {
  const response = await fetch(`${apiBaseUrl}/checkout`, { method: "POST", credentials: "include" });

  if (response.status === 401 || response.status === 403) {
    throw new Error("Bạn cần đăng nhập để checkout giỏ hàng.");
  }

  if (response.status === 400) {
    throw new Error("Giỏ hàng có sản phẩm không còn khả dụng hoặc vượt quá tồn kho. Vui lòng kiểm tra lại giỏ hàng.");
  }

  if (!response.ok) {
    throw new Error("Không checkout được giỏ hàng. Vui lòng thử lại.");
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
