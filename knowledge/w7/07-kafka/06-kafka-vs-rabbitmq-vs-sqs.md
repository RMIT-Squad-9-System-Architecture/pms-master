---
tags: [w7, kafka, rabbitmq, sqs, comparison]
aliases: [Kafka vs RabbitMQ vs SQS, So sánh message broker]
---
# ⚖️ Kafka vs RabbitMQ vs Amazon SQS

> [!abstract] TL;DR — nhớ bằng 3 hình ảnh
> - 🧾 **Kafka** = **cuốn sổ nhật ký**: ghi thêm vào cuối, **đọc xong không xóa**, ai cũng đọc lại được từ trang bất kỳ. Mạnh về **throughput, lưu lại, replay, stream**.
> - 🐰 **RabbitMQ** = **bưu điện thông minh**: nhận thư, **phân loại theo luật** (exchange) rồi bỏ vào đúng hòm thư (queue); **giao xong là hủy**. Mạnh về **định tuyến linh hoạt, task queue**.
> - ☁️ **Amazon SQS** = **hòm thư thuê sẵn của AWS**: không cần vận hành gì, trả tiền theo lượng dùng; chức năng **đơn giản** (queue thuần). Mạnh về **zero-ops, gắn với hệ sinh thái AWS**.

**Điều hướng:** [[w7/00-index|🏠 W7]] · [[w7/07-kafka/00-index|📂 Kafka]] · ← [[w7/07-kafka/05-pub-sub-with-kafka|Pub/Sub with Kafka]] · Next → [[w7/08-c4-communication-cheat-sheet|Always-go khi vẽ C4]]

> [!warning] Nguồn
> Note này **không có trong slide**, được tổng hợp từ kiến thức chung về 3 hệ thống. Giới hạn cụ thể (throughput, kích thước message, thời gian lưu) thay đổi theo phiên bản/cấu hình — hãy kiểm tra docs chính thức trước khi trích dẫn số liệu trong bài nộp.

---

## 1. Ba mô hình khác nhau từ gốc

```mermaid
flowchart TB
    subgraph K["🧾 Kafka — distributed log"]
        direction LR
        KP["Producer"] --> KT[("Topic / partition<br/>[0][1][2][3][4]…")]
        KT -->|"offset 4"| KC1["Group A"]
        KT -->|"offset 1 (đọc lại)"| KC2["Group B"]
    end
    subgraph R["🐰 RabbitMQ — smart broker"]
        direction LR
        RP["Producer"] --> EX{{"Exchange<br/>direct · topic · fanout · headers"}}
        EX -->|"routing key = vn.*"| Q1[["Queue VN"]] --> RC1["Consumer"]
        EX -->|"routing key = th.*"| Q2[["Queue TH"]] --> RC2["Consumer"]
    end
    subgraph S["☁️ Amazon SQS — managed queue"]
        direction LR
        SP["Producer"] --> SQ[["SQS queue"]] -->|"poll"| SC["Consumer"]
        SNS{{"SNS topic"}} -. "fan-out cần thêm SNS" .-> SQ
    end
    style K fill:#fdedec,stroke:#e74c3c,color:#1a1a1a
    style R fill:#fef5e7,stroke:#e67e22,color:#1a1a1a
    style S fill:#eaf2f8,stroke:#3498db,color:#1a1a1a
    style KT fill:#922B21,stroke:#641E16,color:#ffffff
    style EX fill:#935116,stroke:#6E2C00,color:#ffffff
    style SQ fill:#1F618D,stroke:#154360,color:#ffffff
```









---

## 2. Bảng so sánh chi tiết

| Tiêu chí | 🧾 Kafka | 🐰 RabbitMQ | ☁️ Amazon SQS |
|---|---|---|---|
| **Bản chất** | Distributed **commit log** / event streaming platform | **Message broker** truyền thống (AMQP) | **Managed queue service** của AWS |
| **Cách consumer nhận** | **Pull** (consumer tự `poll`) | Chủ yếu **push** tới consumer (có prefetch) | **Pull** (polling, hỗ trợ long polling) |
| **Sau khi đọc xong** | Message **vẫn còn** tới hết retention | Message **bị xóa** sau khi ack | Message **bị xóa** khi consumer gọi delete |
| **Đọc lại (replay)** | ✅ Tua về offset bất kỳ | ❌ (trừ tính năng RabbitMQ Streams) | ❌ |
| **Thứ tự** | Đảm bảo **trong 1 partition** | Theo từng queue (rõ nhất khi 1 consumer) | Standard: **best-effort**; FIFO: đảm bảo theo **message group** |
| **Định tuyến** | Đơn giản: topic + key → partition | ⭐ **Rất linh hoạt**: direct, topic (wildcard), fanout, headers | Không có — queue thuần |
| **Pub/Sub (1 → nhiều)** | ✅ Mỗi consumer group nhận đủ | ✅ Fanout / topic exchange | ⚠️ Cần **SNS → nhiều SQS queue** |
| **Chia tải** | Consumer group, theo partition | Nhiều consumer trên 1 queue (competing consumers) | Nhiều consumer poll 1 queue + visibility timeout |
| **Throughput** | ⭐ **Rất cao** | Cao | Standard: rất cao; FIFO: có giới hạn |
| **Đảm bảo giao** | At-least-once mặc định; exactly-once khi dùng idempotent producer + transaction | At-least-once (ack + publisher confirms) | Standard: at-least-once (có thể **trùng**); FIFO: exactly-once processing |
| **Message lỗi** | Không có DLQ sẵn trong broker → làm ở client (vd Spring `DeadLetterPublishingRecoverer`) | ✅ **Dead-letter exchange** | ✅ **Dead-letter queue** (redrive policy) |
| **Priority queue** | ❌ | ✅ | ❌ (có delay queue) |
| **Vận hành** | Phức tạp nhất (cluster, partition, replication) — hoặc dùng bản managed (Confluent Cloud, Amazon MSK) | Trung bình | ⭐ **Không cần vận hành** |
| **Khóa nhà cung cấp** | Không (open source) | Không (open source) | Có (chỉ trên AWS) |

---

## 3. Đánh giá trực quan

```chart
type: radar
labels: [Throughput, Replay / lưu lâu, Định tuyến linh hoạt, Dễ vận hành, Đảm bảo thứ tự, Hệ sinh thái stream processing]
series:
  - title: Kafka
    data: [5, 5, 2, 2, 4, 5]
  - title: RabbitMQ
    data: [3, 1, 5, 3, 3, 2]
  - title: Amazon SQS
    data: [4, 1, 1, 5, 2, 1]
width: 70%
beginAtZero: true
```
> Điểm 1–5 là **đánh giá tương đối** để so sánh, không phải benchmark.

---

## 4. Vòng đời một message — khác nhau ở đâu?

```mermaid
sequenceDiagram
    participant P as Producer
    participant B as Broker / Queue
    participant C as Consumer
    rect rgba(231, 76, 60, 0.15)
    Note over P,C: 🧾 Kafka
    P->>B: append (offset 42)
    C->>B: poll từ offset 42
    B-->>C: message
    C->>B: commit offset 43
    Note over B: message 42 VẪN CÒN (tới hết retention)
    end
    rect rgba(230, 126, 34, 0.15)
    Note over P,C: 🐰 RabbitMQ
    P->>B: publish → exchange → queue
    B->>C: push message
    C-->>B: ack
    Note over B: message BỊ XÓA
    end
    rect rgba(52, 152, 219, 0.15)
    Note over P,C: ☁️ SQS
    P->>B: SendMessage
    C->>B: ReceiveMessage (poll)
    B-->>C: message (ẩn trong visibility timeout)
    C->>B: DeleteMessage
    Note over B: message BỊ XÓA (không delete → hiện lại, xử lý lần nữa)
    end
```

---

## 5. Chọn cái nào? — cây quyết định

```mermaid
flowchart TB
    Q1{"Cần ĐỌC LẠI lịch sử event,<br/>nhiều hệ thống cùng đọc,<br/>hoặc stream processing?"}
    Q1 -- Có --> KAFKA["🧾 Kafka"]
    Q1 -- Không --> Q2{"Đã ở trên AWS và muốn<br/>KHÔNG phải vận hành broker?"}
    Q2 -- Có --> Q3{"Cần đúng thứ tự /<br/>không trùng?"}
    Q3 -- Có --> FIFO["☁️ SQS FIFO"]
    Q3 -- Không --> STD["☁️ SQS Standard<br/>(+ SNS nếu cần fan-out)"]
    Q2 -- Không --> Q4{"Cần định tuyến phức tạp,<br/>priority, task queue?"}
    Q4 -- Có --> RABBIT["🐰 RabbitMQ"]
    Q4 -- Không --> ANY["Cả RabbitMQ hoặc Kafka đều được<br/>→ chọn cái team quen"]
    style KAFKA fill:#922B21,stroke:#641E16,color:#ffffff
    style RABBIT fill:#935116,stroke:#6E2C00,color:#ffffff
    style FIFO fill:#1F618D,stroke:#154360,color:#ffffff
    style STD fill:#1F618D,stroke:#154360,color:#ffffff
```

| Kịch bản | Nên chọn | Vì sao |
|---|---|---|
| Đơn hàng đã thanh toán → báo kho, giao hàng, thống kê, và sau này thêm service mới | **Kafka** | Nhiều consumer group, service mới đọc lại được lịch sử |
| Gửi email / resize ảnh / xử lý job nền, cần retry, priority | **RabbitMQ** | Task queue, DLX, priority, routing |
| App serverless trên AWS (Lambda) cần hàng đợi đơn giản | **SQS** | Không vận hành, tích hợp sẵn Lambda |
| Clickstream, log, IoT hàng triệu event/giây | **Kafka** | Throughput + lưu trữ + stream processing |
| Định tuyến theo region / loại đơn bằng wildcard (`order.vn.*`) | **RabbitMQ** | Topic exchange làm sẵn việc lọc |

---

## 6. Liên hệ lý thuyết tuần 7

| Khái niệm trong slide | Kafka | RabbitMQ | SQS |
|---|---|---|---|
| Persistent asynchronous | ✅ | ✅ (queue durable) | ✅ |
| Message broker đổi format / định tuyến | ⚠️ ít (logic ở client / Streams) | ✅ sát nhất với "broker" trong slide | ❌ |
| Pub/Sub content-based | ⚠️ lọc ở consumer | ✅ topic/headers exchange | ⚠️ qua SNS filter policy |
| Message-Queuing Model 4 tổ hợp (sender/receiver tắt) | ✅ | ✅ | ✅ |

## 🔗 Liên kết kiến thức
- Lý thuyết MOM / Queue → [[w7/04-message-oriented-communication/01-mom-and-message-queuing|MOM & Queue]]
- Broker & Pub/Sub → [[w7/04-message-oriented-communication/02-message-brokers-and-pub-sub|Brokers & Pub/Sub]]
- Consumer group, partition → [[w7/07-kafka/04-kafka-scaling|Kafka Scaling]]
- Microservices dùng MOM (Kafka, Service Bus) → [[w2/03-microservice-architecture/02-microservice-architecture|W2 – Microservices]]
