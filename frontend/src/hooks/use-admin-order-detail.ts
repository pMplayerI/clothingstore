"use client";

import { useEffect, useState } from "react";
import { getAdminOrder } from "@/api/admin-order-api";
import { requireAdmin } from "@/hooks/use-admin-auth";
import type { Order } from "@/types/order";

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
