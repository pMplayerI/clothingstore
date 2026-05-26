import Link from "next/link";
import { AuthForm } from "@/components/auth-form";

export default function RegisterPage() {
  return (
    <main className="min-h-screen px-6 py-12">
      <AuthForm mode="register" />
      <p className="mt-6 text-center text-sm text-stone-600">
        Đã có tài khoản? <Link className="font-semibold text-stone-950" href="/login">Đăng nhập</Link>
      </p>
    </main>
  );
}
