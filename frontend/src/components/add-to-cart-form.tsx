"use client";

import { useState } from "react";
import Link from "next/link";
import { addCartItem } from "@/services/cart-service";
import type { ProductVariant } from "@/types/product";

type AddToCartFormProps = {
  productSlug: string;
  variants: ProductVariant[];
};

export function AddToCartForm({ productSlug, variants }: AddToCartFormProps) {
  const [variantId, setVariantId] = useState(variants[0]?.id ?? 0);
  const [quantity, setQuantity] = useState(1);
  const [message, setMessage] = useState("");

  async function add() {
    setMessage("");
    try {
      await addCartItem(productSlug, variantId, quantity);
      setMessage("Đã thêm vào giỏ hàng.");
    } catch {
      setMessage("Cần đăng nhập hoặc số lượng không hợp lệ.");
    }
  }

  return (
    <div className="space-y-4 rounded-3xl border border-stone-200 bg-white p-4">
      <select value={variantId} onChange={(event) => setVariantId(Number(event.target.value))} className="w-full rounded-2xl border border-stone-200 px-4 py-3">
        {variants.map((variant) => (
          <option key={variant.id} value={variant.id}>Size {variant.size} · {variant.color} · còn {variant.stockQuantity}</option>
        ))}
      </select>
      <input type="number" min="1" value={quantity} onChange={(event) => setQuantity(Number(event.target.value))} className="w-full rounded-2xl border border-stone-200 px-4 py-3" />
      <button type="button" onClick={add} className="w-full rounded-2xl bg-stone-950 px-4 py-3 font-semibold text-white">Thêm vào giỏ hàng</button>
      {message ? <p className="text-sm text-stone-600">{message} <Link className="font-semibold" href="/cart">Xem giỏ</Link></p> : null}
    </div>
  );
}
