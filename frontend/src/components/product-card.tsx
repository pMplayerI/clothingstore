import Link from "next/link";
import type { Product } from "@/types/product";

function formatPrice(price: number) {
  return new Intl.NumberFormat("vi-VN", {
    style: "currency",
    currency: "VND",
    maximumFractionDigits: 0,
  }).format(price);
}

type ProductCardProps = {
  product: Product;
};

export function ProductCard({ product }: ProductCardProps) {
  const image = product.media[0];

  return (
    <Link href={`/products/${product.slug}`} className="group overflow-hidden rounded-3xl border border-stone-200 bg-white shadow-sm transition hover:-translate-y-1 hover:shadow-md">
      <div className="aspect-[4/5] overflow-hidden bg-stone-100">
        {image ? (
          <img src={image.url} alt={image.altText} className="h-full w-full object-cover transition duration-300 group-hover:scale-105" />
        ) : null}
      </div>
      <div className="space-y-2 p-5">
        <p className="text-xs font-semibold uppercase tracking-[0.25em] text-stone-400">{product.category}</p>
        <h2 className="text-lg font-semibold text-stone-950">{product.name}</h2>
        <p className="text-sm text-stone-600">{formatPrice(product.price)}</p>
      </div>
    </Link>
  );
}
