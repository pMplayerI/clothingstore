"use client";

import { useEffect, useState } from "react";
import { getCurrentUser, logout } from "@/features/auth/api/auth-api";
import { getLoyaltyAccount } from "@/features/loyalty/api/loyalty-api";
import type { AuthUser } from "@/features/auth/types/auth";

export function useSiteHeaderAccount() {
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

  return { user, points, loading, submitLogout };
}
