import { OrderDetailView } from "@/components/order-detail-view";

type OrderPageProps = {
  params: Promise<{ orderCode: string }>;
};

export default async function OrderPage({ params }: OrderPageProps) {
  const { orderCode } = await params;

  return (
    <main className="mx-auto min-h-screen w-full max-w-5xl px-6 py-12">
      <OrderDetailView orderCode={orderCode} />
    </main>
  );
}
