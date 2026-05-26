export type AuthUser = {
  id: number;
  email: string;
  fullName: string;
  role: "ADMIN" | "USER";
};
