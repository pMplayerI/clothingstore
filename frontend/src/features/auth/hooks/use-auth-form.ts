"use client";

import { useState } from "react";
import { useRouter } from "next/navigation";
import { login, register } from "@/features/auth/api/auth-api";
import { parseLoginForm, parseRegisterForm, toLoginRequest, toRegisterRequest } from "@/features/auth/dtos/auth-dto";

type AuthMode = "login" | "register";

const emailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

export function useAuthForm(mode: AuthMode) {
  const router = useRouter();
  const [email, setEmail] = useState("");
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);
  const [message, setMessage] = useState("");
  const [password, setPassword] = useState("");
  const [confirmPassword, setConfirmPassword] = useState("");
  const emailInvalid = email.length > 0 && !emailPattern.test(email.trim().toLowerCase());
  const passwordTooShort = password.length > 0 && password.length < 6;
  const passwordsMismatch = mode === "register" && confirmPassword.length > 0 && password !== confirmPassword;
  const canSubmit = !loading && !emailInvalid && !passwordTooShort && !passwordsMismatch;

  async function submit(formData: FormData) {
    setError("");
    setMessage("");
    if (emailInvalid) {
      setError("Email phải đúng định dạng name@domain.tld.");
      return;
    }
    if (passwordTooShort) {
      setError("Mật khẩu phải có ít nhất 6 ký tự.");
      return;
    }
    if (passwordsMismatch) {
      setError("Xác nhận mật khẩu không khớp.");
      return;
    }
    setLoading(true);
    try {
      if (mode === "register") {
        const request = toRegisterRequest(parseRegisterForm(formData));
        await register(request);
        setMessage("Đã đăng kí thành công, vui lòng chờ Admin kích hoạt tài khoản");
        return;
      }

      await login(toLoginRequest(parseLoginForm(formData)));
      window.dispatchEvent(new Event("auth-changed"));
      router.push("/");
      router.refresh();
    } catch (exception) {
      if (exception instanceof Error) {
        setError(exception.message);
        return;
      }
      setError(mode === "login" ? "Đăng nhập thất bại." : "Đăng ký thất bại.");
    } finally {
      setLoading(false);
    }
  }

  return { canSubmit, confirmPassword, email, emailInvalid, error, loading, message, password, passwordsMismatch, passwordTooShort, setConfirmPassword, setEmail, setPassword, submit };
}
