---
tags: [week1, c4-model, system-design, practice]
up: "[[c4-01-overview]]"
aliases: [C4 07 Design Process And Practice]
---
# Vận dụng C4 vào System Design + Bài tập

> [!abstract] Tóm tắt
> Làm system design với C4 = **đi từ ngoài vào trong**: chốt phạm vi (L1) → chọn app & database (L2) → chia module cho container phức tạp nhất (L3) → kiểm tra lại với yêu cầu phi chức năng.

**Điều hướng:** [[knowledge/w1/03-c4-model/00-index|Mục lục thư mục]]

## 1. Quy trình 6 bước

```mermaid
flowchart LR
    s1["1️⃣ Liệt kê<br/>người dùng"] --> s2["2️⃣ Liệt kê<br/>hệ thống ngoài"]
    s2 --> s3["3️⃣ Vẽ L1<br/>chốt phạm vi"]
    s3 --> s4["4️⃣ Vẽ L2<br/>chọn app + DB"]
    s4 --> s5["5️⃣ Vẽ L3<br/>container phức tạp nhất"]
    s5 --> s6["6️⃣ Kiểm tra NFR"]
    s6 -. "điều chỉnh" .-> s4
```

| Bước | Câu hỏi tự đặt | Quyết định |
|---|---|---|
| 1. Người dùng | Ai dùng? Mấy vai trò? | Phân quyền? Mấy giao diện? |
| 2. Hệ thống ngoài | Cần thanh toán, email, bản đồ, OAuth…? | Tự làm hay tích hợp? |
| 3. Vẽ L1 | Cái gì in scope / out of scope? | Chốt ranh giới với khách/sếp |
| 4. Vẽ L2 | Web hay mobile? SPA hay server-render? SQL hay NoSQL? File lưu đâu? | **Quyết định kiến trúc lớn nằm ở đây** |
| 5. Vẽ L3 | Backend chia module thế nào? | Phân việc cho dev → [[comp-02-seven-step-process]] |
| 6. NFR | Chỗ nào tải cao? Chỗ nào cần bảo mật? | Thêm cache, queue, tách container… ([[arch-01-software-architecture-basics]]) |

## 2. Checklist ký hiệu chung

> [!check] Mỗi HỘP
> **Tên** · **[Loại phần tử: Công nghệ]** · **Mô tả ngắn trách nhiệm**

> [!check] Mỗi MŨI TÊN
> **Một chiều** · **Động từ** mô tả ý định · **[Giao thức]** từ L2 trở xuống

> [!check] Mỗi SƠ ĐỒ
> **Tiêu đề** (VD: *Container diagram – FoodNow*) · **Chú giải (legend)** · ≤ ~20 hộp

## 3. Bài tập tự luyện

> [!question]- Câu 1: Grab có app khách, app tài xế, backend, PostgreSQL, Redis cache, và gọi Google Maps. Phân loại.
> - Khách, Tài xế → **Person**
> - App khách, App tài xế, Backend, PostgreSQL, Redis → **5 Container**
> - Google Maps → **External System**

> [!question]- Câu 2: Redis chạy chung máy với Backend. Gộp thành 1 container?
> **Không.** Redis là process / kho dữ liệu riêng. Chung máy là chuyện của Deployment diagram.

> [!question]- Câu 3: Sơ đồ L1 có nên ghi "React, Spring Boot, PostgreSQL"?
> **Không.** Công nghệ bắt đầu xuất hiện từ **L2**.

> [!question]- Câu 4: Module `auth` trong backend NestJS là gì?
> **Component** — nhóm chức năng sau interface, chạy chung process với backend.

> [!question]- Câu 5: Team "Payment" làm Payment Service, bạn ở team "Order". Vẽ Payment Service thế nào?
> **External Software System** (Conway's Law — [[c4-03-microservice-ownership]]).

> [!question]- Câu 6 (vận dụng): Vẽ L1 + L2 cho hệ thống đăng ký môn học của trường (sinh viên, giảng viên, phòng đào tạo; đăng nhập bằng Microsoft 365; gửi email thông báo).
> **Gợi ý L1:** Person: Sinh viên, Giảng viên, Phòng đào tạo · System: Course Registration · External: Microsoft 365 (SSO), Email service.
> **Gợi ý L2:** Web SPA [React] · API [Node.js] · Database [PostgreSQL] · Scheduler [Cron job] gửi nhắc hạn đăng ký.

---
⬅️ [[c4-06-L4-code-and-supplementary]] · ➡️ [[w1/04-component-guide/00-index|Component Guide — Mục lục]]


## 🔗 Liên kết kiến thức
- [[knowledge/w1/03-c4-model/00-index|Mục lục thư mục]]