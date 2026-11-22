---
tags: [w8, database, microservice-patterns]
aliases: [Shared Database Pattern, Shared DB]
---
# 🗄️ Shared Database Pattern

> [!abstract] TL;DR
> **Một database dùng chung cho nhiều microservice.** Dễ làm, dữ liệu nhất quán (dùng được JOIN và transaction ACID bình thường). Đổi lại, DB thành **điểm chết duy nhất (SPOF)**, thành **nút cổ chai**, và các service **mất tính tự chủ** vì bị buộc chặt vào cùng một schema.

**Điều hướng:** [[w8/02-data-management/00-index|📂 Data Management]] · Next → [[w8/02-data-management/02-database-per-service|Database-per-service]]

> 📄 Slide nguồn: In-class p.3–4.

---

## 1. Hình dạng

```mermaid
flowchart TB
    O["🛒 Order Service"] --> DB[("🗄️ Shared DB<br/>orders · products · users · payments")]
    P["📦 Product Service"] --> DB
    U["👤 User Service"] --> DB
    PAY["💳 Payment Service"] --> DB
    style DB fill:#935116,stroke:#6E2C00,color:#ffffff
```

Mọi service kết nối thẳng vào **cùng một DB**, đọc/ghi **bảng của nhau**. Ví dụ `Order Service` có thể `JOIN orders với products` trong một câu SQL.

## 2. Ưu điểm (slide 3)

| Ưu điểm | Giải thích | Ví dụ |
|---|---|---|
| ➕ **Reduced Complexity** | Chỉ 1 DB để cài, backup, giám sát | 1 instance MySQL cho cả hệ thống |
| ➕ **Lower Development Effort** | Dùng `JOIN`, foreign key, `@Transactional` như monolith | Đặt hàng = 1 transaction: insert order + trừ kho |
| ➕ **Data Consistency** | ACID đảm bảo: hoặc tất cả thành công, hoặc rollback hết | Không bao giờ có chuyện "đã trừ tiền nhưng chưa tạo order" |

## 3. Nhược điểm (slide 4)

```mermaid
flowchart LR
    DB[("🗄️ Shared DB")]
    DB --> X1["💥 Single Point of Failure<br/>DB chết → MỌI service chết"]
    DB --> X2["🐢 Potential Bottleneck<br/>mọi query dồn vào 1 chỗ"]
    DB --> X3["🔗 Reduce Autonomy<br/>đổi schema phải hỏi cả làng"]
    style DB fill:#935116,stroke:#6E2C00,color:#ffffff
    style X1 fill:#fdedec,stroke:#e74c3c,color:#1a1a1a
    style X2 fill:#fdedec,stroke:#e74c3c,color:#1a1a1a
    style X3 fill:#fdedec,stroke:#e74c3c,color:#1a1a1a
```

| Nhược điểm | Giải thích | Kịch bản thực tế |
|---|---|---|
| ➖ **Single Point of Failure** *(if not replicated)* | DB không có bản sao mà chết thì toàn bộ service chết theo | DB bảo trì 10 phút → cả web, app, admin đều lỗi 500 |
| ➖ **Potential Bottleneck** | Mọi service tranh nhau connection, lock, CPU của DB | `Report Service` chạy query nặng → `Order Service` đặt hàng bị chậm |
| ➖ **Reduce Microservice Autonomy** | Schema là **hợp đồng ngầm** giữa các team | Team Product đổi cột `price` thành `unit_price` → `Order Service` của team khác vỡ |

> [!warning] Vì sao gọi là anti-pattern?
> Microservices hứa "**deploy độc lập, scale độc lập**". Shared DB phá cả hai: không deploy độc lập được (schema dùng chung), không scale độc lập được (DB chung là nút cổ chai). Xem [[terms/01-anti-patterns|Anti-patterns]].

## 4. Khi nào vẫn chấp nhận được?

> [!tip] Ngoài slide — gợi ý thực tế
> - Giai đoạn đầu, team nhỏ, đang **chuyển dần** từ monolith sang microservices.
> - Hệ thống nhỏ, tải thấp, nhất quán dữ liệu quan trọng hơn scale.
> - Giảm thiểu: mỗi service chỉ được truy cập **schema/bảng riêng** của nó (logic separation), và **replicate** DB để bớt SPOF.

## 🔗 Liên kết kiến thức
- Lựa chọn ngược lại → [[w8/02-data-management/02-database-per-service|Database-per-service]]
- Coupling qua dữ liệu (common coupling) → [[w4/00-index|W4 – Coupling & Cohesion]]
