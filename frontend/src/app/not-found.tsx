import Link from "next/link";

export default function NotFound() {
  return (
    <main className="mx-auto flex min-h-[60vh] w-full max-w-3xl flex-1 flex-col items-center justify-center px-5 py-16 text-center sm:px-8">
      <p className="text-xs font-bold uppercase tracking-[0.35em] text-stone-500">404</p>
      <h1 className="mt-4 text-4xl font-black uppercase leading-none tracking-[-0.06em] text-stone-950 sm:text-6xl">
        Không tìm thấy trang
      </h1>
      <p className="mt-5 max-w-xl text-sm leading-7 text-stone-600">
        Trang bạn đang tìm không tồn tại hoặc sản phẩm đã không còn khả dụng.
      </p>
      <Link href="/" className="mt-8 rounded-full bg-stone-950 px-6 py-3 text-xs font-bold uppercase tracking-[0.2em] text-white transition hover:bg-stone-800">
        Về trang chủ
      </Link>
    </main>
  );
}
