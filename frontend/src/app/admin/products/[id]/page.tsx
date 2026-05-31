import { AdminProductEditView } from "@/features/admin/products/screens/admin-product-edit-page";

type AdminProductPageProps = {
  params: Promise<{ id: string }>;
};

export default async function AdminProductPage({ params }: AdminProductPageProps) {
  const { id } = await params;

  return (
    <main className="flex-1 px-6 py-12">
      <AdminProductEditView id={id} />
    </main>
  );
}
