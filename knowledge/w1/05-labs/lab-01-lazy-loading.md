---
tags: [week1, lab, react, lazy-loading]
up: "[[w1/00-index|Week 1 — Mục lục]]"
aliases: [Lab 01 Lazy Loading]
---
# Lab 1 — Lazy Loading trong React

> [!abstract] Tóm tắt
> Chỉ tải dữ liệu/tài nguyên **khi cần**. Lab có 2 cách: **A — nút "Load More"** (người dùng chủ động) và **B — Infinite Scroll** (tự tải khi cuộn chạm đáy, dùng `IntersectionObserver`).
> Component diagram của lab này: [[comp-06-example-react-lazy-loading]].

**Điều hướng:** [[knowledge/w1/05-labs/00-index|Mục lục thư mục]]

## 1. Lazy Loading là gì?

Thay vì tải toàn bộ ngay, ứng dụng chỉ tải hình ảnh, video, script, dữ liệu **khi người dùng cần** hoặc khi chúng **xuất hiện trong viewport**.

| Lợi ích | Vì sao |
|---|---|
| ⚡ **Faster Page Loads** | Ít dữ liệu phải tải lần đầu |
| 🚀 **Improved Performance** | Giảm băng thông & tải cho server |
| 😊 **Enhanced UX** | Ít chờ đợi, giữ chân người dùng |

**Công cụ:** `React.lazy` + `Suspense`, hoặc `IntersectionObserver` API của trình duyệt.

> [!tip] Liên hệ kiến trúc
> Lazy loading là một chiến thuật cho **quality attribute Performance** ([[arch-01-software-architecture-basics]]).

## 2. So sánh hai phương pháp

| Tiêu chí | A: Load More | B: Infinite Scroll |
|---|---|---|
| **Kích hoạt** | Bấm nút `"Load More"` | Cuộn tới vùng `loader` ở đáy |
| **Kỹ thuật** | `React.lazy`, `<Suspense>`, `useState`, `useEffect` | `IntersectionObserver`, `useRef`, `useState`, `useEffect` |
| **Ưu điểm** | Dễ kiểm soát luồng & trạng thái | Liền mạch, có thể **preload** trước khi chạm đáy |
| **Page size** | 5 | 7 |

## 3. Phương pháp A — Load More

```mermaid
flowchart LR
    A["page = 0<br/>tải trang đầu"] --> B["Bấm Load More"]
    B --> C["page = page + 1"]
    C --> D["slice dữ liệu trang mới"]
    D --> E{"page === 0?"}
    E -- Có --> F["users = newUsers"]
    E -- Không --> G["users = [...current, ...new]"]
    F & G --> H{"page < maxPage - 1?"}
    H -- Có --> B
    H -- Không --> I["Ẩn nút Load More"]
```

| File | Vai trò |
|---|---|
| `LazyLoadUserTable.jsx` | Component cha; bọc `LazyUserGrid` trong `<Suspense fallback={<div>Loading...</div>}>` (dùng `React.lazy` để tách bundle); hiển thị nút `"Load More"` |
| `LazyLoadUserEventHandler.js` | Hook quản lý `page` (bắt đầu 0), `usersPerPage` (5), hàm `loadMoreUsers` |
| `LazyUserGridEventHandler.js` | Hook `useEffect` theo `[page]`: `page === 0` gán mới (tránh nhân đôi trang đầu), `page > 0` nối mảng |
| `LazyUserGridApiCall.js` | Giả lập API: `usersInBackend.slice(pageNumber * pageSize, (pageNumber + 1) * pageSize)` |

## 4. Phương pháp B — Infinite Scroll

```mermaid
sequenceDiagram
    actor U as Người dùng
    participant G as LazyLoadingUsersGrid
    participant O as useObserveScrolling
    participant D as useLazyLoadData
    participant A as LazyLoadingApiCall
    U->>G: Cuộn xuống
    G->>O: <div ref={loader}> vào viewport
    O->>D: target.isIntersecting
    D->>D: currentPage < maxPage ?
    D->>A: getUsersPaginated(page, 7)
    A-->>D: { data, maxPage }
    D-->>G: users nối thêm, page + 1
```

| File | Vai trò |
|---|---|
| `LazyLoadingUsersGrid.jsx` | Render danh sách `UserCard` + `<div ref={loader}>` ở cuối (hiện icon khi `loading === true`) |
| `LazyLoadingApiCall.js` | `getUsersPaginated` trả `data` theo trang (`DEFAULT_PAGE_SIZE = 7`) và `maxPage = Math.ceil(total / pageSize)` |
| `LazyLoadingAddData.js` (`useLazyLoadData`) | Quản lý `users`, `page`, `loading`, `loader = useRef(null)`; `loadUsers` chỉ tải khi `currentPage < maxPage` |
| `LazyLoadingObserveScrolling.js` (`useObserveScrolling`) | Tạo `IntersectionObserver` trong `useEffect` |

### Cấu hình `IntersectionObserver`

| Option | Giá trị | Ý nghĩa |
|---|---|---|
| `root` | `null` | Quan sát theo viewport trình duyệt |
| `rootMargin` | `"70px"` | Kích hoạt sớm khi còn cách `loader` 70px |
| `threshold` | `1` | Kích hoạt khi 100% `loader` nằm trong vùng quét |

> [!warning] Đừng quên cleanup
> Trong `useEffect`, trả về hàm gọi `observer.unobserve(loader.current)` khi unmount để **tránh memory leak**.

---
⬅️ [[comp-08-exercises]] · ➡️ [[w1/00-index|Mục lục]]


## 🔗 Liên kết kiến thức
- [[knowledge/w1/05-labs/00-index|Mục lục thư mục]]