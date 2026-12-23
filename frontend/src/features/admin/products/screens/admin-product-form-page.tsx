"use client";

import { AdminPageHeader } from "@/features/admin/shared/components/AdminPageHeader";
import { useAdminProductForm } from "@/features/admin/products/hooks/use-admin-product-form";
import { adminCompactFieldClass, adminFieldClass } from "@/styles/classes";
import type { Product } from "@/features/products/types/product";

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
    <div className="mx-auto w-full max-w-6xl space-y-6">
      <AdminPageHeader
        activeSection="products"
        eyebrow="Merchandising form"
        title={draft.id ? "Sửa sản phẩm" : "Tạo sản phẩm"}
        description="Quản lý product, variant và media theo cùng visual language của storefront Phase 8."
      />

      <form onSubmit={submit} className="grid gap-6 lg:grid-cols-[0.85fr_1.15fr]">
        <aside className="space-y-5 lg:sticky lg:top-32 lg:self-start">
          <button className="w-full rounded-full bg-stone-950 px-5 py-4 text-sm font-black uppercase tracking-[0.2em] text-white transition hover:bg-stone-800">Lưu sản phẩm</button>
          {error ? <p role="alert" className="rounded-2xl border border-red-200 bg-red-50 p-4 text-sm text-red-700">{error}</p> : null}
        </aside>

        <div className="space-y-6">
        <section className="space-y-4 rounded-[2rem] border border-stone-950/10 bg-white/85 p-5 shadow-xl shadow-stone-950/5">
          <div>
            <h2 className="text-2xl font-black uppercase tracking-[-0.05em] text-stone-950">Product</h2>
            <p className="mt-1 text-sm text-stone-600">Giá sản phẩm mặc định lấy từ variant đầu tiên.</p>
          </div>
          <div className="grid gap-4 md:grid-cols-2">
            <input value={draft.name} onChange={(e) => updateProduct({ name: e.target.value })} required placeholder="Tên" aria-label="Tên sản phẩm" className={adminFieldClass} />
            <input value={draft.slug} onChange={(e) => updateProduct({ slug: e.target.value })} required placeholder="Slug" aria-label="Slug" className={adminFieldClass} />
            <textarea value={draft.description} onChange={(e) => updateProduct({ description: e.target.value })} required placeholder="Mô tả" aria-label="Mô tả" className={`${adminFieldClass} min-h-32 md:col-span-2`} />
            <select aria-label="Category" value={draft.category} onChange={(e) => updateProduct({ category: e.target.value })} className={adminFieldClass}>
              <option value="HOODIE">HOODIE</option>
              <option value="JACKET">JACKET</option>
              <option value="PANTS">PANTS</option>
              <option value="JEANS">JEANS</option>
              <option value="SHIRT">SHIRT</option>
            </select>
            <select aria-label="Status" value={draft.status} onChange={(e) => updateProduct({ status: e.target.value })} className={adminFieldClass}>
              <option value="ACTIVE">ACTIVE</option>
              <option value="INACTIVE">INACTIVE</option>
            </select>
          </div>
        </section>

        <section className="space-y-4 rounded-[2rem] border border-stone-950/10 bg-white/85 p-5 shadow-xl shadow-stone-950/5">
          <div className="flex items-center justify-between gap-4">
            <h2 className="text-2xl font-black uppercase tracking-[-0.05em] text-stone-950">Variants</h2>
            <button type="button" onClick={appendVariant} className="rounded-full border border-stone-950/10 px-4 py-2 text-xs font-bold uppercase tracking-[0.18em] text-stone-950">Thêm variant</button>
          </div>
          {draft.variants.map((variant, index) => (
            <div key={index} className="grid gap-3 rounded-2xl bg-stone-100 p-3 lg:grid-cols-[1fr_1fr_1.25fr_1fr_1fr_1.2fr_auto] lg:items-center">
              <input value={variant.size} onChange={(e) => updateVariant(index, { size: e.target.value })} required placeholder="Size" aria-label={`Size của variant ${index + 1}`} className={adminCompactFieldClass} />
              <input value={variant.color} onChange={(e) => updateVariant(index, { color: e.target.value })} required placeholder="Màu" aria-label={`Màu của variant ${index + 1}`} className={adminCompactFieldClass} />
              <input value={variant.sku} onChange={(e) => updateVariant(index, { sku: e.target.value })} required placeholder="SKU" aria-label={`SKU của variant ${index + 1}`} className={adminCompactFieldClass} />
              <input type="number" value={variant.price} onChange={(e) => updateVariant(index, { price: Number(e.target.value) })} required placeholder="Giá" aria-label={`Giá của variant ${index + 1}`} className={adminCompactFieldClass} />
              <input type="number" value={variant.stockQuantity} onChange={(e) => updateVariant(index, { stockQuantity: Number(e.target.value) })} required placeholder="Kho" aria-label={`Kho của variant ${index + 1}`} className={adminCompactFieldClass} />
              <select aria-label={`Status của variant ${index + 1}`} value={variant.status} onChange={(e) => updateVariant(index, { status: e.target.value })} className={adminCompactFieldClass}>
                <option value="ACTIVE">ACTIVE</option>
                <option value="INACTIVE">INACTIVE</option>
              </select>
              {index === 0 ? (
                <span className="rounded-full bg-stone-200 px-3 py-2 text-center text-xs font-bold uppercase tracking-[0.16em] text-stone-600">Default</span>
              ) : (
                <button type="button" onClick={() => deleteVariant(index)} className="rounded-full border border-red-200 px-3 py-2 text-xs font-bold uppercase tracking-[0.16em] text-red-700 transition hover:bg-red-50">Xóa</button>
              )}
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
                {media.url ? <img src={media.url} alt={media.altText || draft.name} className="aspect-[3/4] w-full object-cover" /> : <div className="flex aspect-[3/4] items-center justify-center text-xs uppercase tracking-[0.2em] text-stone-600">Preview</div>}
              </div>
              <div className="grid gap-3 md:grid-cols-2">
                <input type="file" aria-label={`Tệp ảnh ${index + 1}`} accept="image/jpeg,image/png,image/webp" onChange={(e) => uploadImage(index, e.target.files?.[0] ?? null)} className={`${adminCompactFieldClass} md:col-span-2`} />
                <input value={media.url} readOnly placeholder="URL ảnh" aria-label={`URL ảnh ${index + 1}`} className={`${adminCompactFieldClass} cursor-not-allowed bg-stone-200 text-stone-600`} />
                <input value={media.objectKey} readOnly placeholder="Object key" aria-label={`Object key ${index + 1}`} className={`${adminCompactFieldClass} cursor-not-allowed bg-stone-200 text-stone-600`} />
                <input value={media.altText} onChange={(e) => updateMedia(index, { altText: e.target.value })} placeholder="Alt text" aria-label={`Alt text ${index + 1}`} className={adminCompactFieldClass} />
                <input type="number" min="1" max={draft.media.length} value={media.sortOrder} onChange={(e) => updateMedia(index, { sortOrder: Number(e.target.value) })} placeholder="Thứ tự" aria-label={`Thứ tự ${index + 1}`} className={adminCompactFieldClass} />
                <button type="button" onClick={() => deleteMedia(index)} className="min-h-6 text-left font-bold text-red-700">Xóa ảnh</button>
                {uploadingIndex === index ? <p className="text-sm text-stone-600">Đang upload...</p> : null}
              </div>
            </div>
          ))}
        </section>
        </div>
      </form>
    </div>
  );
}
