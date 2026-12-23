"use client";

import Link from "next/link";
import { AdminPageHeader } from "@/features/admin/shared/components/AdminPageHeader";
import { useAdminOrders } from "@/features/admin/orders/hooks/use-admin-orders";

function formatPrice(price: number) {
  return new Intl.NumberFormat("vi-VN", { style: "currency", currency: "VND", maximumFractionDigits: 0 }).format(price);
}

export function AdminOrdersView() {
  const { orders, error } = useAdminOrders();

  if (error) {
    return <p role="alert" className="rounded-[2rem] border border-red-200 bg-red-50 p-6 text-red-700">{error}</p>;
  }

  return (
    <div className="space-y-6">
      <AdminPageHeader
        activeSection="orders"
        eyebrow="Operations"
        title="Admin đơn hàng"
        description="Theo dõi toàn bộ đơn hàng, trạng thái order/payment và chi tiết các item đã checkout."
      />
      <div className="overflow-x-auto rounded-[2rem] border border-stone-950/10 bg-white/85 shadow-xl shadow-stone-950/5">
        <table className="w-full min-w-[760px] text-left text-sm">
          <thead className="bg-stone-950 text-xs uppercase tracking-[0.18em] text-stone-300">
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
              <tr key={order.id} className="border-t border-stone-950/10">
                <td className="p-4 font-black text-stone-950">{order.orderCode}</td>
                <td className="p-4 text-stone-600">{order.userId}</td>
                <td className="p-4"><span className="rounded-full bg-stone-100 px-3 py-1 text-xs font-bold uppercase tracking-[0.16em] text-stone-700">{order.status}</span></td>
                <td className="p-4 text-stone-600">{order.payment.status}</td>
                <td className="p-4 text-stone-600">{order.items.length}</td>
                <td className="p-4 font-black text-stone-950">{formatPrice(order.total)}</td>
                <td className="p-4"><Link aria-label={`Chi tiết đơn ${order.orderCode}`} className="inline-flex min-h-6 items-center font-bold text-stone-950 underline underline-offset-4" href={`/admin/orders/${order.orderCode}`}>Chi tiết</Link></td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
