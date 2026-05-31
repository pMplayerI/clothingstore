import Link from "next/link";
import type { Product } from "@/features/products/types/product";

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
    <Link href={`/products/${product.slug}`} className="group block overflow-hidden rounded-[1.75rem] border border-stone-950/10 bg-[#fbfaf7] transition duration-300 hover:-translate-y-1 hover:border-stone-950/30 hover:shadow-2xl hover:shadow-stone-950/10 focus-visible:outline focus-visible:outline-2 focus-visible:outline-stone-950">
      <div className="relative aspect-[3/4] overflow-hidden bg-stone-200">
        {image ? (
          <img src={image.url} alt={image.altText} className="h-full w-full object-cover transition duration-500 group-hover:scale-105" />
        ) : (
          <div className="flex h-full items-center justify-center text-xs uppercase tracking-[0.25em] text-stone-500">No image</div>
        )}
        <span className="absolute left-4 top-4 rounded-full bg-white/90 px-3 py-1 text-[0.65rem] font-bold uppercase tracking-[0.2em] text-stone-950 backdrop-blur">
          {product.category}
        </span>
      </div>
      <div className="space-y-3 p-5">
        <div className="flex items-start justify-between gap-4">
          <h2 className="text-lg font-black uppercase leading-tight tracking-[-0.04em] text-stone-950">{product.name}</h2>
          <p className="whitespace-nowrap text-sm font-bold text-stone-700">{formatPrice(product.price)}</p>
        </div>
        <p className="line-clamp-2 text-sm leading-6 text-stone-500">{product.description}</p>
        <p className="text-xs font-bold uppercase tracking-[0.22em] text-stone-950">View product</p>
      </div>
    </Link>
  );
}
