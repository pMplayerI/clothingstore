import { ProductCard } from "@/components/common/product-card";
import type { Product } from "@/types/product";

type ProductGridProps = {
  products: Product[];
};

export function ProductGrid({ products }: ProductGridProps) {
  if (products.length === 0) {
    return <p className="rounded-[2rem] border border-stone-950/10 bg-white/80 p-8 text-stone-600">Chưa có sản phẩm trong catalog.</p>;
  }

  const categories = Array.from(new Set(products.map((product) => product.category))).slice(0, 6);

  return (
    <section className="space-y-8">
      <div className="flex flex-wrap items-center justify-between gap-4 rounded-[2rem] border border-stone-950/10 bg-white/70 p-4 backdrop-blur">
        <div className="flex flex-wrap gap-2">
          <span className="rounded-full bg-stone-950 px-4 py-2 text-xs font-bold uppercase tracking-[0.2em] text-white">All</span>
          {categories.map((category) => (
            <span key={category} className="rounded-full border border-stone-950/10 px-4 py-2 text-xs font-bold uppercase tracking-[0.2em] text-stone-700">
              {category}
            </span>
          ))}
        </div>
        <p className="text-xs font-bold uppercase tracking-[0.22em] text-stone-500">{products.length} products</p>
      </div>
      <div className="grid gap-5 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4">
        {products.map((product) => (
          <ProductCard key={product.id} product={product} />
        ))}
      </div>
    </section>
  );
}
