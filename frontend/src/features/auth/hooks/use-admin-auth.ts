"use client";

import { getCurrentUser } from "@/features/auth/api/auth-api";

export async function requireAdmin() {
  const user = await getCurrentUser();
  if (!user) {
    throw new Error("Bạn cần đăng nhập admin.");
  }
  if (user.role !== "ADMIN") {
    throw new Error("Tài khoản không có quyền admin.");
  }
  return user;
}
