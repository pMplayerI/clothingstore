import type { AdminAccount } from "@/types/admin-account";

export function replaceAdminAccount(accounts: AdminAccount[], updatedAccount: AdminAccount) {
  return accounts.map((account) => account.id === updatedAccount.id ? updatedAccount : account);
}

export function isCurrentAdminAccount(account: AdminAccount, currentAdminId: number | null) {
  return account.id === currentAdminId;
}
