"use client";

import { useState } from "react";
import { useRouter } from "next/navigation";
import { login, register } from "@/services/auth-service";

type AuthFormProps = {
  mode: "login" | "register";
};

export function AuthForm({ mode }: AuthFormProps) {
  const router = useRouter();
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  async function submit(formData: FormData) {
    setError("");
    setLoading(true);
    try {
      const email = String(formData.get("email") ?? "");
      const password = String(formData.get("password") ?? "");
      if (mode === "register") {
        const fullName = String(formData.get("fullName") ?? "");
        await register(email, password, fullName);
        await login(email, password);
      } else {
        await login(email, password);
      }
      window.dispatchEvent(new Event("auth-changed"));
      router.push("/");
      router.refresh();
    } catch {
      setError(mode === "login" ? "Đăng nhập thất bại." : "Đăng ký thất bại.");
    } finally {
      setLoading(false);
    }
  }

  return (
    <form action={submit} className="mx-auto flex w-full max-w-md flex-col gap-4 rounded-3xl border border-stone-200 bg-white p-6 shadow-sm">
      <h1 className="text-3xl font-semibold text-stone-950">{mode === "login" ? "Đăng nhập" : "Đăng ký"}</h1>
      {mode === "register" ? <input name="fullName" required placeholder="Họ tên" className="rounded-2xl border border-stone-200 px-4 py-3" /> : null}
      <input name="email" required type="email" placeholder="Email" className="rounded-2xl border border-stone-200 px-4 py-3" />
      <input name="password" required type="password" placeholder="Mật khẩu" className="rounded-2xl border border-stone-200 px-4 py-3" />
      {error ? <p className="text-sm text-red-600">{error}</p> : null}
      <button disabled={loading} className="rounded-2xl bg-stone-950 px-4 py-3 font-semibold text-white disabled:opacity-60">
        {loading ? "Đang xử lý..." : mode === "login" ? "Đăng nhập" : "Tạo tài khoản"}
      </button>
    </form>
  );
}
