import { AdminOrderDetailView } from "@/components/admin-order-detail-view";

type AdminOrderPageProps = {
  params: Promise<{ orderCode: string }>;
};

export default async function AdminOrderPage({ params }: AdminOrderPageProps) {
  const { orderCode } = await params;

  return (
    <main className="mx-auto min-h-screen w-full max-w-6xl px-6 py-12">
      <AdminOrderDetailView orderCode={orderCode} />
    </main>
  );
}
