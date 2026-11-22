---
tags: [w8, saga, transaction, acid]
aliases: [SAGA Concerns, Nhược điểm SAGA]
---
# ⚠️ SAGA Concerns — Mặt trái của SAGA

> [!abstract] TL;DR
> SAGA **tránh distributed transaction** để giữ nhất quán giữa các service, nhưng phải trả giá 3 thứ:
> 1. **Không có automatic rollback**: dev phải **tự viết compensating transaction**.
> 2. **Mất Isolation** (chữ **I** trong ACID): nhiều SAGA chạy song song có thể đọc phải **dữ liệu dở dang**.
> 3. **Phức tạp** khi viết transaction failsafe (lỗi trong lúc bù trừ thì sao?).

**Điều hướng:** [[w8/03-saga/00-index|📂 SAGA]] · ← [[w8/03-saga/01-saga-overview|SAGA Overview]] · Next → [[w8/03-saga/03-saga-countermeasures|Countermeasures]]

> 📄 Slide nguồn: In-class p.11–12.

---

## 0. Nhắc lại ACID (ngoài slide)

| Chữ | Nghĩa | Transaction 1 DB | SAGA |
|---|---|---|---|
| **A**tomicity | Tất cả hoặc không gì cả | ✅ DB tự `ROLLBACK` | ⚠️ "gần như", nhờ compensating **tự viết** |
| **C**onsistency | Dữ liệu luôn hợp lệ | ✅ | ⚠️ **Eventual** (cuối cùng mới nhất quán) |
| **I**solation | Các transaction song song không thấy dữ liệu dở dang của nhau | ✅ (lock) | ❌ **Không đảm bảo** |
| **D**urability | Commit rồi là không mất | ✅ | ✅ (từng local tx) |

---

## 1. Không có automatic rollback (slide 12)

> *There is **no automatic rollback**: developers shall implement **compensating transactions** for reverting transactions in other services.*

Mỗi bước "xuôi" đều cần dev viết thêm một bước "ngược":

| Bước xuôi (T) | Bước ngược (C) dev phải tự viết | Cái khó |
|---|---|---|
| Tạo order | Đổi `status = CANCELLED` | Dễ |
| Trừ kho 2 sản phẩm | Cộng lại đúng 2 sản phẩm | Lỡ có người vừa mua hết thì sao? Phải cộng đúng số đã trừ |
| Trừ tiền ví | Hoàn tiền | Phí giao dịch có hoàn không? |
| **Gửi email xác nhận** | ❓ Không thể "thu hồi" email | Chỉ gửi được email xin lỗi, hoặc **dời bước gửi email xuống cuối** SAGA |

> [!danger] Bẫy: bước không thể hoàn tác
> Một số hành động **không có compensation** (gửi email/SMS, gọi API bên thứ ba, in vé). Hãy đặt chúng ở **cuối** SAGA, sau khi mọi bước có thể thất bại đã thành công. Microservices.io gọi đây là *pivot transaction* (ngoài slide).

---

## 2. Mất Isolation (slide 12)

> *Isolation is not guaranteed: if concurrent multiple transactions are sent from one service to the others, then services may work with **anomaly data**.*

Vì mỗi local transaction **commit ngay**, kết quả trung gian **lộ ra** cho các SAGA khác trước khi cả SAGA kết thúc.

```mermaid
sequenceDiagram
    autonumber
    participant A as SAGA A (khách Zapy)
    participant R as Room Service<br/>(phòng 15)
    participant B as SAGA B (khách Zapin)
    A->>R: T1 đặt phòng 15 → commit
    Note over R: phòng 15 = ĐÃ ĐẶT
    B->>R: đọc phòng 15
    R-->>B: ĐÃ ĐẶT → báo hết phòng ❌
    A->>A: T2 thanh toán ❌ thất bại
    A->>R: C1 hủy đặt phòng 15
    Note over R: phòng 15 = TRỐNG
    Note over B: Zapin bị từ chối oan<br/>dù cuối cùng phòng vẫn trống
```

| Loại bất thường (ngoài slide) | Ví dụ |
|---|---|
| **Dirty read** | SAGA B đọc trạng thái mà SAGA A sắp bù trừ (ví dụ trên) |
| **Lost update** | SAGA A và B cùng ghi đè một bản ghi, một trong hai bị mất |
| **Non-repeatable read** | SAGA đọc 2 lần ra 2 giá trị khác nhau vì SAGA khác chen vào giữa |

> Cách xử lý xem [[w8/03-saga/03-saga-countermeasures#4. (d) Semantic lock (slide 16–17)|Countermeasure (d) Semantic lock]].

---

## 3. Phức tạp khi viết failsafe transaction (slide 12)

Các câu hỏi dev phải tự trả lời:

```mermaid
flowchart TB
    Q1{"Compensating transaction<br/>cũng lỗi?"} --> A1["Retry cho tới khi thành công<br/>→ C phải idempotent"]
    Q2{"Message bị gửi 2 lần?"} --> A2["Consumer phải idempotent<br/>(xử lý 2 lần = 1 lần)"]
    Q3{"Service chết giữa chừng?"} --> A3["Lưu trạng thái SAGA bền vững<br/>để chạy tiếp khi sống lại"]
    Q4{"Timeout không phản hồi?"} --> A4["Coi là lỗi → bù trừ<br/>hay chờ thêm?"]
    style Q1 fill:#fdedec,stroke:#e74c3c,color:#1a1a1a
    style Q2 fill:#fdedec,stroke:#e74c3c,color:#1a1a1a
    style Q3 fill:#fdedec,stroke:#e74c3c,color:#1a1a1a
    style Q4 fill:#fdedec,stroke:#e74c3c,color:#1a1a1a
```

> [!tip] Idempotent là gì? (ngoài slide)
> Một thao tác chạy **1 lần hay nhiều lần cho cùng kết quả**. Ví dụ "đặt `status = CANCELLED`" là idempotent; "cộng lại kho +2" thì **không**, vì chạy 2 lần là +4. Cách sửa: lưu `compensated = true` hoặc dùng `sagaId` để bỏ qua lần chạy trùng.

## 4. Tóm tắt

| Concern | Hậu quả | Hướng giải |
|---|---|---|
| No automatic rollback | Dev viết thêm code "ngược" cho mỗi bước | Thiết kế compensation ngay từ đầu, đặt bước không hoàn tác ở cuối |
| No Isolation | Dữ liệu bất thường giữa các SAGA song song | Semantic lock, trạng thái `PENDING` |
| Complexity | Nhiều trường hợp lỗi phải xử lý | Idempotency, retry, lưu state SAGA, dùng framework (Axon, Eventuate, Temporal, ngoài slide) |

## 🔗 Liên kết kiến thức
- Các chiến lược đối phó → [[w8/03-saga/03-saga-countermeasures|Countermeasures]]
- Kafka giao **at-least-once** (message có thể lặp) → [[w7/07-kafka/04-kafka-scaling|W7 – Kafka Scaling]]
