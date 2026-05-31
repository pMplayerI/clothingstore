"use client";

import { useEffect, useState } from "react";
import { useRouter } from "next/navigation";
import { getCart, removeCartItem, updateCartItem } from "@/features/cart/api/cart-api";
import { checkout } from "@/features/orders/api/checkout-api";
import { toUpdateCartItemRequest } from "@/features/cart/dtos/cart-dto";
import type { Cart } from "@/features/cart/types/cart";

export function useCart() {
  const router = useRouter();
  const [cart, setCart] = useState<Cart | null>(null);
  const [error, setError] = useState("");
  const [checkingOut, setCheckingOut] = useState(false);

  useEffect(() => {
    getCart().then(setCart).catch(() => setError("Bạn cần đăng nhập để xem giỏ hàng."));
  }, []);

  async function refreshCart() {
    try {
      setCart(await getCart());
    } catch {
      setCart(null);
    }
  }

  async function update(variantId: number, quantity: number) {
    try {
      setCart(await updateCartItem(variantId, toUpdateCartItemRequest(quantity)));
    } catch {
      setError("Không cập nhật được giỏ hàng.");
    }
  }

  async function remove(variantId: number) {
    setCart(await removeCartItem(variantId));
  }

  async function submitCheckout() {
    try {
      setCheckingOut(true);
      setError("");
      const order = await checkout();
      setCart({ userId: cart?.userId ?? 0, items: [], total: 0 });
      router.push(`/orders/${order.orderCode}`);
    } catch (exception) {
      await refreshCart();
      setError(exception instanceof Error ? exception.message : "Không checkout được giỏ hàng. Vui lòng thử lại.");
      setCheckingOut(false);
    }
  }

  return { cart, error, checkingOut, update, remove, submitCheckout };
}
