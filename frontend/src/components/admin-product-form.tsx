"use client";

import { useState } from "react";
import { useRouter } from "next/navigation";
import { saveAdminProduct, uploadAdminProductImage } from "@/services/admin-product-service";
import type { Product, ProductMedia, ProductVariant } from "@/types/product";

const emptyVariant: ProductVariant = { id: 0, size: "M", color: "Default", sku: "", price: 299000, stockQuantity: 20 };
const emptyMedia: ProductMedia = { id: 0, objectKey: "", url: "", altText: "", sortOrder: 0 };

const emptyProduct: Product = {
  id: 0,
  name: "",
  slug: "",
  description: "",
  category: "SHIRT",
  price: 299000,
  status: "ACTIVE",
  variants: [emptyVariant],
  media: [emptyMedia],
};

type AdminProductFormProps = {
  product?: Product;
};

export function AdminProductForm({ product }: AdminProductFormProps) {
  const router = useRouter();
  const [draft, setDraft] = useState<Product>(product ?? emptyProduct);
  const [error, setError] = useState("");
  const [uploadingIndex, setUploadingIndex] = useState<number | null>(null);

  async function submit(event: React.FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setError("");
    try {
      await saveAdminProduct({
        ...draft,
        id: draft.id || 0,
        variants: draft.variants.length ? draft.variants : [emptyVariant],
        media: draft.media.filter((media) => media.url || media.objectKey),
      });
      router.push("/admin/products");
      router.refresh();
    } catch {
      setError("Không lưu được sản phẩm.");
    }
  }

  function updateVariant(index: number, patch: Partial<ProductVariant>) {
    setDraft({ ...draft, variants: draft.variants.map((variant, current) => current === index ? { ...variant, ...patch } : variant) });
  }

  function updateMedia(index: number, patch: Partial<ProductMedia>) {
    setDraft({ ...draft, media: draft.media.map((media, current) => current === index ? { ...media, ...patch } : media) });
  }

  async function uploadImage(index: number, file: File | null) {
    if (!file) {
      return;
    }
    setError("");
    setUploadingIndex(index);
    try {
      const media = await uploadAdminProductImage(file);
      updateMedia(index, { ...media, altText: draft.name || media.altText, sortOrder: draft.media[index]?.sortOrder ?? index });
    } catch {
      setError("Không upload được ảnh.");
    } finally {
      setUploadingIndex(null);
    }
  }

  return (
    <form onSubmit={submit} className="mx-auto flex w-full max-w-4xl flex-col gap-5 rounded-3xl border border-stone-200 bg-white p-6">
      <h1 className="text-3xl font-semibold text-stone-950">{draft.id ? "Sửa sản phẩm" : "Tạo sản phẩm"}</h1>
      <input value={draft.name} onChange={(e) => setDraft({ ...draft, name: e.target.value })} required placeholder="Tên" className="rounded-2xl border border-stone-200 px-4 py-3" />
      <input value={draft.slug} onChange={(e) => setDraft({ ...draft, slug: e.target.value })} required placeholder="Slug" className="rounded-2xl border border-stone-200 px-4 py-3" />
      <textarea value={draft.description} onChange={(e) => setDraft({ ...draft, description: e.target.value })} required placeholder="Mô tả" className="rounded-2xl border border-stone-200 px-4 py-3" />
      <select value={draft.category} onChange={(e) => setDraft({ ...draft, category: e.target.value })} className="rounded-2xl border border-stone-200 px-4 py-3">
        <option value="HOODIE">HOODIE</option>
        <option value="JACKET">JACKET</option>
        <option value="PANTS">PANTS</option>
        <option value="JEANS">JEANS</option>
        <option value="SHIRT">SHIRT</option>
      </select>
      <input type="number" value={draft.price} onChange={(e) => setDraft({ ...draft, price: Number(e.target.value) })} required placeholder="Giá" className="rounded-2xl border border-stone-200 px-4 py-3" />
      <select value={draft.status} onChange={(e) => setDraft({ ...draft, status: e.target.value })} className="rounded-2xl border border-stone-200 px-4 py-3">
        <option value="ACTIVE">ACTIVE</option>
        <option value="INACTIVE">INACTIVE</option>
      </select>

      <section className="space-y-3 rounded-3xl border border-stone-200 p-4">
        <div className="flex items-center justify-between gap-4">
          <h2 className="text-xl font-semibold text-stone-950">Variants</h2>
          <button type="button" onClick={() => setDraft({ ...draft, variants: [...draft.variants, { ...emptyVariant, price: draft.price }] })} className="font-semibold text-stone-950">Thêm variant</button>
        </div>
        {draft.variants.map((variant, index) => (
          <div key={index} className="grid gap-3 rounded-2xl bg-stone-50 p-3 md:grid-cols-5">
            <input value={variant.size} onChange={(e) => updateVariant(index, { size: e.target.value })} required placeholder="Size" className="rounded-xl border border-stone-200 px-3 py-2" />
            <input value={variant.color} onChange={(e) => updateVariant(index, { color: e.target.value })} required placeholder="Màu" className="rounded-xl border border-stone-200 px-3 py-2" />
            <input value={variant.sku} onChange={(e) => updateVariant(index, { sku: e.target.value })} required placeholder="SKU" className="rounded-xl border border-stone-200 px-3 py-2" />
            <input type="number" value={variant.price} onChange={(e) => updateVariant(index, { price: Number(e.target.value) })} required placeholder="Giá" className="rounded-xl border border-stone-200 px-3 py-2" />
            <div className="flex gap-2">
              <input type="number" value={variant.stockQuantity} onChange={(e) => updateVariant(index, { stockQuantity: Number(e.target.value) })} required placeholder="Kho" className="min-w-0 flex-1 rounded-xl border border-stone-200 px-3 py-2" />
              <button type="button" disabled={draft.variants.length === 1} onClick={() => setDraft({ ...draft, variants: draft.variants.filter((_, current) => current !== index) })} className="font-semibold text-red-700 disabled:opacity-40">Xóa</button>
            </div>
          </div>
        ))}
      </section>

      <section className="space-y-3 rounded-3xl border border-stone-200 p-4">
        <div className="flex items-center justify-between gap-4">
          <h2 className="text-xl font-semibold text-stone-950">Media</h2>
          <button type="button" onClick={() => setDraft({ ...draft, media: [...draft.media, { ...emptyMedia, sortOrder: draft.media.length }] })} className="font-semibold text-stone-950">Thêm ảnh</button>
        </div>
        {draft.media.map((media, index) => (
          <div key={index} className="grid gap-3 rounded-2xl bg-stone-50 p-3 md:grid-cols-2">
            <input type="file" accept="image/jpeg,image/png,image/webp" onChange={(e) => uploadImage(index, e.target.files?.[0] ?? null)} className="rounded-xl border border-stone-200 bg-white px-3 py-2" />
            <input value={media.url} onChange={(e) => updateMedia(index, { url: e.target.value })} placeholder="URL ảnh" className="rounded-xl border border-stone-200 px-3 py-2" />
            <input value={media.objectKey} onChange={(e) => updateMedia(index, { objectKey: e.target.value })} placeholder="Object key" className="rounded-xl border border-stone-200 px-3 py-2" />
            <input value={media.altText} onChange={(e) => updateMedia(index, { altText: e.target.value })} placeholder="Alt text" className="rounded-xl border border-stone-200 px-3 py-2" />
            <input type="number" value={media.sortOrder} onChange={(e) => updateMedia(index, { sortOrder: Number(e.target.value) })} placeholder="Thứ tự" className="rounded-xl border border-stone-200 px-3 py-2" />
            <button type="button" onClick={() => setDraft({ ...draft, media: draft.media.filter((_, current) => current !== index) })} className="text-left font-semibold text-red-700">Xóa ảnh</button>
            {uploadingIndex === index ? <p className="text-sm text-stone-500">Đang upload...</p> : null}
          </div>
        ))}
      </section>

      {error ? <p className="text-sm text-red-600">{error}</p> : null}
      <button className="rounded-2xl bg-stone-950 px-4 py-3 font-semibold text-white">Lưu</button>
    </form>
  );
}
