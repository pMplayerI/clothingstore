import { ProductDetail } from "@/components/product-detail";
import { getProduct } from "@/services/product-service";
import { notFound } from "next/navigation";

type ProductPageProps = {
  params: Promise<{ slug: string }>;
};

export default async function ProductPage({ params }: ProductPageProps) {
  const { slug } = await params;

  try {
    const product = await getProduct(slug);
    return <ProductDetail product={product} />;
  } catch {
    notFound();
  }
}
