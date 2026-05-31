import { OrderDetailView } from "@/screens/order-detail-page";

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
