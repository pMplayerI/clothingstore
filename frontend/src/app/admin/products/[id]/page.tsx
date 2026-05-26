import { AdminProductEditView } from "@/components/admin-product-edit-view";

type AdminProductPageProps = {
  params: Promise<{ id: string }>;
};

export default async function AdminProductPage({ params }: AdminProductPageProps) {
  const { id } = await params;

  return (
    <main className="min-h-screen px-6 py-12">
      <AdminProductEditView id={id} />
    </main>
  );
}
