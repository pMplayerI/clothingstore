"use client";

import { useEffect, useState } from "react";
import { getOrder } from "@/features/orders/api/checkout-api";
import type { Order } from "@/features/orders/types/order";

export function useOrderDetail(orderCode: string) {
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

  return { order, error };
}
