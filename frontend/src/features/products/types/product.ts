export type ProductVariant = {
  id: number;
  size: string;
  color: string;
  sku: string;
  price: number;
  stockQuantity: number;
  status: string;
};

export type ProductMedia = {
  id: number;
  objectKey: string;
  url: string;
  altText: string;
  sortOrder: number;
};

export type Product = {
  id: number;
  name: string;
  slug: string;
  description: string;
  category: string;
  price: number;
  status: string;
  variants: ProductVariant[];
  media: ProductMedia[];
};

export type AdminProductRequestDto = Product;
