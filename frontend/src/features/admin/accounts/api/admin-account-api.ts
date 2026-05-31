import { toAdminAccountRoleRequest, toAdminAccountStatusRequest } from "@/features/admin/accounts/dtos/admin-account-dto";
import type { AdminAccount, AdminAccountRole, AdminAccountStatus } from "@/features/admin/accounts/types/admin-account";

const apiBaseUrl = typeof window === "undefined" ? process.env.NEXT_PUBLIC_API_BASE_URL ?? "http://localhost:8080/api" : "/api";

async function readAdminAccountResponse(response: Response, fallbackMessage: string): Promise<AdminAccount> {
  if (!response.ok) {
    const message = await response.text();
    throw new Error(message || fallbackMessage);
  }

  return response.json();
}

export async function listAdminAccounts(): Promise<AdminAccount[]> {
  const response = await fetch(`${apiBaseUrl}/admin/accounts`, { cache: "no-store", credentials: "include" });

  if (!response.ok) {
    throw new Error("Admin account list failed");
  }

  return response.json();
}

export async function updateAdminAccountRole(id: number, role: AdminAccountRole): Promise<AdminAccount> {
  const response = await fetch(`${apiBaseUrl}/admin/accounts/${id}/role`, {
    method: "PUT",
    headers: { "Content-Type": "application/json" },
    credentials: "include",
    body: JSON.stringify(toAdminAccountRoleRequest(role)),
  });

  return readAdminAccountResponse(response, "Admin account role update failed");
}

export async function updateAdminAccountStatus(id: number, status: AdminAccountStatus): Promise<AdminAccount> {
  const response = await fetch(`${apiBaseUrl}/admin/accounts/${id}/status`, {
    method: "PUT",
    headers: { "Content-Type": "application/json" },
    credentials: "include",
    body: JSON.stringify(toAdminAccountStatusRequest(status)),
  });

  return readAdminAccountResponse(response, "Admin account status update failed");
}

export async function hardDeleteAdminAccount(id: number): Promise<void> {
  const response = await fetch(`${apiBaseUrl}/admin/accounts/${id}/hard`, { method: "DELETE", credentials: "include" });

  if (!response.ok) {
    const message = await response.text();
    throw new Error(message || "Admin account hard delete failed");
  }
}
