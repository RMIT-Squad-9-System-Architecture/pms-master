---
tags: [moc, w7, kafka]
aliases: [Kafka Index, Microservice Communication with Kafka]
---
# 📂 Microservice Communication with Kafka — Mục lục

> [!abstract] Folder này có gì?
> Phần In-class: vì sao REST không đủ khi một sự kiện cần báo cho nhiều service, Kafka giải quyết thế nào (topic, partition, consumer group), kiến trúc Kafka, code Spring Boot, và so sánh **Kafka vs RabbitMQ vs SQS**.

**Điều hướng:** ⬆ [[w7/00-index|🗂️ Week 7]]

## 📚 Danh sách

| # | Note | Nội dung | Slide |
|---|---|---|---|
| 01 | [[w7/07-kafka/01-why-kafka\|🤔 Why Kafka]] | REST đơn giản → REST at scale → Kafka messaging | p.2–4 |
| 02 | [[w7/07-kafka/02-kafka-architecture\|🏗️ Kafka Architecture]] | Compute layer vs Storage layer, Producer/Consumer API, Connect, ksqlDB | p.9–13 |
| 03 | [[w7/07-kafka/03-events-topics-partitions\|🧾 Events, Topics, Partitions]] | Event record, topic append-only, partition, offset, key | p.14–16 |
| 04 | [[w7/07-kafka/04-kafka-scaling\|📈 Kafka Scaling]] | Scale producer/consumer, consumer group, replica, failover | p.5–8, 17 |
| 05 | [[w7/07-kafka/05-pub-sub-with-kafka\|📣 Pub/Sub with Kafka]] | Nhiều–nhiều, ví dụ YouTube, code Spring, request–reply | p.18–20 + Tutorial |
| 06 | [[w7/07-kafka/06-kafka-vs-rabbitmq-vs-sqs\|⚖️ Kafka vs RabbitMQ vs SQS]] | So sánh, cây quyết định chọn công nghệ | ngoài slide |

## 🧭 Bản đồ

```mermaid
flowchart LR
    W["01 · Vấn đề:<br/>REST at scale"] --> A["02 · Kiến trúc<br/>compute / storage"]
    A --> E["03 · Bên trong:<br/>event · topic · partition"]
    E --> S["04 · Scale &<br/>consumer group"]
    S --> P["05 · Pub/Sub<br/>+ code"]
    P --> C["06 · So sánh<br/>RabbitMQ / SQS"]
    style W fill:#922B21,stroke:#641E16,color:#ffffff
    style E fill:#1F618D,stroke:#154360,color:#ffffff
    style S fill:#1E8449,stroke:#145A32,color:#ffffff
    style C fill:#6C3483,stroke:#4A235A,color:#ffffff
```

## 📖 Từ điển nhanh

| Thuật ngữ | Một câu |
|---|---|
| **Broker** | Một server Kafka; cluster = nhiều broker |
| **Topic** | Kênh/sổ nhật ký theo chủ đề, append-only |
| **Partition** | Một phần của topic, nằm trên một broker; đơn vị để scale |
| **Offset** | Số thứ tự event trong partition, bắt đầu từ 0 |
| **Producer / Consumer** | Bên ghi / bên đọc |
| **Consumer group** | Nhóm instance cùng service; chia partition cho nhau, mỗi group nhận đủ message |
| **Retention** | Thời gian Kafka giữ message (tutorial: 7 ngày) |
| **KRaft** | Chế độ Kafka tự quản lý metadata, không cần ZooKeeper (tutorial dùng `KAFKA_KRAFT_MODE`) |

## 🔗 Liên kết
- Lý thuyết nền: [[w7/04-message-oriented-communication/00-index|Message-Oriented Communication]]
- Code & docker-compose: `learning-materials/w7/Tutorial/`
