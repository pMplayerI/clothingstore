"use client";

import Link from "next/link";
import { useOrders } from "@/features/orders/hooks/use-orders";

function formatPrice(price: number) {
  return new Intl.NumberFormat("vi-VN", { style: "currency", currency: "VND", maximumFractionDigits: 0 }).format(price);
}

export function OrdersView() {
  const { orders, error } = useOrders();

  if (error) {
    return <p role="alert" className="rounded-[2rem] border border-red-200 bg-red-50 p-6 text-red-700">{error} <Link className="font-bold underline underline-offset-4" href="/login">Đăng nhập</Link></p>;
  }

  if (orders.length === 0) {
    return <p className="rounded-[2rem] border border-stone-950/10 bg-white/80 p-8 text-stone-600">Chưa có đơn hàng. <Link className="font-bold text-stone-950 underline underline-offset-4" href="/#catalog">Mua sắm ngay</Link></p>;
  }

  return (
    <div className="space-y-4">
      {orders.map((order) => (
        <Link key={order.id} href={`/orders/${order.orderCode}`} className="group block rounded-[2rem] border border-stone-950/10 bg-white/85 p-5 shadow-xl shadow-stone-950/5 transition hover:-translate-y-0.5 hover:border-stone-950/30">
          <div className="flex flex-wrap items-center justify-between gap-5">
            <div className="space-y-2">
              <p className="text-xs font-bold uppercase tracking-[0.25em] text-stone-600">Order</p>
              <p className="text-2xl font-black uppercase tracking-[-0.05em] text-stone-950">{order.orderCode}</p>
              <p className="text-sm text-stone-600">{order.items.length} sản phẩm · payment {order.payment.status}</p>
            </div>
            <div className="text-right">
              <span className="rounded-full bg-stone-950 px-4 py-2 text-xs font-bold uppercase tracking-[0.2em] text-white">{order.status}</span>
              <p className="mt-3 text-2xl font-black text-stone-950">{formatPrice(order.total)}</p>
            </div>
          </div>
        </Link>
      ))}
    </div>
  );
}
