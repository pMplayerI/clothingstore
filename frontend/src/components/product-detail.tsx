import Link from "next/link";
import { AddToCartForm } from "@/components/add-to-cart-form";
import type { Product } from "@/types/product";

function formatPrice(price: number) {
  return new Intl.NumberFormat("vi-VN", {
    style: "currency",
    currency: "VND",
    maximumFractionDigits: 0,
  }).format(price);
}

type ProductDetailProps = {
  product: Product;
};

export function ProductDetail({ product }: ProductDetailProps) {
  const image = product.media[0];

  return (
    <main className="mx-auto min-h-screen w-full max-w-6xl px-6 py-12">
      <Link href="/" className="text-sm font-medium text-stone-500 hover:text-stone-900">← Quay lại catalog</Link>
      <section className="mt-8 grid gap-10 lg:grid-cols-[1.1fr_0.9fr]">
        <div className="overflow-hidden rounded-[2rem] border border-stone-200 bg-stone-100">
          {image ? <img src={image.url} alt={image.altText} className="h-full max-h-[760px] w-full object-cover" /> : null}
        </div>
        <div className="space-y-6">
          <p className="text-sm font-semibold uppercase tracking-[0.3em] text-stone-500">{product.category}</p>
          <div className="space-y-3">
            <h1 className="text-4xl font-semibold tracking-tight text-stone-950 sm:text-6xl">{product.name}</h1>
            <p className="text-2xl font-semibold text-stone-800">{formatPrice(product.price)}</p>
          </div>
          <p className="leading-8 text-stone-600">{product.description}</p>
          <div className="space-y-3">
            <h2 className="text-sm font-semibold uppercase tracking-[0.2em] text-stone-500">Size / tồn kho</h2>
            <div className="grid grid-cols-2 gap-3">
              {product.variants.map((variant) => (
                <div key={variant.id} className="rounded-2xl border border-stone-200 bg-white p-4">
                  <p className="font-semibold text-stone-950">Size {variant.size}</p>
                  <p className="text-sm text-stone-500">{variant.color} · còn {variant.stockQuantity}</p>
                </div>
              ))}
            </div>
          </div>
          <AddToCartForm productSlug={product.slug} variants={product.variants} />
        </div>
      </section>
    </main>
  );
}
