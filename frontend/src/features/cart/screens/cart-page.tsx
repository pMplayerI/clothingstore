"use client";

import Link from "next/link";
import { useCart } from "@/features/cart/hooks/use-cart";

function formatPrice(price: number) {
  return new Intl.NumberFormat("vi-VN", { style: "currency", currency: "VND", maximumFractionDigits: 0 }).format(price);
}

export function CartView() {
  const { cart, error, checkingOut, update, remove, submitCheckout } = useCart();

  const isAuthError = error.includes("đăng nhập");

  if (!cart && error) {
    return <p role="alert" className="rounded-[2rem] border border-red-200 bg-red-50 p-6 text-red-700">{error} {isAuthError ? <Link className="font-bold underline underline-offset-4" href="/login">Đăng nhập</Link> : null}</p>;
  }

  if (!cart) {
    return <p className="rounded-[2rem] border border-stone-950/10 bg-white/80 p-6 text-stone-600">Đang tải giỏ hàng...</p>;
  }

  return (
    <div className="grid gap-8 lg:grid-cols-[1fr_380px]">
      <section className="space-y-4">
        {error ? <p role="alert" className="rounded-[2rem] border border-red-200 bg-red-50 p-6 text-red-700">{error}</p> : null}
        {cart.items.length === 0 ? (
          <div className="rounded-[2rem] border border-stone-950/10 bg-white/80 p-8 text-stone-600">
            <p className="text-2xl font-black uppercase tracking-[-0.04em] text-stone-950">Giỏ hàng trống</p>
            <Link href="/#catalog" className="mt-4 inline-flex rounded-full bg-stone-950 px-5 py-3 text-xs font-bold uppercase tracking-[0.2em] text-white">Tiếp tục mua sắm</Link>
          </div>
        ) : null}
        {cart.items.map((item) => (
          <div key={item.variantId} className="grid gap-5 rounded-[2rem] border border-stone-950/10 bg-white/85 p-4 shadow-xl shadow-stone-950/5 sm:grid-cols-[140px_1fr_auto]">
            {item.imageUrl ? <img src={item.imageUrl} alt={item.productName} className="aspect-[3/4] w-full rounded-[1.5rem] object-cover" /> : <div className="aspect-[3/4] rounded-[1.5rem] bg-stone-100" />}
            <div className="space-y-2 py-2">
              <Link href={`/products/${item.productSlug}`} className="inline-block text-xl font-black uppercase tracking-[-0.04em] text-stone-950">{item.productName}</Link>
              <p className="text-sm uppercase tracking-[0.18em] text-stone-600">Size {item.size} · {item.color}</p>
              <p className="font-bold text-stone-800">{formatPrice(item.unitPrice)}</p>
            </div>
            <div className="flex items-center gap-3 sm:flex-col sm:items-end sm:justify-between">
              <input
                type="number"
                aria-label={`Số lượng ${item.productName}`}
                min="1"
                max={item.stockQuantity}
                value={item.quantity}
                onChange={(event) => update(item.variantId, Number(event.target.value))}
                className="w-20 rounded-2xl border border-stone-950/10 bg-white px-3 py-2 text-center font-bold"
              />
              <button aria-label={`Remove ${item.productName}`} onClick={() => remove(item.variantId)} className="rounded-full border border-stone-950/10 px-4 py-2 text-xs font-bold uppercase tracking-[0.18em] text-stone-700 transition hover:border-stone-950">Remove</button>
            </div>
          </div>
        ))}
      </section>

      <aside className="lg:sticky lg:top-32 lg:self-start">
        <div className="space-y-6 rounded-[2.25rem] border border-stone-950/10 bg-stone-950 p-6 text-white shadow-2xl shadow-stone-950/20">
          <div>
            <p className="text-xs font-bold uppercase tracking-[0.3em] text-stone-400">Order summary</p>
            <p className="mt-3 text-4xl font-black tracking-[-0.06em]">{formatPrice(cart.total)}</p>
            <p className="mt-2 text-sm text-stone-400">{cart.items.length} item groups · COD payment · loyalty points after payment success.</p>
          </div>
          {cart.items.length > 0 ? (
            <button
              onClick={submitCheckout}
              disabled={checkingOut}
              className="w-full rounded-full bg-white px-6 py-4 focus-visible:outline-white text-sm font-black uppercase tracking-[0.2em] text-stone-950 transition hover:bg-amber-100 disabled:bg-stone-400"
            >
              {checkingOut ? "Đang checkout..." : "Checkout"}
            </button>
          ) : null}
          <div className="grid gap-2 text-xs uppercase tracking-[0.18em] text-stone-400">
            <p className="rounded-2xl border border-white/10 p-3">Stock validated by backend</p>
            <p className="rounded-2xl border border-white/10 p-3">Worker handles payment/inventory</p>
          </div>
        </div>
      </aside>
    </div>
  );
}
