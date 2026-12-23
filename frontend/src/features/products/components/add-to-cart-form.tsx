"use client";

import Link from "next/link";
import { useAddToCart } from "@/features/products/hooks/use-add-to-cart";
import type { ProductVariant } from "@/features/products/types/product";

type AddToCartFormProps = {
  productSlug: string;
  variants: ProductVariant[];
};

export function AddToCartForm({ productSlug, variants }: AddToCartFormProps) {
  const { variantId, setVariantId, quantity, setQuantity, message, add } = useAddToCart(productSlug, variants);
  const hasVariants = variants.length > 0;

  return (
    <div className="space-y-5 rounded-[2rem] border border-stone-950/10 bg-white/85 p-5 shadow-xl shadow-stone-950/5 backdrop-blur">
      <div className="space-y-2">
        <label className="text-xs font-bold uppercase tracking-[0.25em] text-stone-600" htmlFor="variant">Size / Color</label>
        <select id="variant" value={variantId} disabled={!hasVariants} onChange={(event) => setVariantId(Number(event.target.value))} className="w-full rounded-2xl border border-stone-950/10 bg-white px-4 py-3 text-sm font-semibold text-stone-950 disabled:text-stone-400">
          {hasVariants ? variants.map((variant) => (
            <option key={variant.id} value={variant.id}>Size {variant.size} · {variant.color} · còn {variant.stockQuantity}</option>
          )) : <option value={0}>Không có variant đang bán</option>}
        </select>
      </div>
      <div className="space-y-2">
        <label className="text-xs font-bold uppercase tracking-[0.25em] text-stone-600" htmlFor="quantity">Quantity</label>
        <input id="quantity" type="number" min="1" value={quantity} onChange={(event) => setQuantity(Number(event.target.value))} className="w-full rounded-2xl border border-stone-950/10 bg-white px-4 py-3 text-sm font-semibold text-stone-950" />
      </div>
      <button type="button" onClick={add} disabled={!hasVariants} className="w-full rounded-full bg-stone-950 px-5 py-4 text-sm font-black uppercase tracking-[0.2em] text-white transition hover:bg-stone-800 disabled:bg-stone-400">
        {hasVariants ? "Thêm vào giỏ hàng" : "Tạm hết hàng"}
      </button>
      {message ? <p role="status" className="text-sm leading-6 text-stone-600">{message} <Link className="font-bold text-stone-950 underline underline-offset-4" href="/cart">Xem giỏ</Link></p> : null}
      <div className="grid gap-2 text-xs uppercase tracking-[0.18em] text-stone-600 sm:grid-cols-2">
        <p className="rounded-2xl bg-stone-100 p-3">COD payment</p>
        <p className="rounded-2xl bg-stone-100 p-3">Loyalty points</p>
      </div>
    </div>
  );
}
