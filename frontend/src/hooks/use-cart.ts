"use client";

import { useEffect, useState } from "react";
import { useRouter } from "next/navigation";
import { getCart, removeCartItem, updateCartItem } from "@/api/cart-api";
import { checkout } from "@/api/checkout-api";
import { toUpdateCartItemRequest } from "@/dtos/cart-dto";
import type { Cart } from "@/types/cart";

export function useCart() {
  const router = useRouter();
  const [cart, setCart] = useState<Cart | null>(null);
  const [error, setError] = useState("");
  const [checkingOut, setCheckingOut] = useState(false);

  useEffect(() => {
    getCart().then(setCart).catch(() => setError("Bạn cần đăng nhập để xem giỏ hàng."));
  }, []);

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
      const order = await checkout();
      router.push(`/orders/${order.orderCode}`);
    } catch {
      setError("Không checkout được giỏ hàng.");
      setCheckingOut(false);
    }
  }

  return { cart, error, checkingOut, update, remove, submitCheckout };
}
