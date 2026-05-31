"use client";

import { useEffect, useState } from "react";
import { getAdminProduct } from "@/features/admin/products/api/admin-product-api";
import type { Product } from "@/features/products/types/product";

export function useAdminProductEdit(id: string) {
  const [product, setProduct] = useState<Product | null>(null);
  const [error, setError] = useState("");

  useEffect(() => {
    getAdminProduct(id).then(setProduct).catch(() => setError("Không tải được sản phẩm."));
  }, [id]);

  return { product, error };
}
