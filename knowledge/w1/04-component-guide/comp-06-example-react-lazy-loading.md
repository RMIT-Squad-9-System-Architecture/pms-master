---
tags: [week1, component-guide, example, react]
up: "[[w1/04-component-guide/00-index|Component Guide — Mục lục]]"
aliases: [Comp 06 Example React Lazy Loading]
---
# 06 · Tự vẽ: Component diagram cho Frontend (Lab 1 Lazy Loading)

> [!abstract] Tóm tắt
> Component không chỉ dành cho backend. Một **React SPA** cũng là container và có component: **UI components** (cửa vào từ người dùng) → **custom hooks** (lõi logic) → **API client** (cửa ra). Bài này dùng code của [[lab-01-lazy-loading]].

**Điều hướng:** [[knowledge/w1/04-component-guide/00-index|Mục lục thư mục]]

> [!warning] Đừng nhầm hai chữ "component"
> - **React component** (`<UserCard/>`) = đơn vị UI trong code → thường là mức **Code (L4)**.
> - **C4 component** = **nhóm** chức năng sau một interface. Một C4 component có thể gồm nhiều React component + hook.

## 1. Đề bài

> [!example] Hãy thử tự vẽ trước khi xem đáp án
> Container: **`User Directory SPA [Container: React]`**, gọi **`User API [Container: REST]`** để lấy danh sách user theo trang. Có 2 cách hiển thị:
> - **A — Load More**: `LazyLoadUserTable.jsx`, `LazyLoadUserEventHandler.js`, `LazyUserGridEventHandler.js`, `LazyUserGridApiCall.js`
> - **B — Infinite Scroll**: `LazyLoadingUsersGrid.jsx`, `LazyLoadingAddData.js`, `LazyLoadingObserveScrolling.js`, `LazyLoadingApiCall.js`

## 2. Áp quy trình

| Bước | Kết quả |
|---|---|
| 1–2. Container & khung | `User Directory SPA [React]` |
| 3. Hàng xóm | Gọi vào: 👤 Người dùng (qua trình duyệt). Bị gọi: `User API` |
| 4. Cửa vào (UI) | **Load-More User Table** (`LazyLoadUserTable.jsx` + `LazyUserGrid` lazy) · **Infinite Scroll Grid** (`LazyLoadingUsersGrid.jsx` + `UserCard`) |
| 5. Lõi (state/logic) | **Pagination State** (hooks quản lý `page`, `users`, nối mảng) · **Scroll Observer** (`IntersectionObserver`) |
| 6. Cửa ra | **User API Client** (`...ApiCall.js` — gọi API/cắt trang) |

> [!tip] Gộp file thế nào?
> `LazyLoadUserEventHandler.js` + `LazyUserGridEventHandler.js` + `LazyLoadingAddData.js` cùng một trách nhiệm (**quản lý trang & danh sách**) → gộp thành **1 C4 component**. Hai file `...ApiCall.js` cùng trách nhiệm (**lấy dữ liệu phân trang**) → **1 component**.

## 3. Đáp án

> [!success]- Bấm để xem sơ đồ
> ```mermaid
> flowchart TB
>     user["👤 Người dùng<br/>[Person]"]
>     subgraph SPA["User Directory SPA [Container: React]"]
>         direction TB
>         subgraph IN[" UI — cửa vào "]
>             lm["Load-More User Table<br/>[Component: React.lazy + Suspense]<br/>Hiển thị bảng + nút Load More"]
>             inf["Infinite Scroll Grid<br/>[Component: React]<br/>Hiển thị UserCard + loader div"]
>         end
>         subgraph CORE[" Logic — lõi "]
>             ps["Pagination State<br/>[Component: Custom hooks]<br/>Quản lý page, users, nối dữ liệu"]
>             so["Scroll Observer<br/>[Component: IntersectionObserver hook]<br/>Phát hiện chạm đáy (rootMargin 70px)"]
>         end
>         subgraph OUT[" Data — cửa ra "]
>             cli["User API Client<br/>[Component: JS module]<br/>Lấy users theo page/pageSize"]
>         end
>     end
>     api["User API<br/>[Container: REST]"]
>     user -- "Bấm Load More" --> lm
>     user -- "Cuộn trang" --> inf
>     lm -- "Yêu cầu trang kế tiếp" --> ps
>     inf -- "Theo dõi loader bằng" --> so
>     so -- "Báo chạm đáy → tải thêm" --> ps
>     ps -- "Lấy trang n bằng" --> cli
>     cli -- "GET /users?page=n&size=k<br/>[JSON/HTTPS]" --> api
>     classDef cont fill:#438dd5,color:#1a1a1a
>     classDef comp fill:#85bbf0,color:#000
>     classDef person fill:#08427b,color:#fff
>     class api cont
>     class lm,inf,ps,so,cli comp
>     class user person
> ```

## 4. Luồng chạy (Dynamic view) — Infinite Scroll

```mermaid
sequenceDiagram
    actor U as Người dùng
    participant G as Infinite Scroll Grid
    participant O as Scroll Observer
    participant P as Pagination State
    participant C as User API Client
    U->>G: Cuộn xuống
    G->>O: loader vào viewport (cách 70px)
    O->>P: isIntersecting = true
    P->>P: currentPage < maxPage ?
    P->>C: getUsersPaginated(page, 7)
    C-->>P: { data, maxPage }
    P-->>G: users = [...users, ...data]
    G-->>U: Hiển thị thêm UserCard
```

> [!info] Liên hệ kiến trúc
> Tách **Pagination State** khỏi UI giúp **hai cách hiển thị (A và B) dùng chung logic** — chính là *Separation of Concerns* trong [[arch-01-software-architecture-basics]]. Muốn đổi API giả (`slice`) thành API thật, chỉ sửa **User API Client**.

---
⬅️ [[comp-05-walkthrough-internet-banking]] · ➡️ [[comp-07-mistakes-and-checklist]]


## 🔗 Liên kết kiến thức
- [[knowledge/w1/04-component-guide/00-index|Mục lục thư mục]]