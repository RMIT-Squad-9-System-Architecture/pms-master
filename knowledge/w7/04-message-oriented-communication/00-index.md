---
tags: [moc, w7, mom]
aliases: [Message-Oriented Communication Index]
---
# 📂 Message-Oriented Communication — Mục lục

> [!abstract] Folder này có gì?
> Cách giao tiếp khi **không thể đảm bảo hai bên cùng online**: **MOM / Message Queue** (giữ hộ message), **Broker** (đổi format + định tuyến), **Pub/Sub** (giao theo nội dung), **Actor model** (mọi thứ là actor có mailbox).

**Điều hướng:** ⬆ [[w7/00-index|🗂️ Week 7]]

## 📚 Danh sách

| #   | Note                                                                                          | Nội dung                                                          | Slide   |
| --- | --------------------------------------------------------------------------------------------- | ----------------------------------------------------------------- | ------- |
| 01  | [[w7/04-message-oriented-communication/01-mom-and-message-queuing\|📬 MOM & Message Queuing]] | Persistent async, kiến trúc queue, 4 tổ hợp, queue addressing     | p.15–19 |
| 02  | [[w7/04-message-oriented-communication/02-message-brokers-and-pub-sub\|🏤 Brokers & Pub/Sub]] | Broker đổi format, IBM WebSphere MQ, routing, pub/sub chứng khoán | p.20–25 |
| 03  | [[w7/04-message-oriented-communication/03-actor-model\|🎭 Actor Model]]                       | Everything is an actor, mailbox, async                            | p.26    |

## 🧭 Bản đồ — từ queue đơn giản tới Kafka

```mermaid
flowchart LR
    Q["📬 Message Queue<br/>giữ hộ message<br/>1 → 1"] --> BR["🏤 Broker<br/>+ đổi format<br/>+ định tuyến"]
    BR --> PS["📣 Pub/Sub<br/>giao theo NỘI DUNG<br/>1 → nhiều"]
    PS --> K["🧾 Kafka<br/>log bền vững, replay,<br/>scale theo partition"]
    Q -.-> AC["🎭 Actor<br/>mỗi actor 1 mailbox"]
    style Q fill:#1F618D,stroke:#154360,color:#ffffff
    style BR fill:#935116,stroke:#6E2C00,color:#ffffff
    style PS fill:#6C3483,stroke:#4A235A,color:#ffffff
    style K fill:#1E8449,stroke:#145A32,color:#ffffff
```

## 🔗 Liên kết
- Áp dụng thực tế → [[w7/07-kafka/00-index|Kafka]] · [[w7/07-kafka/06-kafka-vs-rabbitmq-vs-sqs|Kafka vs RabbitMQ vs SQS]]
