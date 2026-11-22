---
tags: [week1, component-guide, practice]
up: "[[w1/04-component-guide/00-index|Component Guide — Mục lục]]"
aliases: [Comp 08 Exercises]
---
# 08 · Bài tập Component Diagram

> [!abstract] Cách làm
> Tự làm trên giấy hoặc Mermaid ([[comp-04-notation-and-templates|template]]) → mở đáp án → so sánh bằng [[comp-07-mistakes-and-checklist|checklist]]. Đáp án là **một** lời giải hợp lý, không phải duy nhất.

**Điều hướng:** [[knowledge/w1/04-component-guide/00-index|Mục lục thư mục]]

## Bài 1 — Nhận diện (dễ)

Trong một Spring Boot backend có các class sau. Gom thành component:
`ProductController`, `ProductService`, `ProductServiceImpl`, `ProductRepository`, `Product`, `ProductDTO`, `CartController`, `CartService`, `CartServiceImpl`, `StripeClient`, `JwtFilter`, `JwtUtil`, `StringUtils`.

> [!success]- Đáp án
> | Component | Gồm |
> |---|---|
> | Product Controller | `ProductController` |
> | Product Service | `ProductService` + `ProductServiceImpl` |
> | Product Repository | `ProductRepository` |
> | Cart Controller | `CartController` |
> | Cart Service | `CartService` + `CartServiceImpl` |
> | Payment Adapter | `StripeClient` |
> | Security Component | `JwtFilter` + `JwtUtil` |
> | *(bỏ)* | `Product`, `ProductDTO` (model), `StringUtils` (util) |

## Bài 2 — Tìm lỗi (trung bình)

Sơ đồ sau sai ở đâu?

```mermaid
flowchart LR
    spa["React SPA"] --> uc["UserController"]
    uc <--> us["UserService"]
    uc --> db[("MySQL")]
    us --> h["Helpers"]
    spa --> pc["PostController"]
    subgraph X["Backend"]
        uc
        us
        h
    end
```

> [!success]- Đáp án
> 1. `PostController` nằm **ngoài** khung Backend.
> 2. Mũi tên **hai chiều** `UserController <--> UserService`.
> 3. Controller **gọi thẳng DB**, thiếu Repository.
> 4. Component **`Helpers`** không có trách nhiệm rõ.
> 5. Không có **nhãn**, **công nghệ**, **mô tả**, **giao thức** (SPA → API phải có `[JSON/HTTPS]`).
> 6. Không có **tiêu đề** và **legend**.

## Bài 3 — Thiết kế từ yêu cầu (khó)

> [!example] Đề
> Hệ thống **thư viện trường**. Container **`Library API [Node.js / NestJS]`**. Use case:
> - Sinh viên đăng nhập bằng **Microsoft 365 (SSO)**
> - Tìm sách, xem chi tiết
> - Mượn / trả sách; quá hạn thì tính phí
> - Mỗi đêm gửi **email nhắc** sách sắp hết hạn qua **SendGrid**
> - Dữ liệu ở **PostgreSQL**; ảnh bìa sách ở **S3**
>
> Hàng xóm: `Library Web [React]`, `PostgreSQL`, `S3`, `Microsoft 365`, `SendGrid`.
> Vẽ Component diagram cho `Library API`.

> [!success]- Đáp án — bảng component
> | Tầng | Component | Công nghệ | Trách nhiệm |
> |---|---|---|---|
> | Cửa vào | Auth Controller | NestJS Controller | Đăng nhập SSO |
> | Cửa vào | Book Controller | NestJS Controller | Tìm & xem sách |
> | Cửa vào | Loan Controller | NestJS Controller | Mượn / trả |
> | Cửa vào | Reminder Job | NestJS Schedule (cron) | Chạy mỗi đêm |
> | Lõi | Auth Module | NestJS Module | Xác thực, JWT nội bộ |
> | Lõi | Catalog Service | NestJS Service | Nghiệp vụ sách |
> | Lõi | Loan Service | NestJS Service | Mượn/trả, tính phí quá hạn |
> | Cửa ra | Book Repository / Loan Repository | TypeORM | Truy cập PostgreSQL |
> | Cửa ra | Cover Storage Adapter | AWS SDK | Ảnh bìa trên S3 |
> | Cửa ra | SSO Adapter | MSAL | Gọi Microsoft 365 |
> | Cửa ra | Email Adapter | SendGrid SDK | Gửi email |

> [!success]- Đáp án — sơ đồ
> ```mermaid
> flowchart TB
>     web["Library Web<br/>[Container: React]"]
>     subgraph API["Library API [Container: NestJS]"]
>         direction TB
>         ac["Auth Controller<br/>[NestJS Controller]"]
>         bc["Book Controller<br/>[NestJS Controller]"]
>         lc["Loan Controller<br/>[NestJS Controller]"]
>         job["Reminder Job<br/>[NestJS Schedule]"]
>         am["Auth Module<br/>[NestJS Module]"]
>         cs["Catalog Service<br/>[NestJS Service]"]
>         ls["Loan Service<br/>[NestJS Service]"]
>         br["Book Repository<br/>[TypeORM]"]
>         lr["Loan Repository<br/>[TypeORM]"]
>         csa["Cover Storage Adapter<br/>[AWS SDK]"]
>         sso["SSO Adapter<br/>[MSAL]"]
>         ea["Email Adapter<br/>[SendGrid SDK]"]
>     end
>     db[("PostgreSQL<br/>[Container]")]
>     s3[("S3<br/>[Container]")]
>     ms["Microsoft 365<br/>[External System]"]
>     sg["SendGrid<br/>[External System]"]
>     web -- "Đăng nhập [JSON/HTTPS]" --> ac
>     web -- "Tìm sách [JSON/HTTPS]" --> bc
>     web -- "Mượn/trả [JSON/HTTPS]" --> lc
>     ac -- "Xác thực bằng" --> am
>     am -- "Xác minh qua" --> sso
>     bc -- "Truy vấn sách" --> cs
>     lc -- "Xử lý mượn/trả" --> ls
>     job -- "Lấy sách sắp hạn" --> ls
>     ls -- "Kiểm tra sách" --> cs
>     ls -- "Nhắc qua" --> ea
>     cs -- "Đọc/ghi" --> br
>     cs -- "Lấy URL ảnh" --> csa
>     ls -- "Đọc/ghi" --> lr
>     br -- "[SQL]" --> db
>     lr -- "[SQL]" --> db
>     csa -- "[HTTPS]" --> s3
>     sso -- "[OIDC/HTTPS]" --> ms
>     ea -- "[HTTPS]" --> sg
>     classDef cont fill:#438dd5,color:#1a1a1a
>     classDef comp fill:#85bbf0,color:#000
>     classDef ext fill:#999,color:#1a1a1a
>     class web,db,s3 cont
>     class ac,bc,lc,job,am,cs,ls,br,lr,csa,sso,ea comp
>     class ms,sg ext
> ```
> **12 component** — trong ngưỡng 5–15. Chú ý `Reminder Job` là **cửa vào không đến từ người dùng** (do lịch hẹn giờ kích hoạt).

## Bài 4 — Áp dụng cho Squad Project (mở)

> [!todo] Tự làm
> 1. Lấy Container diagram của nhóm bạn.
> 2. Chọn container backend chính.
> 3. Áp [[comp-02-seven-step-process|quy trình 7 bước]].
> 4. Review bằng [[comp-07-mistakes-and-checklist|checklist]].
> 5. Mang đi hỏi giảng viên trong buổi họp bi-weekly ([[course-01-introduction]]).

---
⬅️ [[comp-07-mistakes-and-checklist]] · ➡️ [[lab-01-lazy-loading]]


## 🔗 Liên kết kiến thức
- [[knowledge/w1/04-component-guide/00-index|Mục lục thư mục]]