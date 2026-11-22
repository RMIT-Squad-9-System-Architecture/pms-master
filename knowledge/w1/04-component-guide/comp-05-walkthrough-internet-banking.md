---
tags: [week1, component-guide, example]
up: "[[w1/04-component-guide/00-index|Component Guide — Mục lục]]"
aliases: [Comp 05 Walkthrough Internet Banking]
---
# 05 · Phân tích mẫu: Internet Banking — Backend

> [!abstract] Tóm tắt
> Sơ đồ mẫu chính thức của c4model.com có **7 component** trong container `Backend`, xếp đúng 3 tầng: **3 API (cửa vào) → Security + Statement (lõi) → Email + Core Banking Adapter (cửa ra)**.

**Điều hướng:** [[knowledge/w1/04-component-guide/00-index|Mục lục thư mục]]

![[Pasted image 20261024141852.png]]

## 1. Áp quy trình 7 bước vào sơ đồ

| Bước ([[comp-02-seven-step-process]]) | Trong sơ đồ mẫu |
|---|---|
| 1. Chọn container | `Backend` |
| 2. Khung | Khung *Backend [Container]* nằm trong khung *Internet Banking System* |
| 3. Hàng xóm | Gọi vào: `UI [Angular]`. Bị gọi: `Statement Store [S3]`, `Database [MySQL]`, `AWS SES`, `Core Banking System` |
| 4. Cửa vào | `Statement API`, `Sign In API`, `Accounts Summary API` — đều `[Spring MVC]` |
| 5. Lõi | `Statement Component`, `Security Component` — `[Spring Bean]` |
| 6. Cửa ra | `Email Component`, `Core Banking System Adapter` |
| 7. Mũi tên | Có nhãn động từ; ra ngoài container thì có giao thức |

## 2. Từng component

| Component | Loại | Tầng | Trách nhiệm | Gọi tới |
|---|---|---|---|---|
| **Statement API** | Spring MVC | Cửa vào | Endpoint lấy sao kê PDF | Statement Component, Security Component |
| **Sign In API** | Spring MVC | Cửa vào | Endpoint đăng nhập | Security Component |
| **Accounts Summary API** | Spring MVC | Cửa vào | Endpoint tóm tắt tài khoản | Security Component, Core Banking Adapter |
| **Statement Component** | Spring Bean | Lõi | Cung cấp sao kê PDF | Core Banking Adapter, Statement Store (S3) |
| **Security Component** | Spring Bean | Lõi (dùng chung) | Đăng nhập, đổi mật khẩu… | Email Component, Database (MySQL) |
| **Email Component** | Spring Bean | Cửa ra | Gửi email | AWS SES |
| **Core Banking System Adapter** | Spring Bean | Cửa ra | Wrapper Java cho API Core Banking | Core Banking System |

## 3. Vẽ lại bằng Mermaid để thấy rõ 3 tầng

```mermaid
flowchart TB
    ui["UI<br/>[Container: Angular SPA]"]
    subgraph BE["Backend [Container]"]
        direction TB
        subgraph IN[" Cửa vào "]
            stApi["Statement API<br/>[Spring MVC]"]
            siApi["Sign In API<br/>[Spring MVC]"]
            acApi["Accounts Summary API<br/>[Spring MVC]"]
        end
        subgraph CORE[" Lõi "]
            stC["Statement Component<br/>[Spring Bean]"]
            sec["Security Component<br/>[Spring Bean]"]
        end
        subgraph OUT[" Cửa ra "]
            em["Email Component<br/>[Spring Bean]"]
            cba["Core Banking System Adapter<br/>[Spring Bean]"]
        end
    end
    s3[("Statement Store<br/>[Container: S3]")]
    db[("Database<br/>[Container: MySQL]")]
    ses["AWS SES<br/>[Software System]"]
    cbs["Core Banking System<br/>[Software System]"]
    ui -- "Requests statements<br/>[JSON/HTTP]" --> stApi
    ui -- "Sign in<br/>[JSON/HTTP]" --> siApi
    ui -- "Requests accounts<br/>[JSON/HTTP]" --> acApi
    stApi -- "Requests statements from" --> stC
    stApi -- "Validates token using" --> sec
    siApi -- "Validates credentials using" --> sec
    acApi -- "Validates token using" --> sec
    acApi -- "Requests accounts from" --> cba
    stC -- "Requests statement info from" --> cba
    sec -- "Sends emails using" --> em
    stC -- "Reads/writes<br/>[AWS S3 API/HTTP]" --> s3
    sec -- "Reads/writes<br/>[MySQL protocol]" --> db
    em -- "Sends e-mails<br/>[AWS SES API/HTTP]" --> ses
    cba -- "Makes API requests<br/>[XML/HTTPS]" --> cbs
    classDef cont fill:#438dd5,color:#1a1a1a
    classDef comp fill:#85bbf0,color:#000
    classDef ext fill:#999,color:#1a1a1a
    class ui,s3,db cont
    class stApi,siApi,acApi,stC,sec,em,cba comp
    class ses,cbs ext
```

## 4. Bài học rút ra

> [!success] 6 điều sơ đồ mẫu làm đúng
> 1. **Scope đúng 1 container** (`Backend`); UI, DB, S3 nằm ngoài khung Backend nhưng trong khung hệ thống.
> 2. **Mỗi hệ thống ngoài có 1 adapter riêng** (`Email Component` ↔ SES, `Core Banking Adapter` ↔ Core Banking) → đổi nhà cung cấp chỉ sửa 1 chỗ.
> 3. **Security dùng chung** được tách thành component riêng, cả 3 API cùng gọi.
> 4. Nhãn mũi tên **đọc thành câu**: *"Sign In API validates credentials using Security Component"*.
> 5. **Giao thức chỉ ghi khi ra khỏi container** (`[JSON/HTTP]`, `[MySQL protocol]`, `[XML/HTTPS]`).
> 6. **Không vẽ** class model (`Account`, `Statement`), DTO, util.

> [!question]- Câu hỏi suy ngẫm: Vì sao Accounts Summary API gọi thẳng Core Banking Adapter mà không qua một "Accounts Component"?
> Vì logic chỉ là **chuyển tiếp dữ liệu** từ Core Banking — không có nghiệp vụ riêng. Thêm một component trung gian rỗng chỉ làm sơ đồ rối. **Không bắt buộc** mọi luồng phải đi đủ 3 tầng.

> [!question]- Câu hỏi suy ngẫm: Nếu ngân hàng muốn gửi thêm SMS OTP, sơ đồ đổi thế nào?
> Thêm External System `SMS Gateway`, thêm component cửa ra `SMS Component` (bọc gateway), và mũi tên `Security Component → SMS Component` *"Sends OTP using"*. Không component nào khác phải đổi — đó là lợi ích của adapter.

---
⬅️ [[comp-04-notation-and-templates]] · ➡️ [[comp-06-example-react-lazy-loading]]


## 🔗 Liên kết kiến thức
- [[knowledge/w1/04-component-guide/00-index|Mục lục thư mục]]