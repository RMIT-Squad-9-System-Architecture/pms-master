---
tags: [w7, kafka, pub-sub, spring-boot]
aliases: [Pub/Sub with Kafka, Kafka Spring Boot, Kafka request reply]
---
# 📣 Publish–Subscribe với Kafka (+ code Spring Boot)

> [!abstract] TL;DR
> - **Một event** từ một service có thể được **nhiều service** lắng nghe.
> - **Một service** có thể lắng nghe event từ **nhiều service** khác.
> - Trong Spring Boot: producer dùng `KafkaTemplate.send(topic, msg)`, consumer dùng `@KafkaListener(topics, groupId)`.

**Điều hướng:** [[w7/00-index|🏠 W7]] · [[w7/07-kafka/00-index|📂 Kafka]] · ← [[w7/07-kafka/04-kafka-scaling|Scaling]] · Next → [[w7/07-kafka/06-kafka-vs-rabbitmq-vs-sqs|Kafka vs RabbitMQ vs SQS]]

> 📄 Slide nguồn: In-class trang 18–20 · Code: `learning-materials/w7/Tutorial/W7-Kafka-Microservice-Code.zip`

---

## 1. Nhiều–nhiều giữa microservice (slide 18)

```mermaid
flowchart LR
    subgraph PUB["Publisher"]
        O["Order MS"]
        P["Payment MS"]
    end
    T1[("process.order.v1")]
    T2[("payment.order.v1")]
    subgraph SUB["Subscriber"]
        I["Inventory MS"]
        A["Analytic MS"]
        AC["Accounting MS"]
    end
    O --> T1
    P --> T2
    T1 --> I
    T1 --> A
    T2 --> A
    T2 --> AC
    style PUB fill:#f4ecf7,stroke:#8e44ad,color:#1a1a1a
    style SUB fill:#fdebd0,stroke:#e67e22,color:#1a1a1a
    style A fill:#935116,stroke:#6E2C00,color:#ffffff
    style T1 fill:#922B21,stroke:#641E16,color:#ffffff
    style T2 fill:#922B21,stroke:#641E16,color:#ffffff
```

| Quan hệ | Ví dụ |
|---|---|
| **1 event → nhiều service** | `process.order.v1` → Inventory **và** Analytic |
| **1 service ← nhiều event** | **Analytic** nghe cả `process.order.v1` **và** `payment.order.v1` |

---

## 2. Pub/Sub cho người dùng — kiểu YouTube (slide 19)

```mermaid
flowchart LR
    JC["🐱 johnchannel"] -- "upload vid162" --> V["🎬 Video MS<br/>(Publisher)"]
    AM["🐱 amychannel"] -- "upload vid179" --> V
    V --> TJ[("topic: johnchannel")]
    V --> TA[("topic: amychannel")]
    TJ --> U["👤 User MS<br/>(Subscriber)"]
    TA --> U
    U -- "inform johnchannel" --> ZA["🐹 Zapa<br/>sub: john"]
    U -- "inform john + amy" --> ZY["🐹 Zapy<br/>sub: john, amy"]
    U -- "inform amychannel" --> ZO["🐹 Zapo<br/>sub: amy"]
    style V fill:#6C3483,stroke:#4A235A,color:#ffffff
    style U fill:#935116,stroke:#6E2C00,color:#ffffff
```

| Người xem | Subscribe | Nhận thông báo khi |
|---|---|---|
| Zapa | `[johnchannel]` | john upload |
| Zapy | `[johnchannel, amychannel]` | john **hoặc** amy upload |
| Zapo | `[amychannel]` | amy upload |

> Mỗi **kênh = 1 topic**. User MS đọc các topic rồi **phân phối** thông báo theo danh sách subscribe của từng user.

---

## 3. Code Spring Boot — Producer & Consumer cơ bản

```mermaid
sequenceDiagram
    participant C as OrderController
    participant P as KafkaTemplate (Producer)
    participant K as 🧾 Kafka topic
    participant L as @KafkaListener (Inventory)
    C->>P: send("process.order.v1", order)
    P->>K: append event
    C-->>C: trả 200 cho client ngay
    K-->>L: poll() → event
    L->>L: trừ tồn kho
```

```java
// ===== Producer (Order MS) — giống KafkaGenericProducer trong tutorial =====
@Component
public class KafkaGenericProducer<T> {
    @Autowired
    private KafkaTemplate<String, T> kafkaTemplate;

    public void sendMessage(String topic, T message) {
        kafkaTemplate.send(topic, message);       // ghi xong đi luôn (persistent async)
    }
}

// Dùng trong service
producer.sendMessage("process.order.v1", new OrderPaidEvent(123L, "c045", 221.25));
```

```java
// ===== Consumer (Inventory MS) =====
@Service
public class InventoryConsumer {
    @KafkaListener(topics = "process.order.v1", groupId = "inventory-service")
    public void onOrderPaid(String message) {
        System.out.println("Received: " + message);
        // parse JSON → trừ tồn kho
    }
}
// Analytic MS dùng groupId KHÁC ("analytic-service") → cũng nhận đủ mọi message
```

```yaml
# application.yml
spring:
  kafka:
    bootstrap-servers: localhost:9092
```

---

## 4. Request–Reply qua Kafka (code tutorial Bird ↔ Habitat)

Tutorial dùng Kafka cho cả trường hợp **cần câu trả lời**: Bird Service hỏi Habitat Service mô tả môi trường sống.

```mermaid
sequenceDiagram
    autonumber
    participant B as 🐦 Bird Service<br/>(ReplyingKafkaTemplate)
    participant T1 as topic: birdInfo
    participant H as 🌳 Habitat Service<br/>(@KafkaListener)
    participant T2 as topic: birdInfoResponse
    B->>T1: BirdDto + header CORRELATION_ID=abc + REPLY_TOPIC
    T1-->>H: consume
    H->>H: getHabitatDescription(habitatCode)
    H->>T2: HabitatDescDto + CORRELATION_ID=abc
    T2-->>B: reply container nhận
    Note over B: khớp CORRELATION_ID=abc<br/>→ trả kết quả cho đúng request
```

```java
// Habitat Service — trích từ HabitatServiceConsumer.java
@KafkaListener(topics = "birdInfo", groupId = "habitat-service-id-2")
public void consume(@Payload String message,
                    @Header(KafkaHeaders.CORRELATION_ID) byte[] correlationId,
                    @Header(KafkaHeaders.REPLY_TOPIC) byte[] replyTopic) throws Exception {
    BirdDto bird = objectMapper.readValue(message, BirdDto.class);
    HabitatDescDto desc = habitatService.getHabitatDescription(bird.getHabitatCode()).orElse(null);

    ProducerRecord<String, Object> reply = new ProducerRecord<>("birdInfoResponse", desc);
    reply.headers().add(KafkaHeaders.CORRELATION_ID, correlationId); // để bên gửi biết reply này của request nào
    reply.headers().add(KafkaHeaders.REPLY_TOPIC, replyTopic);
    kafkaTemplate.send(reply);
}
```

> [!question] Vì sao cần CORRELATION_ID?
> Bird Service có thể gửi **nhiều request cùng lúc**, và mọi reply đều đổ về **cùng một topic** `birdInfoResponse`. Correlation ID giống **số phiếu gửi đồ**: nhìn số là biết reply nào thuộc request nào.

> [!note] Đây là kiểu gì?
> Bên Bird **đợi kết quả** (synchronous về mặt logic) nhưng message đi qua **topic bền vững** (persistent). Đây là cách làm **RPC trên nền messaging**.

## 🔗 Liên kết kiến thức
- Pub/Sub content-based trong lý thuyết → [[w7/04-message-oriented-communication/02-message-brokers-and-pub-sub|Brokers & Pub/Sub]]
- Observer pattern (bản in-process) → [[w5/03-behavioral-patterns/06-observer|Observer]]
- `@EventListener` của Spring (EDA trong 1 app) → [[w2/07-eda-event-driven-architecture|W2 – EDA]]
