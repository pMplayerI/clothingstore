import type { AdminAccount } from "@/features/admin/accounts/types/admin-account";

export function replaceAdminAccount(accounts: AdminAccount[], updatedAccount: AdminAccount) {
  return accounts.map((account) => account.id === updatedAccount.id ? updatedAccount : account);
}

export function isCurrentAdminAccount(account: AdminAccount, currentAdminId: number | null) {
  return account.id === currentAdminId;
}

export function isSystemAccount(account: AdminAccount) {
  return account.email === "admin@clothingstore.local" || account.email === "deleted-user@clothingstore.local";
}
