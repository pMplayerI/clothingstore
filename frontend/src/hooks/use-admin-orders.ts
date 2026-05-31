"use client";

import { useEffect, useState } from "react";
import { listAdminOrders } from "@/api/admin-order-api";
import { requireAdmin } from "@/hooks/use-admin-auth";
import type { Order } from "@/types/order";

export function useAdminOrders() {
  const [orders, setOrders] = useState<Order[]>([]);
  const [error, setError] = useState("");

  useEffect(() => {
    requireAdmin()
      .then(() => listAdminOrders())
      .then(setOrders)
      .catch((exception) => setError(exception instanceof Error ? exception.message : "Không tải được dashboard đơn hàng."));
  }, []);

  return { orders, error };
}
