---
tags: [architecture-style, microservices, w2]
aliases: [Microservices Architecture Style, Microservices]
---
# 🔷 Microservice Architecture Style

> [!abstract] TL;DR
> Tập hợp các service **nhỏ, tự trị, deploy độc lập**, mỗi service làm **một nghiệp vụ** trong **một bounded context**, có **DB riêng**, giao tiếp qua API hoặc message. Được: agility, scale, fault isolation. Mất: đơn giản, nhất quán dữ liệu, dễ test.

**Điều hướng:** [[w2/00-index|🏠 W2 Index]] · [[w2/03-microservice-architecture/01-overview|🧭 Microservices Overview]] · Next → [[w2/03-microservice-architecture/03-service-splitting-methods|Service Splitting]]

---

## 1. Tổng quan về Microservices & Các thành phần cốt lõi

Microservices là phong cách kiến trúc chia ứng dụng thành tập hợp các dịch vụ nhỏ, tự trị, có thể triển khai độc lập, mỗi dịch vụ thực hiện một chức năng nghiệp vụ riêng trong một _bounded context_.

```mermaid
flowchart LR
    C["📱 Clients"] --> GW["🚪 API Gateway<br/>(Envoy, Nginx)"]
    subgraph ORCH["☸️ Management / Orchestration (Kubernetes, Azure Container Apps)"]
        S1["Service A"]
        S2["Service B"]
        S3["Service C"]
    end
    GW --> S1 & S2
    S1 -- "async event" --> MOM[["📨 MOM<br/>(Kafka, Service Bus)"]]
    MOM --> S3
    S1 --> DB1[(SQL)]
    S2 --> DB2[(NoSQL)]
    S3 --> DB3[(SQL)]
    OBS["📈 Observability<br/>(OpenTelemetry)"] -.-> ORCH

    style GW fill:#d6eaf8,stroke:#2980b9,color:#1a1a1a
    style MOM fill:#fdebd0,stroke:#e67e22,color:#1a1a1a
    style OBS fill:#f4ecf7,stroke:#8e44ad,color:#1a1a1a
```

| **Thành phần chính** | **Vai trò & Chức năng** | **Công nghệ phổ biến** |
|---|---|---|
| **API Gateway** | Điểm truy cập duy nhất cho client: định tuyến, xác thực, logging, cân bằng tải (tránh expose trực tiếp service). | Envoy, Nginx |
| **Management / Orchestration** | Lên lịch, triển khai service giữa các node, phát hiện lỗi, tự phục hồi, **autoscaling**. | Kubernetes, Azure Container Apps |
| **Message-Oriented Middleware (MOM)** | Giao tiếp bất đồng bộ, thúc đẩy **loose coupling**, nền tảng cho **event-driven**. | Apache Kafka, Azure Service Bus |
| **Observability** | Logging tập trung, distributed tracing, metrics. | OpenTelemetry |
| **Domain Databases** | Dữ liệu phi tập trung (**polyglot persistence**), mỗi service tự quản lý DB riêng. | SQL, NoSQL |

---

## 2. Đánh giá Ưu điểm và Thách thức

| **Tiêu chí** | **Nội dung chi tiết** |
|---|---|
| **Ưu điểm** | • **Agility:** Deploy độc lập từng service, sửa lỗi / phát hành nhanh mà không build lại toàn bộ.<br>• **Team nhỏ, tập trung:** Mỗi service vừa đủ cho một team chịu trách nhiệm A→Z.<br>• **Fault Isolation:** Một service chết không kéo sập cả hệ thống (nếu upstream xử lý tốt, vd. **Circuit Breaker**).<br>• **Polyglot:** Mỗi service chọn công nghệ phù hợp.<br>• **Scalability & Data Isolation:** Scale độc lập, đổi schema chỉ ảnh hưởng một service. |
| **Thách thức** | • **Độ phức tạp cao:** service discovery, consistency, distributed transaction.<br>• **Network Latency:** gọi qua lại nhiều service làm tăng độ trễ.<br>• **Data Integrity:** Khó có ACID toàn cục → chấp nhận **Eventual Consistency / BASE**.<br>• **Testing & Management:** Test phụ thuộc, quản lý version, trace log xuyên service. |

```chart
type: bar
labels: [Agility, Team autonomy, Fault isolation, Polyglot, Scalability, Đơn giản, Latency thấp, Data integrity, Dễ test]
series:
  - title: "Mức độ (1-5)"
    data: [5, 5, 4, 5, 5, 1, 2, 2, 2]
width: 80%
beginAtZero: true
```

> [!example] Fault isolation với Circuit Breaker
> ```mermaid
> stateDiagram-v2
>     [*] --> Closed
>     Closed --> Open : lỗi vượt ngưỡng
>     Open --> HalfOpen : hết timeout
>     HalfOpen --> Closed : request thử thành công
>     HalfOpen --> Open : request thử thất bại
> ```

---

## 3. Các Best Practices khi thiết kế Microservices

| **Hạng mục** | **Khuyến nghị kỹ thuật** |
|---|---|
| **Domain & Boundaries** | • Mô hình hóa service quanh nghiệp vụ bằng **Domain-Driven Design (DDD)**.<br>• Tránh chia service quá nhỏ (_overly granular_). |
| **Data & Communication** | • Dữ liệu cô lập tuyệt đối theo service sở hữu; **không chia sẻ DB schema**.<br>• Dùng messaging framework (MassTransit, NServiceBus) thay vì tự viết. |
| **Security & Gateway** | • Đặt bảo mật/SSL tại API Gateway hoặc dùng Service Mesh (Dapr) cho **mTLS**.<br>• **Không đưa domain logic vào Gateway** (tránh nút thắt phụ thuộc). |
| **Operations** | • CI/CD tự động cho từng service.<br>• **Chaos Engineering** để kiểm tra khả năng chống chịu lỗi. |

```mermaid
%%{init: {"theme": "base", "themeVariables": {"git0": "#2C3E50", "gitBranchLabel0": "#ffffff", "cScale0": "#1F618D", "cScaleLabel0": "#ffffff", "cScale1": "#1E8449", "cScaleLabel1": "#ffffff", "cScale2": "#935116", "cScaleLabel2": "#ffffff", "cScale3": "#922B21", "cScaleLabel3": "#ffffff", "cScale4": "#6C3483", "cScaleLabel4": "#ffffff", "cScale5": "#117A65", "cScaleLabel5": "#ffffff", "cScale6": "#A04000", "cScaleLabel6": "#ffffff", "cScale7": "#1A5276", "cScaleLabel7": "#ffffff", "cScale8": "#7D6608", "cScaleLabel8": "#ffffff", "cScale9": "#4A235A", "cScaleLabel9": "#ffffff", "cScale10": "#0E6655", "cScaleLabel10": "#ffffff", "cScale11": "#2C3E50", "cScaleLabel11": "#ffffff"}}}%%
mindmap
  root((Best Practices))
    Domain
      DDD
      Bounded Context
      Không quá nhỏ
    Data
      DB per service
      Messaging framework
    Security
      Gateway / SSL
      Service Mesh mTLS
      Gateway không chứa domain logic
    Operations
      CI/CD độc lập
      Chaos Engineering
```

---

## 4. Các Antipatterns phổ biến

| **Antipattern** | **Hậu quả** |
|---|---|
| **Chia service không hiểu rõ nghiệp vụ** | Ranh giới service lệch lạc, phức tạp không cần thiết. |
| **Chia sẻ thư viện/dependency chung** | **Tight coupling**, mất tính tự trị. |
| **Dùng database entities làm event** | Lộ chi tiết nội bộ, phụ thuộc ngầm khó gỡ. |
| **Expose trực tiếp microservices cho client** | Rủi ro bảo mật, khó mở rộng, lộ cấu trúc nội bộ. |
| **Nhúng bảo mật/cấu hình cứng trong code** | Khó cấu hình giữa các môi trường (Dev, Staging, Prod). |

```mermaid
flowchart LR
    subgraph BAD["❌ Anti-pattern"]
        C1["Client"] --> A1["Service A"] & B1["Service B"]
        A1 --> SDB[("Shared DB")]
        B1 --> SDB
    end
    subgraph GOOD["✅ Đúng"]
        C2["Client"] --> GW["API Gateway"]
        GW --> A2["Service A"] & B2["Service B"]
        A2 --> DA[(DB A)]
        B2 --> DB[(DB B)]
    end
    style BAD fill:#fdedec,stroke:#e74c3c,color:#1a1a1a
    style GOOD fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
```

---

## 🔗 Liên kết kiến thức
- Cách chia service → [[w2/03-microservice-architecture/03-service-splitting-methods|Service Splitting Methods]]
- Lộ trình Monolith → Modular → Microservices, API Gateway, Service Discovery → [[w2/06-backend-architecture-style|Backend Styles]]
- MOM & giao tiếp bất đồng bộ → [[w2/07-eda-event-driven-architecture|EDA]]
- Danh sách anti-pattern đầy đủ → [[terms/01-anti-patterns|Anti-patterns]]
- Process View & Physical View của microservices → [[w2/05-4plus1-view-model|4+1 View Model]]
- Pattern: API Gateway ≈ [[w5/02-structural-patterns/05-facade|Facade]] / [[w5/02-structural-patterns/07-proxy|Proxy]]
