---
tags: [w7, communication, transient]
aliases: [Transient asynchronous, Receipt-based transient synchronous]
---
# 📢 Transient Async (c) & Receipt-based Transient Sync (d)

> [!abstract] TL;DR
> **Transient** = không có "hộp thư" giữ hộ → **B bắt buộc phải đang chạy** lúc A gửi, nếu không tin **mất**.
> (c) A bắn đi rồi **chạy tiếp ngay**. (d) A đợi tới khi B **xác nhận đã nhận (ACK)** — nhưng chưa cần B xử lý.

**Điều hướng:** [[w7/00-index|🏠 W7]] · [[w7/02-types-of-communications/00-index|📂 Types of Communication]] · ← [[w7/02-types-of-communications/04-persistent-communications|Persistent]] · Next → [[w7/02-types-of-communications/06-transient-synchronous-communications|Transient Sync]]

> 📄 Slide nguồn: *Synchronicity in Communication (2)* — PreClass trang 6.

---

## (c) Transient Asynchronous — "hét qua cửa sổ"

| Thuộc tính | Giá trị |
|---|---|
| A có đợi? | ❌ Không — gửi xong chạy tiếp |
| B phải online? | ✅ **Bắt buộc** ("Message can be sent only if B is running") |
| Nếu B tắt? | 💥 Message **mất** |
| Ví dụ | UDP datagram, gửi log/metrics kiểu "fire-and-forget", phát loa |

```mermaid
sequenceDiagram
    participant A
    participant B
    Note over B: ✅ B đang chạy
    A->>B: message
    Note left of A: A chạy tiếp NGAY
    Note over B: B receives message
```

```mermaid
sequenceDiagram
    participant A
    participant B
    Note over B: 💤 B đang tắt
    A->>B: message
    Note over A,B: ❌ Không có ai giữ hộ → message MẤT
```

---

## (d) Receipt-based Transient Synchronous — "gửi và đợi 'đã nhận'"

| Thuộc tính | Giá trị |
|---|---|
| A có đợi? | ✅ Đợi tới khi nhận **ACK** (B đã nhận được request) |
| B phải online? | ✅ Bắt buộc |
| B đã xử lý chưa? | ❌ Chưa — B "running, but doing something else", xử lý **sau** |
| Ví dụ | TCP: gửi segment và chờ ACK; gửi tin nhắn hiện "Đã nhận" |

```mermaid
sequenceDiagram
    participant A
    participant B
    Note over B: B đang làm việc khác
    A->>B: request
    activate A
    Note left of A: A ĐỢI…
    B-->>A: ACK (đã nhận)
    deactivate A
    Note left of A: A chạy tiếp
    B->>B: Process request (sau)
```

---

## 🆚 (c) vs (d) vs (e) vs (f) — "đợi tới đâu?"

```mermaid
flowchart LR
    C["(c) Không đợi"] --> D["(d) Đợi tới khi<br/>B NHẬN (ACK)"] --> E["(e) Đợi tới khi<br/>B CHẤP NHẬN xử lý"] --> F["(f) Đợi tới khi<br/>B XỬ LÝ XONG"]
    style C fill:#d6eaf8,stroke:#2980b9,color:#1a1a1a
    style D fill:#85C1E9,stroke:#2471A3,color:#1a1a1a
    style E fill:#2E86C1,stroke:#1B4F72,color:#1a1a1a
    style F fill:#1B4F72,stroke:#154360,color:#ffffff
```
> Màu càng đậm = A bị block càng lâu.

> [!warning] Dễ nhầm (d) và (e)
> - (d) **Receipt-based**: ACK ngay khi request **tới** B.
> - (e) **Delivery-based**: "Accepted" khi B **bắt đầu nhận xử lý** request (B rời việc khác để tiếp nhận).
> Cả hai đều **chưa** chờ kết quả — đó là việc của (f).

## 🔗 Liên kết kiến thức
- Bảng so sánh đủ 6 kiểu → [[w7/02-types-of-communications/07-comparison-6-types|So sánh 6 kiểu]]
- TCP/UDP nằm ở tầng 4 OSI → [[w7/02-types-of-communications/01-osi-models|OSI]]
