---
tags: [moc, w8, saga]
aliases: [SAGA Index, SAGA Pattern]
---
# 📂 SAGA Pattern — Mục lục

> [!abstract] Folder này có gì?
> Khi mỗi service có DB riêng, một nghiệp vụ như "đặt hàng" phải đi qua nhiều DB. **SAGA** chia nghiệp vụ thành **chuỗi local transaction**. Mỗi bước commit ở DB của nó rồi báo bước tiếp theo; bước nào lỗi thì chạy **compensating transaction** để hoàn tác các bước trước. Có 2 kiểu điều phối: **Choreography** và **Orchestration**.

**Điều hướng:** ⬆ [[w8/00-index|🗂️ Week 8]] · ← [[w8/02-data-management/00-index|📂 Data Management]] · Next → [[w8/04-circuit-breaker/00-index|📂 Circuit Breaker]]

## 📚 Danh sách

| # | Note | Nội dung | Slide |
|---|---|---|---|
| 01 | [[w8/03-saga/01-saga-overview\|🔁 SAGA Overview]] | SAGA là gì, compensating transaction, **Choreography vs Orchestration** | p.8–10 |
| 02 | [[w8/03-saga/02-saga-concerns\|⚠️ SAGA Concerns]] | Không auto rollback, mất **Isolation**, khó viết failsafe | p.11–12 |
| 03 | [[w8/03-saga/03-saga-countermeasures\|🛠️ Countermeasures]] | Client gọi sync, SAGA chạy async: (a) response event, (b) polling, (c) socket, (d) semantic lock | p.13–17 |

## 🧭 Bản đồ

```mermaid
flowchart LR
    A["01 · SAGA là gì?<br/>chuỗi local tx"] --> B["01 · Choreography<br/>vs Orchestration"]
    B --> C["02 · Concerns<br/>no rollback · no I"]
    C --> D["03 · Countermeasures<br/>a · b · c · d"]
    style A fill:#1F618D,stroke:#154360,color:#ffffff
    style C fill:#922B21,stroke:#641E16,color:#ffffff
    style D fill:#1E8449,stroke:#145A32,color:#ffffff
```

## 📖 Từ điển nhanh

| Thuật ngữ | Một câu |
|---|---|
| **Local transaction** | Transaction ACID bình thường **trong 1 DB** của 1 service |
| **Compensating transaction** | Thao tác **ngược** để hoàn tác một bước đã commit (trừ kho ↔ cộng lại kho) |
| **Choreography** | Không có chỉ huy, các service **nghe event của nhau** và tự phản ứng |
| **Orchestration** | Có một **Orchestrator** ra lệnh và chuyển message giữa các service |
| **Semantic lock** | Cờ ở tầng ứng dụng (vd `status: BOOKING`) báo "bản ghi đang trong một SAGA dở dang" |

## 🔗 Liên kết
- Nguồn gốc bài toán → [[w8/02-data-management/02-database-per-service|Database-per-service]]
- Event broker để chạy Choreography → [[w7/07-kafka/05-pub-sub-with-kafka|W7 – Pub/Sub with Kafka]]
- SAGA là chuyện east–west (service ↔ service), không phải gateway → [[w7/09-north-south-vs-east-west|W7 – North–South vs East–West]]
- Orchestrator ≈ [[w5/03-behavioral-patterns/04-mediator|Mediator]] · Choreography ≈ [[w5/03-behavioral-patterns/06-observer|Observer]] · Compensation ≈ [[w5/03-behavioral-patterns/02-command|Command (undo)]]
