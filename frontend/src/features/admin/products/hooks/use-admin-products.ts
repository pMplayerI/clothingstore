"use client";

import { useEffect, useState } from "react";
import { deleteAdminProduct, hardDeleteAdminProduct, listAdminProducts } from "@/features/admin/products/api/admin-product-api";
import { requireAdmin } from "@/features/auth/hooks/use-admin-auth";
import type { Product } from "@/features/products/types/product";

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
    if (!window.confirm("Ẩn sản phẩm này khỏi storefront?")) {
      return;
    }
    await deleteAdminProduct(id);
    setProducts((currentProducts) => currentProducts.map((product) => product.id === id ? { ...product, status: "INACTIVE" } : product));
  }

  async function hardRemove(id: number) {
    if (!window.confirm("Xóa vĩnh viễn sản phẩm này? Ảnh, cache, cart liên quan sẽ bị dọn và lịch sử đơn hàng sẽ được ẩn danh.")) {
      return;
    }
    await hardDeleteAdminProduct(id);
    setProducts((currentProducts) => currentProducts.filter((product) => product.id !== id));
  }

  return { products, error, remove, hardRemove };
}
