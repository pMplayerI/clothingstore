import { AdminOrderDetailView } from "@/features/admin/orders/screens/admin-order-detail-page";

type AdminOrderPageProps = {
  params: Promise<{ orderCode: string }>;
};

export default async function AdminOrderPage({ params }: AdminOrderPageProps) {
  const { orderCode } = await params;

  return (
    <main className="mx-auto flex-1 w-full max-w-6xl px-6 py-12">
      <AdminOrderDetailView orderCode={orderCode} />
    </main>
  );
}
