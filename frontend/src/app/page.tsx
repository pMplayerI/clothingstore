import { HeroSection } from "@/components/common/hero-section";
import { ProductGrid } from "@/components/common/product-grid";
import { getHealthStatus } from "@/api/health-api";
import { listProducts } from "@/api/product-api";

export default async function Home() {
  let apiStatus = "unavailable";
  let products: Awaited<ReturnType<typeof listProducts>> = [];
  let catalogError = "";

  try {
    const health = await getHealthStatus();
    apiStatus = `${health.service} ${health.status}`;
  } catch {
    apiStatus = "backend unavailable";
  }

  try {
    products = await listProducts();
  } catch {
    catalogError = "Không tải được catalog từ backend.";
  }

  return (
    <main className="mx-auto flex min-h-screen w-full max-w-7xl flex-col gap-16 px-5 py-8 sm:px-8 lg:py-12">
      <HeroSection apiStatus={apiStatus} />
      <section id="catalog" className="space-y-8 scroll-mt-32">
        <div className="flex flex-col gap-4 border-t border-stone-950/10 pt-10 lg:flex-row lg:items-end lg:justify-between">
          <div className="space-y-3">
            <p className="text-xs font-bold uppercase tracking-[0.35em] text-stone-500">Catalog</p>
            <h2 className="max-w-2xl text-4xl font-black uppercase leading-none tracking-[-0.06em] text-stone-950 sm:text-6xl">New season essentials</h2>
          </div>
          <p className="max-w-md text-sm leading-7 text-stone-600">
            Image-led product discovery, category chips and clean commerce metadata inspired by premium fashion storefronts.
          </p>
        </div>
        {catalogError ? <p className="rounded-[2rem] border border-red-200 bg-red-50 p-6 text-red-700">{catalogError}</p> : <ProductGrid products={products} />}
      </section>
    </main>
  );
}
