"use client";

import { useEffect, useState } from "react";
import Link from "next/link";
import { useRouter } from "next/navigation";
import { getCart, removeCartItem, updateCartItem } from "@/services/cart-service";
import { checkout } from "@/services/checkout-service";
import type { Cart } from "@/types/cart";

function formatPrice(price: number) {
  return new Intl.NumberFormat("vi-VN", { style: "currency", currency: "VND", maximumFractionDigits: 0 }).format(price);
}

export function CartView() {
  const router = useRouter();
  const [cart, setCart] = useState<Cart | null>(null);
  const [error, setError] = useState("");
  const [checkingOut, setCheckingOut] = useState(false);

  useEffect(() => {
    getCart().then(setCart).catch(() => setError("Bạn cần đăng nhập để xem giỏ hàng."));
  }, []);

  async function update(variantId: number, quantity: number) {
    try {
      setCart(await updateCartItem(variantId, quantity));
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

  if (error) {
    return <p className="rounded-3xl border border-red-200 bg-red-50 p-6 text-red-700">{error} <Link className="font-semibold" href="/login">Đăng nhập</Link></p>;
  }

  if (!cart) {
    return <p className="text-stone-500">Đang tải giỏ hàng...</p>;
  }

  return (
    <div className="space-y-6">
      {cart.items.length === 0 ? <p className="rounded-3xl border border-stone-200 bg-white p-6 text-stone-600">Giỏ hàng trống.</p> : null}
      {cart.items.map((item) => (
        <div key={item.variantId} className="grid gap-4 rounded-3xl border border-stone-200 bg-white p-4 sm:grid-cols-[120px_1fr_auto]">
          {item.imageUrl ? <img src={item.imageUrl} alt={item.productName} className="h-28 w-full rounded-2xl object-cover" /> : <div className="h-28 rounded-2xl bg-stone-100" />}
          <div>
            <Link href={`/products/${item.productSlug}`} className="text-lg font-semibold text-stone-950">{item.productName}</Link>
            <p className="text-sm text-stone-500">Size {item.size} · {item.color}</p>
            <p className="font-semibold text-stone-800">{formatPrice(item.unitPrice)}</p>
          </div>
          <div className="flex items-center gap-3">
            <input
              type="number"
              min="1"
              max={item.stockQuantity}
              value={item.quantity}
              onChange={(event) => update(item.variantId, Number(event.target.value))}
              className="w-20 rounded-2xl border border-stone-200 px-3 py-2"
            />
            <button onClick={() => remove(item.variantId)} className="rounded-2xl border border-stone-200 px-4 py-2 text-sm font-semibold text-stone-700">Xóa</button>
          </div>
        </div>
      ))}
      <div className="flex flex-wrap items-center justify-end gap-4">
        <p className="text-2xl font-semibold text-stone-950">Tổng: {formatPrice(cart.total)}</p>
        {cart.items.length > 0 ? (
          <button
            onClick={submitCheckout}
            disabled={checkingOut}
            className="rounded-full bg-stone-950 px-6 py-3 text-sm font-semibold text-white disabled:bg-stone-400"
          >
            {checkingOut ? "Đang checkout..." : "Checkout"}
          </button>
        ) : null}
      </div>
    </div>
  );
}
