"use client";

import Link from "next/link";
import { useOrderDetail } from "@/features/orders/hooks/use-order-detail";

function formatPrice(price: number) {
  return new Intl.NumberFormat("vi-VN", { style: "currency", currency: "VND", maximumFractionDigits: 0 }).format(price);
}

export function OrderDetailView({ orderCode }: { orderCode: string }) {
  const { order, error } = useOrderDetail(orderCode);

  if (error) {
    return <p role="alert" className="rounded-[2rem] border border-red-200 bg-red-50 p-6 text-red-700">{error}</p>;
  }

  if (!order) {
    return <p className="rounded-[2rem] border border-stone-950/10 bg-white/80 p-6 text-stone-600">Đang tải đơn hàng...</p>;
  }

  return (
    <div className="space-y-6">
      <Link href="/orders" className="inline-block py-1 text-xs font-bold uppercase tracking-[0.24em] text-stone-600 transition hover:text-stone-950">← Danh sách đơn hàng</Link>
      <div className="grid gap-5 rounded-[2.5rem] border border-stone-950/10 bg-stone-950 p-6 text-white shadow-2xl shadow-stone-950/20 lg:grid-cols-[1fr_auto]">
        <div>
          <p className="text-xs font-bold uppercase tracking-[0.3em] text-stone-400">Order detail</p>
          <h1 className="mt-3 text-4xl font-black uppercase tracking-[-0.06em]">{order.orderCode}</h1>
          <p className="mt-3 text-stone-300">Payment {order.payment.status}{order.payment.transactionRef ? ` · ${order.payment.transactionRef}` : ""}</p>
        </div>
        <div className="flex flex-col justify-end gap-3 lg:text-right">
          <span className="rounded-full bg-white px-4 py-2 text-xs font-black uppercase tracking-[0.2em] text-stone-950">{order.status}</span>
          <p className="text-3xl font-black">{formatPrice(order.total)}</p>
        </div>
      </div>
      <div className="grid gap-4">
        {order.items.map((item) => (
          <div key={item.id} className="rounded-[2rem] border border-stone-950/10 bg-white/85 p-5 shadow-xl shadow-stone-950/5">
            <div className="flex flex-wrap justify-between gap-4">
              <div>
                <Link href={`/products/${item.productSlug}`} className="inline-block text-lg font-black uppercase tracking-[-0.04em] text-stone-950">{item.productName}</Link>
                <p className="mt-1 text-sm uppercase tracking-[0.18em] text-stone-600">Size {item.size} · {item.color} · SL {item.quantity}</p>
              </div>
              <p className="text-xl font-black text-stone-950">{formatPrice(item.lineTotal)}</p>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
