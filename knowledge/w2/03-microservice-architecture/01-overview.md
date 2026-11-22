---
tags: [architecture-style, microservices, w2, moc]
aliases: [Microservices Overview, Microservice Index]
---
# 🧭 Microservice Architecture — Overview

> [!abstract] TL;DR
> Microservices = chia hệ thống thành **nhiều service nhỏ, tự trị, deploy độc lập**, mỗi service sở hữu **một bounded context** và **database riêng**. Đổi lại sự linh hoạt là độ phức tạp của **hệ thống phân tán**.

**Điều hướng:** [[w2/00-index|🏠 W2 Index]] · ← Prev [[w2/02-modular-monolith-architecture|Modular Monolith]] · Next → [[w2/04-misconceptions-in-c4-modeling|Misconceptions in C4]]

## 📂 Nội dung trong thư mục

| # | Note | Trả lời câu hỏi |
|---|---|---|
| 1 | [[w2/03-microservice-architecture/02-microservice-architecture\|Microservice Architecture]] | Microservices gồm những thành phần gì? Ưu/nhược? Best practice & anti-pattern? |
| 2 | [[w2/03-microservice-architecture/03-service-splitting-methods\|Service Splitting Methods]] | Chia service theo tiêu chí nào? |

---

## 1. Vị trí của Microservices trên con đường tiến hóa

```mermaid
flowchart LR
    A["🏢 N-tier<br/>Monolith"] -->|"chia theo<br/>module nghiệp vụ"| B["🧩 Modular<br/>Monolith"]
    B -->|"tách mỗi module<br/>thành 1 deployable"| C["🔷 Microservices"]
    C -->|"giao tiếp bất đồng bộ"| D["📣 Event-Driven<br/>Microservices"]
    style A fill:#fdedec,stroke:#e74c3c,color:#1a1a1a
    style B fill:#fef9e7,stroke:#f1c40f,color:#1a1a1a
    style C fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
    style D fill:#eaf2f8,stroke:#3498db,color:#1a1a1a
```

| Tiêu chí | Monolith (N-tier) | Modular Monolith | Microservices |
|---|---|---|---|
| **Số deployable** | 1 | 1 | N (mỗi service 1) |
| **Ranh giới** | Layer kỹ thuật | Module nghiệp vụ (interface + DTO) | Service + network API |
| **Database** | 1 DB chung | 1 DB (có thể chia schema) | **Database per service** |
| **Giao tiếp nội bộ** | Gọi hàm | Gọi qua interface / in-process event | HTTP/gRPC, message broker |
| **Scale** | Cả khối | Cả khối | Từng service |
| **Độ phức tạp vận hành** | Thấp | Thấp–Trung bình | **Cao** |

```chart
type: radar
labels: [Deploy độc lập, Scale độc lập, Fault isolation, Đơn giản vận hành, Nhất quán dữ liệu]
series:
  - title: Monolith
    data: [1, 1, 1, 5, 5]
  - title: Modular Monolith
    data: [2, 1, 2, 4, 4]
  - title: Microservices
    data: [5, 5, 4, 1, 2]
width: 60%
beginAtZero: true
```

---

## 2. Bức tranh tổng thể một hệ thống Microservices

```mermaid
flowchart LR
    Client["📱 Web / Mobile"] --> GW["🚪 API Gateway"]
    GW --> SD{{"🔎 Service Discovery"}}
    GW --> OS["Order Service"]
    GW --> PS["Product Service"]
    GW --> CS["Customer Service"]
    OS --> ODB[(Order DB)]
    PS --> PDB[(Product DB)]
    CS --> CDB[(Customer DB)]
    OS -- "OrderCreated" --> MB[["📨 Message Broker"]]
    MB --> PS
    OBS["📈 Observability<br/>logs · traces · metrics"] -.-> OS & PS & CS
    ORC["☸️ Orchestrator (K8s)"] -.-> OS & PS & CS
```

---

## 🔗 Liên kết kiến thức
- Các thách thức (nhiều endpoint, IP động, DB nghẽn) & giải pháp API Gateway / Service Discovery / DB per service → [[w2/06-backend-architecture-style#4. Các Thách thức lớn trong Microservices & Giải pháp khắc phục|Backend Styles §4]]
- Giao tiếp bất đồng bộ giữa service → [[w2/07-eda-event-driven-architecture|Event-Driven Architecture]]
- Anti-patterns microservices → [[terms/01-anti-patterns|Anti-patterns]]
- Design pattern liên quan: API Gateway ≈ [[w5/02-structural-patterns/05-facade|Facade]] + [[w5/02-structural-patterns/07-proxy|Proxy]]; Message broker ≈ [[w5/03-behavioral-patterns/06-observer|Observer]] / [[w5/03-behavioral-patterns/04-mediator|Mediator]]
