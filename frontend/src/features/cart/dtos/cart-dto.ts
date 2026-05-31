import type { AddCartItemRequestDto, UpdateCartItemRequestDto } from "@/features/cart/types/cart";

function validateQuantity(quantity: number) {
  if (!Number.isInteger(quantity) || quantity < 1) {
    throw new Error("Số lượng phải là số nguyên lớn hơn hoặc bằng 1.");
  }
}

function validateVariantId(variantId: number) {
  if (!Number.isInteger(variantId) || variantId < 1) {
    throw new Error("Biến thể sản phẩm không hợp lệ.");
  }
}

export function toAddCartItemRequest(productSlug: string, variantId: number, quantity: number): AddCartItemRequestDto {
  const cleanProductSlug = productSlug.trim();
  if (!cleanProductSlug) {
    throw new Error("Sản phẩm không hợp lệ.");
  }
  validateVariantId(variantId);
  validateQuantity(quantity);
  return { productSlug: cleanProductSlug, variantId, quantity };
}

export function toUpdateCartItemRequest(quantity: number): UpdateCartItemRequestDto {
  validateQuantity(quantity);
  return { quantity };
}
