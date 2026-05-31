"use client";

import { AdminPageHeader } from "@/components/common/AdminPageHeader";
import { listAdminAccountRoles, listAdminAccountStatuses } from "@/dtos/admin-account-dto";
import { useAdminAccounts } from "@/hooks/use-admin-accounts";
import { isCurrentAdminAccount } from "@/states/admin-account-state";
import { adminAccountSelectClass, adminActivateButtonClass, adminActiveStatusBadgeClass, adminInactiveStatusBadgeClass, adminInactivateButtonClass, adminTableHeadClass, adminTableRowClass, adminTableWrapperClass } from "@/styles/classes";
import type { AdminAccountRole } from "@/types/admin-account";

const roleOptions = listAdminAccountRoles();
const statusOptions = listAdminAccountStatuses();

export function AdminAccountsView() {
  const { accounts, changeRole, changeStatus, currentAdminId, error } = useAdminAccounts();

  return (
    <div className="space-y-6">
      <AdminPageHeader
        activeSection="accounts"
        eyebrow="Access control"
        title="Admin tài khoản"
        description="Kích hoạt tài khoản mới, đổi role và khóa/mở tài khoản khác. Admin không thể tự đổi role hoặc trạng thái của chính mình."
      />

      {error ? <p className="rounded-[2rem] border border-red-200 bg-red-50 p-6 text-red-700">{error}</p> : null}

      <div className={adminTableWrapperClass}>
        <table className="w-full min-w-[920px] text-left text-sm">
          <thead className={adminTableHeadClass}>
            <tr>
              <th className="p-4">Email</th>
              <th className="p-4">Tên</th>
              <th className="p-4">Role</th>
              <th className="p-4">Status</th>
              <th className="p-4">Thao tác</th>
            </tr>
          </thead>
          <tbody>
            {accounts.map((account) => {
              const isCurrentAdmin = isCurrentAdminAccount(account, currentAdminId);
              return (
                <tr key={account.id} className={adminTableRowClass}>
                  <td className="p-4 font-bold text-stone-950">{account.email}</td>
                  <td className="p-4 text-stone-600">{account.fullName}</td>
                  <td className="p-4">
                    <select
                      value={account.role}
                      disabled={isCurrentAdmin}
                      onChange={(event) => changeRole(account.id, event.target.value as AdminAccountRole)}
                      className={adminAccountSelectClass}
                    >
                      {roleOptions.map((role) => <option key={role} value={role}>{role}</option>)}
                    </select>
                  </td>
                  <td className="p-4">
                    <span className={account.status === "ACTIVE" ? adminActiveStatusBadgeClass : adminInactiveStatusBadgeClass}>{account.status}</span>
                  </td>
                  <td className="p-4">
                    {isCurrentAdmin ? (
                      <span className="text-xs font-bold uppercase tracking-[0.16em] text-stone-400">Không thể tự sửa</span>
                    ) : (
                      <div className="flex flex-wrap gap-2">
                        {statusOptions.map((status) => (
                          <button
                            key={status}
                            type="button"
                            disabled={account.status === status}
                            onClick={() => changeStatus(account.id, status)}
                            className={status === "ACTIVE" ? adminActivateButtonClass : adminInactivateButtonClass}
                          >
                            {status === "ACTIVE" ? "Active" : "Inactive"}
                          </button>
                        ))}
                      </div>
                    )}
                  </td>
                </tr>
              );
            })}
          </tbody>
        </table>
      </div>
    </div>
  );
}
