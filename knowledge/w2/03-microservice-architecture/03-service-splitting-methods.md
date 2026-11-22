---
tags: [microservices, ddd, decomposition, w2]
aliases: [Service Splitting, Decomposition Strategies, Cách chia microservice]
---
# ✂️ Các phương pháp chia Microservice

> [!abstract] TL;DR
> Có 6 "con dao" để cắt hệ thống: **Domain (DDD)** là chuẩn mực nhất; các tiêu chí còn lại (workflow, tải, tần suất thay đổi, team, loại dữ liệu) dùng để **tinh chỉnh** ranh giới.

**Điều hướng:** [[w2/00-index|🏠 W2 Index]] · [[w2/03-microservice-architecture/01-overview|🧭 Microservices Overview]] · ← Prev [[w2/03-microservice-architecture/02-microservice-architecture|Microservice Architecture]]

```mermaid
%%{init: {"theme": "base", "themeVariables": {"git0": "#2C3E50", "gitBranchLabel0": "#ffffff", "cScale0": "#1F618D", "cScaleLabel0": "#ffffff", "cScale1": "#1E8449", "cScaleLabel1": "#ffffff", "cScale2": "#935116", "cScaleLabel2": "#ffffff", "cScale3": "#922B21", "cScaleLabel3": "#ffffff", "cScale4": "#6C3483", "cScaleLabel4": "#ffffff", "cScale5": "#117A65", "cScaleLabel5": "#ffffff", "cScale6": "#A04000", "cScaleLabel6": "#ffffff", "cScale7": "#1A5276", "cScaleLabel7": "#ffffff", "cScale8": "#7D6608", "cScaleLabel8": "#ffffff", "cScale9": "#4A235A", "cScaleLabel9": "#ffffff", "cScale10": "#0E6655", "cScaleLabel10": "#ffffff", "cScale11": "#2C3E50", "cScaleLabel11": "#ffffff"}}}%%
mindmap
  root((Chia Microservice))
    1 Business Capability / DDD
      Bounded Context
    2 Workflow / User Journey
      Search → Booking → Pay → Ticket
    3 Resource / Scalability
      Video, AI/ML, Background job
    4 Volatility
      Khuyến mãi vs Core
    5 Team / Conway's Law
      Two-Pizza Team
    6 Data / Polyglot Persistence
      Elasticsearch, PostgreSQL, Redis
```

---

## 1. Phân chia theo Miền nghiệp vụ (Business Capability / DDD)

| **Thuộc tính** | **Nội dung chi tiết** |
|---|---|
| **Bản chất** | Phương pháp chuẩn mực nhất, dựa trên **Domain-Driven Design (DDD)**. |
| **Cách thực hiện** | Mỗi microservice chịu trách nhiệm một chức năng cốt lõi (e-commerce: Sản phẩm, Giỏ hàng, Thanh toán, Vận chuyển). |
| **Đặc điểm** | Xác định rõ **Bounded Context** để mỗi service sở hữu mô hình dữ liệu riêng, tránh chồng chéo logic. |

```mermaid
flowchart LR
    subgraph Shop["🛒 E-commerce"]
        P["📦 Product<br/>Catalog"]
        C["🛍️ Cart"]
        PAY["💳 Payment"]
        SH["🚚 Shipping"]
    end
    C -->|productId| P
    C -->|checkout| PAY
    PAY -->|paid| SH
```

## 2. Phân chia theo Luồng công việc (Workflows / User Journeys)

| **Thuộc tính** | **Nội dung chi tiết** |
|---|---|
| **Bản chất** | Dựa theo hành trình người dùng hoặc các bước xử lý tuần tự. |
| **Cách thực hiện** | Tách các giai đoạn của một quy trình lớn thành các service độc lập. |
| **Ví dụ thực tế** | Hệ thống đặt vé máy bay. |

```mermaid
flowchart LR
    A["🔎 Flight Search"] --> B["🪑 Booking"] --> C["💳 Payment"] --> D["🎫 Ticketing"]
```

## 3. Phân chia theo Đặc tính tài nguyên & Tải (Resource / Scalability)

| **Thuộc tính** | **Nội dung chi tiết** |
|---|---|
| **Bản chất** | Tách theo nhu cầu phần cứng hoặc khả năng chịu tải khác nhau. |
| **Cách thực hiện** | Tác vụ nặng → service riêng để **scale-out** độc lập. |
| **Ví dụ thực tế** | Xử lý video, AI/ML, **Background Jobs** qua Message Queue tách khỏi CRUD thông thường. |

```mermaid
flowchart LR
    API["CRUD API<br/>(2 replicas)"] -- "job" --> Q[["Queue"]]
    Q --> W1["🎞️ Video Worker"]
    Q --> W2["🎞️ Video Worker"]
    Q --> W3["🎞️ Video Worker"]
    Q --> W4["🎞️ Video Worker<br/>(scale theo tải)"]
```

## 4. Phân chia theo Mức độ thay đổi của Code (Volatility)

| **Thuộc tính** | **Nội dung chi tiết** |
|---|---|
| **Bản chất** | Tách theo tần suất thay đổi mã nguồn. |
| **Cách thực hiện** | Tách code **hay thay đổi** khỏi code **ổn định**. |
| **Ví dụ thực tế** | Khuyến mãi / mã giảm giá (đổi liên tục) tách khỏi quản lý tài khoản gốc (ít đổi). |

```chart
type: bar
labels: [Promotion, Pricing, Cart, Account, Auth]
series:
  - title: Số lần deploy / tháng (minh họa)
    data: [30, 12, 6, 2, 1]
width: 60%
beginAtZero: true
```

## 5. Phân chia theo Đội ngũ phát triển (Conway's Law / Team Topologies)

| **Thuộc tính** | **Nội dung chi tiết** |
|---|---|
| **Bản chất** | Định hình kiến trúc theo cơ cấu tổ chức (**Inverse Conway Maneuver**). |
| **Cách thực hiện** | Mỗi service ↔ một team nhỏ ("Two-Pizza Team", 5–9 người). |
| **Đặc điểm** | Team tự chủ hoàn toàn: code, test, deploy, vận hành. |

```mermaid
flowchart LR
    TA["👥 Team A"] --> SA["Order Service"]
    TB["👥 Team B"] --> SB["Payment Service"]
    TC["👥 Team C"] --> SC["Search Service"]
```

## 6. Phân chia theo Loại dữ liệu (Data-Driven / Polyglot Persistence)

| **Thuộc tính** | **Nội dung chi tiết** |
|---|---|
| **Bản chất** | Gắn với nguyên tắc **Database-per-Service**. |
| **Cách thực hiện** | Tách theo công nghệ lưu trữ phù hợp (**Polyglot Persistence**). |
| **Ví dụ thực tế** | Search → Elasticsearch, quan hệ → PostgreSQL, cache → Redis. |

```mermaid
flowchart LR
    S1["Search Service"] --> E[("Elasticsearch")]
    S2["Order Service"] --> PG[("PostgreSQL")]
    S3["Session Service"] --> R[("Redis")]
```

---

## 🔗 Liên kết kiến thức
- Bounded context, Inverse Conway Maneuver trong case study thực tế → [[w2/02-modular-monolith-architecture|Modular Architecture & Teams]]
- Thành phần & anti-pattern của microservices → [[w2/03-microservice-architecture/02-microservice-architecture|Microservice Architecture]]
- One database per microservice → [[w2/06-backend-architecture-style#4. Các Thách thức lớn trong Microservices & Giải pháp khắc phục|Backend Styles §4]]
- Background jobs qua queue → [[w2/07-eda-event-driven-architecture|EDA]]
