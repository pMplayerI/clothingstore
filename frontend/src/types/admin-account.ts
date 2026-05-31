export type AdminAccountRole = "ADMIN" | "USER";
export type AdminAccountStatus = "ACTIVE" | "INACTIVE";

export type AdminAccount = {
  id: number;
  email: string;
  fullName: string;
  role: AdminAccountRole;
  status: AdminAccountStatus;
};

export type AdminAccountRoleRequest = {
  role: AdminAccountRole;
};

export type AdminAccountStatusRequest = {
  status: AdminAccountStatus;
};
