---
tags: [w8, saga, microservice-patterns, transaction]
aliases: [SAGA Overview, Choreography vs Orchestration]
---
# 🔁 SAGA — Khái niệm, Choreography & Orchestration

> [!abstract] TL;DR
> - **SAGA** = chuỗi **local transaction**. Mỗi service commit vào DB riêng rồi gửi message/event cho service tiếp theo. Có lỗi thì **rollback** các bước hiện tại và trước đó bằng **compensating transaction**.
> - **Choreography**: không có chỉ huy, mỗi service có **2 kênh** (gửi/nhận) và tự phản ứng với event.
> - **Orchestration**: một **Orchestrator** (vd message broker) quản lý kênh, nhận message rồi chuyển tới service đích. Orchestrator có thể thành **SPOF** nếu không replicate.

**Điều hướng:** [[w8/03-saga/00-index|📂 SAGA]] · ← [[w8/02-data-management/02-database-per-service|Database-per-service]] · Next → [[w8/03-saga/02-saga-concerns|SAGA Concerns]]

> 📄 Slide nguồn: In-class p.8–10 (Chris Richardson – microservices.io; Microsoft Azure Architecture Center).

---

## 1. SAGA là gì? (slide 8)

Ba câu trên slide:
1. *Each service **transfers messages/events** to another.*
2. *Each service performs its transactions **into its database**.*
3. *If an exception occurs, **rollback all the current and previous transactions**.*

> [!example] Ví dụ đời thường: đặt tour du lịch ✈️🏨🚗
> Bạn đặt một chuyến đi gồm 3 phần ở 3 công ty khác nhau:
> 1. Đặt **vé máy bay** (Vietnam Airlines) ✅
> 2. Đặt **khách sạn** (Agoda) ✅
> 3. Thuê **xe** (Grab) ❌ hết xe
>
> Không có nút "undo" chung cho cả 3 công ty. Bạn phải **tự gọi hủy khách sạn**, rồi **tự gọi hủy vé máy bay**, theo **thứ tự ngược lại**. Mỗi cuộc gọi hủy = **compensating transaction**.

```mermaid
flowchart LR
    T1["T1: Tạo order<br/>(Order DB)"] --> T2["T2: Trừ kho<br/>(Inventory DB)"] --> T3["T3: Trừ tiền<br/>(Payment DB) ❌"]
    T3 -. "lỗi" .-> C2["C2: Cộng lại kho"]
    C2 -.-> C1["C1: Hủy order<br/>status=REJECTED"]
    style T1 fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
    style T2 fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
    style T3 fill:#922B21,stroke:#641E16,color:#ffffff
    style C2 fill:#fdebd0,stroke:#e67e22,color:#1a1a1a
    style C1 fill:#fdebd0,stroke:#e67e22,color:#1a1a1a
```

| Khái niệm | Ở ví dụ đặt hàng |
|---|---|
| Local transaction `T1, T2, T3` | Mỗi bước là 1 transaction ACID **trong 1 DB** |
| Compensating transaction `C1, C2` | Thao tác **ngược nghĩa nghiệp vụ** của T1, T2 (không phải `ROLLBACK` của DB, vì T1, T2 đã commit rồi) |
| Thứ tự bù trừ | **Ngược** thứ tự thực hiện: T3 lỗi → C2 → C1 |

> [!warning] Compensating ≠ xóa dấu vết
> Bù trừ là **một transaction mới**, không phải "quay ngược thời gian". Order không bị `DELETE` mà chuyển sang `REJECTED`; tiền không "chưa từng bị trừ" mà có thêm một giao dịch **hoàn tiền**. Lịch sử vẫn còn, và đó là điều tốt cho audit.

---

## 2. SAGA Choreography-based (slide 9)

> *Each service maintains **2 channels** for a bi-directional communication: one channel for **sending** data, one channel for **receiving** data.*

**Choreography** (biên đạo múa): mỗi vũ công **tự biết** khi nghe nhạc đoạn này thì mình làm động tác gì, không ai đứng giữa chỉ huy.

```mermaid
flowchart LR
    O["🛒 Order Service"] -- "OrderCreated" --> CH1(["channel"])
    CH1 --> I["📦 Inventory Service"]
    I -- "StockReserved" --> CH2(["channel"])
    CH2 --> P["💳 Payment Service"]
    P -- "PaymentCompleted /<br/>PaymentFailed" --> CH3(["channel"])
    CH3 --> O
    CH3 --> I
    style O fill:#d6eaf8,stroke:#2e86c1,color:#1a1a1a
    style I fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
    style P fill:#fdebd0,stroke:#e67e22,color:#1a1a1a
```

```mermaid
sequenceDiagram
    autonumber
    participant O as Order Service
    participant I as Inventory Service
    participant P as Payment Service
    O->>O: T1 insert order (PENDING)
    O->>I: OrderCreated
    I->>I: T2 reserve stock
    I->>P: StockReserved
    P->>P: T3 charge ❌ thiếu tiền
    P->>I: PaymentFailed
    I->>I: C2 release stock
    P->>O: PaymentFailed
    O->>O: C1 status = REJECTED
```

| Đặc điểm | Giải thích |
|---|---|
| ➕ Không có điểm trung tâm | Không có SPOF điều phối, các service **lỏng lẻo** với nhau |
| ➕ Đơn giản khi ít bước | 2–3 service thì rất dễ làm |
| ➖ Khó theo dõi luồng | Logic nghiệp vụ **rải rác** khắp các service; muốn biết "đặt hàng gồm những bước nào" phải đọc code của tất cả |
| ➖ Dễ vòng lặp phụ thuộc | Service A nghe B, B nghe C, C nghe A… |
| ➖ **Extra latency nếu dùng REST API** (slide) | Mỗi kênh là một HTTP call đồng bộ thì cộng dồn độ trễ. Nên dùng **message broker** (Kafka, RabbitMQ) |

---

## 3. SAGA Orchestration-based (slide 10)

> *An **Orchestrator** (e.g., Message Broker) manages the send/receive channels among services. Each service sends a message with data to the Orchestrator; the Orchestrator **forwards** the message to the recipient service(s).*

**Orchestration** (dàn nhạc giao hưởng): có **nhạc trưởng** cầm đũa, chỉ ai chơi lúc nào.

```mermaid
flowchart TB
    OR{{"🎼 Orchestrator<br/>(SAGA coordinator / broker)"}}
    O["🛒 Order Service"] <--> OR
    I["📦 Inventory Service"] <--> OR
    P["💳 Payment Service"] <--> OR
    style OR fill:#935116,stroke:#6E2C00,color:#ffffff
```

```mermaid
sequenceDiagram
    autonumber
    participant OR as 🎼 Orchestrator
    participant O as Order
    participant I as Inventory
    participant P as Payment
    O->>OR: createOrder(123)
    OR->>I: reserveStock(123)
    I-->>OR: reserved ✅
    OR->>P: charge(123)
    P-->>OR: failed ❌
    OR->>I: releaseStock(123)  (compensate)
    OR->>O: rejectOrder(123)  (compensate)
```

| Đặc điểm | Giải thích |
|---|---|
| ➕ Logic tập trung | Toàn bộ quy trình nằm ở **1 chỗ**, dễ đọc, dễ thêm bước, dễ biết đang ở bước nào |
| ➕ Service đơn giản | Service chỉ cần "nhận lệnh, làm, trả lời", không cần biết ai đứng sau |
| ➖ **Orchestrator có thể là SPOF** *(if not replicated)* | Nhạc trưởng ngất thì cả dàn nhạc dừng → phải chạy nhiều bản |
| ➖ Nguy cơ "God service" | Nhồi quá nhiều logic nghiệp vụ vào orchestrator |

---

## 4. So sánh Choreography vs Orchestration

| Tiêu chí | 💃 Choreography | 🎼 Orchestration |
|---|---|---|
| Ai điều phối? | Không ai, mỗi service tự phản ứng với event | Orchestrator trung tâm |
| Kênh giao tiếp | Mỗi service **2 channel** (send/receive) | Orchestrator quản lý mọi channel |
| Coupling | Thấp (chỉ biết event) | Service phụ thuộc orchestrator |
| Theo dõi luồng | Khó, logic rải rác | Dễ, logic ở 1 nơi |
| Rủi ro | Vòng lặp event, latency nếu dùng REST | **SPOF** nếu không replicate |
| Hợp với | Ít bước (2–4), team độc lập | Nhiều bước, quy trình phức tạp |
| Pattern GoF tương tự | [[w5/03-behavioral-patterns/06-observer\|Observer]] | [[w5/03-behavioral-patterns/04-mediator\|Mediator]] |
![[Pasted image 20261103135722.png]]
```chart
type: radar
labels: [Coupling thấp, Dễ theo dõi luồng, Không SPOF, Dễ thêm bước, Đơn giản khi ít bước]
series:
  - title: Choreography
    data: [5, 2, 5, 2, 5]
  - title: Orchestration
    data: [3, 5, 2, 5, 3]
width: 60%
beginAtZero: true
```
> Thang 1–5, đánh giá định tính (ngoài slide).

> [!tip] Mẹo chọn nhanh
> Hỏi: "**Có ai cần nhìn toàn cảnh quy trình không?**" Có (vd đặt vé máy bay 6 bước, có màn hình theo dõi trạng thái) → **Orchestration**. Không, chỉ là "có order mới thì kho tự trừ, email tự gửi" → **Choreography**.

## 🔗 Liên kết kiến thức
- Mặt trái của SAGA → [[w8/03-saga/02-saga-concerns|SAGA Concerns]]
- Kafka làm kênh event cho Choreography → [[w7/07-kafka/05-pub-sub-with-kafka|W7 – Pub/Sub with Kafka]]
- Broker là gì → [[w7/04-message-oriented-communication/02-message-brokers-and-pub-sub|W7 – Message Brokers]]
- EDA trong Spring → [[w2/07-eda-event-driven-architecture|W2 – EDA]]
