---
tags: [week1, component-guide]
up: "[[w1/04-component-guide/00-index|Component Guide — Mục lục]]"
aliases: [Comp 02 Seven Step Process]
---
# 02 · Quy trình 7 bước vẽ Component Diagram

> [!abstract] Tóm tắt
> **Chọn container → vẽ khung → đặt hàng xóm → tìm "cửa vào" → tìm "lõi xử lý" → tìm "cửa ra" → nối mũi tên & review.**
> Mẹo nhớ: sơ đồ component thường có **3 tầng**: *cửa vào* ở trên, *lõi nghiệp vụ* ở giữa, *cửa ra* ở dưới/bên phải.

**Điều hướng:** [[knowledge/w1/04-component-guide/00-index|Mục lục thư mục]]

## Tổng quan

```mermaid
flowchart LR
    S1["1. Chọn<br/>container"] --> S2["2. Vẽ khung<br/>boundary"]
    S2 --> S3["3. Đặt<br/>hàng xóm"]
    S3 --> S4["4. Cửa vào<br/>(entry points)"]
    S4 --> S5["5. Lõi<br/>nghiệp vụ"]
    S5 --> S6["6. Cửa ra<br/>(adapters)"]
    S6 --> S7["7. Nối mũi tên<br/>& review"]
```

Ta sẽ làm mẫu với container **`API Application [Spring Boot]`** của FoodNow (xem L2 ở [[c4-04-L2-container]]).

---

## Bước 1 — Chọn MỘT container

Lấy từ Container diagram. Chọn container **phức tạp nhất** hoặc **được yêu cầu**.

> [!warning] Sai lầm phổ biến
> Vẽ component của **cả hệ thống** trong một hình. ❌ Component diagram luôn có **scope = 1 container**.

## Bước 2 — Vẽ khung boundary

Một khung lớn mang tên container + công nghệ: `API Application [Container: Spring Boot]`. Mọi component sẽ nằm **bên trong**.

## Bước 3 — Đặt "hàng xóm" (supporting elements)

Copy từ L2 **mọi thứ nối trực tiếp với container này** và đặt **bên ngoài** khung:

| Hướng | Hàng xóm của API FoodNow |
|---|---|
| **Gọi vào** container | Web App [React], Mobile App [Flutter] |
| **Bị container gọi** | Database [PostgreSQL], Image Storage [S3], VNPay, AWS SES |

> [!tip] Mẹo
> Mũi tên của L2 vào/ra container này **phải còn nguyên** ở L3 — chỉ là giờ nó cắm vào/ra **một component cụ thể** thay vì cả container. Đây là cách kiểm tra L2 và L3 **nhất quán**.

## Bước 4 — Tìm "cửa vào" (entry points)

Hỏi: *"Hàng xóm gọi vào container này qua những cửa nào?"*

| Loại cửa vào | Ví dụ | Đặt tên |
|---|---|---|
| REST endpoint nhóm theo tài nguyên | `/orders/*`, `/menu/*`, `/auth/*` | `Order Controller`, `Menu Controller`, `Sign In Controller` |
| Webhook từ hệ thống ngoài | VNPay gọi lại `/payment/callback` | `Payment Callback Controller` |
| Message consumer | Nghe queue `order.created` | `Order Event Listener` |
| Scheduled job | Hủy đơn quá 15 phút | `Order Expiry Job` |

## Bước 5 — Tìm "lõi nghiệp vụ" (business logic)

Hỏi: *"Các cửa vào giao việc cho ai xử lý?"* Thường là các **Service** nhóm theo nghiệp vụ.

- `Order Service` — tạo đơn, tính tiền, đổi trạng thái
- `Menu Service` — quản lý món ăn
- `Security Component` — xác thực token, mã hoá mật khẩu (**dùng chung** nhiều controller)

## Bước 6 — Tìm "cửa ra" (adapters / gateways)

Hỏi: *"Container này gọi ra ngoài qua những đâu?"* — **mỗi hàng xóm bị gọi ở bước 3 thường có 1 component bọc nó**.

| Hàng xóm | Component cửa ra |
|---|---|
| Database | `Order Repository`, `Menu Repository` |
| S3 | `Image Storage Adapter` |
| VNPay | `Payment Adapter` |
| AWS SES | `Email Component` |

## Bước 7 — Nối mũi tên & review

1. Nối hàng xóm gọi vào → **cửa vào** (ghi giao thức).
2. Cửa vào → lõi (ghi động từ: *"Tạo đơn bằng"*).
3. Lõi → cửa ra.
4. Cửa ra → hàng xóm bị gọi (ghi giao thức).
5. Review bằng [[comp-07-mistakes-and-checklist]].

### Kết quả

```mermaid
flowchart TB
    spa["Web App<br/>[Container: React]"]
    vnpIn["VNPay<br/>[External System]"]
    subgraph API["API Application [Container: Spring Boot]"]
        direction TB
        subgraph IN[" Cửa vào "]
            oc["Order Controller<br/>[Component: Spring REST]<br/>API đặt & xem đơn"]
            sc["Sign In Controller<br/>[Component: Spring REST]<br/>API đăng nhập"]
            pc["Payment Callback Controller<br/>[Component: Spring REST]<br/>Nhận kết quả thanh toán"]
        end
        subgraph CORE[" Lõi nghiệp vụ "]
            os["Order Service<br/>[Component: Spring Bean]<br/>Tạo đơn, tính tiền, trạng thái"]
            sec["Security Component<br/>[Component: Spring Bean]<br/>Xác thực, JWT"]
        end
        subgraph OUT[" Cửa ra "]
            repo["Order Repository<br/>[Component: Spring Data JPA]"]
            pay["Payment Adapter<br/>[Component: Spring Bean]<br/>Bọc API VNPay"]
            mail["Email Component<br/>[Component: Spring Bean]"]
        end
    end
    db[("Database<br/>[Container: PostgreSQL]")]
    vnp["VNPay<br/>[External System]"]
    ses["AWS SES<br/>[External System]"]
    spa -- "Đặt món<br/>[JSON/HTTPS]" --> oc
    spa -- "Đăng nhập<br/>[JSON/HTTPS]" --> sc
    vnpIn -- "Callback<br/>[HTTPS]" --> pc
    oc -- "Kiểm tra token" --> sec
    sc -- "Xác thực bằng" --> sec
    oc -- "Tạo đơn bằng" --> os
    pc -- "Cập nhật trạng thái" --> os
    os -- "Lưu đơn" --> repo
    os -- "Thanh toán qua" --> pay
    os -- "Gửi xác nhận qua" --> mail
    sec -- "Đọc user" --> repo
    repo -- "Đọc/ghi<br/>[SQL/JDBC]" --> db
    pay -- "Tạo giao dịch<br/>[HTTPS]" --> vnp
    mail -- "Gửi email<br/>[AWS SES API]" --> ses
    classDef cont fill:#438dd5,color:#1a1a1a
    classDef comp fill:#85bbf0,color:#000
    classDef ext fill:#999,color:#1a1a1a
    class spa,db cont
    class oc,sc,pc,os,sec,repo,pay,mail comp
    class vnp,vnpIn,ses ext
```

> [!note] Ghi chú
> `VNPay` xuất hiện 2 lần (gọi vào & bị gọi) chỉ để Mermaid dễ dàn trang. Khi vẽ bằng draw.io/Structurizr, chỉ cần **1 hộp** với 2 mũi tên.

---
⬅️ [[comp-01-component-mindset]] · ➡️ [[comp-03-finding-components]]


## 🔗 Liên kết kiến thức
- [[knowledge/w1/04-component-guide/00-index|Mục lục thư mục]]