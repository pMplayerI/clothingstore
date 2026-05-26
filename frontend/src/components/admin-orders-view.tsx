"use client";

import { useEffect, useState } from "react";
import Link from "next/link";
import { getCurrentUser } from "@/services/auth-service";
import { listAdminOrders } from "@/services/admin-order-service";
import type { Order } from "@/types/order";

function formatPrice(price: number) {
  return new Intl.NumberFormat("vi-VN", { style: "currency", currency: "VND", maximumFractionDigits: 0 }).format(price);
}

export function AdminOrdersView() {
  const [orders, setOrders] = useState<Order[]>([]);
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
        return listAdminOrders().then(setOrders);
      })
      .catch(() => setError("Không tải được dashboard đơn hàng."));
  }, []);

  if (error) {
    return <p className="rounded-3xl border border-red-200 bg-red-50 p-6 text-red-700">{error}</p>;
  }

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between gap-4">
        <h1 className="text-4xl font-semibold tracking-tight text-stone-950">Admin đơn hàng</h1>
        <div className="flex gap-3">
          <Link href="/admin" className="rounded-2xl border border-stone-200 px-4 py-3 font-semibold text-stone-950">Dashboard</Link>
          <Link href="/admin/products" className="rounded-2xl bg-stone-950 px-4 py-3 font-semibold text-white">Admin sản phẩm</Link>
        </div>
      </div>
      <div className="overflow-hidden rounded-3xl border border-stone-200 bg-white">
        <table className="w-full text-left text-sm">
          <thead className="bg-stone-100 text-stone-600">
            <tr>
              <th className="p-4">Mã đơn</th>
              <th className="p-4">User</th>
              <th className="p-4">Order</th>
              <th className="p-4">Payment</th>
              <th className="p-4">Items</th>
              <th className="p-4">Tổng</th>
              <th className="p-4">Thao tác</th>
            </tr>
          </thead>
          <tbody>
            {orders.map((order) => (
              <tr key={order.id} className="border-t border-stone-100">
                <td className="p-4 font-semibold text-stone-950">{order.orderCode}</td>
                <td className="p-4 text-stone-600">{order.userId}</td>
                <td className="p-4 text-stone-600">{order.status}</td>
                <td className="p-4 text-stone-600">{order.payment.status}</td>
                <td className="p-4 text-stone-600">{order.items.length}</td>
                <td className="p-4 font-semibold text-stone-950">{formatPrice(order.total)}</td>
                <td className="p-4"><Link className="font-semibold text-stone-950" href={`/admin/orders/${order.orderCode}`}>Chi tiết</Link></td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
