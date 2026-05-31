"use client";

import { useEffect, useState } from "react";
import { getAdminOrder } from "@/features/admin/orders/api/admin-order-api";
import { requireAdmin } from "@/features/auth/hooks/use-admin-auth";
import type { Order } from "@/features/orders/types/order";

export function useAdminOrderDetail(orderCode: string) {
  const [order, setOrder] = useState<Order | null>(null);
  const [error, setError] = useState("");

  useEffect(() => {
    requireAdmin()
      .then(() => getAdminOrder(orderCode))
      .then(setOrder)
      .catch((exception) => setError(exception instanceof Error ? exception.message : "Không tải được đơn hàng."));
  }, [orderCode]);

  return { order, error };
}
