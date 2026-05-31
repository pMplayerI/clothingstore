import { CartView } from "@/features/cart/screens/cart-page";

export default function CartPage() {
  return (
    <main className="mx-auto flex-1 w-full max-w-5xl px-6 py-12">
      <h1 className="mb-8 text-4xl font-semibold tracking-tight text-stone-950">Giỏ hàng</h1>
      <CartView />
    </main>
  );
}
