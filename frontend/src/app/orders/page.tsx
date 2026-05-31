import { OrdersView } from "@/features/orders/screens/orders-page";

export default function OrdersPage() {
  return (
    <main className="mx-auto flex-1 w-full max-w-5xl px-6 py-12">
      <h1 className="mb-8 text-4xl font-semibold tracking-tight text-stone-950">Đơn hàng</h1>
      <OrdersView />
    </main>
  );
}
