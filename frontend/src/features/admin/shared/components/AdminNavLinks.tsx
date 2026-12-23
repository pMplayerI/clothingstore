import Link from "next/link";
import type { ReactNode } from "react";
import { adminNavActiveLinkClass, adminNavContainerClass, adminNavLinkClass } from "@/styles/classes";

export type AdminNavSection = "dashboard" | "orders" | "products" | "accounts";

type AdminNavLinksProps = {
  activeSection: AdminNavSection;
  extraAction?: ReactNode;
};

const adminLinks: Array<{ href: string; label: string; section: AdminNavSection }> = [
  { href: "/admin", label: "Dashboard", section: "dashboard" },
  { href: "/admin/orders", label: "Orders", section: "orders" },
  { href: "/admin/products", label: "Products", section: "products" },
  { href: "/admin/accounts", label: "Accounts", section: "accounts" },
];

export function AdminNavLinks({ activeSection, extraAction }: AdminNavLinksProps) {
  return (
    <nav aria-label="Mục quản trị" className={adminNavContainerClass}>
      {adminLinks.map((link) => {
        const active = link.section === activeSection;
        return (
          <Link key={link.href} href={link.href} aria-current={active ? "page" : undefined} className={active ? adminNavActiveLinkClass : adminNavLinkClass}>
            {link.label}
          </Link>
        );
      })}
      {extraAction}
    </nav>
  );
}
