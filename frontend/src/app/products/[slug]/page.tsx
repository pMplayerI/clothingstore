import { ProductDetail } from "@/features/products/screens/product-detail-page";
import { unstable_noStore as noStore } from "next/cache";
import { getProduct } from "@/features/products/api/product-api";
import { notFound } from "next/navigation";

type ProductPageProps = {
  params: Promise<{ slug: string }>;
};

export const dynamic = "force-dynamic";

export default async function ProductPage({ params }: ProductPageProps) {
  noStore();
  const { slug } = await params;
  let product;

  try {
    product = await getProduct(slug);
  } catch {
    notFound();
  }

  return <ProductDetail product={product} />;
}
