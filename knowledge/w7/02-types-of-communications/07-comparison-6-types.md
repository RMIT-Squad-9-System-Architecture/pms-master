---
tags: [w7, communication, cheat-sheet]
aliases: [6 types of communication, So sánh 6 kiểu giao tiếp]
---
# 🧮 So sánh 6 kiểu giao tiếp (a) → (f)

> [!abstract] TL;DR
> 6 hình timeline trong slide chỉ khác nhau ở **2 chi tiết**: có **kho lưu** không (B tắt có sao không?) và A **đợi tới mốc nào**. Học bảng này là đủ để làm câu hỏi trắc nghiệm.

**Điều hướng:** [[w7/00-index|🏠 W7]] · [[w7/02-types-of-communications/00-index|📂 Types of Communication]] · ← [[w7/02-types-of-communications/06-transient-synchronous-communications|Transient Sync]] · Next → [[w7/03-rpc|RPC]]

---

## 1. Bảng tổng hợp

| Hình | Tên | Lưu trữ? | B tắt được không? | A đợi tới khi… | Ví dụ |
|---|---|---|---|---|---|
| **(a)** | Persistent **asynchronous** | ✅ | ✅ Được | ❌ Không đợi | Email, Kafka/RabbitMQ/SQS |
| **(b)** | Persistent **synchronous** | ✅ | ✅ Được | Hệ thống **lưu xong** (Accepted) | Kafka `acks=all` chờ ack |
| **(c)** | Transient **asynchronous** | ❌ | ❌ Mất tin | ❌ Không đợi | UDP |
| **(d)** | **Receipt**-based transient sync | ❌ | ❌ | B **nhận được** (ACK) | TCP ACK |
| **(e)** | **Delivery**-based transient sync | ❌ | ❌ | B **chấp nhận** xử lý | Tổng đài "đã ghi nhận" |
| **(f)** | **Response**-based transient sync | ❌ | ❌ | B **trả kết quả** | **RPC, REST** |

## 2. Cây quyết định — gặp câu hỏi nào cũng giải được

```mermaid
flowchart TB
    S{"Message có được LƯU<br/>khi B không chạy?"}
    S -- Có --> P{"A có đợi<br/>xác nhận lưu?"}
    P -- Không --> a["(a) Persistent Async"]
    P -- Có --> b["(b) Persistent Sync"]
    S -- Không --> T{"A đợi tới đâu?"}
    T -- "Không đợi" --> c["(c) Transient Async"]
    T -- "B nhận được" --> d["(d) Receipt-based"]
    T -- "B chấp nhận" --> e["(e) Delivery-based"]
    T -- "B xử lý xong" --> f["(f) Response-based = RPC"]
    style a fill:#1E8449,stroke:#145A32,color:#ffffff
    style b fill:#1E8449,stroke:#145A32,color:#ffffff
    style c fill:#922B21,stroke:#641E16,color:#ffffff
    style d fill:#922B21,stroke:#641E16,color:#ffffff
    style e fill:#922B21,stroke:#641E16,color:#ffffff
    style f fill:#922B21,stroke:#641E16,color:#ffffff
```

## 3. "Độ đồng bộ" tăng dần

```chart
type: bar
labels: ["(a) P-Async", "(c) T-Async", "(b) P-Sync", "(d) Receipt", "(e) Delivery", "(f) Response"]
series:
  - title: Mức độ A bị block (0 = không đợi, 4 = đợi kết quả)
    data: [0, 0, 1, 2, 3, 4]
width: 80%
beginAtZero: true
```
> Thang thứ bậc (ordinal) để nhớ thứ tự, không phải thời gian đo được.

## 4. Đánh đổi khi chọn

```chart
type: radar
labels: [Giảm coupling, Chịu lỗi khi B tắt, Biết kết quả ngay, Đơn giản để code, Độ trễ thấp cho A]
series:
  - title: "(a) Persistent Async"
    data: [5, 5, 1, 3, 5]
  - title: "(f) Response-based (RPC)"
    data: [1, 1, 5, 5, 2]
width: 60%
beginAtZero: true
```

> [!tip] Câu hỏi hay gặp
> - *"RPC và TCP/UDP là transient hay persistent?"* → **Transient** (cả hai bên phải active). RPC còn là **synchronous**.
> - *"Email thuộc loại nào?"* → **Persistent asynchronous**.
> - *"MOM hướng tới kiểu nào?"* → **Persistent asynchronous**.

## 🔗 Liên kết kiến thức
- (f) chi tiết → [[w7/03-rpc|RPC]] · (a) chi tiết → [[w7/04-message-oriented-communication/00-index|MOM]]
