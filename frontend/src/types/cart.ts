export type CartItem = {
  variantId: number;
  productSlug: string;
  productName: string;
  imageUrl: string;
  size: string;
  color: string;
  unitPrice: number;
  quantity: number;
  stockQuantity: number;
};

export type Cart = {
  userId: number;
  items: CartItem[];
  total: number;
};

export type AddCartItemRequestDto = {
  productSlug: string;
  variantId: number;
  quantity: number;
};

export type UpdateCartItemRequestDto = {
  quantity: number;
};
