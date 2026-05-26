"use client";

import { useEffect, useState } from "react";
import Link from "next/link";
import { getCurrentUser } from "@/services/auth-service";
import { getAdminOrder } from "@/services/admin-order-service";
import type { Order } from "@/types/order";

function formatPrice(price: number) {
  return new Intl.NumberFormat("vi-VN", { style: "currency", currency: "VND", maximumFractionDigits: 0 }).format(price);
}

export function AdminOrderDetailView({ orderCode }: { orderCode: string }) {
  const [order, setOrder] = useState<Order | null>(null);
  const [error, setError] = useState("");

  useEffect(() => {
    getCurrentUser()
      .then((user) => {
        if (!user) {
          setError("Bạn cần đăng nhập admin.");
          return;
        }
        if (user.role !== "ADMIN") {
          setError("Tài khoản không có quyền admin.");
          return;
        }
        return getAdminOrder(orderCode).then(setOrder);
      })
      .catch(() => setError("Không tải được đơn hàng."));
  }, [orderCode]);

  if (error) {
    return <p className="rounded-3xl border border-red-200 bg-red-50 p-6 text-red-700">{error}</p>;
  }

  if (!order) {
    return <p className="text-stone-500">Đang tải đơn hàng...</p>;
  }

  return (
    <div className="space-y-6">
      <Link href="/admin/orders" className="text-sm font-semibold text-stone-600">← Admin đơn hàng</Link>
      <div className="rounded-3xl border border-stone-200 bg-white p-6">
        <h1 className="text-3xl font-semibold tracking-tight text-stone-950">{order.orderCode}</h1>
        <p className="mt-2 text-stone-600">User #{order.userId} · Đơn hàng: {order.status} · Thanh toán: {order.payment.status}</p>
        <p className="text-sm text-stone-500">Provider: {order.payment.provider}{order.payment.transactionRef ? ` · Mã giao dịch: ${order.payment.transactionRef}` : ""}</p>
      </div>
      <div className="space-y-4">
        {order.items.map((item) => (
          <div key={item.id} className="rounded-3xl border border-stone-200 bg-white p-5">
            <div className="flex flex-wrap justify-between gap-3">
              <div>
                <Link href={`/products/${item.productSlug}`} className="font-semibold text-stone-950">{item.productName}</Link>
                <p className="text-sm text-stone-500">Variant #{item.variantId} · Size {item.size} · {item.color} · SL {item.quantity}</p>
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
