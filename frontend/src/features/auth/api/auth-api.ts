import type { AuthUser, LoginRequestDto, RegisterRequestDto } from "@/features/auth/types/auth";

const apiBaseUrl = typeof window === "undefined" ? process.env.NEXT_PUBLIC_API_BASE_URL ?? "http://localhost:8080/api" : "/api";

export async function getCurrentUser(): Promise<AuthUser | null> {
  const response = await fetch(`${apiBaseUrl}/auth/me`, { cache: "no-store", credentials: "include" });

  if (response.status === 401 || response.status === 403) {
    return null;
  }

  if (!response.ok) {
    throw new Error("Current user request failed");
  }

  return response.json();
}

export async function login(request: LoginRequestDto): Promise<AuthUser> {
  const response = await fetch(`${apiBaseUrl}/auth/login`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    credentials: "include",
    body: JSON.stringify(request),
  });

  if (!response.ok) {
    const message = await response.text();
    if (message === "Tài khoản chưa được kích hoạt") {
      throw new Error(message);
    }
    throw new Error("Sai email hoặc mật khẩu");
  }

  return response.json();
}

export async function register(request: RegisterRequestDto): Promise<AuthUser> {
  const response = await fetch(`${apiBaseUrl}/auth/register`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    credentials: "include",
    body: JSON.stringify(request),
  });

  if (!response.ok) {
    const message = await response.text();
    if (message === "Email already exists") {
      throw new Error("Email này đã được đăng ký.");
    }
    throw new Error("Đăng ký thất bại.");
  }

  return response.json();
}

export async function logout(): Promise<void> {
  await fetch(`${apiBaseUrl}/auth/logout`, { method: "POST", credentials: "include" });
}
