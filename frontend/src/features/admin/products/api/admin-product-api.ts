import type { AdminProductRequestDto, Product } from "@/features/products/types/product";

const apiBaseUrl = typeof window === "undefined" ? process.env.NEXT_PUBLIC_API_BASE_URL ?? "http://localhost:8080/api" : "/api";

export async function listAdminProducts(): Promise<Product[]> {
  const response = await fetch(`${apiBaseUrl}/admin/products`, { cache: "no-store", credentials: "include" });

  if (!response.ok) {
    throw new Error("Admin product list failed");
  }

  return response.json();
}

export async function getAdminProduct(id: string): Promise<Product> {
  const response = await fetch(`${apiBaseUrl}/admin/products/${id}`, { cache: "no-store", credentials: "include" });

  if (!response.ok) {
    throw new Error("Admin product detail failed");
  }

  return response.json();
}

export async function saveAdminProduct(request: AdminProductRequestDto): Promise<Product> {
  const response = await fetch(request.id ? `${apiBaseUrl}/admin/products/${request.id}` : `${apiBaseUrl}/admin/products`, {
    method: request.id ? "PUT" : "POST",
    headers: { "Content-Type": "application/json" },
    credentials: "include",
    body: JSON.stringify(request),
  });

  if (!response.ok) {
    const message = await response.text();
    throw new Error(message || "Admin product save failed");
  }

  return response.json();
}

export async function deleteAdminProduct(id: number): Promise<void> {
  const response = await fetch(`${apiBaseUrl}/admin/products/${id}`, { method: "DELETE", credentials: "include" });

  if (!response.ok) {
    throw new Error("Admin product delete failed");
  }
}

export async function hardDeleteAdminProduct(id: number): Promise<void> {
  const response = await fetch(`${apiBaseUrl}/admin/products/${id}/hard`, { method: "DELETE", credentials: "include" });

  if (!response.ok) {
    throw new Error("Admin product hard delete failed");
  }
}

export async function uploadAdminProductImage(file: File): Promise<Product["media"][number]> {
  const formData = new FormData();
  formData.append("file", file);

  const response = await fetch(`${apiBaseUrl}/admin/products/media`, {
    method: "POST",
    credentials: "include",
    body: formData,
  });

  if (!response.ok) {
    throw new Error("Admin product image upload failed");
  }

  return response.json();
}
