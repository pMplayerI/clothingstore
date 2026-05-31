"use client";

import Link from "next/link";
import { AdminPageHeader } from "@/components/common/AdminPageHeader";
import { useAdminProducts } from "@/hooks/use-admin-products";

export function AdminProductsView() {
  const { products, error, remove } = useAdminProducts();

  if (error) {
    return <p className="rounded-[2rem] border border-red-200 bg-red-50 p-6 text-red-700">{error}</p>;
  }

  return (
    <div className="space-y-6">
      <AdminPageHeader
        activeSection="products"
        eyebrow="Merchandising"
        title="Admin sản phẩm"
        description="Quản lý catalog, trạng thái sản phẩm, variants và media hiển thị trên storefront."
        extraAction={<Link href="/admin/products/new" className="rounded-full bg-amber-100 px-5 py-3 text-xs font-bold uppercase tracking-[0.2em] text-stone-950 transition hover:bg-amber-200">Tạo sản phẩm</Link>}
      />
      <div className="overflow-x-auto rounded-[2rem] border border-stone-950/10 bg-white/85 shadow-xl shadow-stone-950/5">
        <table className="w-full min-w-[760px] text-left text-sm">
          <thead className="bg-stone-950 text-xs uppercase tracking-[0.18em] text-stone-300">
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
              <tr key={product.id} className="border-t border-stone-950/10">
                <td className="p-4 font-black uppercase tracking-[-0.03em] text-stone-950">{product.name}</td>
                <td className="p-4 text-stone-600">{product.category}</td>
                <td className="p-4"><span className={product.status === "ACTIVE" ? "rounded-full bg-emerald-100 px-3 py-1 text-xs font-bold uppercase tracking-[0.16em] text-emerald-800" : "rounded-full bg-stone-100 px-3 py-1 text-xs font-bold uppercase tracking-[0.16em] text-stone-600"}>{product.status}</span></td>
                <td className="p-4 text-stone-600">{product.variants.length}</td>
                <td className="p-4 text-stone-600">{product.media.length}</td>
                <td className="flex gap-3 p-4">
                  <Link className="font-bold text-stone-950 underline underline-offset-4" href={`/admin/products/${product.id}`}>Sửa</Link>
                  <button className="font-bold text-red-700 underline underline-offset-4" onClick={() => remove(product.id)}>Xóa mềm</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
