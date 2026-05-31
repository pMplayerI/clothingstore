"use client";

import Link from "next/link";
import { AdminPageHeader } from "@/components/common/AdminPageHeader";
import { useAdminOrderDetail } from "@/hooks/use-admin-order-detail";

function formatPrice(price: number) {
  return new Intl.NumberFormat("vi-VN", { style: "currency", currency: "VND", maximumFractionDigits: 0 }).format(price);
}

export function AdminOrderDetailView({ orderCode }: { orderCode: string }) {
  const { order, error } = useAdminOrderDetail(orderCode);

  if (error) {
    return <p className="rounded-[2rem] border border-red-200 bg-red-50 p-6 text-red-700">{error}</p>;
  }

  if (!order) {
    return <p className="rounded-[2rem] border border-stone-950/10 bg-white/80 p-6 text-stone-500">Đang tải đơn hàng...</p>;
  }

  return (
    <div className="space-y-6">
      <AdminPageHeader
        activeSection="orders"
        eyebrow="Order operations"
        title={order.orderCode}
        description={`User #${order.userId} · Provider ${order.payment.provider}${order.payment.transactionRef ? ` · ${order.payment.transactionRef}` : ""}`}
        extraAction={<span className="rounded-full bg-amber-100 px-5 py-3 text-xs font-bold uppercase tracking-[0.2em] text-stone-950">{order.status}</span>}
      />
      <div className="grid gap-3 rounded-[2rem] border border-stone-950/10 bg-white/85 p-5 shadow-xl shadow-stone-950/5 md:grid-cols-2">
        <span className="rounded-full bg-stone-100 px-4 py-2 text-xs font-black uppercase tracking-[0.2em] text-stone-950">Payment {order.payment.status}</span>
        <p className="text-right text-3xl font-black text-stone-950">{formatPrice(order.total)}</p>
      </div>
      <div className="grid gap-4">
        {order.items.map((item) => (
          <div key={item.id} className="rounded-[2rem] border border-stone-950/10 bg-white/85 p-5 shadow-xl shadow-stone-950/5">
            <div className="flex flex-wrap justify-between gap-4">
              <div>
                <Link href={`/products/${item.productSlug}`} className="text-lg font-black uppercase tracking-[-0.04em] text-stone-950">{item.productName}</Link>
                <p className="mt-1 text-sm uppercase tracking-[0.18em] text-stone-500">Variant #{item.variantId} · Size {item.size} · {item.color} · SL {item.quantity}</p>
              </div>
              <p className="text-xl font-black text-stone-950">{formatPrice(item.lineTotal)}</p>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
