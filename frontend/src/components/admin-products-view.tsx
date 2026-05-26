"use client";

import { useEffect, useState } from "react";
import Link from "next/link";
import { deleteAdminProduct, listAdminProducts } from "@/services/admin-product-service";
import { getCurrentUser } from "@/services/auth-service";
import type { Product } from "@/types/product";

export function AdminProductsView() {
  const [products, setProducts] = useState<Product[]>([]);
  const [error, setError] = useState("");

  useEffect(() => {
    getCurrentUser()
      .then((user) => {
        if (!user) {
          setError("Bạn cần đăng nhập admin.");
          return;
        }
        if (user.role !== "ADMIN") {
          setError("Tài khoản không có quyền admin.");
          return;
        }
        return listAdminProducts().then(setProducts);
      })
      .catch(() => setError("Không tải được dashboard admin."));
  }, []);

  async function remove(id: number) {
    if (!window.confirm("Xóa mềm sản phẩm này?")) {
      return;
    }
    await deleteAdminProduct(id);
    setProducts(products.map((product) => product.id === id ? { ...product, status: "INACTIVE" } : product));
  }

  if (error) {
    return <p className="rounded-3xl border border-red-200 bg-red-50 p-6 text-red-700">{error}</p>;
  }

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between gap-4">
        <h1 className="text-4xl font-semibold tracking-tight text-stone-950">Admin sản phẩm</h1>
        <div className="flex gap-3">
          <Link href="/admin" className="rounded-2xl border border-stone-200 px-4 py-3 font-semibold text-stone-950">Dashboard</Link>
          <Link href="/admin/products/new" className="rounded-2xl bg-stone-950 px-4 py-3 font-semibold text-white">Tạo sản phẩm</Link>
        </div>
      </div>
      <div className="overflow-hidden rounded-3xl border border-stone-200 bg-white">
        <table className="w-full text-left text-sm">
          <thead className="bg-stone-100 text-stone-600">
            <tr>
              <th className="p-4">Tên</th>
              <th className="p-4">Category</th>
              <th className="p-4">Status</th>
              <th className="p-4">Variants</th>
              <th className="p-4">Media</th>
              <th className="p-4">Thao tác</th>
            </tr>
          </thead>
          <tbody>
            {products.map((product) => (
              <tr key={product.id} className="border-t border-stone-100">
                <td className="p-4 font-semibold text-stone-950">{product.name}</td>
                <td className="p-4 text-stone-600">{product.category}</td>
                <td className="p-4 text-stone-600">{product.status}</td>
                <td className="p-4 text-stone-600">{product.variants.length}</td>
                <td className="p-4 text-stone-600">{product.media.length}</td>
                <td className="flex gap-3 p-4">
                  <Link className="font-semibold text-stone-950" href={`/admin/products/${product.id}`}>Sửa</Link>
                  <button className="font-semibold text-red-700" onClick={() => remove(product.id)}>Xóa mềm</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
