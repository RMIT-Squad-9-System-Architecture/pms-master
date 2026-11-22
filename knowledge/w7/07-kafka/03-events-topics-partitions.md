---
tags: [w7, kafka, event, topic, partition]
aliases: [Kafka Event, Kafka Topic, Kafka Partition, Offset]
---
# 🧾 Event, Topic, Partition, Offset

> [!abstract] TL;DR
> - **Event** = một bản ghi nhỏ nói "**chuyện gì đã xảy ra**" (timestamp, key, value, headers).
> - **Topic** = **tên logic** gom các event cùng loại, như một cuốn **sổ nhật ký** chỉ được **ghi thêm vào cuối** (append-only), event **không sửa được** (immutable).
> - **Partition** = topic được **chia thành nhiều cuốn sổ con**, nằm trên **các broker khác nhau** để chia tải.
> - **Offset** = **số thứ tự** của event trong một partition, bắt đầu từ **0** và chỉ tăng.

**Điều hướng:** [[w7/00-index|🏠 W7]] · [[w7/07-kafka/00-index|📂 Kafka]] · ← [[w7/07-kafka/02-kafka-architecture|Architecture]] · Next → [[w7/07-kafka/04-kafka-scaling|Scaling]]

> 📄 Slide nguồn: In-class trang 14–16.

---

## 1. Event là gì? (slide 14)

> *A record that provides information about **what happened** (e.g., payment, customer order). **Small in size**.*

```mermaid
flowchart LR
    SRC["📤 Event Source<br/>Order MS"] --> ST["Event Stream<br/>▮▮▮▮▮▮"] --> APP["⚙️ Event Processing App<br/>Inventory MS"]
    ST -.- REC["📄 Record<br/>• timestamp<br/>• key (optional)<br/>• value ← dữ liệu<br/>• headers"]
    style REC fill:#fdebd0,stroke:#e67e22,color:#1a1a1a
```

| Trường | Ý nghĩa | Ví dụ |
|---|---|---|
| `timestamp` | Thời điểm xảy ra | `2026-11-02T10:15:00Z` |
| `key` | **Tùy chọn** — dùng để **giữ thứ tự**, gom event cùng loại vào **cùng partition**, lưu theo key | `"order-123"` |
| `value` | **Dữ liệu chính** | `{"id":123,"total":221.25}` |
| `headers` | Metadata | `correlationId`, `replyTopic` |

> [!tip] Đặt tên event ở **thì quá khứ**: `OrderCreated`, `PaymentCompleted` — vì event là **sự thật đã xảy ra**, không phải lệnh.

---

## 2. Event được lưu ở đâu? — Topic (slide 15)

> ***Topic logs events as immutable data in append-only style.***

```mermaid
flowchart LR
    SRC["📤 Event Source"] --> LOG
    subgraph LOG["🧾 Topic: account-deposits (Kafka Cluster)"]
        direction LR
        e0["0"] --- e1["1"] --- e2["2"] --- e3["3"] --- e4["4"] --- e5["5"] --- NEW["➕ ghi vào CUỐI"]
    end
    LOG --> CON["📥 Event Consumer"]
    style NEW fill:#1E8449,stroke:#145A32,color:#ffffff
    style LOG fill:#fdedec,stroke:#e74c3c,color:#1a1a1a
```

| Tính chất | Nghĩa | Hệ quả |
|---|---|---|
| **Immutable** | Event đã ghi **không sửa, không xóa lẻ** | Có lịch sử đầy đủ, **đọc lại (replay)** được |
| **Append-only** | Chỉ thêm vào **cuối** | Ghi tuần tự trên đĩa → **rất nhanh** |
| **Đọc không xóa** | Consumer đọc xong, event **vẫn còn** | Nhiều consumer đọc cùng topic; consumer mới đọc lại từ đầu được |

> [!question] Khác queue truyền thống chỗ nào?
> Queue truyền thống: đọc xong (ack) là **message biến mất**. Kafka: message ở lại tới khi hết **retention** (vd tutorial cấu hình `KAFKA_LOG_RETENTION_HOURS: 168` = 7 ngày). Mỗi consumer tự nhớ **mình đã đọc tới offset nào**.

---

## 3. Topic được lưu ở đâu? — Partition & Offset (slide 16)

- Một **topic** gồm **một hoặc nhiều partition**.
- Các partition nằm trên **các node (broker) khác nhau** của cluster.
- **Offset** của event đầu tiên là **0**, và **tăng đơn điệu** (monotonically).
- Dữ liệu cũ có thể đẩy sang **tiered storage** (AWS S3, Google Cloud Storage).

```mermaid
flowchart TB
    subgraph CL["Kafka Cluster — topic account-deposits"]
        subgraph BR1["Broker 1"]
            P0["partition 0<br/>[0][1]"]
        end
        subgraph BR2["Broker 2"]
            P1["partition 1<br/>[0][1][2][3]"]
        end
        subgraph BR3["Broker 3"]
            P2["partition 2<br/>[0][1][2]"]
            P4["partition 4<br/>[0][1][2][3]"]
        end
        subgraph BR4["Broker 4"]
            P3["partition 3<br/>[0][1][2][3][4]"]
        end
    end
    CL --> TS[("☁️ Tiered storage<br/>S3 / GCS")]
    style CL fill:#f4f6f7,stroke:#34495e,color:#1a1a1a
```

> [!warning] Diễn giải lại câu "One event → multiple partitions at the same time"
> Một event được ghi vào **đúng MỘT partition** (chọn theo `hash(key) % số partition`, hoặc chia vòng nếu không có key). Cái "nhiều nơi cùng lúc" là **bản sao (replica)** của partition đó trên các broker khác để chống mất dữ liệu. Còn **nhiều event khác nhau** thì được ghi **song song** vào nhiều partition → đó là cách Kafka scale.

### Key quyết định partition → quyết định thứ tự

```mermaid
flowchart LR
    E1["key = order-123<br/>OrderCreated"] --> H{"hash(key) % 3"}
    E2["key = order-123<br/>OrderPaid"] --> H
    E3["key = order-777<br/>OrderCreated"] --> H
    H -->|"= 1"| PA["partition 1:<br/>order-123 Created → Paid ✅ đúng thứ tự"]
    H -->|"= 2"| PB["partition 2:<br/>order-777 Created"]
    style PA fill:#1E8449,stroke:#145A32,color:#ffffff
```

> [!important] Quy tắc thứ tự
> Kafka đảm bảo thứ tự **trong một partition**, **không** đảm bảo thứ tự **giữa các partition**. Muốn các event của cùng một đơn hàng đúng thứ tự → dùng **cùng key** (vd `orderId`).

---

## 4. Phân biệt rõ: Topic (logic) vs Partition (vật lý)

> [!question] Hiểu nhầm hay gặp
> "Partition giống vùng nhớ, topic là cái gì đó bao ngoài?" → **Gần đúng nhưng cần chỉnh**: partition **không phải RAM**, mà là **file log trên đĩa**. Topic thì **không chứa dữ liệu**, nó chỉ là **cái tên** để gom nhóm.

### 4.1 Topic = cái tên logic

**Topic** là một **tên logic** để gom các event **cùng loại**:
- topic `orders`: mọi event về đơn hàng (`OrderCreated`, `OrderPaid`…)
- topic `payments`: mọi event về thanh toán
- topic `account-deposits`: mọi event nạp tiền

Producer nói "*gửi vào topic `orders`*", consumer nói "*tôi subscribe topic `orders`*". Topic giống **tên bảng trong database** hoặc **tên một kênh**: nó trả lời câu hỏi event **thuộc loại gì**, chưa nói event **nằm ở đâu**.

### 4.2 Partition = chỗ lưu dữ liệu thật

Mỗi topic được chia thành **N partition**. Mỗi partition là một **file log append-only nằm trên đĩa** của một broker, nên tắt máy dữ liệu **vẫn còn**. Trên broker sẽ thấy các thư mục kiểu:

```
/kafka-logs/orders-0/   ← partition 0 của topic orders
/kafka-logs/orders-1/   ← partition 1
/kafka-logs/orders-2/   ← partition 2
```

So với database thì partition giống **shard**: một bảng lớn được cắt thành nhiều mảnh, mỗi mảnh nằm trên một máy khác nhau.

```mermaid
flowchart TB
    T["🏷️ Topic: orders<br/>(chỉ là TÊN, logic)"]
    T --> P0["📁 Partition 0 — Broker 1<br/>[0][1][2][3]"]
    T --> P1["📁 Partition 1 — Broker 2<br/>[0][1][2]"]
    T --> P2["📁 Partition 2 — Broker 3<br/>[0][1][2][3][4]"]
    P0 -.- N["Mỗi partition đánh offset RIÊNG, đều bắt đầu từ 0"]
    style T fill:#d6eaf8,stroke:#2e86c1,color:#1a1a1a
    style N fill:#fdebd0,stroke:#e67e22,color:#1a1a1a
```

> [!example] Ví dụ đời thường: siêu thị
> - **Topic** = "quầy thanh toán" (khái niệm chung).
> - **Partition** = **các làn thu ngân** cụ thể.
> - **Event** = một khách, và mỗi khách chỉ đứng ở **một làn**.
> - Trong **cùng một làn** có thứ tự trước sau rõ ràng; giữa **các làn khác nhau** thì không so được ai trước ai.
> - Mở thêm làn thì phục vụ được nhiều khách hơn cùng lúc → đó là cách Kafka **scale**.

### 4.3 Event vào partition nào?

| Trường hợp | Cách chọn partition | Hệ quả |
|---|---|---|
| Event **có key** | `hash(key) % số_partition` | Cùng key thì **luôn** vào cùng partition, nên các event đó **giữ được thứ tự** |
| Event **không có key** | Kafka tự rải: round-robin, hoặc *sticky* (gom một lô vào một partition rồi chuyển sang partition khác) | Tải chia đều, nhưng **không có thứ tự** giữa các event |
| Producer **chỉ định thẳng** | Ghi vào đúng partition số X | Ít dùng, khi cần kiểm soát thủ công |

**Ví dụ** với 3 partition:
- `key = "order-123"` → `hash % 3 = 1` → partition 1. Cả `OrderCreated` lẫn `OrderPaid` của đơn này đều vào partition 1, nên **đúng thứ tự** ✅
- `key = "order-777"` → `hash % 3 = 2` → partition 2.

> [!danger] Bẫy: tăng số partition làm vỡ thứ tự theo key
> Giả sử đang có 3 partition, `order-123` nằm ở partition 1. Sau đó tăng lên **4 partition** thì `hash("order-123") % 4` có thể ra **3**:
> - Event **cũ** của `order-123` vẫn nằm ở partition 1.
> - Event **mới** của `order-123` chạy sang partition 3.
> - Consumer có thể đọc event mới **trước** event cũ, tức là thứ tự theo key bị phá.
>
> 👉 Nên **chọn số partition hợp lý ngay từ đầu** (dự trù cho tải tương lai). Kafka cho phép **tăng** nhưng **không cho giảm** số partition.

### 4.4 Tóm tắt 4 khái niệm

| Khái niệm | Bản chất | Câu hỏi nó trả lời |
|---|---|---|
| **Topic** | Tên logic, nhóm event cùng loại | Event này **thuộc loại gì**? |
| **Partition** | File log thật trên đĩa của một broker | Event này **nằm ở đâu**? |
| **Key** | Thông tin để chọn partition | Event này vào **partition nào**? |
| **Offset** | Số thứ tự trong **một** partition | Event này là **cái thứ mấy** trong partition đó? |

## 🔗 Liên kết kiến thức
- Partition là đơn vị để scale consumer → [[w7/07-kafka/04-kafka-scaling|Kafka Scaling]]
- Event không phải database entity (anti-pattern) → [[terms/01-anti-patterns|Anti-patterns]]
- Giống ý tưởng sharding dữ liệu → [[w5/01-overview#4. Kiến trúc Dữ liệu Bổ sung (Database Sharding)|W5 – Database Sharding]]
