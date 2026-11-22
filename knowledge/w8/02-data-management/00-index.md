---
tags: [moc, w8, database]
aliases: [Data Management Index, Microservice Data Patterns]
---
# 📂 Data Management trong Microservices — Mục lục

> [!abstract] Folder này có gì?
> Câu hỏi đầu tiên khi tách microservices: **dữ liệu để ở đâu?** Có 2 lựa chọn ở hai đầu: **Shared Database** (mọi service dùng chung 1 DB) và **Database-per-service** (mỗi service sở hữu DB riêng). Chọn cái sau thì sinh ra bài toán giao dịch xuyên service, dẫn sang [[w8/03-saga/00-index|SAGA]].

**Điều hướng:** ⬆ [[w8/00-index|🗂️ Week 8]] · Next → [[w8/03-saga/00-index|📂 SAGA]]

## 📚 Danh sách

| # | Note | Nội dung | Slide |
|---|---|---|---|
| 01 | [[w8/02-data-management/01-shared-database\|🗄️ Shared Database]] | 1 DB cho nhiều service: ưu (đơn giản, nhất quán), nhược (SPOF, bottleneck, mất tự chủ) | p.3–4 |
| 02 | [[w8/02-data-management/02-database-per-service\|🧱 Database-per-service]] | 1 service = 1 DB: scale riêng, partition, redundancy; mối lo về giao dịch xuyên service | p.5–7 |

## 🧭 Bản đồ

```mermaid
flowchart LR
    Q{"Dữ liệu để ở đâu?"} --> A["🗄️ Shared Database"]
    Q --> B["🧱 Database-per-service"]
    A -- "khi tải tăng, team đông" --> B
    B -- "giao dịch nhiều service?" --> S["🔁 SAGA"]
    style A fill:#fdedec,stroke:#e74c3c,color:#1a1a1a
    style B fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
    style S fill:#935116,stroke:#6E2C00,color:#ffffff
```

## 🔗 Liên kết
- Shared DB trong danh sách anti-pattern → [[terms/01-anti-patterns|Anti-patterns]]
- Cách tách service theo domain → [[w2/03-microservice-architecture/03-service-splitting-methods|W2 – Service Splitting]]
