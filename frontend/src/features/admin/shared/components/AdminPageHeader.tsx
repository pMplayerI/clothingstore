import type { ReactNode } from "react";
import { AdminNavLinks, type AdminNavSection } from "@/features/admin/shared/components/AdminNavLinks";

type AdminPageHeaderProps = {
  activeSection: AdminNavSection;
  eyebrow: string;
  title: string;
  description: string;
  extraAction?: ReactNode;
};

export function AdminPageHeader({ activeSection, eyebrow, title, description, extraAction }: AdminPageHeaderProps) {
  return (
    <div className="grid gap-6 rounded-[2.5rem] border border-stone-950/10 bg-stone-950 p-6 text-white shadow-2xl shadow-stone-950/20 lg:grid-cols-[1fr_auto] lg:p-8">
      <div>
        <p className="text-xs font-bold uppercase tracking-[0.35em] text-stone-400">{eyebrow}</p>
        <h1 className="mt-3 text-4xl font-black uppercase leading-none sm:text-5xl tracking-[-0.07em]">{title}</h1>
        <p className="mt-4 max-w-2xl text-sm leading-7 text-stone-300">{description}</p>
      </div>
      <div className="rounded-[2rem] bg-white p-3 lg:self-end">
        <AdminNavLinks activeSection={activeSection} extraAction={extraAction} />
      </div>
    </div>
  );
}
