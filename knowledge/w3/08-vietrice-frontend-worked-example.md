---
tags: [tutorial, frontend, c4, vietrice, worked-example, w3]
aliases: [VietRice Frontend Worked Example, VietRice Frontend C4]
---
# 🍚 VietRice Frontend — Worked example (C4 Container + Component)

> [!abstract] TL;DR
> Một lời giải **tham khảo** (đề nói *no master solution*). Chọn **Modularized Component + Headless UI** (hybrid): mỗi tính năng (Catalog, Cart, Checkout, Order Tracking, Auth…) là một **module UI → Hook → Service**; phần UI lặp lại (bảng/lưới sản phẩm, thanh search-filter, nút hành động) gom vào **headless template** trong `reusable/`. Mỗi khối dưới đây ghi **mô tả + lấy từ đâu trong đề**, mỗi mũi tên ghi **kiểu giao tiếp**.

**Điều hướng:** [[w3/00-index|🏠 W3 Index]] · ← Prev [[w3/07-tutorial-vietrice-frontend|Tutorial (đề + checklist)]] · Next → [[w3/09-lab-update-delete-user|Lab Update & Delete]]

## 📑 Mục lục

| # | Phần | Nội dung chính |
|---|---|---|
| 1 | [[#1. Chọn kiến trúc và lý do]] | So 3 kiến trúc theo yêu cầu VietRice |
| 2 | [[#2. C4 Container — Frontend]] | Sơ đồ + bảng giải thích từng khối |
| 3 | [[#3. C4 Component — Cart module]] | UI / Hook / Service của Cart |
| 4 | [[#4. C4 Component — Catalog dùng Headless]] | Template ProductGrid + SearchFilterPanel |
| 5 | [[#5. Resilience, Security, Maintainability]] | Trả lời các key considerations |

---

## 1. Chọn kiến trúc và lý do

| Yêu cầu đề | Layer-based | Modularized | Headless (hybrid) | Kết luận |
|---|---|---|---|---|
| Nhiều tính năng nghiệp vụ (catalog, cart, checkout, tracking, discount, back-office) | Thư mục tầng phình to | ✅ Mỗi tính năng 1 module | ✅ | Chia theo tính năng |
| **Flexibility**: thêm sản phẩm/tính năng tương lai | Sửa 3 tầng | ✅ Thêm 1 module | ✅ | |
| Nhiều màn hình **cùng mẫu bảng/lưới** (sản phẩm, đơn hàng, tồn kho, khiếu nại) | Lặp | Lặp (con của Modularized) | ✅ Một `HeadlessGrid` | Cần headless |
| Nhiều team / 4 nước | Xung đột thư mục | ✅ Sở hữu module | ✅ | |
| Học nhanh cho team mới | ✅ | — | Khó hơn | Chấp nhận để đổi lấy tái dùng |

→ **Modularized Component cho tính năng + Headless UI cho phần dùng chung.** Trade-off chấp nhận: cần thời gian thiết kế ranh giới module và props của template; thêm một tầng indirection.

---

## 2. C4 Container — Frontend

```mermaid
flowchart TB
    BUY["👤 Buyer"]
    STAFF["👤 Support · Shopkeeper · Manager · Admin"]
    subgraph FE["VietRice Web Frontend [Software System · React SPA]"]
        MAIN["Main / App shell<br/>[React]"]
        ROUTER["Browser Router<br/>[React Router]"]
        SEC["Security<br/>[JWT decode, route guard]"]
        LAYOUT["Layout<br/>[Navbar, Footer, i18n]"]
        STATE["State Management<br/>[Redux Toolkit]<br/>auth, cart, country"]
        PAGES["Pages<br/>[React]"]
        subgraph MODS["Feature modules (UI + Hook + Service)"]
            AUTH["Auth module"]
            CAT["Catalog & Search module"]
            CART["Cart module"]
            CHK["Checkout & Payment module"]
            TRK["Order Tracking module"]
            BO["Back-office modules<br/>Support · Orders · Inventory · Discount"]
        end
        REUSE["Reusable / Headless<br/>[React hooks]<br/>HeadlessGrid, SearchFilterPanel,<br/>ActionButton, atomic UI"]
        URL["URL Config<br/>[JS]"]
        HTTP["HttpUtil<br/>[Axios + interceptors]"]
        WS["Realtime client<br/>[WebSocket/STOMP]"]
    end
    BE[("VietRice Backend<br/>API Gateway")]
    PSP["Stripe / VNPAY·NAPAS / Klarna<br/>hosted payment page"]
    IDP["Google / Facebook"]

    BUY -- "HTTPS · trình duyệt" --> MAIN
    STAFF -- "HTTPS · trình duyệt" --> MAIN
    MAIN -- "render · props" --> ROUTER
    ROUTER -- "guard · function call" --> SEC
    ROUTER -- "render · props" --> LAYOUT
    ROUTER -- "render · props" --> PAGES
    PAGES -- "render · props" --> MODS
    MODS -- "truyền hook/service + template · props" --> REUSE
    MODS -- "read/dispatch · Redux" --> STATE
    MODS -- "đọc endpoint · import" --> URL
    MODS -- "gọi API · function call" --> HTTP
    TRK -- "subscribe · function call" --> WS
    HTTP -- "REST · HTTPS/JSON + JWT" --> BE
    WS -- "push trạng thái đơn · WebSocket" --> BE
    CHK -- "chuyển trang · redirect" --> PSP
    AUTH -- "OAuth2 login · redirect qua backend" --> IDP
    style MODS fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
    style REUSE fill:#d6eaf8,stroke:#2980b9,color:#1a1a1a
```

| Khối | Mô tả | Lấy từ đâu trong đề |
|---|---|---|
| Buyer / Staff | 6 nhóm user | Mục *Users Identification* |
| Main / App shell | Khởi tạo provider, mount app | Container chuẩn (slide in-class) |
| Browser Router | Map URL → page, **authorize page access** | Đề: *"Router for linking and authorizing page access requests"* |
| Security | **Decode & verify JWT**, ẩn route theo role (Buyer vs Manager vs Admin). Backend vẫn kiểm mọi request. | Đề: *"Security components to decode and verify JWT token"* |
| Layout | Navbar, footer, chọn nước/ngôn ngữ (4 nước) | Customer Experience, 4 thị trường |
| State Management | Redux: phiên đăng nhập, giỏ hàng, nước đang chọn | Đề: *"State Management to manage variables shared across components"* |
| Auth module | Login email / **Facebook / Google** | Key requirement: Facebook or Google Login |
| Catalog & Search | Danh mục 6 nhóm gạo, search keyword/category/price | Product Catalog, Search and Filtering |
| Cart | Add, remove, view, đổi số lượng | Shopping Cart |
| Checkout & Payment | Cash hoặc credit card; chuyển sang trang của PSP theo nước | Checkout; NAPAS/VNPAY, Klarna, Stripe |
| Order Tracking | Trạng thái đơn **realtime** | Order Tracking |
| Back-office | Khiếu nại (Support), chuẩn bị đơn (Shopkeeper), tồn kho & discount (Manager), tài khoản (Admin) | Users 2, 3, 5, 6; Discount Management |
| Reusable / Headless | Template bảng/lưới, search-filter, nút hành động | Đề: *"If you apply Headless Architecture, think about the Template class"* |
| URL Config | Base URL + endpoint; khác nhau theo môi trường | Container chuẩn |
| HttpUtil | Axios + interceptor gắn JWT, retry, chuẩn hóa lỗi | Đề: *"Util classes to send HttpRequest"* |
| Realtime client | WebSocket nhận cập nhật đơn | Real-time order tracking |

---

## 3. C4 Component — Cart module

Đề yêu cầu: Cart phải có **UI, Event Handler/Hook, Services** để render sản phẩm trong cart, **add / subtract / remove**, và **gửi order request**.

```mermaid
flowchart LR
    PAGE["CartPage<br/>[React page]"] -- "render · props" --> UI
    subgraph CART["Cart module [Component group]"]
        UI["CartView<br/>[React UI]<br/>danh sách item, tổng tiền"]
        ITEM["CartItemRow<br/>[React UI]<br/>nút +, −, xóa"]
        HOOK["useCart<br/>[React hook]<br/>add, subtract, remove,<br/>tính tổng + discount, placeOrder"]
        SVC["cartService<br/>[JS]<br/>GET/PUT /cart, POST /orders"]
        UI -- "render từng item · props" --> ITEM
        ITEM -- "onIncrease/onDecrease/onRemove · callback" --> HOOK
        UI -- "đọc items, total · hook call" --> HOOK
        HOOK -- "gọi API · async function call" --> SVC
    end
    HOOK -- "dispatch cart actions · Redux" --> ST["State Management"]
    SVC -- "đọc endpoint · import" --> URL["URL Config"]
    SVC -- "gửi request · function call" --> HTTP["HttpUtil"]
    HTTP -- "REST · HTTPS/JSON + JWT" --> BE[("Backend API")]
    style CART fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
```

| Component | Trách nhiệm | Lấy từ đề |
|---|---|---|
| `CartView` | Render danh sách và tổng (đã áp **nhiều discount**) | Shopping Cart: view; Discount Management |
| `CartItemRow` | Nút add / subtract / remove cho từng dòng — chỉ gọi callback | *add, subtract, remove items* |
| `useCart` | Business logic: cập nhật số lượng, gọi service, đồng bộ Redux, `placeOrder` | *Event Handler/Hook* |
| `cartService` | Gọi API giỏ hàng và **gửi order request** | *send the order request to the server* |

---

## 4. C4 Component — Catalog dùng Headless

```mermaid
flowchart LR
    subgraph CATM["Catalog & Search module"]
        PL["ProductListing<br/>[React UI]"]
        UPH["useProductSearch<br/>[hook]<br/>criteria → service"]
        PS["productService<br/>[JS] GET /products?..."]
        PC["ProductCard<br/>[React UI template]"]
    end
    subgraph RE["Reusable / Headless"]
        SFP["SearchFilterPanel<br/>UI + hook"]
        HG["HeadlessGrid<br/>UI + hook"]
    end
    PL -- "filters, onSearch · props" --> SFP
    SFP -- "onSearch(criteria) · callback" --> UPH
    PL -- "data, CardComponent=ProductCard · props" --> HG
    HG -- "render mỗi item · props" --> PC
    UPH -- "search(criteria) · async call" --> PS
    PS -- "REST · HTTPS/JSON" --> HTTP["HttpUtil"]
    style RE fill:#d6eaf8,stroke:#2980b9,color:#1a1a1a
```

| Điểm thiết kế | Giải thích |
|---|---|
| `SearchFilterPanel` trao **criteria object**, không phải URL | Panel dùng lại cho tìm đơn hàng, tồn kho, khiếu nại ở back-office |
| `HeadlessGrid` nhận `data` + `CardComponent` | Cùng template cho ProductCard, OrderCard, InventoryRow |
| Headless không import module nghiệp vụ, không gọi service | Quy tắc phụ thuộc (lab headless) |

---

## 5. Resilience, Security, Maintainability

| Consideration | Giải pháp đề xuất |
|---|---|
| **Resilience** | Interceptor **retry có giới hạn** cho GET; **Error Boundary** mỗi page; trạng thái `loading/error/data` chuẩn (như `useService`); Order Tracking mất WebSocket → **fallback polling**. |
| **Security** | **Không** lưu số thẻ ở frontend — dùng hosted page/fields của PSP (đề yêu cầu mã hóa thẻ cho lần mua sau → token do PSP/backend giữ). JWT trong **cookie HttpOnly**; route guard chỉ là UX, backend mới authorize. OAuth Google/Facebook qua **redirect**. |
| **Performance (peak)** | Code splitting theo route, cache catalog, phân trang / virtual list trong `HeadlessGrid`, CDN cho asset. |
| **Maintainability** | Mỗi module một thư mục, đặt tên `XxxView / useXxx / xxxService`; tài liệu props của headless template. |
| **Flexibility** | Thêm nước mới = thêm cấu hình (tiền tệ, PSP, đối tác giao hàng) → có thể dùng **Strategy** như `CountryPayment` trong [[w3/02-modularizing-react-applications|Modularizing React (bước 7)]]. |

---

## 🔗 Liên kết kiến thức
- Đề + checklist → [[w3/07-tutorial-vietrice-frontend|Tutorial VietRice]]
- Backend VietRice → [[tutorials/vietrice-design-notes|VietRice design notes]]
- Pattern dùng → [[w3/04-frontend-architecture-styles|Frontend Architecture Styles]] · [[w3/06-interactive-c4-labs|Interactive labs]] · [[w5/03-behavioral-patterns/08-strategy|Strategy]]
