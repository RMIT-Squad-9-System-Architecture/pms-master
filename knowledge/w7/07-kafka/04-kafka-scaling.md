---
tags: [w7, kafka, scaling, consumer-group]
aliases: [Kafka Scaling, Consumer Group, Kafka Failover]
---
# 📈 Kafka Scaling — Producer, Consumer, Replica, Failover

> [!abstract] TL;DR
> Kafka cho phép **thêm instance ở cả hai phía** mà không ai phải biết ai:
> - **Producer**: nhiều Order MS cùng ghi vào 1 topic.
> - **Consumer**: các service khác nhau đều nhận đủ message (mỗi service = 1 **consumer group**).
> - **Replica**: nhiều instance **cùng một service** (cùng group) → Kafka **tự chia tải**.
> - **Failover**: một instance chết → Kafka **tự chuyển** phần việc sang instance còn sống.

**Điều hướng:** [[w7/00-index|🏠 W7]] · [[w7/07-kafka/00-index|📂 Kafka]] · ← [[w7/07-kafka/03-events-topics-partitions|Events & Partitions]] · Next → [[w7/07-kafka/05-pub-sub-with-kafka|Pub/Sub with Kafka]]

> 📄 Slide nguồn: In-class trang 5–8 (+ demo trang 17).

---

## 1. Scale phía Producer (slide 5)

```mermaid
flowchart LR
    GW["🚪 API Gateway"] --> O1["Order MS 1"]
    GW --> O2["Order MS 2"]
    O1 --> T[("🧾 process.order.v1")]
    O2 --> T
    T --> S["Statistics"]
    T --> L["Logistics MS"]
    T --> W["Warehouse MS"]
    style T fill:#922B21,stroke:#641E16,color:#ffffff
    style O1 fill:#1F618D,stroke:#154360,color:#ffffff
    style O2 fill:#1F618D,stroke:#154360,color:#ffffff
```
> Thêm Order MS 3, 4… chỉ cần trỏ cùng topic. Consumer **không hề biết** có bao nhiêu producer.

---

## 2. Scale phía Consumer — lọc theo region (slide 6)

```mermaid
flowchart LR
    T[("🧾 process.order.v1")] --> S["Statistics"]
    T -->|"{…, region: VN}"| VN["✅ Logistics Vietnam MS"]
    T -.->|"{…, region: VN}"| TH["❌ Logistics Thailand MS"]
    T --> W["Warehouse MS"]
    style VN fill:#1E8449,stroke:#145A32,color:#ffffff
    style TH fill:#922B21,stroke:#641E16,color:#ffffff
```

Message có `region: VN` chỉ được **Logistics Vietnam** xử lý, Thailand bỏ qua.

> [!info] Làm thế nào trong thực tế?
> Kafka **không** tự lọc theo nội dung như broker pub/sub "content-based". Có 3 cách thường dùng:
> 1. **Consumer tự lọc**: cả VN và TH đều đọc, TH thấy `region != TH` thì bỏ qua.
> 2. **Topic riêng theo region**: `process.order.vn`, `process.order.th`.
> 3. **Key = region**: cùng region vào cùng partition, mỗi service đọc partition của mình.

---

## 3. Replica — chia tải tự động (slide 7)

Chạy **2 instance của cùng Logistics VN** (Main + Replica). Kafka **tự cân bằng message** giữa chúng.

```mermaid
flowchart LR
    subgraph TOPIC["🧾 Topic (3 partition)"]
        P0["partition 0"]
        P1["partition 1"]
        P2["partition 2"]
    end
    subgraph G["👥 Consumer group: logistics-vn"]
        M["VN Logistics Main"]
        R["VN Logistics Replica"]
    end
    P0 --> M
    P1 --> M
    P2 --> R
    style G fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
    style M fill:#1E8449,stroke:#145A32,color:#ffffff
    style R fill:#1E8449,stroke:#145A32,color:#ffffff
```

> [!important] Quy tắc vàng của Consumer Group
> - **Trong cùng một group**: mỗi partition chỉ được giao cho **1 consumer** → message **không bị xử lý trùng**, tải được **chia**.
> - **Giữa các group khác nhau**: **mỗi group nhận đủ toàn bộ** message → đó là pub/sub.
> - Số consumer **hữu ích tối đa** trong 1 group = **số partition**. Thừa consumer sẽ ngồi chơi.

```mermaid
flowchart LR
    T[("🧾 process.order.v1")]
    subgraph G1["group: statistics"]
        S1["stat-1"]
    end
    subgraph G2["group: logistics-vn"]
        L1["main"]
        L2["replica"]
    end
    subgraph G3["group: warehouse"]
        W1["wh-1"]
    end
    T -->|"TẤT CẢ message"| G1
    T -->|"TẤT CẢ message<br/>(chia cho main/replica)"| G2
    T -->|"TẤT CẢ message"| G3
```

---

## 4. Replica Failover (slide 8)

```mermaid
sequenceDiagram
    participant K as 🧾 Kafka (group coordinator)
    participant M as VN Logistics Main
    participant R as VN Logistics Replica
    K->>M: giao partition 0, 1
    K->>R: giao partition 2
    Note over M: 💥 Main crash (không gửi heartbeat)
    K->>K: phát hiện mất heartbeat → REBALANCE
    K->>R: giao partition 0, 1, 2
    R->>K: đọc tiếp từ offset đã commit của partition 0, 1
    Note over R: ✅ Không mất message chưa xử lý
```

> [!tip] Vì sao không mất message?
> Mỗi group **commit offset** (đã đọc tới đâu) vào Kafka. Instance mới tiếp quản sẽ đọc **tiếp từ offset đã commit** → message chưa xử lý vẫn còn trong topic.

---

## 5. Tổng hợp lợi ích qua các slide

```mermaid
flowchart LR
    A["One message →<br/>multiple services"] --> B["Recipient consumes<br/>when available"] --> C["Unread messages<br/>are not lost"] --> D["Scale Producer<br/>& Consumer"] --> E["🟢 Auto balancing<br/>messages"]
    style E fill:#1E8449,stroke:#145A32,color:#ffffff
```

> [!warning] Đừng nhầm 2 nghĩa của "replica"
> - **Replica trong slide** = thêm **instance consumer** của cùng service (scale xử lý).
> - **Replication trong Kafka** = **bản sao partition** trên nhiều broker (leader/follower) để broker chết không mất dữ liệu (`replication.factor`).

## 🔗 Liên kết kiến thức
- Partition & offset → [[w7/07-kafka/03-events-topics-partitions|Events, Topics, Partitions]]
- Scale theo tải là một tiêu chí chia microservice → [[w2/03-microservice-architecture/03-service-splitting-methods|W2 – Service Splitting]]
- Load balancing ở API Gateway (đồng bộ) → [[w6/02-api-gateway/00-index|W6 – API Gateway]]
