import Link from "next/link";

type HeroSectionProps = {
  apiStatus: string;
};

export function HeroSection({ apiStatus }: HeroSectionProps) {
  return (
    <section className="grid min-h-[72vh] overflow-hidden rounded-[2.5rem] border border-stone-950/10 bg-stone-950 text-white shadow-2xl shadow-stone-950/10 lg:grid-cols-[1.05fr_0.95fr]">
      <div className="flex flex-col justify-between gap-12 p-8 sm:p-12 lg:p-16">
        <div className="space-y-7">
          <p className="text-xs font-semibold uppercase tracking-[0.4em] text-stone-300">ClothingStore / Phase 8</p>
          <h1 className="max-w-3xl text-5xl font-black uppercase leading-[0.9] tracking-[-0.08em] sm:text-7xl lg:text-8xl">
            Weather ready. Street clean.
          </h1>
          <p className="max-w-xl text-base leading-8 text-stone-300 sm:text-lg">
            Trải nghiệm mua sắm quần áo theo phong cách premium: hình ảnh lớn, catalog rõ ràng, checkout nhanh và dashboard vận hành gọn.
          </p>
          <div className="flex flex-wrap gap-3">
            <Link href="#catalog" className="rounded-full bg-white px-6 py-3 text-sm font-bold uppercase tracking-[0.2em] text-stone-950 transition hover:bg-amber-100">
              Shop catalog
            </Link>
            <Link href="/cart" className="rounded-full border border-white/40 px-6 py-3 text-sm font-bold uppercase tracking-[0.2em] text-white transition hover:bg-white/10">
              View cart
            </Link>
          </div>
        </div>
        <div className="grid gap-3 text-xs uppercase tracking-[0.18em] text-stone-300 sm:grid-cols-3">
          <p className="rounded-2xl border border-white/15 p-4">Next.js storefront</p>
          <p className="rounded-2xl border border-white/15 p-4">COD checkout</p>
          <p className="rounded-2xl border border-white/15 p-4">API {apiStatus}</p>
        </div>
      </div>
      <div className="relative min-h-[26rem] bg-[linear-gradient(135deg,#f5f2ed_0%,#d9d0c2_45%,#7c2d12_45%,#7c2d12_55%,#1c1917_55%,#1c1917_100%)]">
        <div className="absolute inset-6 rounded-[2rem] border border-white/30 bg-white/10 backdrop-blur-[1px]" />
        <div className="absolute bottom-8 left-8 right-8 rounded-[2rem] bg-white p-6 text-stone-950 shadow-2xl">
          <p className="text-xs font-bold uppercase tracking-[0.3em] text-stone-500">Reference direction</p>
          <p className="mt-3 text-2xl font-black uppercase tracking-[-0.05em]">Editorial commerce layout inspired by premium outerwear stores.</p>
        </div>
      </div>
    </section>
  );
}
