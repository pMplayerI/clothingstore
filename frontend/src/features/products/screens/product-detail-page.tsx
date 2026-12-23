import Link from "next/link";
import { AddToCartForm } from "@/features/products/components/add-to-cart-form";
import type { Product } from "@/features/products/types/product";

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
  const images = product.media.length > 0 ? product.media : [];
  const primaryImage = images[0];
  const activeVariants = product.variants.filter((variant) => variant.status === "ACTIVE");

  return (
    <main className="mx-auto flex-1 w-full max-w-7xl px-5 py-8 sm:px-8 lg:py-12">
      <Link href="/#catalog" className="inline-block py-1 text-xs font-bold uppercase tracking-[0.24em] text-stone-600 transition hover:text-stone-950">← Back to catalog</Link>
      <section className="mt-8 grid gap-8 lg:grid-cols-[1.12fr_0.88fr]">
        <div className="space-y-4">
          <div className="overflow-hidden rounded-[2.5rem] border border-stone-950/10 bg-stone-200 shadow-2xl shadow-stone-950/10">
            {primaryImage ? <img src={primaryImage.url} alt={primaryImage.altText} className="h-full max-h-[780px] w-full object-cover" /> : <div className="flex aspect-[4/5] items-center justify-center text-xs uppercase tracking-[0.25em] text-stone-600">No image</div>}
          </div>
          {images.length > 1 ? (
            <div className="grid grid-cols-2 gap-4 md:grid-cols-4">
              {images.slice(1, 5).map((image) => (
                <div key={image.id} className="overflow-hidden rounded-[1.5rem] border border-stone-950/10 bg-stone-200">
                  <img src={image.url} alt={image.altText} className="aspect-[3/4] w-full object-cover" />
                </div>
              ))}
            </div>
          ) : null}
        </div>

        <aside className="lg:sticky lg:top-32 lg:self-start">
          <div className="space-y-7 rounded-[2.5rem] border border-stone-950/10 bg-[#fbfaf7]/90 p-6 shadow-2xl shadow-stone-950/10 backdrop-blur sm:p-8">
            <div className="space-y-4">
              <p className="text-xs font-bold uppercase tracking-[0.35em] text-stone-600">{product.category}</p>
              <h1 className="text-4xl font-black uppercase leading-none tracking-[-0.07em] text-stone-950 sm:text-6xl">{product.name}</h1>
              <p className="text-2xl font-black text-stone-900">{formatPrice(product.price)}</p>
            </div>
            <p className="border-t border-stone-950/10 pt-5 text-sm leading-7 text-stone-600">{product.description}</p>
            <div className="space-y-3">
              <h2 className="text-xs font-bold uppercase tracking-[0.25em] text-stone-600">Available sizes</h2>
              <div className="grid grid-cols-2 gap-3">
                {activeVariants.map((variant) => (
                  <div key={variant.id} className="rounded-2xl border border-stone-950/10 bg-white p-4">
                    <p className="font-black uppercase text-stone-950">{variant.size}</p>
                    <p className="text-sm text-stone-600">{variant.color} · còn {variant.stockQuantity}</p>
                  </div>
                ))}
              </div>
            </div>
            <AddToCartForm productSlug={product.slug} variants={activeVariants} />
            <div className="grid gap-3 text-xs uppercase tracking-[0.18em] text-stone-600 sm:grid-cols-3">
              <p className="rounded-2xl border border-stone-950/10 p-3">Secure session</p>
              <p className="rounded-2xl border border-stone-950/10 p-3">Async worker</p>
              <p className="rounded-2xl border border-stone-950/10 p-3">Stock checked</p>
            </div>
          </div>
        </aside>
      </section>
    </main>
  );
}
