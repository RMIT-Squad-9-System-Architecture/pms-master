---
tags: [w7, communication, actor-model]
aliases: [Actor Model]
---
# 🎭 Actor Model for Communication

> [!abstract] TL;DR
> Triết lý: **"mọi thứ đều là actor"**. Mỗi actor có **hộp thư (mailbox)** riêng, chỉ giao tiếp bằng cách **gửi message bất đồng bộ**, không chia sẻ bộ nhớ. Khi nhận message, actor có thể: phản hồi, gửi một số hữu hạn message cho actor khác, tạo actor mới, đổi trạng thái của chính nó.

**Điều hướng:** [[w7/00-index|🏠 W7]] · [[w7/04-message-oriented-communication/00-index|📂 Message-Oriented]] · ← [[w7/04-message-oriented-communication/02-message-brokers-and-pub-sub|Brokers & Pub/Sub]] · Next → [[w7/05-stream-oriented-communication|Stream]]

> 📄 Slide nguồn: PreClass trang 26.

---

## 1. Ý chính trong slide

| Ý | Giải thích dễ hiểu |
|---|---|
| *Everything is an actor* | Mỗi thực thể (user, đơn hàng, thiết bị…) là một actor độc lập |
| Phản hồi message & gửi **số hữu hạn** message cho actor khác | Actor chỉ "làm việc" khi có message tới |
| **Async communication**; cấu trúc điều khiển = **mẫu truyền message** | Không có lời gọi hàm trực tiếp; luồng chương trình = chuỗi message |
| Giống framework **Enterprise Application Integration (EAI)** | Các hệ thống tích hợp với nhau qua message |

## 2. Hình dung

```mermaid
flowchart LR
    subgraph A1["🎭 Actor: Order"]
        MB1[["📥 mailbox"]] --> ST1["state riêng"]
    end
    subgraph A2["🎭 Actor: Payment"]
        MB2[["📥 mailbox"]] --> ST2["state riêng"]
    end
    subgraph A3["🎭 Actor: Shipping"]
        MB3[["📥 mailbox"]] --> ST3["state riêng"]
    end
    ST1 -- "PayRequest" --> MB2
    ST2 -- "Paid" --> MB1
    ST1 -- "Ship" --> MB3
    style A1 fill:#eaf2f8,stroke:#3498db,color:#1a1a1a
    style A2 fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
    style A3 fill:#fdebd0,stroke:#e67e22,color:#1a1a1a
```

```mermaid
sequenceDiagram
    participant O as 🎭 Order
    participant P as 🎭 Payment
    participant S as 🎭 Shipping
    O->>P: PayRequest(orderId, 221.25)
    Note left of O: không đợi — xử lý message tiếp theo
    P->>O: Paid(orderId)
    O->>S: Ship(orderId)
```

## 3. So sánh với Object-oriented

| | Object (OO) | Actor |
|---|---|---|
| Giao tiếp | Gọi method **đồng bộ** | Gửi message **bất đồng bộ** |
| Bộ nhớ | Có thể chia sẻ | **Không chia sẻ**, chỉ state riêng |
| Concurrency | Phải tự lo lock | Mỗi actor xử lý **từng message một** → không cần lock |
| Phân tán | Khó | Tự nhiên (actor có thể ở máy khác) |

> [!example] Công nghệ thực tế
> Akka (JVM), Erlang/Elixir (OTP), Microsoft Orleans.

## 🔗 Liên kết kiến thức
- Actor ↔ đối tượng trong OO style → [[w3/01-architectural-styles/01-overview#2.2. Object-Oriented (Hướng đối tượng)|W3 – Object-oriented]]
- Mỗi message là một "lệnh" được đóng gói → [[w5/03-behavioral-patterns/02-command|Command]]
