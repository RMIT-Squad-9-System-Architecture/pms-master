---
tags: [w7, communication, mom, message-queue]
aliases: [MOM, Message-Oriented Middleware, Message Queuing]
---
# 📬 MOM & Message-Queuing Model

> [!abstract] TL;DR
> RPC, TCP, UDP đều **transient** (B phải online). Nhưng nhiều ứng dụng cần **giữ message tới khi B sẵn sàng** (như email). → **MOM (Message-Oriented Middleware)**: ứng dụng nói chuyện bằng cách **bỏ message vào hàng đợi (queue)**. Mục tiêu: **Persistent Asynchronous**.

**Điều hướng:** [[w7/00-index|🏠 W7]] · [[w7/04-message-oriented-communication/00-index|📂 Message-Oriented]] · Next → [[w7/04-message-oriented-communication/02-message-brokers-and-pub-sub|Brokers & Pub/Sub]]

> 📄 Slide nguồn: PreClass trang 15–19.

---

## 1. Từ transient sang persistent (slide 15)

| Cơ chế | Sync? | Persistent? | Hệ quả |
|---|---|---|---|
| RPC / RMI | Synchronous | ❌ Transient | Cả hai bên phải active |
| TCP / UDP | — | ❌ Transient | Cả hai bên phải active |
| **MOM** | **Asynchronous** | ✅ **Persistent** | Message nằm trong hệ thống tới khi receiver active |

```mermaid
flowchart LR
    subgraph TR["⚡ Transient (RPC, TCP)"]
        A1["A"] -- "B phải online" --> B1["B"]
    end
    subgraph PE["💾 Persistent (MOM)"]
        A2["A"] -- "put" --> Q[["📥 Queue"]] -- "get (khi rảnh)" --> B2["B"]
    end
    style TR fill:#fdedec,stroke:#e74c3c,color:#1a1a1a
    style PE fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
    style Q fill:#935116,stroke:#6E2C00,color:#ffffff
```

---

## 2. Đặc điểm của MOM (slide 16)

```mermaid
%%{init: {"theme": "base", "themeVariables": {"git0": "#2C3E50", "gitBranchLabel0": "#ffffff", "cScale0": "#1F618D", "cScaleLabel0": "#ffffff", "cScale1": "#1E8449", "cScaleLabel1": "#ffffff", "cScale2": "#935116", "cScaleLabel2": "#ffffff", "cScale3": "#922B21", "cScaleLabel3": "#ffffff", "cScale4": "#6C3483", "cScaleLabel4": "#ffffff", "cScale5": "#117A65", "cScaleLabel5": "#ffffff", "cScale6": "#A04000", "cScaleLabel6": "#ffffff", "cScale7": "#1A5276", "cScaleLabel7": "#ffffff", "cScale8": "#7D6608", "cScaleLabel8": "#ffffff", "cScale9": "#4A235A", "cScaleLabel9": "#ffffff", "cScale10": "#0E6655", "cScaleLabel10": "#ffffff", "cScale11": "#2C3E50", "cScaleLabel11": "#ffffff"}}}%%
mindmap
  root((MOM))
    Lưu message trong hệ thống
    Giao tiếp bằng cách chèn message vào QUEUE
    Message được chuyển qua overlay network
      các server tầng ứng dụng đóng vai router
    Mỗi app có QUEUE RIÊNG
      app khác gửi vào queue đó
    KHÔNG đảm bảo
      khi nào message được giao
      message có được đọc hay không
```

> [!warning] Điểm hay bị hỏi
> MOM **không đảm bảo thời điểm** message được giao, cũng **không đảm bảo** người nhận sẽ đọc nó. Nó chỉ đảm bảo message **không mất** trong lúc chờ.

---

## 3. Kiến trúc tổng quát (slide 17)

```mermaid
flowchart LR
    subgraph SH["Sending host"]
        APP1["Application"] --> MI["Messaging interface"] --> LB1[["Local buffer"]]
    end
    subgraph CS1["Communication server"]
        RP1["Routing program"] --> BQ1[["Buffer độc lập<br/>với 2 host"]]
    end
    subgraph CS2["Communication server"]
        RP2["Routing program"] --> BQ2[["Buffer"]]
    end
    subgraph RH["Receiving host"]
        LB2[["Local buffer"]] --> APP2["Application"]
    end
    LB1 -- "local network" --> RP1
    BQ1 -- "🌐 internetwork" --> RP2
    BQ2 -- "local network" --> LB2
    style CS1 fill:#eaf2f8,stroke:#3498db,color:#1a1a1a
    style CS2 fill:#eaf2f8,stroke:#3498db,color:#1a1a1a
```

> Ý chính: **communication server** có buffer **độc lập** với host gửi/nhận → host tắt thì message vẫn nằm an toàn ở server trung gian.

---

## 4. Message-Queuing Model — 4 tổ hợp (slide 18)

MQM hướng tới **persistent asynchronous**: sender và receiver **không cần chạy cùng lúc**.

```mermaid
flowchart LR
    subgraph A["(a) cả hai đang chạy"]
        direction TB
        s1["🟢 Sender running"] --> q1[["Queue"]] --> r1["🟢 Receiver running"]
    end
    subgraph B["(b) receiver tắt"]
        direction TB
        s2["🟢 Sender running"] --> q2[["Queue<br/>giữ hộ"]]
        r2["⚪ Receiver passive"]
    end
    subgraph C["(c) sender tắt"]
        direction TB
        s3["⚪ Sender passive"]
        q3[["Queue"]] --> r3["🟢 Receiver running"]
    end
    subgraph D["(d) cả hai tắt"]
        direction TB
        s4["⚪ Sender passive"]
        q4[["Queue<br/>vẫn giữ message"]]
        r4["⚪ Receiver passive"]
    end
```

| Tổ hợp | Sender | Receiver | Chuyện gì xảy ra |
|---|---|---|---|
| (a) | running | running | Gửi và nhận gần như ngay |
| (b) | running | **passive** | Message chờ trong queue |
| (c) | **passive** | running | Receiver lấy message đã gửi từ trước |
| (d) | passive | passive | Queue vẫn giữ message |

> [!tip] "Loosely-coupled" theo **thời gian**
> Đây là lý do queue giảm coupling: hai bên **không cần sống cùng lúc** (temporal decoupling).

---

## 5. Địa chỉ queue vs địa chỉ mạng (slide 19)

Sender gửi tới **tên queue** (queue-level address), không cần biết IP:port của receiver. **Queuing layer** tra một **address look-up database** để đổi tên queue → **transport-level address** (host:port).

```mermaid
sequenceDiagram
    participant S as Sender app
    participant QL as Queuing layer (sender)
    participant DB as 📇 Address look-up DB
    participant N as 🌐 Network
    participant QR as Queuing layer (receiver)
    participant R as Receiver app
    S->>QL: put("orders-queue", msg)
    QL->>DB: lookup("orders-queue")
    DB-->>QL: 10.0.0.7:5672
    QL->>N: gửi tới transport-level address
    N->>QR: msg
    QR->>R: deliver từ queue
```

> [!example] Liên hệ W6
> Giống hệt ý tưởng **Service Discovery**: dùng *tên logic* thay cho IP thật → [[w6/03-service-discovery-pattern/00-index|Service Discovery]].

## 🔗 Liên kết kiến thức
- Kiểu (a) Persistent Async → [[w7/02-types-of-communications/04-persistent-communications|Persistent]]
- MOM trong microservices (Kafka, Service Bus) → [[w2/03-microservice-architecture/02-microservice-architecture|W2 – Microservices]]
- Hiện thực hiện đại → [[w7/07-kafka/00-index|Kafka]] · [[w7/07-kafka/06-kafka-vs-rabbitmq-vs-sqs|Kafka vs RabbitMQ vs SQS]]
