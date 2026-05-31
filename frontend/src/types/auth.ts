export type AuthUser = {
  id: number;
  email: string;
  fullName: string;
  role: "ADMIN" | "USER";
};

export type LoginFormInput = {
  email: string;
  password: string;
};

export type RegisterFormInput = LoginFormInput & {
  username: string;
  confirmPassword: string;
};

export type LoginRequestDto = LoginFormInput;

export type RegisterRequestDto = {
  email: string;
  password: string;
  fullName: string;
};
