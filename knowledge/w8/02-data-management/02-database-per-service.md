---
tags: [w8, database, microservice-patterns]
aliases: [Database per Service, DB-per-service]
---
# 🧱 Database-per-service Pattern

> [!abstract] TL;DR
> **One Database, One Microservice**: mỗi service sở hữu DB riêng, và **chỉ service đó** được đọc/ghi DB của nó. Service khác muốn dữ liệu thì phải **hỏi qua API hoặc event**. Lợi ích: scale riêng từng service, chia domain (partitioning), có bản sao dư thừa (redundancy). Mối lo lớn nhất: **thao tác cần nhiều service thì làm sao giữ nhất quán?** Câu trả lời là [[w8/03-saga/00-index|SAGA]].

**Điều hướng:** [[w8/02-data-management/00-index|📂 Data Management]] · ← [[w8/02-data-management/01-shared-database|Shared Database]] · Next → [[w8/03-saga/00-index|📂 SAGA]]

> 📄 Slide nguồn: In-class p.5–7.

---

## 1. Hình dạng (slide 5)

```mermaid
flowchart TB
    subgraph S1["Order bounded context"]
        O["🛒 Order Service"] --> ODB[("Order DB<br/>MySQL")]
    end
    subgraph S2["Product bounded context"]
        P["📦 Product Service"] --> PDB[("Product DB<br/>MongoDB")]
    end
    subgraph S3["Payment bounded context"]
        PAY["💳 Payment Service"] --> PAYDB[("Payment DB<br/>PostgreSQL")]
    end
    O -- "API / event" --> P
    O -- "API / event" --> PAY
    O -. "❌ CẤM truy cập thẳng" .-> PDB
    style S1 fill:#d6eaf8,stroke:#2e86c1,color:#1a1a1a
    style S2 fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
    style S3 fill:#fdebd0,stroke:#e67e22,color:#1a1a1a
```

> [!important] Quy tắc vàng
> *Only a microservice is allowed to access its database(s).* DB là **chi tiết nội bộ** (private) của service, giống field `private` trong class: muốn đọc thì gọi method public (API), không được thò tay vào.

Hệ quả hay: mỗi service được chọn **loại DB hợp với nó** (*polyglot persistence*, ngoài slide). Ví dụ Order dùng SQL vì cần transaction, Product dùng MongoDB vì schema linh hoạt, Cart dùng Redis vì cần nhanh.

## 2. Lợi ích (slide 6)

| Lợi ích | Giải thích | Ví dụ |
|---|---|---|
| ✅ **Promote Scaling individual services** | DB của service nào nóng thì scale DB đó | Black Friday: chỉ nâng cấp Order DB, Product DB giữ nguyên |
| ✅ **Promote Partitioning Service Domain** | Dữ liệu chia theo domain, mỗi team làm chủ một phần | Team Payment tự đổi schema mà không ảnh hưởng ai |
| ✅ **Support Load Balancing** | Nhiều instance service + nhiều bản DB chia tải | 3 instance Order Service đọc từ 3 read-replica |
| ✅ **Promote Redundancy** | Mỗi service giữ **Shards/Clones** của DB | Order DB có bản clone ở region khác, region chính chết vẫn chạy |

```mermaid
flowchart LR
    LB["⚖️ Load Balancer"] --> O1["Order #1"] & O2["Order #2"] & O3["Order #3"]
    O1 --> SH1[("Shard A<br/>user 1–1M")]
    O2 --> SH2[("Shard B<br/>user 1M–2M")]
    O3 --> CL[("Clone<br/>(read replica)")]
    style LB fill:#1F618D,stroke:#154360,color:#ffffff
    style SH1 fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
    style SH2 fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
    style CL fill:#d6eaf8,stroke:#2e86c1,color:#1a1a1a
```

> [!note] Shard vs Clone
> - **Shard** = chia **dữ liệu khác nhau** ra nhiều máy (partitioning), để mỗi máy gánh một phần.
> - **Clone/Replica** = **bản sao giống hệt**, để chịu lỗi và chia tải đọc.
> Kafka cũng làm y hệt: partition = shard, replica = clone → [[w7/07-kafka/04-kafka-scaling|W7 – Kafka Scaling]].

## 3. Mối lo (slide 7): giao dịch đụng nhiều service

> ***How to handle operations that involve multiple microservices?***

Với Shared DB, đặt hàng chỉ là:
```sql
BEGIN;
  INSERT INTO orders ...;
  UPDATE inventory SET qty = qty - 1 ...;
  UPDATE wallet SET balance = balance - 100 ...;
COMMIT;   -- lỗi ở đâu cũng ROLLBACK hết
```

Với Database-per-service, 3 câu lệnh nằm ở **3 DB khác nhau, 3 process khác nhau**. Không còn một `BEGIN … COMMIT` chung nào bao được cả ba.

```mermaid
flowchart LR
    REQ["POST /order"] --> O["Order DB<br/>INSERT ✅"]
    O --> I["Inventory DB<br/>UPDATE ✅"]
    I --> W["Payment DB<br/>UPDATE ❌"]
    W -. "Ai rollback 2 bước trước?" .-> Q{{"❓"}}
    style W fill:#922B21,stroke:#641E16,color:#ffffff
    style Q fill:#fdebd0,stroke:#e67e22,color:#1a1a1a
```

> [!question] Sao không dùng distributed transaction (2PC)?
> Two-Phase Commit (ngoài slide) khóa tài nguyên ở **tất cả** DB cho tới khi mọi bên đồng ý. Cách này chậm, một bên treo là tất cả treo, và nhiều DB NoSQL/broker không hỗ trợ. Nó đi ngược mục tiêu "Design for Failure". Vì vậy microservices dùng **SAGA** → [[w8/03-saga/01-saga-overview|SAGA Overview]].

## 4. So sánh nhanh

| Tiêu chí | Shared Database | Database-per-service |
|---|---|---|
| Độ phức tạp | Thấp | Cao |
| Nhất quán dữ liệu | Mạnh (ACID) | Cuối cùng (eventual) qua SAGA |
| Scale riêng | ❌ | ✅ |
| Lỗi lan truyền | DB chết là tất cả chết | Chỉ service đó bị ảnh hưởng |
| Tự chủ team | ❌ phải phối hợp schema | ✅ |
| JOIN dữ liệu nhiều domain | Dễ (`JOIN`) | Khó (gọi API / giữ bản sao qua event) |

```chart
type: radar
labels: [Đơn giản, Nhất quán dữ liệu, Scale riêng, Chịu lỗi, Tự chủ team]
series:
  - title: Shared Database
    data: [5, 5, 1, 1, 1]
  - title: Database-per-service
    data: [2, 2, 5, 4, 5]
width: 60%
beginAtZero: true
```
> Thang 1–5, đánh giá định tính (ngoài slide).

## 🔗 Liên kết kiến thức
- Bài toán giao dịch xuyên service → [[w8/03-saga/00-index|SAGA]]
- Redis làm DB cho Cart Service → [[w9/05-caching-and-redis/00-index|W9 – Redis]]
- Microservices tổng quan → [[w2/03-microservice-architecture/02-microservice-architecture|W2 – Microservices]]
