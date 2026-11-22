---
tags: [moc, w2, microservices]
aliases: [Microservices Index]
---
# 🔷 Microservice Architecture — Mục lục

> [!abstract] Folder này có gì?
> Phong cách **Microservices**: vị trí trên lộ trình tiến hóa, thành phần cốt lõi, ưu/nhược, best practices, anti-patterns và **6 cách chia service**.

**Điều hướng:** ⬆ [[w2/00-index|🗂️ Week 2]]

## 📚 Danh sách

| # | Note | Nội dung |
|---|---|---|
| 01 | [[w2/03-microservice-architecture/01-overview\|Overview]] | So sánh Monolith / Modular Monolith / Microservices, bức tranh tổng thể |
| 02 | [[w2/03-microservice-architecture/02-microservice-architecture\|Microservice Architecture]] | Thành phần, ưu/nhược, best practices, anti-patterns |
| 03 | [[w2/03-microservice-architecture/03-service-splitting-methods\|Service Splitting Methods]] | 6 tiêu chí chia service |

## 🧭 Bản đồ

```mermaid
flowchart LR
    O["01 · Overview<br/>Monolith vs Microservices"] --> A["02 · Architecture<br/>thành phần & best practices"] --> S["03 · Splitting<br/>chia service thế nào"]
    S -.-> W6["W6: API Gateway & Service Discovery"]
    style A fill:#1F618D,stroke:#154360,color:#ffffff
    style W6 fill:#fdebd0,stroke:#e67e22,color:#1a1a1a
```

## 🔗 Liên kết
- Học tiếp phần giao tiếp giữa service → [[w6/00-index|W6 – Microservice Communication]]
