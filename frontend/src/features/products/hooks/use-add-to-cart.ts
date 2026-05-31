"use client";

import { useState } from "react";
import { addCartItem } from "@/features/cart/api/cart-api";
import { toAddCartItemRequest } from "@/features/cart/dtos/cart-dto";
import type { ProductVariant } from "@/features/products/types/product";

export function useAddToCart(productSlug: string, variants: ProductVariant[]) {
  const [variantId, setVariantId] = useState(variants[0]?.id ?? 0);
  const [quantity, setQuantity] = useState(1);
  const [message, setMessage] = useState("");

  async function add() {
    setMessage("");
    try {
      await addCartItem(toAddCartItemRequest(productSlug, variantId, quantity));
      setMessage("Đã thêm vào giỏ hàng.");
      window.dispatchEvent(new Event("cart-changed"));
    } catch {
      setMessage("Cần đăng nhập hoặc số lượng không hợp lệ.");
    }
  }

  return { variantId, setVariantId, quantity, setQuantity, message, add };
}
