"use client";

import { AdminProductForm } from "@/features/admin/products/screens/admin-product-form-page";
import { useAdminProductEdit } from "@/features/admin/products/hooks/use-admin-product-edit";

type AdminProductEditViewProps = {
  id: string;
};

export function AdminProductEditView({ id }: AdminProductEditViewProps) {
  const { product, error } = useAdminProductEdit(id);

  if (error) {
    return <p role="alert" className="rounded-[2rem] border border-red-200 bg-red-50 p-6 text-red-700">{error}</p>;
  }

  if (!product) {
    return <p className="rounded-[2rem] border border-stone-950/10 bg-white/80 p-6 text-stone-600">Đang tải sản phẩm...</p>;
  }

  return <AdminProductForm product={product} />;
}
