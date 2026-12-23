"use client";

import { useAuthForm } from "@/features/auth/hooks/use-auth-form";
import { formFieldClass, primaryButtonClass } from "@/styles/classes";

type AuthFormProps = {
  mode: "login" | "register";
};

export function AuthForm({ mode }: AuthFormProps) {
  const { canSubmit, confirmPassword, email, emailInvalid, error, loading, message, password, passwordsMismatch, passwordTooShort, setConfirmPassword, setEmail, setPassword, submit } = useAuthForm(mode);

  return (
    <form action={submit} className="mx-auto grid w-full max-w-5xl overflow-hidden rounded-[2.5rem] border border-stone-950/10 bg-[#fbfaf7] shadow-2xl shadow-stone-950/10 lg:grid-cols-[0.9fr_1.1fr]">
      <div className="flex min-h-[24rem] flex-col justify-between bg-stone-950 p-8 text-white sm:p-10">
        <div className="space-y-5">
          <p className="text-xs font-bold uppercase tracking-[0.35em] text-stone-400">Member area</p>
          <h1 className="text-5xl font-black uppercase leading-none tracking-[-0.07em]">{mode === "login" ? "Welcome back" : "Join the club"}</h1>
          <p className="text-sm leading-7 text-stone-300">Đăng nhập để checkout, xem đơn hàng và nhận điểm thành viên sau mỗi đơn thành công.</p>
        </div>
        <p className="text-xs uppercase tracking-[0.22em] text-stone-400">Secure session · Admin aware nav</p>
      </div>
      <div className="flex flex-col gap-4 p-6 sm:p-10">
        {mode === "register" ? <input name="username" required autoComplete="name" aria-label="Username" placeholder="Username" className={formFieldClass} /> : null}
        <input name="email" required type="email" autoComplete="email" aria-label="Email" value={email} onChange={(event) => setEmail(event.target.value)} placeholder="Email" className={formFieldClass} />
        {emailInvalid ? <p className="rounded-2xl border border-amber-200 bg-amber-50 p-4 text-sm text-amber-700">Email phải đúng định dạng name@domain.tld trước khi {mode === "login" ? "đăng nhập" : "đăng ký"}.</p> : null}
        <input name="password" required type="password" autoComplete={mode === "login" ? "current-password" : "new-password"} aria-label="Mật khẩu" minLength={6} value={password} onChange={(event) => setPassword(event.target.value)} placeholder="Mật khẩu" className={formFieldClass} />
        {passwordTooShort ? <p className="rounded-2xl border border-amber-200 bg-amber-50 p-4 text-sm text-amber-700">Mật khẩu phải có ít nhất 6 ký tự trước khi {mode === "login" ? "đăng nhập" : "đăng ký"}.</p> : null}
        {mode === "register" ? <input name="confirmPassword" required type="password" autoComplete="new-password" aria-label="Xác nhận mật khẩu" minLength={6} value={confirmPassword} onChange={(event) => setConfirmPassword(event.target.value)} placeholder="Xác nhận mật khẩu" className={formFieldClass} /> : null}
        {passwordsMismatch ? <p className="rounded-2xl border border-amber-200 bg-amber-50 p-4 text-sm text-amber-700">Xác nhận mật khẩu phải khớp trước khi đăng ký.</p> : null}
        {message ? <p role="status" className="rounded-2xl border border-emerald-200 bg-emerald-50 p-4 text-sm text-emerald-700">{message}</p> : null}
        {error ? <p role="alert" className="rounded-2xl border border-red-200 bg-red-50 p-4 text-sm text-red-700">{error}</p> : null}
        <button disabled={!canSubmit} className={primaryButtonClass}>
          {loading ? "Đang xử lý..." : mode === "login" ? "Đăng nhập" : "Tạo tài khoản"}
        </button>
      </div>
    </form>
  );
}
