import type { Product, ProductMedia, ProductVariant } from "@/features/products/types/product";

export const emptyVariant: ProductVariant = { id: 0, size: "M", color: "Default", sku: "", price: 299000, stockQuantity: 20, status: "ACTIVE" };
export const emptyMedia: ProductMedia = { id: 0, objectKey: "", url: "", altText: "", sortOrder: 1 };

export const emptyProduct: Product = {
  id: 0,
  name: "",
  slug: "",
  description: "",
  category: "SHIRT",
  price: 299000,
  status: "ACTIVE",
  variants: [emptyVariant],
  media: [emptyMedia],
};

export function patchProduct(product: Product, patch: Partial<Product>): Product {
  return { ...product, ...patch };
}

export function patchVariant(product: Product, index: number, patch: Partial<ProductVariant>): Product {
  return {
    ...product,
    variants: product.variants.map((variant, current) => current === index ? { ...variant, ...patch } : variant),
  };
}

export function addVariant(product: Product): Product {
  return { ...product, variants: [...product.variants, { ...emptyVariant, price: product.variants[0]?.price ?? product.price }] };
}

export function removeVariant(product: Product, index: number): Product {
  if (index === 0) {
    return product;
  }

  return { ...product, variants: product.variants.filter((_, current) => current !== index) };
}

export function patchMedia(product: Product, index: number, patch: Partial<ProductMedia>): Product {
  return {
    ...product,
    media: product.media.map((media, current) => current === index ? { ...media, ...patch } : media),
  };
}

export function addMedia(product: Product): Product {
  return { ...product, media: [...product.media, { ...emptyMedia, sortOrder: product.media.length + 1 }] };
}

export function removeMedia(product: Product, index: number): Product {
  return { ...product, media: product.media.filter((_, current) => current !== index) };
}
