"use client";

import { useEffect, useState } from "react";
import { listAdminAccounts, updateAdminAccountRole, updateAdminAccountStatus } from "@/api/admin-account-api";
import { requireAdmin } from "@/hooks/use-admin-auth";
import { replaceAdminAccount } from "@/states/admin-account-state";
import type { AdminAccount, AdminAccountRole, AdminAccountStatus } from "@/types/admin-account";

export function useAdminAccounts() {
  const [accounts, setAccounts] = useState<AdminAccount[]>([]);
  const [currentAdminId, setCurrentAdminId] = useState<number | null>(null);
  const [error, setError] = useState("");

  useEffect(() => {
    requireAdmin()
      .then((admin) => {
        setCurrentAdminId(admin.id);
        return listAdminAccounts();
      })
      .then(setAccounts)
      .catch((exception) => setError(exception instanceof Error ? exception.message : "Không tải được tài khoản admin."));
  }, []);

  async function changeRole(id: number, role: AdminAccountRole) {
    setError("");
    try {
      const updatedAccount = await updateAdminAccountRole(id, role);
      setAccounts((currentAccounts) => replaceAdminAccount(currentAccounts, updatedAccount));
    } catch (exception) {
      setError(exception instanceof Error ? exception.message : "Không cập nhật được role tài khoản.");
    }
  }

  async function changeStatus(id: number, status: AdminAccountStatus) {
    if (status === "INACTIVE" && !window.confirm("Inactive tài khoản này?")) {
      return;
    }

    setError("");
    try {
      const updatedAccount = await updateAdminAccountStatus(id, status);
      setAccounts((currentAccounts) => replaceAdminAccount(currentAccounts, updatedAccount));
    } catch (exception) {
      setError(exception instanceof Error ? exception.message : "Không cập nhật được trạng thái tài khoản.");
    }
  }

  return { accounts, changeRole, changeStatus, currentAdminId, error };
}
