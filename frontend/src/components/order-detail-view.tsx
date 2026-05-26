"use client";

import { useEffect, useState } from "react";
import Link from "next/link";
import { getOrder } from "@/services/checkout-service";
import type { Order } from "@/types/order";

function formatPrice(price: number) {
  return new Intl.NumberFormat("vi-VN", { style: "currency", currency: "VND", maximumFractionDigits: 0 }).format(price);
}

export function OrderDetailView({ orderCode }: { orderCode: string }) {
  const [order, setOrder] = useState<Order | null>(null);
  const [error, setError] = useState("");

  useEffect(() => {
    let cancelled = false;

    async function loadOrder() {
      try {
        const currentOrder = await getOrder(orderCode);
        if (cancelled) {
          return;
        }
        setOrder(currentOrder);
        if (currentOrder.status === "PAID") {
          window.dispatchEvent(new Event("auth-changed"));
          return;
        }
        if (currentOrder.status === "PENDING_PAYMENT") {
          window.setTimeout(loadOrder, 1500);
        }
      } catch {
        if (!cancelled) {
          setError("Không tải được đơn hàng.");
        }
      }
    }

    loadOrder();
    return () => {
      cancelled = true;
    };
  }, [orderCode]);

  if (error) {
    return <p className="rounded-3xl border border-red-200 bg-red-50 p-6 text-red-700">{error}</p>;
  }

  if (!order) {
    return <p className="text-stone-500">Đang tải đơn hàng...</p>;
  }

  return (
    <div className="space-y-6">
      <Link href="/orders" className="text-sm font-semibold text-stone-600">← Danh sách đơn hàng</Link>
      <div className="rounded-3xl border border-stone-200 bg-white p-6">
        <h1 className="text-3xl font-semibold tracking-tight text-stone-950">{order.orderCode}</h1>
        <p className="mt-2 text-stone-600">Đơn hàng: {order.status} · Thanh toán: {order.payment.status}</p>
        {order.payment.transactionRef ? <p className="text-sm text-stone-500">Mã giao dịch: {order.payment.transactionRef}</p> : null}
      </div>
      <div className="space-y-4">
        {order.items.map((item) => (
          <div key={item.id} className="rounded-3xl border border-stone-200 bg-white p-5">
            <div className="flex flex-wrap justify-between gap-3">
              <div>
                <Link href={`/products/${item.productSlug}`} className="font-semibold text-stone-950">{item.productName}</Link>
                <p className="text-sm text-stone-500">Size {item.size} · {item.color} · SL {item.quantity}</p>
              </div>
              <p className="font-semibold text-stone-950">{formatPrice(item.lineTotal)}</p>
            </div>
          </div>
        ))}
      </div>
      <div className="rounded-3xl border border-stone-200 bg-white p-6 text-right">
        <p className="text-sm text-stone-500">Tổng thanh toán</p>
        <p className="text-3xl font-semibold text-stone-950">{formatPrice(order.total)}</p>
      </div>
    </div>
  );
}
