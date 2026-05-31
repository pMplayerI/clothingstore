import type { ReactNode } from "react";
import { cookies } from "next/headers";
import { redirect } from "next/navigation";
import type { AuthUser } from "@/features/auth/types/auth";

const apiBaseUrl = process.env.NEXT_PUBLIC_API_BASE_URL ?? "http://localhost:8080/api";

type AdminLayoutProps = {
  children: ReactNode;
};

async function getServerUser(): Promise<AuthUser | null> {
  const cookieStore = await cookies();
  const response = await fetch(`${apiBaseUrl}/auth/me`, {
    cache: "no-store",
    headers: {
      cookie: cookieStore.toString(),
    },
  });

  if (response.status === 401 || response.status === 403) {
    return null;
  }

  if (!response.ok) {
    return null;
  }

  return response.json();
}

export default async function AdminLayout({ children }: AdminLayoutProps) {
  const user = await getServerUser();

  if (!user) {
    redirect("/login");
  }

  if (user.role !== "ADMIN") {
    return (
      <main className="mx-auto flex-1 w-full max-w-3xl px-6 py-12">
        <section className="rounded-[2rem] border border-red-200 bg-red-50 p-8 text-red-800 shadow-xl shadow-red-950/5">
          <p className="text-xs font-bold uppercase tracking-[0.28em] text-red-600">Access denied</p>
          <h1 className="mt-3 text-4xl font-black uppercase tracking-[-0.06em] text-red-950">Không có quyền truy cập Admin</h1>
          <p className="mt-4 text-sm leading-7">
            Tài khoản hiện tại không có quyền Admin. Vui lòng đăng nhập bằng tài khoản Admin để truy cập khu vực quản trị.
          </p>
        </section>
      </main>
    );
  }

  return children;
}
