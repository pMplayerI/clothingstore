import type { AdminAccountRole, AdminAccountRoleRequest, AdminAccountStatus, AdminAccountStatusRequest } from "@/features/admin/accounts/types/admin-account";

const adminAccountRoles: AdminAccountRole[] = ["ADMIN", "USER"];
const adminAccountStatuses: AdminAccountStatus[] = ["ACTIVE", "INACTIVE"];

export function listAdminAccountRoles() {
  return adminAccountRoles;
}

export function listAdminAccountStatuses() {
  return adminAccountStatuses;
}

export function toAdminAccountRoleRequest(role: AdminAccountRole): AdminAccountRoleRequest {
  return { role };
}

export function toAdminAccountStatusRequest(status: AdminAccountStatus): AdminAccountStatusRequest {
  return { status };
}
