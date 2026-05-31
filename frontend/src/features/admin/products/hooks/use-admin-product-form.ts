"use client";

import { useState } from "react";
import { useRouter } from "next/navigation";
import { saveAdminProduct, uploadAdminProductImage } from "@/features/admin/products/api/admin-product-api";
import { toAdminProductRequest } from "@/features/admin/products/dtos/admin-product-dto";
import {
  addMedia,
  addVariant,
  emptyProduct,
  patchMedia,
  patchProduct,
  patchVariant,
  removeMedia,
  removeVariant,
} from "@/features/admin/products/states/admin-product-form-state";
import type { Product, ProductMedia, ProductVariant } from "@/features/products/types/product";

export function useAdminProductForm(product?: Product) {
  const router = useRouter();
  const [draft, setDraft] = useState<Product>(product ?? emptyProduct);
  const [error, setError] = useState("");
  const [uploadingIndex, setUploadingIndex] = useState<number | null>(null);

  async function submit(event: React.FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setError("");
    try {
      await saveAdminProduct(toAdminProductRequest(draft));
      router.push("/admin/products");
      router.refresh();
    } catch (exception) {
      setError(exception instanceof Error ? exception.message : "Không lưu được sản phẩm.");
    }
  }

  function updateProduct(patch: Partial<Product>) {
    setDraft((currentDraft) => patchProduct(currentDraft, patch));
  }

  function updateVariant(index: number, patch: Partial<ProductVariant>) {
    setDraft((currentDraft) => patchVariant(currentDraft, index, patch));
  }

  function appendVariant() {
    setDraft(addVariant);
  }

  function deleteVariant(index: number) {
    setDraft((currentDraft) => removeVariant(currentDraft, index));
  }

  function updateMedia(index: number, patch: Partial<ProductMedia>) {
    setDraft((currentDraft) => patchMedia(currentDraft, index, patch));
  }

  function appendMedia() {
    setDraft(addMedia);
  }

  function deleteMedia(index: number) {
    setDraft((currentDraft) => removeMedia(currentDraft, index));
  }

  async function uploadImage(index: number, file: File | null) {
    if (!file) {
      return;
    }
    setError("");
    setUploadingIndex(index);
    try {
      const media = await uploadAdminProductImage(file);
      setDraft((currentDraft) => patchMedia(currentDraft, index, { ...media, altText: currentDraft.name || media.altText, sortOrder: currentDraft.media[index]?.sortOrder ?? index + 1 }));
    } catch {
      setError("Không upload được ảnh.");
    } finally {
      setUploadingIndex(null);
    }
  }

  return {
    draft,
    error,
    uploadingIndex,
    submit,
    updateProduct,
    updateVariant,
    appendVariant,
    deleteVariant,
    updateMedia,
    appendMedia,
    deleteMedia,
    uploadImage,
  };
}
