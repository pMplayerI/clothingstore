# Frontend Explanation

## Vai trò

Frontend là Next.js App Router app cho website bán quần áo. UI dùng Tailwind CSS, ưu tiên SSR/SEO và tách boundary theo Clean Architecture frontend. UI hiện có storefront premium fashion, image-led catalog, product detail gallery/purchase panel, cart summary, auth/order UI và admin dashboard/order/product/account polish. Các reference/local artifacts ở root như `templates/` không nằm trong source whitelist để push; UI không copy logo, ảnh, text hoặc asset của K-Way.

## Cấu trúc

```text
frontend/
├── src/app/                    ← Next.js App Router routes/layout/global CSS
│   ├── page.tsx                ← Home + catalog listing route
│   ├── not-found.tsx           ← Custom 404 fallback toàn app
│   ├── products/[slug]/page.tsx← Product detail route
│   ├── login/page.tsx          ← Login route
│   ├── register/page.tsx       ← Register route
│   ├── cart/page.tsx           ← Cart route
│   ├── orders/                 ← Order list/detail routes
│   ├── admin/page.tsx          ← Admin metrics dashboard route
│   ├── admin/orders/           ← Admin order list/detail routes
│   ├── admin/products/         ← Admin product CRUD routes
│   └── admin/accounts/page.tsx ← Admin account role/status route
├── src/layouts/                ← App-shell layout components such as `site-header.tsx` and `site-footer.tsx`
├── src/features/               ← Feature-based modules: api/dtos/hooks/screens/states/types/components
│   ├── auth/                   ← Login/register/session hooks, DTOs, API and auth screen
│   ├── cart/                   ← Cart API, DTOs, hook, screen and cart contracts
│   ├── health/                 ← Health API client and contract
│   ├── loyalty/                ← Loyalty account API client and contract
│   ├── orders/                 ← Checkout/customer orders API, hooks, screens and order contract
│   ├── products/               ← Catalog/product API, detail screen, product UI and contracts
│   └── admin/                  ← Admin dashboard/orders/products/accounts feature modules
│       ├── shared/             ← Admin header/navigation shared by admin screens
│       ├── accounts/           ← Admin account API/DTO/hook/screen/state/types
│       ├── dashboard/          ← Admin metrics API/hook/screen/types
│       ├── orders/             ← Admin order API/hooks/screens
│       └── products/           ← Admin product API/DTO/hooks/screens/state
└── src/styles/                 ← Design tokens/style helpers and shared class patterns
```

## Boundary rules

- `src/app/*` giữ framework-native routing/layout của Next.js App Router; không tạo `src/pages/` vì đó là Pages Router reserved folder.
- `src/app/*` chỉ compose route/layout và import screen/API từ `src/features/*` khi cần SSR data. `src/app/admin/layout.tsx` là server-side route guard cho toàn bộ `/admin/**`, đọc session cookie qua `/api/auth/me`; user chưa đăng nhập được redirect về `/login`, còn user đã đăng nhập nhưng không phải `ADMIN` thấy thông báo không có quyền truy cập.
- `src/features/*` là boundary chính theo nghiệp vụ; mỗi feature tự chứa `api`, `dtos`, `hooks`, `screens`, `states`, `types` hoặc `components` nếu phần đó chỉ phục vụ feature đó.
- `src/features/*/screens/*` chứa route-level screen components để app routes compose lại; không giữ API orchestration trực tiếp nếu đã có hook riêng.
- `src/features/*/hooks/*` giữ orchestration cho UI state, effects, form submit, router action và gọi API.
- `src/features/*/api/*` là nơi gọi backend API; giữ request functions mỏng, không chứa UI state.
- `src/features/*/dtos/*` giữ runtime validation và build request DTO. Auth DTO validate email dạng `name@domain.tld`, password >= 6, confirm password và map username frontend sang `fullName`; cart DTO validate quantity/variant trước khi gọi cart API; admin account DTO build role/status request payload và option list; admin product DTO validate/save payload trước khi gọi admin product API.
- `src/features/*/types/*` giữ TypeScript compile-time contracts; không thay thế runtime validation của `dtos/`.
- `src/layouts/*` giữ app-shell components dùng bởi root layout, hiện có `site-header.tsx` và `site-footer.tsx`; route-local UI như homepage hero được inline trong route khi chỉ dùng một nơi.
- `src/styles/*` giữ design tokens và class helpers cho các pattern Tailwind lặp lại như form fields, panel, pill link, button, admin nav/table/status/action classes.

## Catalog flow

`src/app/page.tsx` và `src/app/products/[slug]/page.tsx` force dynamic/no-store để khi admin xóa/ẩn sản phẩm, thao tác back/refresh không giữ lại catalog/detail render cũ từ Next route cache. `src/app/not-found.tsx` thay trang 404 mặc định của Next bằng fallback đơn giản cho route sai hoặc product không tồn tại.

```text
src/app/page.tsx
→ features/products/api/listProducts()
→ GET /api/products
→ features/products/components/ProductGrid/ProductCard
```

```text
src/app/products/[slug]/page.tsx
→ features/products/api/getProduct(slug)
→ GET /api/products/{slug}
→ features/products/screens/ProductDetail
```

Ảnh sản phẩm lấy từ URL backend trả về, hiện là URL MinIO public endpoint. Frontend không đọc trực tiếp folder `assets/`. `ProductGrid` là client component để category chips lọc danh sách sản phẩm đã fetch theo `product.category`; nút `All` trả về toàn bộ catalog.

## Auth / cart / checkout / admin flow

- `SiteHeader` render account/nav UI; `features/auth/hooks/useSiteHeaderAccount` gọi `/api/auth/me` và `/api/loyalty/me`, lắng nghe `auth-changed`, xử lý logout.
- `login/page.tsx` và `register/page.tsx` dùng `features/auth/screens/AuthForm`; `useAuthForm` chặn submit sớm khi email sai định dạng, mật khẩu dưới 6 ký tự hoặc confirm password chưa khớp, parse/validate `features/auth/dtos/auth-dto.ts`, gọi `/api/auth/*`. Login thành công dispatch `auth-changed` và redirect; login sai email/mật khẩu hiển thị `Sai email hoặc mật khẩu`, còn tài khoản inactive hiển thị `Tài khoản chưa được kích hoạt`.
- Register form có `username`, email, password, confirm password; DTO map `username` sang backend `fullName` vì API backend chưa có field `username` riêng. Register thành công không auto-login/redirect, ở lại trang đăng ký và hiển thị `Đã đăng kí thành công, vui lòng chờ Admin kích hoạt tài khoản`. Nếu backend báo email đã tồn tại, frontend hiển thị `Email này đã được đăng ký.`.
- `features/products/screens/ProductDetail` render `features/products/components/AddToCartForm`; public product detail chỉ đưa variant `ACTIVE` vào size picker/add-to-cart. `useAddToCart` giữ variant/quantity/message, dùng `features/cart/dtos/cart-dto.ts` validate request và gọi `POST /api/cart/items`.
- `cart/page.tsx` render `features/cart/screens/CartView`; `useCart` dùng `features/cart/dtos/cart-dto.ts` cho update quantity, gọi get/update/remove cart endpoints và `POST /api/checkout` khi user bấm Checkout.
- Checkout thành công redirect sang `/orders/{orderCode}` và cart được clear từ backend; khi checkout fail do item stale/vượt stock, frontend refresh lại cart và hiển thị lỗi giỏ hàng thay vì gắn link đăng nhập sai ngữ cảnh.
- `orders/page.tsx` render `features/orders/screens/OrdersView`; `useOrders` gọi `GET /api/orders`.
- `orders/[orderCode]/page.tsx` render `features/orders/screens/OrderDetailView`; `useOrderDetail` poll `GET /api/orders/{orderCode}` để xem order/payment status.
- `admin/layout.tsx` guard toàn bộ admin UI bằng session cookie server-side trước khi render page; chỉ user role `ADMIN` mới vào được `/admin`, `/admin/products/**`, `/admin/orders/**` và `/admin/accounts`. User chưa đăng nhập bị redirect `/login`, còn user role `USER` nhận access-denied panel. `admin/page.tsx` render dashboard metrics toàn stack; `features/admin/dashboard/hooks/useAdminDashboard` guard role `ADMIN`, gọi `/api/admin/metrics` ngay khi mở trang và auto-refresh mỗi 30 giây. Backend đọc snapshot Redis ngắn hạn hoặc query Prometheus rồi nhóm frontend/NGINX/backend/worker/MariaDB/Redis/Kafka/MinIO/Prometheus/ops UI thành các service cards.
- `admin/orders/*` render admin order list/detail UI; admin hooks trong `features/admin/orders` gọi `/api/admin/orders` và `/api/admin/orders/{orderCode}` để xem toàn bộ đơn hàng.
- `admin/products/*` render admin list/create/edit UI; `useAdminProductForm` + `features/admin/products/states/admin-product-form-state.ts` quản lý draft/variant/media state, gồm size/color/SKU/giá/tồn kho/status cho từng variant và status tổng của product. Variant đầu tiên là default variant, không xóa được trong form, và product price gửi lên API được lấy từ giá variant này. Slug sản phẩm phải là một URL segment an toàn chỉ gồm chữ thường, số và dấu gạch ngang để không tạo link lồng route như `/products//admin/...`. Media `url` và `objectKey` là dữ liệu kỹ thuật do upload/API điền và hiển thị readonly trong form; admin vẫn sửa được `altText` và `sortOrder`. Media `sortOrder` bắt đầu từ 1 và phải tăng liên tiếp không trùng/không bỏ số để quyết định thứ tự hiển thị ảnh. `features/admin/products/dtos/admin-product-dto.ts` validate/build save request, upload ảnh qua `/api/admin/products/media`. Product list có nút `Ẩn` gọi soft-delete và nút `Xóa vĩnh viễn` gọi hard-delete để backend dọn MariaDB/MinIO/Redis và ẩn danh order item snapshot. Backend quyết định quyền theo session role `ADMIN`.
- `admin/accounts` render account dashboard; `features/admin/accounts/hooks/useAdminAccounts` guard role `ADMIN`, gọi `/api/admin/accounts`, cho admin đổi role/status tài khoản thường khác, hard-delete tài khoản thường khác qua `DELETE /api/admin/accounts/{id}/hard`, và disable thao tác tự sửa/xóa chính mình. Hai email hệ thống `admin@clothingstore.local` và `deleted-user@clothingstore.local` cũng bị disable role/status/delete trên UI và hiển thị nhãn `Tài khoản hệ thống`; backend vẫn là nguồn chặn chính. Các admin screens dùng `features/admin/shared/components/AdminNavLinks` để chuyển giữa Dashboard, Orders, Products và Accounts.
- Phase 8 restyle giữ nguyên service/API behavior: header, hero, catalog cards, product detail, cart, auth, order và admin pages chỉ đổi presentation/UX, không đổi business logic backend.

Client-side mutation API modules dùng same-origin `/api` trên browser; server-side fetch vẫn dùng `NEXT_PUBLIC_API_BASE_URL` trong Docker (`http://nginx/api`).

## Runtime

- Dev local: `npm --prefix frontend run dev`.
- Docker: service `frontend` chạy port internal `3000`.
- NGINX route `/` tới frontend qua port host `8080` ở dev hoặc domain/HTTPS ở production.
- API base URL: `NEXT_PUBLIC_API_BASE_URL`; trong Docker dev dùng `http://nginx/api`, browser vẫn truy cập same-origin qua `/api`.
- Phase 7 dùng `.env` root để cấu hình `NEXT_PUBLIC_API_BASE_URL`. Production không publish port frontend trực tiếp; người dùng vẫn truy cập UI public qua NGINX/domain.

*Tài liệu phản ánh trạng thái frontend hiện tại sau Phase 8, gồm storefront/admin UI, account dashboard và boundary hybrid feature-based `features/*` + shared `app`/`layouts`/`styles`.*
