"use client";

import { useEffect, useState } from "react";
import Link from "next/link";
import { listOrders } from "@/services/checkout-service";
import type { Order } from "@/types/order";

function formatPrice(price: number) {
  return new Intl.NumberFormat("vi-VN", { style: "currency", currency: "VND", maximumFractionDigits: 0 }).format(price);
}

export function OrdersView() {
  const [orders, setOrders] = useState<Order[]>([]);
  const [error, setError] = useState("");

  useEffect(() => {
    listOrders().then(setOrders).catch(() => setError("Bạn cần đăng nhập để xem đơn hàng."));
  }, []);

  if (error) {
    return <p className="rounded-3xl border border-red-200 bg-red-50 p-6 text-red-700">{error} <Link className="font-semibold" href="/login">Đăng nhập</Link></p>;
  }

  if (orders.length === 0) {
    return <p className="rounded-3xl border border-stone-200 bg-white p-6 text-stone-600">Chưa có đơn hàng.</p>;
  }

  return (
    <div className="space-y-4">
      {orders.map((order) => (
        <Link key={order.id} href={`/orders/${order.orderCode}`} className="block rounded-3xl border border-stone-200 bg-white p-5 hover:border-stone-400">
          <div className="flex flex-wrap items-center justify-between gap-3">
            <div>
              <p className="text-lg font-semibold text-stone-950">{order.orderCode}</p>
              <p className="text-sm text-stone-500">{order.items.length} sản phẩm · {order.status}</p>
            </div>
            <p className="text-xl font-semibold text-stone-950">{formatPrice(order.total)}</p>
          </div>
        </Link>
      ))}
    </div>
  );
}
