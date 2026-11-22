---
tags: [moc, w7, communication]
aliases: [W7 Index, Week 7 - Communication]
---
# 🗂️ Week 7 — Software Architecture & Communication (Mục lục)

> [!abstract] Tuần này học gì? (đọc câu này trước)
> Kiến trúc phần mềm = **các tiến trình (process) nói chuyện với nhau**. Tuần này trả lời đúng **một câu hỏi**:
> **"Service A gửi thông tin cho Service B bằng cách nào, và A có phải ĐỢI không?"**
> Mọi khái niệm (RPC, MOM, Queue, Broker, Pub/Sub, Stream, Gossip, Kafka) chỉ là **các câu trả lời khác nhau** cho câu hỏi đó.

**Điều hướng:** ⬆ [[00-index|🏠 Vault Home]] · ← [[w6/00-index|W6]] · → [[w8/00-index|W8]]

---

## 🧭 Bản đồ tư duy — 2 câu hỏi để phân loại MỌI kiểu giao tiếp

```mermaid
flowchart TB
    Q1{"❓ 1. Tin nhắn có được<br/>LƯU LẠI khi B đang tắt không?"}
    Q1 -- "Có → Persistent" --> P["💾 Persistent<br/>(có 'hộp thư' giữ hộ)"]
    Q1 -- "Không → Transient" --> T["⚡ Transient<br/>(B phải đang online)"]
    P --> Q2a{"❓ 2. A có đứng ĐỢI không?"}
    T --> Q2b{"❓ 2. A có đứng ĐỢI không?"}
    Q2a -- "Không" --> PA["📧 Persistent Async<br/>Email, Kafka, Queue"]
    Q2a -- "Có, đợi kho xác nhận" --> PS["📮 Persistent Sync"]
    Q2b -- "Không" --> TA["📢 Transient Async<br/>UDP"]
    Q2b -- "Có" --> TS["📞 Transient Sync<br/>RPC, REST, gọi điện"]

    style P fill:#1E8449,stroke:#145A32,color:#ffffff
    style T fill:#922B21,stroke:#641E16,color:#ffffff
    style PA fill:#d5f5e3,stroke:#27ae60,color:#1a1a1a
    style PS fill:#d5f5e3,stroke:#27ae60,color:#1a1a1a
    style TA fill:#fadbd8,stroke:#c0392b,color:#1a1a1a
    style TS fill:#fadbd8,stroke:#c0392b,color:#1a1a1a
```

## 🗺️ Các "cơ chế" giao tiếp nằm ở đâu trên bản đồ

```mermaid
flowchart LR
    subgraph SYNC["⏳ A phải ĐỢI (synchronous)"]
        RPC["📞 RPC / RMI<br/>REST API"]
    end
    subgraph ASYNC["🚀 A KHÔNG đợi (asynchronous)"]
        MOM["📬 MOM<br/>Message Queue"]
        PUB["📣 Pub/Sub<br/>Broker"]
        KAFKA["🧾 Kafka<br/>(event log)"]
        ACTOR["🎭 Actor model"]
    end
    subgraph TIME["⏱️ Quan tâm THỜI GIAN thực"]
        STREAM["🎬 Stream<br/>video / audio"]
    end
    subgraph MANY["🌐 Gửi cho RẤT NHIỀU node"]
        MC["🌳 Multicast / Overlay"]
        GOS["🦠 Gossip / Epidemic"]
    end
    MOM --> PUB --> KAFKA
    style SYNC fill:#fdedec,stroke:#e74c3c,color:#1a1a1a
    style ASYNC fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
    style TIME fill:#eaf2f8,stroke:#3498db,color:#1a1a1a
    style MANY fill:#f4ecf7,stroke:#8e44ad,color:#1a1a1a
```

## 📚 Danh sách (đọc theo thứ tự)

| # | Note | Trả lời câu hỏi | Nguồn |
|---|---|---|---|
| 01 | [[w7/01-overview\|Overview — cheat sheet]] | Toàn bộ tuần tóm trong 1 trang | PreClass |
| 02 | [[w7/02-types-of-communications/00-index\|📂 Types of Communication]] | OSI là gì? Persistent/Transient, Sync/Async — 6 kiểu a→f | PreClass p.3–7 |
| 03 | [[w7/03-rpc\|Remote Procedure Call (RPC)]] | Gọi hàm ở máy khác như gọi hàm local thế nào? | PreClass p.8–14 |
| 04 | [[w7/04-message-oriented-communication/00-index\|📂 Message-Oriented Communication]] | Queue, Broker, Pub/Sub, Actor — giao tiếp khi B đang tắt | PreClass p.15–26 |
| 05 | [[w7/05-stream-oriented-communication\|Stream-oriented Communication]] | Gửi video/audio thì khác gì? QoS, jitter | PreClass p.27–32 |
| 06 | [[w7/06-multicast-and-gossip\|Multicast & Gossip]] | Gửi cho hàng nghìn node mà không có server trung tâm? | PreClass p.33–36 |
| 07 | [[w7/07-kafka/00-index\|📂 Microservice Communication with Kafka]] | Vì sao REST không đủ khi scale? Kafka giải quyết thế nào? | In-class |
| 08 | [[w7/08-c4-communication-cheat-sheet\|🧭 Always-go khi vẽ C4]] | Tình huống nào **luôn** chọn REST / Kafka / Queue / WebSocket…, vẽ nét gì, ghi nhãn gì | Tổng hợp |
| 09 | [[w7/09-north-south-vs-east-west\|🧭 North–South vs East–West]] | Chọn cơ chế cho 2 luồng traffic; Circuit Breaker & SAGA nằm ở đâu | Tổng hợp |

## 🧗 Lộ trình học đề xuất

```mermaid
flowchart LR
    A["1 · Hai trục phân loại<br/>Persistent × Sync"] --> B["2 · 6 timeline a→f"]
    B --> C["3 · RPC<br/>= Transient Sync"]
    B --> D["4 · MOM / Queue<br/>= Persistent Async"]
    D --> E["5 · Broker & Pub/Sub"]
    E --> F["7 · Kafka<br/>(áp dụng thực tế)"]
    B --> G["5 · Stream<br/>(thêm trục thời gian)"]
    B --> H["6 · Gossip<br/>(nhiều người nhận)"]
    style A fill:#1F618D,stroke:#154360,color:#ffffff
    style F fill:#1E8449,stroke:#145A32,color:#ffffff
```

> [!tip] Mẹo nhớ cả tuần bằng 3 hình ảnh đời thường
> - 📞 **Gọi điện thoại** = RPC/REST (transient + sync): người kia phải bắt máy, bạn phải cầm máy chờ.
> - 📧 **Gửi email** = MOM/Kafka (persistent + async): gửi xong đi làm việc khác, người nhận mở hộp thư lúc nào cũng được.
> - 📺 **Xem livestream** = Stream: dữ liệu phải tới **đúng nhịp**, trễ/giật là hỏng.

## 🔗 Liên kết chéo
- Event-Driven Architecture (Spring `@EventListener`, call stack bị "cắt") → [[w2/07-eda-event-driven-architecture|W2 – EDA]]
- Message-Oriented Middleware trong microservices → [[w2/03-microservice-architecture/02-microservice-architecture|W2 – Microservices]]
- Phong cách Implicit invocation / Pub-Sub / P2P → [[w3/01-architectural-styles/01-overview|W3 – Architectural Styles]]
- Pattern gốc: [[w5/03-behavioral-patterns/06-observer|Observer]] (Pub/Sub), [[w5/03-behavioral-patterns/04-mediator|Mediator]] (Broker), [[w5/02-structural-patterns/07-proxy|Proxy]] (RPC stub)
- API Gateway, Service Discovery (giao tiếp đồng bộ) → [[w6/00-index|W6]]
