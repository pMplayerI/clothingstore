import type { Product } from "@/features/products/types/product";

const apiBaseUrl = process.env.NEXT_PUBLIC_API_BASE_URL ?? "http://localhost:8080/api";

export async function listProducts(): Promise<Product[]> {
  const response = await fetch(`${apiBaseUrl}/products`, { cache: "no-store" });

  if (!response.ok) {
    throw new Error("Product list request failed");
  }

  return response.json();
}

export async function getProduct(slug: string): Promise<Product> {
  const response = await fetch(`${apiBaseUrl}/products/${slug}`, { cache: "no-store" });

  if (!response.ok) {
    throw new Error("Product detail request failed");
  }

  return response.json();
}
