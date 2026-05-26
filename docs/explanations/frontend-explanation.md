# Frontend Explanation

## Vai trò

Frontend là Next.js App Router app cho website bán quần áo. UI dùng Tailwind CSS, ưu tiên SSR/SEO và tách boundary theo Clean Architecture frontend. Phase 6 có catalog, auth login/register, header theo session/role, điểm thành viên, cart page checkout, order list/detail, admin metrics dashboard, admin order dashboard và admin CRUD sản phẩm kèm upload ảnh.

## Cấu trúc

```text
frontend/
├── src/app/                    ← Routes/layout/page theo Next.js App Router
│   ├── page.tsx                ← Home + catalog listing
│   ├── products/[slug]/page.tsx← Product detail + add-to-cart
│   ├── login/page.tsx          ← Login form
│   ├── register/page.tsx       ← Register form
│   ├── cart/page.tsx           ← Cart page + checkout action
│   ├── orders/                 ← Order list/detail pages
│   ├── admin/page.tsx          ← Admin metrics dashboard
│   ├── admin/orders/           ← Admin order list/detail pages
│   └── admin/products/         ← Admin product CRUD pages
├── src/components/             ← UI/client components thuần
│   ├── hero-section.tsx
│   ├── product-card.tsx
│   ├── product-grid.tsx
│   ├── product-detail.tsx
│   ├── add-to-cart-form.tsx
│   ├── cart-view.tsx
│   ├── orders-view.tsx
│   ├── order-detail-view.tsx
│   ├── auth-form.tsx
│   ├── admin-dashboard-view.tsx
│   ├── admin-order*.tsx
│   └── admin-product*.tsx
├── src/hooks/                  ← UI orchestration hooks
├── src/services/               ← API clients/service boundary
│   ├── health-service.ts
│   ├── product-service.ts
│   ├── auth-service.ts
│   ├── loyalty-service.ts
│   ├── cart-service.ts
│   ├── checkout-service.ts
│   ├── admin-order-service.ts
│   ├── admin-product-service.ts
│   └── admin-metrics-service.ts
├── src/schemas/                ← Contract/validation constants
├── src/state/                  ← UI/cart state skeleton
├── src/styles/                 ← Design tokens/style helpers
└── src/types/                  ← Shared frontend types
    ├── health.ts
    ├── loyalty.ts
    ├── metrics.ts
    └── product.ts
```

## Boundary rules

- `src/app/*` compose page/layout, không chứa business logic phức tạp.
- `src/components/*` nhận props và render UI.
- `src/services/*` là nơi gọi backend API.
- `src/hooks/*` điều phối interaction/state ở biên UI.
- `src/types/*` và `src/schemas/*` giữ contract dữ liệu.

## Catalog flow

```text
src/app/page.tsx
→ listProducts()
→ GET /api/products
→ ProductGrid/ProductCard
```

```text
src/app/products/[slug]/page.tsx
→ getProduct(slug)
→ GET /api/products/{slug}
→ ProductDetail
```

Ảnh sản phẩm lấy từ URL backend trả về, hiện là URL MinIO public endpoint. Frontend không đọc trực tiếp folder `assets/`.

## Auth / cart / checkout / admin flow

- `SiteHeader` là client component gọi `/api/auth/me` và `/api/loyalty/me`; anonymous thấy `Đăng nhập`/`Đăng ký`, user đăng nhập thấy tên + điểm + `Đăng xuất`, chỉ role `ADMIN` thấy link `Admin`.
- `login/page.tsx` và `register/page.tsx` dùng `AuthForm` client component gọi `/api/auth/*` với cookie credentials.
- `ProductDetail` render `AddToCartForm`; client gọi `POST /api/cart/items`.
- `cart/page.tsx` render `CartView`; client gọi get/update/remove cart endpoints và `POST /api/checkout` khi user bấm Checkout.
- Checkout thành công redirect sang `/orders/{orderCode}`; cart không bị clear theo behavior backend Phase 4.
- `orders/page.tsx` render `OrdersView`; client gọi `GET /api/orders`.
- `orders/[orderCode]/page.tsx` render `OrderDetailView`; client gọi `GET /api/orders/{orderCode}` để xem order/payment status.
- `admin/page.tsx` render dashboard metrics; client gọi `/api/admin/metrics`, backend query Prometheus và chỉ role `ADMIN` được phép xem.
- `admin/orders/*` render admin order list/detail UI; client gọi `/api/admin/orders` và `/api/admin/orders/{orderCode}` để xem toàn bộ đơn hàng.
- `admin/products/*` render admin list/create/edit UI; form hỗ trợ nhiều variant, nhiều media và upload ảnh qua `/api/admin/products/media`. Backend quyết định quyền theo session role `ADMIN`.

Client-side mutation services dùng same-origin `/api` trên browser; server-side fetch vẫn dùng `NEXT_PUBLIC_API_BASE_URL` trong Docker (`http://nginx/api`).

## Runtime

- Dev local: `npm --prefix frontend run dev`.
- Docker: service `frontend` chạy port internal `3000`.
- NGINX route `/` tới frontend qua port host `8080`.
- API base URL: `NEXT_PUBLIC_API_BASE_URL`; trong Docker dùng `http://nginx/api`, browser vẫn truy cập qua `http://localhost:8080/api`.

*Tài liệu phản ánh trạng thái frontend tại **Phase 6 — Admin và vận hành**.*
