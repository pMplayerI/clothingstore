import type { AdminProductRequestDto, Product } from "@/types/product";

function assertText(value: string, message: string) {
  if (!value.trim()) {
    throw new Error(message);
  }
}

function assertNonNegative(value: number, message: string) {
  if (!Number.isFinite(value) || value < 0) {
    throw new Error(message);
  }
}

export function toAdminProductRequest(product: Product): AdminProductRequestDto {
  assertText(product.name, "Tên sản phẩm không được để trống.");
  assertText(product.slug, "Slug sản phẩm không được để trống.");
  assertText(product.description, "Mô tả sản phẩm không được để trống.");
  assertText(product.category, "Category sản phẩm không được để trống.");
  assertText(product.status, "Status sản phẩm không được để trống.");
  assertNonNegative(product.price, "Giá sản phẩm không hợp lệ.");

  const variants = product.variants.length ? product.variants : [];
  if (variants.length === 0) {
    throw new Error("Sản phẩm phải có ít nhất một variant.");
  }

  variants.forEach((variant) => {
    assertText(variant.size, "Size variant không được để trống.");
    assertText(variant.color, "Màu variant không được để trống.");
    assertText(variant.sku, "SKU variant không được để trống.");
    assertNonNegative(variant.price, "Giá variant không hợp lệ.");
    assertNonNegative(variant.stockQuantity, "Tồn kho variant không hợp lệ.");
  });

  return {
    ...product,
    id: product.id || 0,
    variants,
    media: product.media.filter((media) => media.url || media.objectKey),
  };
}
