import Link from "next/link";
import { AuthForm } from "@/components/auth-form";

export default function LoginPage() {
  return (
    <main className="min-h-screen px-6 py-12">
      <AuthForm mode="login" />
      <p className="mt-6 text-center text-sm text-stone-600">
        Chưa có tài khoản? <Link className="font-semibold text-stone-950" href="/register">Đăng ký</Link>
      </p>
    </main>
  );
}
