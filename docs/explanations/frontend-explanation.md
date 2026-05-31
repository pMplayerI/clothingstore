# Frontend Explanation

## Vai trò

Frontend là Next.js App Router app cho website bán quần áo. UI dùng Tailwind CSS, ưu tiên SSR/SEO và tách boundary theo Clean Architecture frontend. UI hiện có storefront premium fashion, image-led catalog, product detail gallery/purchase panel, cart summary, auth/order UI và admin dashboard/order/product/account polish. Các reference/local artifacts ở root như `templates/` không nằm trong source whitelist để push; UI không copy logo, ảnh, text hoặc asset của K-Way.

## Cấu trúc

```text
frontend/
├── src/app/                    ← Next.js App Router routes/layout/global CSS
│   ├── page.tsx                ← Home + catalog listing route
│   ├── products/[slug]/page.tsx← Product detail route
│   ├── login/page.tsx          ← Login route
│   ├── register/page.tsx       ← Register route
│   ├── cart/page.tsx           ← Cart route
│   ├── orders/                 ← Order list/detail routes
│   ├── admin/page.tsx          ← Admin metrics dashboard route
│   ├── admin/orders/           ← Admin order list/detail routes
│   ├── admin/products/         ← Admin product CRUD routes
│   └── admin/accounts/page.tsx ← Admin account role/status route
├── src/screens/                ← Route-level screen components used by app routes
│   ├── product-detail-page.tsx
│   ├── cart-page.tsx
│   ├── auth-page.tsx
│   ├── orders-page.tsx
│   ├── order-detail-page.tsx
│   └── admin-*-page.tsx
├── src/components/             ← Presentational UI components
│   ├── common/                 ← Hero, product grid/card, add-to-cart form
│   └── layouts/                ← Site shell/header components
├── src/api/                    ← Backend API clients/request functions
│   ├── health-api.ts
│   ├── product-api.ts
│   ├── auth-api.ts
│   ├── loyalty-api.ts
│   ├── cart-api.ts
│   ├── checkout-api.ts
│   ├── admin-order-api.ts
│   ├── admin-product-api.ts
│   ├── admin-account-api.ts
│   └── admin-metrics-api.ts
├── src/dtos/                   ← Runtime form/request validation and backend request DTO builders
│   ├── auth-dto.ts
│   ├── cart-dto.ts
│   ├── admin-account-dto.ts
│   └── admin-product-dto.ts
├── src/hooks/                  ← Client orchestration: state/effects/API calls/router actions
│   ├── use-auth-form.ts
│   ├── use-cart.ts
│   ├── use-add-to-cart.ts
│   └── use-admin-*.ts
├── src/states/                 ← Reusable state helpers/reducers for non-trivial UI state
│   ├── admin-account-state.ts
│   └── admin-product-form-state.ts
├── src/styles/                 ← Design tokens/style helpers and shared class patterns
└── src/types/                  ← Shared frontend TypeScript contracts
    ├── auth.ts
    ├── cart.ts
    ├── health.ts
    ├── loyalty.ts
    ├── admin-account.ts
    ├── metrics.ts
    ├── order.ts
    └── product.ts
```

## Boundary rules

- `src/app/*` giữ framework-native routing/layout của Next.js App Router; không tạo `src/pages/` vì đó là Pages Router reserved folder.
- `src/screens/*` chứa route-level screen components để app routes compose lại; không giữ `useState`/`useEffect`, router action hoặc API orchestration trực tiếp.
- `src/components/common/*` và `src/components/layouts/*` là presentational/shared UI; logic client-side dùng hook riêng.
- `src/hooks/*` giữ orchestration cho UI state, effects, form submit, router action và gọi API.
- `src/states/*` giữ state helper/reducer dùng lại cho state phức tạp, hiện dùng cho admin product draft mutations và admin account list/self-action helpers.
- `src/api/*` là nơi gọi backend API; giữ request functions mỏng, không chứa UI state.
- `src/dtos/*` giữ runtime validation và build request DTO. Auth DTO validate email dạng `name@domain.tld`, password >= 6, confirm password và map username frontend sang `fullName`; cart DTO validate quantity/variant trước khi gọi cart API; admin account DTO build role/status request payload và option list; admin product DTO validate/save payload trước khi gọi admin product API.
- `src/types/*` giữ TypeScript compile-time contracts; không thay thế runtime validation của `dtos/`.
- `src/styles/*` giữ design tokens và class helpers cho các pattern Tailwind lặp lại như form fields, panel, pill link, button, admin nav/table/status/action classes.

## Catalog flow

```text
src/app/page.tsx
→ listProducts()
→ GET /api/products
→ components/common/ProductGrid/ProductCard
```

```text
src/app/products/[slug]/page.tsx
→ getProduct(slug)
→ GET /api/products/{slug}
→ screens/ProductDetail
```

Ảnh sản phẩm lấy từ URL backend trả về, hiện là URL MinIO public endpoint. Frontend không đọc trực tiếp folder `assets/`.

## Auth / cart / checkout / admin flow

- `SiteHeader` render account/nav UI; `useSiteHeaderAccount` gọi `/api/auth/me` và `/api/loyalty/me`, lắng nghe `auth-changed`, xử lý logout.
- `login/page.tsx` và `register/page.tsx` dùng `screens/AuthForm`; `useAuthForm` chặn submit sớm khi email sai định dạng, mật khẩu dưới 6 ký tự hoặc confirm password chưa khớp, parse/validate `dtos/auth-dto.ts`, gọi `/api/auth/*`. Login thành công dispatch `auth-changed` và redirect; login sai email/mật khẩu hiển thị `Sai email hoặc mật khẩu`, còn tài khoản inactive hiển thị `Tài khoản chưa được kích hoạt`.
- Register form có `username`, email, password, confirm password; DTO map `username` sang backend `fullName` vì API backend chưa có field `username` riêng. Register thành công không auto-login/redirect, ở lại trang đăng ký và hiển thị `Đã đăng kí thành công, vui lòng chờ Admin kích hoạt tài khoản`. Nếu backend báo email đã tồn tại, frontend hiển thị `Email này đã được đăng ký.`.
- `screens/ProductDetail` render `components/common/AddToCartForm`; `useAddToCart` giữ variant/quantity/message, dùng `dtos/cart-dto.ts` validate request và gọi `POST /api/cart/items`.
- `cart/page.tsx` render `screens/CartView`; `useCart` dùng `dtos/cart-dto.ts` cho update quantity, gọi get/update/remove cart endpoints và `POST /api/checkout` khi user bấm Checkout.
- Checkout thành công redirect sang `/orders/{orderCode}`; cart không bị clear theo behavior backend Phase 4.
- `orders/page.tsx` render `OrdersView`; `useOrders` gọi `GET /api/orders`.
- `orders/[orderCode]/page.tsx` render `OrderDetailView`; `useOrderDetail` poll `GET /api/orders/{orderCode}` để xem order/payment status.
- `admin/page.tsx` render dashboard metrics toàn stack; `useAdminDashboard` guard role `ADMIN`, gọi `/api/admin/metrics`, backend query Prometheus rồi nhóm frontend/NGINX/backend/worker/MariaDB/Redis/Kafka/MinIO/Prometheus/ops UI thành các service cards.
- `admin/orders/*` render admin order list/detail UI; admin hooks gọi `/api/admin/orders` và `/api/admin/orders/{orderCode}` để xem toàn bộ đơn hàng.
- `admin/products/*` render admin list/create/edit UI; `useAdminProductForm` + `states/admin-product-form-state.ts` quản lý draft/variant/media state, `dtos/admin-product-dto.ts` validate/build save request, upload ảnh qua `/api/admin/products/media`. Backend quyết định quyền theo session role `ADMIN`.
- `admin/accounts` render account dashboard; `useAdminAccounts` guard role `ADMIN`, gọi `/api/admin/accounts`, cho admin đổi role/status tài khoản khác và disable thao tác tự sửa chính mình. Các admin screens dùng `AdminNavLinks` để chuyển giữa Dashboard, Orders, Products và Accounts.
- Phase 8 restyle giữ nguyên service/API behavior: header, hero, catalog cards, product detail, cart, auth, order và admin pages chỉ đổi presentation/UX, không đổi business logic backend.

Client-side mutation API modules dùng same-origin `/api` trên browser; server-side fetch vẫn dùng `NEXT_PUBLIC_API_BASE_URL` trong Docker (`http://nginx/api`).

## Runtime

- Dev local: `npm --prefix frontend run dev`.
- Docker: service `frontend` chạy port internal `3000`.
- NGINX route `/` tới frontend qua port host `8080` ở dev hoặc domain/HTTPS ở production.
- API base URL: `NEXT_PUBLIC_API_BASE_URL`; trong Docker dev dùng `http://nginx/api`, browser vẫn truy cập same-origin qua `/api`.
- Phase 7 dùng `.env` root để cấu hình `NEXT_PUBLIC_API_BASE_URL`. Production không publish port frontend trực tiếp; người dùng vẫn truy cập UI public qua NGINX/domain.

*Tài liệu phản ánh trạng thái frontend hiện tại, gồm storefront/admin UI, account dashboard và boundary `api`/`dtos`/`hooks`/`states`/`styles`/`types` sau khi cập nhật source whitelist.*
