type HeroSectionProps = {
  apiStatus: string;
};

export function HeroSection({ apiStatus }: HeroSectionProps) {
  return (
    <section className="flex flex-col justify-center gap-10 py-10">
      <section className="max-w-3xl space-y-6">
        <p className="text-sm font-semibold uppercase tracking-[0.3em] text-stone-500">
          Clothing Store
        </p>
        <h1 className="text-5xl font-semibold tracking-tight text-stone-950 sm:text-7xl">
          Nền tảng e-commerce bán quần áo theo Clean Architecture.
        </h1>
        <p className="max-w-2xl text-lg leading-8 text-stone-600">
          Frontend, backend, worker và infrastructure được tách boundary rõ ràng để dễ mở rộng catalog, cart và checkout.
        </p>
      </section>
      <section className="grid gap-4 sm:grid-cols-3">
        {[
          "Next.js + Tailwind",
          "Spring Boot Core API",
          "Kafka, Redis, MariaDB, MinIO",
        ].map((item) => (
          <div key={item} className="rounded-3xl border border-stone-200 bg-white p-6 shadow-sm">
            <p className="text-sm font-medium text-stone-700">{item}</p>
          </div>
        ))}
      </section>
      <p className="text-sm text-stone-500">API status: {apiStatus}</p>
    </section>
  );
}
