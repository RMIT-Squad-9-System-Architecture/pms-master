---
tags: [moc, w9, redis, caching]
aliases: [Caching & Redis Index, Redis Index]
---
# 📂 Caching & Redis — Mục lục

> [!abstract] Folder này có gì?
> **Cache** là gì và vì sao cần (In-class p.27–29), rồi đi sâu vào **Redis** (*REmote DIctionary Server*): mô hình dữ liệu, lệnh, transaction, kiến trúc single-thread, lưu bền vững (RDB/AOF), nhân bản và CAP (Redis deck `mar07-redis.pdf`).

**Điều hướng:** ⬆ [[w9/00-index|🗂️ Week 9]] · ← [[w9/04-rest-architecture|REST]]

## 📚 Danh sách

| # | Note | Nội dung | Slide |
|---|---|---|---|
| 01 | [[w9/05-caching-and-redis/01-caching\|⚡ Caching]] | Cache là gì, cache-aside, ví dụ Stack Overflow 3 tầng cache | In-class p.27–28 · Redis p.33–34 |
| 02 | [[w9/05-caching-and-redis/02-redis-data-model-and-operations\|🗃️ Redis Data Model & Operations]] | 5 kiểu dữ liệu, giỏ hàng SQL vs Redis, lệnh + độ phức tạp, transaction, key namespace | Redis p.3–20, 35 |
| 03 | [[w9/05-caching-and-redis/03-redis-architecture\|🏗️ Redis Architecture]] | Single-thread, RDB/AOF, cấu trúc nội bộ, replication, CAP | Redis p.21–32, 36 |

## 🧭 Bản đồ

```mermaid
flowchart LR
    C["⚡ Caching<br/>vì sao cần?"] --> D["🗃️ Data model<br/>key → string/hash/list/set/zset"]
    D --> O["⌨️ Lệnh & Transaction<br/>MULTI · EXEC · WATCH"]
    O --> A["🏗️ Kiến trúc<br/>RAM · single-thread"]
    A --> P["💾 Persistence<br/>RDB · AOF"]
    A --> R["🌳 Replication<br/>+ CAP"]
    style C fill:#1F618D,stroke:#154360,color:#ffffff
    style A fill:#922B21,stroke:#641E16,color:#ffffff
    style R fill:#6C3483,stroke:#4A235A,color:#ffffff
```

## 📖 Từ điển nhanh

| Thuật ngữ | Một câu |
|---|---|
| **Cache hit / miss** | Tìm thấy / không tìm thấy dữ liệu trong cache |
| **TTL** | Thời gian sống của key, hết hạn thì tự xóa |
| **RDB** | Snapshot toàn bộ DB xuống đĩa định kỳ |
| **AOF** | Append-only file: ghi lại mọi lệnh write |
| **Master / Slave (replica)** | Node nhận ghi / node bản sao |
| **Eventually consistent** | Bản sao **sẽ** giống master, nhưng không ngay lập tức |

## 🔗 Liên kết
- Redis lưu session dùng chung để REST stateless → [[w9/04-rest-architecture|REST]]
- Chạy Redis bằng Docker → [[w11/03-docker/00-index|W11 – Docker]]
