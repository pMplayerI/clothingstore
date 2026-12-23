"use client";

import Link from "next/link";
import { useSiteHeaderAccount } from "@/features/auth/hooks/use-site-header-account";

export function SiteHeader() {
  const { user, points, loading, submitLogout } = useSiteHeaderAccount();

  return (
    <header className="sticky top-0 z-30 border-b border-stone-950/10 bg-[#f8f5ef]/90 backdrop-blur-xl">
      <div className="border-b border-stone-950/10 bg-stone-950 px-4 py-2 text-center text-[0.68rem] font-semibold uppercase tracking-[0.3em] text-stone-50">
        Premium essentials · COD checkout · Loyalty points
      </div>
      <nav aria-label="Điều hướng chính" className="mx-auto flex w-full max-w-7xl flex-col gap-4 px-5 py-4 text-sm font-semibold text-stone-700 lg:flex-row lg:items-center lg:justify-between lg:px-8">
        <div className="flex items-center justify-between gap-4">
          <Link href="/" className="text-xl font-black uppercase tracking-[-0.04em] text-stone-950">
            ClothingStore
          </Link>
          <Link href="/cart" className="rounded-full border border-stone-950 px-4 py-2 text-xs uppercase tracking-[0.2em] text-stone-950 lg:hidden">
            Cart
          </Link>
        </div>

        <div className="flex flex-wrap items-center gap-2 text-xs uppercase tracking-[0.18em]">
          <Link className="rounded-full px-3 py-2 transition hover:bg-white" href="/">New arrivals</Link>
          <Link className="rounded-full px-3 py-2 transition hover:bg-white" href="/#catalog">Catalog</Link>
          <Link className="rounded-full px-3 py-2 transition hover:bg-white" href="/orders">Orders</Link>
          <Link className="hidden rounded-full px-3 py-2 transition hover:bg-white lg:inline-flex" href="/cart">Cart</Link>
          {loading ? null : user ? (
            <>
              <span className="rounded-full bg-white px-3 py-2 text-stone-950">{user.fullName}</span>
              <span className="rounded-full border border-amber-300 bg-amber-100 px-3 py-2 text-amber-950">{points ?? 0} pts</span>
              {user.role === "ADMIN" ? <Link className="rounded-full bg-stone-950 px-3 py-2 text-white" href="/admin">Admin</Link> : null}
              <button onClick={submitLogout} className="rounded-full px-3 py-2 text-xs font-semibold uppercase tracking-[0.18em] text-stone-700 transition hover:bg-white">
                Logout
              </button>
            </>
          ) : (
            <>
              <Link className="rounded-full px-3 py-2 transition hover:bg-white" href="/login">Login</Link>
              <Link className="rounded-full bg-stone-950 px-3 py-2 text-white" href="/register">Join</Link>
            </>
          )}
        </div>
      </nav>
    </header>
  );
}
