import { HeroSection } from "@/components/hero-section";
import { ProductGrid } from "@/components/product-grid";
import { getHealthStatus } from "@/services/health-service";
import { listProducts } from "@/services/product-service";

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
    <main className="mx-auto flex min-h-screen w-full max-w-6xl flex-col gap-12 px-6 py-12">
      <HeroSection apiStatus={apiStatus} />
      <section className="space-y-6">
        <div className="space-y-2">
          <p className="text-sm font-semibold uppercase tracking-[0.3em] text-stone-500">Catalog</p>
          <h2 className="text-3xl font-semibold tracking-tight text-stone-950">Sản phẩm mới</h2>
        </div>
        {catalogError ? <p className="rounded-3xl border border-red-200 bg-red-50 p-6 text-red-700">{catalogError}</p> : <ProductGrid products={products} />}
      </section>
    </main>
  );
}
