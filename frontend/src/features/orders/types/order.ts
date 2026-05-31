export type OrderItem = {
  id: number;
  variantId: number;
  productSlug: string;
  productName: string;
  size: string;
  color: string;
  unitPrice: number;
  quantity: number;
  lineTotal: number;
};

export type Payment = {
  id: number;
  provider: string;
  status: "PENDING" | "SUCCESS" | "FAILED";
  amount: number;
  transactionRef: string | null;
};

export type Order = {
  id: number;
  orderCode: string;
  userId: number;
  status: "PENDING_PAYMENT" | "PAID" | "PAYMENT_FAILED";
  subtotal: number;
  total: number;
  items: OrderItem[];
  payment: Payment;
};
