"use client";

import { useEffect, useState } from "react";
import { AdminProductForm } from "@/components/admin-product-form";
import { getAdminProduct } from "@/services/admin-product-service";
import type { Product } from "@/types/product";

type AdminProductEditViewProps = {
  id: string;
};

export function AdminProductEditView({ id }: AdminProductEditViewProps) {
  const [product, setProduct] = useState<Product | null>(null);
  const [error, setError] = useState("");

  useEffect(() => {
    getAdminProduct(id).then(setProduct).catch(() => setError("Không tải được sản phẩm."));
  }, [id]);

  if (error) {
    return <p className="rounded-3xl border border-red-200 bg-red-50 p-6 text-red-700">{error}</p>;
  }

  if (!product) {
    return <p className="text-stone-500">Đang tải sản phẩm...</p>;
  }

  return <AdminProductForm product={product} />;
}
