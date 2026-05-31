import { ProductDetail } from "@/screens/product-detail-page";
import { getProduct } from "@/api/product-api";
import { notFound } from "next/navigation";

type ProductPageProps = {
  params: Promise<{ slug: string }>;
};

export default async function ProductPage({ params }: ProductPageProps) {
  const { slug } = await params;
  let product;

  try {
    product = await getProduct(slug);
  } catch {
    notFound();
  }

  return <ProductDetail product={product} />;
}
