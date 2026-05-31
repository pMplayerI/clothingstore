import type { LoginFormInput, LoginRequestDto, RegisterFormInput, RegisterRequestDto } from "@/features/auth/types/auth";

const emailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

function clean(value: FormDataEntryValue | null) {
  return String(value ?? "").trim();
}

export function parseLoginForm(formData: FormData): LoginFormInput {
  return {
    email: clean(formData.get("email")).toLowerCase(),
    password: String(formData.get("password") ?? ""),
  };
}

export function parseRegisterForm(formData: FormData): RegisterFormInput {
  return {
    username: clean(formData.get("username")),
    email: clean(formData.get("email")).toLowerCase(),
    password: String(formData.get("password") ?? ""),
    confirmPassword: String(formData.get("confirmPassword") ?? ""),
  };
}

export function toLoginRequest(input: LoginFormInput): LoginRequestDto {
  if (!emailPattern.test(input.email)) {
    throw new Error("Email phải đúng định dạng name@domain.tld.");
  }
  if (!input.password) {
    throw new Error("Mật khẩu không được để trống.");
  }
  return input;
}

export function toRegisterRequest(input: RegisterFormInput): RegisterRequestDto {
  if (!input.username) {
    throw new Error("Username không được để trống.");
  }
  if (!emailPattern.test(input.email)) {
    throw new Error("Email phải đúng định dạng name@domain.tld.");
  }
  if (input.password.length < 6) {
    throw new Error("Mật khẩu phải có ít nhất 6 ký tự.");
  }
  if (input.password !== input.confirmPassword) {
    throw new Error("Xác nhận mật khẩu không khớp.");
  }
  return { email: input.email, password: input.password, fullName: input.username };
}
