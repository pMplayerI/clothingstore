"use client";

import { useEffect, useState } from "react";
import { listOrders } from "@/features/orders/api/checkout-api";
import type { Order } from "@/features/orders/types/order";

export function useOrders() {
  const [orders, setOrders] = useState<Order[]>([]);
  const [error, setError] = useState("");

  useEffect(() => {
    listOrders().then(setOrders).catch(() => setError("Bạn cần đăng nhập để xem đơn hàng."));
  }, []);

  return { orders, error };
}
