"use client";

import Link from "next/link";
import { useEffect, useState } from "react";
import { getCurrentUser, logout } from "@/services/auth-service";
import { getLoyaltyAccount } from "@/services/loyalty-service";
import type { AuthUser } from "@/types/auth";

export function SiteHeader() {
  const [user, setUser] = useState<AuthUser | null>(null);
  const [points, setPoints] = useState<number | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    async function loadAccount() {
      const currentUser = await getCurrentUser();
      setUser(currentUser);
      if (currentUser) {
        const loyalty = await getLoyaltyAccount();
        setPoints(loyalty?.points ?? 0);
      } else {
        setPoints(null);
      }
    }

    function reloadAccount() {
      setLoading(true);
      loadAccount()
        .catch(() => {
          setUser(null);
          setPoints(null);
        })
        .finally(() => setLoading(false));
    }

    reloadAccount();
    window.addEventListener("auth-changed", reloadAccount);
    return () => window.removeEventListener("auth-changed", reloadAccount);
  }, []);

  async function submitLogout() {
    await logout();
    setUser(null);
    setPoints(null);
    window.location.href = "/";
  }

  return (
    <header className="border-b border-stone-200 bg-white/80">
      <nav className="mx-auto flex w-full max-w-6xl items-center justify-between px-6 py-4 text-sm font-semibold text-stone-700">
        <Link href="/" className="text-stone-950">Clothing Store</Link>
        <div className="flex items-center gap-4">
          <Link href="/cart">Giỏ hàng</Link>
          <Link href="/orders">Đơn hàng</Link>
          {loading ? null : user ? (
            <>
              <span className="text-stone-950">{user.fullName}</span>
              <span>{points ?? 0} điểm</span>
              {user.role === "ADMIN" ? <Link href="/admin">Admin</Link> : null}
              <button onClick={submitLogout} className="font-semibold text-stone-700">Đăng xuất</button>
            </>
          ) : (
            <>
              <Link href="/login">Đăng nhập</Link>
              <Link href="/register">Đăng ký</Link>
            </>
          )}
        </div>
      </nav>
    </header>
  );
}
