import type { AdminProductRequestDto, Product } from "@/features/products/types/product";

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

function assertPositive(value: number, message: string) {
  if (!Number.isFinite(value) || value < 1) {
    throw new Error(message);
  }
}

function assertSlug(value: string) {
  assertText(value, "Slug sản phẩm không được để trống.");
  if (!/^[a-z0-9]+(?:-[a-z0-9]+)*$/.test(value)) {
    throw new Error("Slug chỉ được gồm chữ thường, số và dấu gạch ngang, ví dụ: ao-khoac-den.");
  }
}

export function toAdminProductRequest(product: Product): AdminProductRequestDto {
  assertText(product.name, "Tên sản phẩm không được để trống.");
  assertSlug(product.slug);
  assertText(product.description, "Mô tả sản phẩm không được để trống.");
  assertText(product.category, "Category sản phẩm không được để trống.");
  assertText(product.status, "Status sản phẩm không được để trống.");

  const variants = product.variants.length ? product.variants : [];
  if (variants.length === 0) {
    throw new Error("Sản phẩm phải có ít nhất một variant.");
  }

  variants.forEach((variant) => {
    assertText(variant.size, "Size variant không được để trống.");
    assertText(variant.color, "Màu variant không được để trống.");
    assertText(variant.sku, "SKU variant không được để trống.");
    assertText(variant.status, "Status variant không được để trống.");
    assertNonNegative(variant.price, "Giá variant không hợp lệ.");
    assertNonNegative(variant.stockQuantity, "Tồn kho variant không hợp lệ.");
  });

  const media = product.media.filter((item) => item.url || item.objectKey);
  media.forEach((item) => {
    assertPositive(item.sortOrder, "Thứ tự ảnh phải lớn hơn hoặc bằng 1.");
  });
  const sortedMediaOrders = media.map((item) => item.sortOrder).sort((left, right) => left - right);
  sortedMediaOrders.forEach((sortOrder, index) => {
    if (sortOrder !== index + 1) {
      throw new Error("Thứ tự ảnh phải bắt đầu từ 1 và tăng liên tiếp, không được trùng hoặc bỏ số.");
    }
  });

  return {
    ...product,
    id: product.id || 0,
    price: variants[0].price,
    variants,
    media,
  };
}
