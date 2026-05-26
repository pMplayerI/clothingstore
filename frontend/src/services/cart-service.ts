import type { Cart } from "@/types/cart";

const apiBaseUrl = typeof window === "undefined" ? process.env.NEXT_PUBLIC_API_BASE_URL ?? "http://localhost:8080/api" : "/api";

export async function getCart(): Promise<Cart> {
  const response = await fetch(`${apiBaseUrl}/cart`, { cache: "no-store", credentials: "include" });

  if (!response.ok) {
    throw new Error("Cart request failed");
  }

  return response.json();
}

export async function addCartItem(productSlug: string, variantId: number, quantity: number): Promise<Cart> {
  const response = await fetch(`${apiBaseUrl}/cart/items`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    credentials: "include",
    body: JSON.stringify({ productSlug, variantId, quantity }),
  });

  if (!response.ok) {
    throw new Error("Add cart item failed");
  }

  return response.json();
}

export async function updateCartItem(variantId: number, quantity: number): Promise<Cart> {
  const response = await fetch(`${apiBaseUrl}/cart/items/${variantId}`, {
    method: "PUT",
    headers: { "Content-Type": "application/json" },
    credentials: "include",
    body: JSON.stringify({ quantity }),
  });

  if (!response.ok) {
    throw new Error("Update cart item failed");
  }

  return response.json();
}

export async function removeCartItem(variantId: number): Promise<Cart> {
  const response = await fetch(`${apiBaseUrl}/cart/items/${variantId}`, { method: "DELETE", credentials: "include" });

  if (!response.ok) {
    throw new Error("Remove cart item failed");
  }

  return response.json();
}
