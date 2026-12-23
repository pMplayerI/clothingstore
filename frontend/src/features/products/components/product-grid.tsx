"use client";

import { useState } from "react";
import { ProductCard } from "@/features/products/components/product-card";
import type { Product } from "@/features/products/types/product";

type ProductGridProps = {
  products: Product[];
};

function categoryButtonClass(isActive: boolean) {
  return isActive
    ? "rounded-full bg-stone-950 px-4 py-2 text-xs font-bold uppercase tracking-[0.2em] text-white"
    : "rounded-full border border-stone-950/10 px-4 py-2 text-xs font-bold uppercase tracking-[0.2em] text-stone-700 transition hover:border-stone-950/30 hover:bg-white";
}

export function ProductGrid({ products }: ProductGridProps) {
  const [activeCategory, setActiveCategory] = useState("ALL");

  if (products.length === 0) {
    return <p className="rounded-[2rem] border border-stone-950/10 bg-white/80 p-8 text-stone-600">Chưa có sản phẩm trong catalog.</p>;
  }

  const categories = Array.from(new Set(products.map((product) => product.category))).slice(0, 6);
  const visibleProducts = activeCategory === "ALL" ? products : products.filter((product) => product.category === activeCategory);

  return (
    <section className="space-y-8">
      <div className="flex flex-wrap items-center justify-between gap-4 rounded-[2rem] border border-stone-950/10 bg-white/70 p-4 backdrop-blur">
        <div className="flex flex-wrap gap-2">
          <button type="button" aria-pressed={activeCategory === "ALL"} onClick={() => setActiveCategory("ALL")} className={categoryButtonClass(activeCategory === "ALL")}>
            All
          </button>
          {categories.map((category) => (
            <button type="button" key={category} aria-pressed={activeCategory === category} onClick={() => setActiveCategory(category)} className={categoryButtonClass(activeCategory === category)}>
              {category}
            </button>
          ))}
        </div>
        <p className="text-xs font-bold uppercase tracking-[0.22em] text-stone-600">{visibleProducts.length} products</p>
      </div>
      {visibleProducts.length === 0 ? (
        <p className="rounded-[2rem] border border-stone-950/10 bg-white/80 p-8 text-stone-600">Không có sản phẩm trong category này.</p>
      ) : (
        <div className="grid gap-5 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4">
          {visibleProducts.map((product) => (
            <ProductCard key={product.id} product={product} />
          ))}
        </div>
      )}
    </section>
  );
}
