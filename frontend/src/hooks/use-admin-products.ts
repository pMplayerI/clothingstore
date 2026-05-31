"use client";

import { useEffect, useState } from "react";
import { deleteAdminProduct, listAdminProducts } from "@/api/admin-product-api";
import { requireAdmin } from "@/hooks/use-admin-auth";
import type { Product } from "@/types/product";

export function useAdminProducts() {
  const [products, setProducts] = useState<Product[]>([]);
  const [error, setError] = useState("");

  useEffect(() => {
    requireAdmin()
      .then(() => listAdminProducts())
      .then(setProducts)
      .catch((exception) => setError(exception instanceof Error ? exception.message : "Không tải được dashboard admin."));
  }, []);

  async function remove(id: number) {
    if (!window.confirm("Xóa mềm sản phẩm này?")) {
      return;
    }
    await deleteAdminProduct(id);
    setProducts((currentProducts) => currentProducts.map((product) => product.id === id ? { ...product, status: "INACTIVE" } : product));
  }

  return { products, error, remove };
}
