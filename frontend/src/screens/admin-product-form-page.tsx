"use client";

import Link from "next/link";
import { AdminPageHeader } from "@/components/common/AdminPageHeader";
import { useAdminProductForm } from "@/hooks/use-admin-product-form";
import { adminCompactFieldClass, adminFieldClass } from "@/styles/classes";
import type { Product } from "@/types/product";

type AdminProductFormProps = {
  product?: Product;
};

export function AdminProductForm({ product }: AdminProductFormProps) {
  const {
    draft,
    error,
    uploadingIndex,
    submit,
    updateProduct,
    updateVariant,
    appendVariant,
    deleteVariant,
    updateMedia,
    appendMedia,
    deleteMedia,
    uploadImage,
  } = useAdminProductForm(product);

  return (
    <form onSubmit={submit} className="mx-auto grid w-full max-w-6xl gap-6 lg:grid-cols-[0.85fr_1.15fr]">
      <aside className="space-y-5 lg:sticky lg:top-32 lg:self-start">
        <AdminPageHeader
          activeSection="products"
          eyebrow="Merchandising form"
          title={draft.id ? "Sửa sản phẩm" : "Tạo sản phẩm"}
          description="Quản lý product, variant và media theo cùng visual language của storefront Phase 8."
          extraAction={<Link href="/admin/products/new" className="rounded-full bg-amber-100 px-5 py-3 text-xs font-bold uppercase tracking-[0.2em] text-stone-950 transition hover:bg-amber-200">Tạo sản phẩm</Link>}
        />
        <button className="w-full rounded-full bg-stone-950 px-5 py-4 text-sm font-black uppercase tracking-[0.2em] text-white transition hover:bg-stone-800">Lưu sản phẩm</button>
        {error ? <p className="rounded-2xl border border-red-200 bg-red-50 p-4 text-sm text-red-700">{error}</p> : null}
      </aside>

      <div className="space-y-6">
        <section className="grid gap-4 rounded-[2rem] border border-stone-950/10 bg-white/85 p-5 shadow-xl shadow-stone-950/5 md:grid-cols-2">
          <input value={draft.name} onChange={(e) => updateProduct({ name: e.target.value })} required placeholder="Tên" className={adminFieldClass} />
          <input value={draft.slug} onChange={(e) => updateProduct({ slug: e.target.value })} required placeholder="Slug" className={adminFieldClass} />
          <textarea value={draft.description} onChange={(e) => updateProduct({ description: e.target.value })} required placeholder="Mô tả" className={`${adminFieldClass} min-h-32 md:col-span-2`} />
          <select value={draft.category} onChange={(e) => updateProduct({ category: e.target.value })} className={adminFieldClass}>
            <option value="HOODIE">HOODIE</option>
            <option value="JACKET">JACKET</option>
            <option value="PANTS">PANTS</option>
            <option value="JEANS">JEANS</option>
            <option value="SHIRT">SHIRT</option>
          </select>
          <input type="number" value={draft.price} onChange={(e) => updateProduct({ price: Number(e.target.value) })} required placeholder="Giá" className={adminFieldClass} />
          <select value={draft.status} onChange={(e) => updateProduct({ status: e.target.value })} className={`${adminFieldClass} md:col-span-2`}>
            <option value="ACTIVE">ACTIVE</option>
            <option value="INACTIVE">INACTIVE</option>
          </select>
        </section>

        <section className="space-y-4 rounded-[2rem] border border-stone-950/10 bg-white/85 p-5 shadow-xl shadow-stone-950/5">
          <div className="flex items-center justify-between gap-4">
            <h2 className="text-2xl font-black uppercase tracking-[-0.05em] text-stone-950">Variants</h2>
            <button type="button" onClick={appendVariant} className="rounded-full border border-stone-950/10 px-4 py-2 text-xs font-bold uppercase tracking-[0.18em] text-stone-950">Thêm variant</button>
          </div>
          {draft.variants.map((variant, index) => (
            <div key={index} className="grid gap-3 rounded-2xl bg-stone-100 p-3 md:grid-cols-5">
              <input value={variant.size} onChange={(e) => updateVariant(index, { size: e.target.value })} required placeholder="Size" className={adminCompactFieldClass} />
              <input value={variant.color} onChange={(e) => updateVariant(index, { color: e.target.value })} required placeholder="Màu" className={adminCompactFieldClass} />
              <input value={variant.sku} onChange={(e) => updateVariant(index, { sku: e.target.value })} required placeholder="SKU" className={adminCompactFieldClass} />
              <input type="number" value={variant.price} onChange={(e) => updateVariant(index, { price: Number(e.target.value) })} required placeholder="Giá" className={adminCompactFieldClass} />
              <div className="flex gap-2">
                <input type="number" value={variant.stockQuantity} onChange={(e) => updateVariant(index, { stockQuantity: Number(e.target.value) })} required placeholder="Kho" className={`${adminCompactFieldClass} min-w-0 flex-1`} />
                <button type="button" disabled={draft.variants.length === 1} onClick={() => deleteVariant(index)} className="font-bold text-red-700 disabled:opacity-40">Xóa</button>
              </div>
            </div>
          ))}
        </section>

        <section className="space-y-4 rounded-[2rem] border border-stone-950/10 bg-white/85 p-5 shadow-xl shadow-stone-950/5">
          <div className="flex items-center justify-between gap-4">
            <h2 className="text-2xl font-black uppercase tracking-[-0.05em] text-stone-950">Media</h2>
            <button type="button" onClick={appendMedia} className="rounded-full border border-stone-950/10 px-4 py-2 text-xs font-bold uppercase tracking-[0.18em] text-stone-950">Thêm ảnh</button>
          </div>
          {draft.media.map((media, index) => (
            <div key={index} className="grid gap-3 rounded-2xl bg-stone-100 p-3 md:grid-cols-[160px_1fr]">
              <div className="overflow-hidden rounded-2xl bg-stone-200">
                {media.url ? <img src={media.url} alt={media.altText || draft.name} className="aspect-[3/4] w-full object-cover" /> : <div className="flex aspect-[3/4] items-center justify-center text-xs uppercase tracking-[0.2em] text-stone-500">Preview</div>}
              </div>
              <div className="grid gap-3 md:grid-cols-2">
                <input type="file" accept="image/jpeg,image/png,image/webp" onChange={(e) => uploadImage(index, e.target.files?.[0] ?? null)} className={`${adminCompactFieldClass} md:col-span-2`} />
                <input value={media.url} onChange={(e) => updateMedia(index, { url: e.target.value })} placeholder="URL ảnh" className={adminCompactFieldClass} />
                <input value={media.objectKey} onChange={(e) => updateMedia(index, { objectKey: e.target.value })} placeholder="Object key" className={adminCompactFieldClass} />
                <input value={media.altText} onChange={(e) => updateMedia(index, { altText: e.target.value })} placeholder="Alt text" className={adminCompactFieldClass} />
                <input type="number" value={media.sortOrder} onChange={(e) => updateMedia(index, { sortOrder: Number(e.target.value) })} placeholder="Thứ tự" className={adminCompactFieldClass} />
                <button type="button" onClick={() => deleteMedia(index)} className="text-left font-bold text-red-700">Xóa ảnh</button>
                {uploadingIndex === index ? <p className="text-sm text-stone-500">Đang upload...</p> : null}
              </div>
            </div>
          ))}
        </section>
      </div>
    </form>
  );
}
