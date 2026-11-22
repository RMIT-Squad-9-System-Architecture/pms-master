---
tags: [w7, kafka, architecture]
aliases: [Kafka Architecture, Compute Layer, Storage Layer]
---
# 🏗️ Kafka hoạt động thế nào? — Compute Layer & Storage Layer

> [!abstract] TL;DR
> Kafka chia làm **2 tầng**:
> - **Storage Layer** = **Kafka Cluster** gồm nhiều **broker**, lưu event dạng log, **phân tán** để scale.
> - **Compute Layer** = các **API** để app đọc/ghi/xử lý event: **Producer API, Consumer API, Kafka Streams API, ksqlDB**, và **Kafka Connect** để nối với DB/hệ thống ngoài.

**Điều hướng:** [[w7/00-index|🏠 W7]] · [[w7/07-kafka/00-index|📂 Kafka]] · ← [[w7/07-kafka/01-why-kafka|Why Kafka]] · Next → [[w7/07-kafka/03-events-topics-partitions|Events, Topics, Partitions]]

> 📄 Slide nguồn: In-class trang 9–13 (hình từ *The Fundamentals of Apache Kafka Architecture* – Confluent).

---

## 1. Bức tranh tổng thể

```mermaid
flowchart TB
    subgraph COMPUTE["🧠 COMPUTE LAYER"]
        KSQL["ksqlDB<br/>xử lý event bằng cú pháp giống SQL"]
        KS["Kafka Streams API"]
        API["Producer API · Consumer API<br/>(Java…)"]
        KSQL --- KS --- API
    end
    subgraph CONNECT["🔌 Kafka Connect"]
        SRC["Source connector<br/>DB / cloud → Kafka"]
        SNK["Sink connector<br/>Kafka → DB / cloud"]
    end
    subgraph STORAGE["💾 STORAGE LAYER — Kafka Cluster"]
        B1["Broker"]
        B2["Broker"]
        B3["Broker"]
        B4["Broker"]
    end
    PAPP["📱 App tạo event<br/>(Producer API)"] --> STORAGE
    STORAGE --> CAPP["📱 App đọc & xử lý event<br/>(Consumer API)"]
    EXT1[("DB / Cloud BÊN NGOÀI<br/>vd: MySQL của 1 service")] --> SRC --> STORAGE
    STORAGE --> SNK --> EXT2[("DB / Cloud BÊN NGOÀI<br/>vd: Elasticsearch, S3")]
    COMPUTE <--> STORAGE
    style COMPUTE fill:#eaf2f8,stroke:#3498db,color:#1a1a1a
    style STORAGE fill:#fdedec,stroke:#e74c3c,color:#1a1a1a
    style CONNECT fill:#fef9e7,stroke:#f1c40f,color:#1a1a1a
```

> [!warning] Đọc sơ đồ này dễ nhầm!
> - Hai ô **`DB / Cloud`** là **database bên ngoài** (DB riêng của các service, hoặc hệ thống như Elasticsearch, S3). Chúng **không phải** nơi Kafka cất dữ liệu.
> - Nơi Kafka thật sự lưu dữ liệu là các ô **Broker** trong Storage Layer.
> - Mọi mũi tên đều do **phía app/connector chủ động** kết nối tới Kafka. Kafka **không tự gọi** ai cả (xem [[#5. Kafka có "nói chuyện" với service không?|mục 5]]).

---

## 2. Storage Layer (slide 10)

- Lưu **brokers, events, logs** và các dữ liệu khác của Kafka.
- Thiết kế là **hệ thống phân tán** → thêm broker để **scale theo nhu cầu**.

> [!info] Broker là gì?
> Một **server Kafka**. Cluster = nhiều broker. Mỗi broker giữ **một số partition** của các topic → dữ liệu và tải được **chia đều** cho nhiều máy.

### Kafka lưu dữ liệu như thế nào?

- Mỗi event được **ghi nối đuôi** (append-only) vào cuối một file log trên **đĩa cứng** của broker. Mỗi event có một số thứ tự gọi là **offset** (0, 1, 2, …).
- Event **không bị sửa** và **không bị xoá khi đã đọc**. Kafka chỉ xoá event khi hết **thời hạn lưu (retention)**, ví dụ 7 ngày, hoặc khi log vượt dung lượng cấu hình.
- Vì event vẫn còn sau khi đọc nên:
  - **nhiều consumer** cùng đọc được một event (mỗi consumer tự nhớ offset của mình);
  - có thể **đọc lại (replay)** từ offset cũ, ví dụ khi sửa bug xong muốn xử lý lại dữ liệu.

```text
topic "orders" (1 partition), lưu trên đĩa của broker:

offset:  0              1               2              3
       [Created #41] [Paid #41]  [Created #42]  [Paid #42]   ← event mới ghi vào cuối
                         ▲                          ▲
             Email MS đang đọc tới đây    Warehouse MS đang đọc tới đây
```

> [!tip] Khác với hàng đợi truyền thống
> Ở RabbitMQ/SQS, message thường **bị xoá ngay khi consumer xác nhận (ack)**. Kafka thì **giữ lại**, nên nó giống một **cuốn nhật ký sự kiện** hơn là một cái hàng đợi. So sánh chi tiết ở [[w7/07-kafka/06-kafka-vs-rabbitmq-vs-sqs|Kafka vs RabbitMQ vs SQS]].

---

## 3. Compute Layer (slide 11–13)

| Thành phần | Vai trò | Ví dụ dùng |
|---|---|---|
| **Producer API** | App **ghi (publish)** event vào storage layer | Order MS gửi `OrderPaid` |
| **Consumer API** | App **đọc (subscribe)** event từ storage layer | Warehouse MS đọc `OrderPaid` |
| **Kafka Connect – Source** | **Import** dữ liệu từ hệ thống ngoài vào Kafka | Bắt thay đổi từ MySQL đẩy vào topic |
| **Kafka Connect – Sink** | **Export** message từ Kafka ra hệ thống ngoài | Đổ topic vào Elasticsearch |
| **Kafka Streams API** | Thư viện Java xử lý stream (lọc, gộp, join) | Đếm số đơn mỗi phút |
| **ksqlDB** | Xử lý event bằng **cú pháp giống SQL** | `SELECT * FROM orders WHERE total > 100 EMIT CHANGES;` |

> [!warning] Lỗi nhỏ trong slide
> - Slide 11 ghi *"Consumer API: **Publish** Events into the Storage Layer"* → đúng ra là **đọc (consume)** event **từ** storage layer.
> - Slide 12 gọi cả hai bên là *"Source Connector"* → bên export đúng tên là **Sink Connector**.

```mermaid
flowchart LR
    P["Producer API"] -- "write" --> K[("Kafka")]
    K -- "read" --> C["Consumer API"]
    DB1[("MySQL")] -- "Source connector" --> K
    K -- "Sink connector" --> DB2[("Elasticsearch")]
    K -- "đọc" --> K2["Streams API / ksqlDB<br/>xử lý stream"]
    K2 -- "ghi kết quả" --> K
    style K fill:#922B21,stroke:#641E16,color:#ffffff
```

---

## 4. Kafka lưu gì? DB lưu gì? (hai nơi lưu khác nhau)

Trong một hệ thống dùng Kafka luôn có **hai loại lưu trữ song song**. Nhầm hai loại này là lý do chính khiến sơ đồ ở trên khó hiểu.

| | 💾 **Kafka (broker)** | 🗄️ **DB của service** (MySQL, Postgres, Elasticsearch…) |
|---|---|---|
| Nằm ở đâu | Trong Kafka Cluster (Storage Layer) | **Ngoài** Kafka, mỗi service có DB riêng |
| Lưu cái gì | **Event**: "chuyện gì **đã xảy ra**" | **Trạng thái hiện tại**: "mọi thứ **bây giờ** đang thế nào" |
| Cách lưu | Append-only log, có offset, không sửa | Bảng/document, insert / update / delete thoải mái |
| Xoá khi nào | Hết thời hạn retention (vd 7 ngày) | Khi app xoá |
| Ví dụ (đơn #42) | `offset 2: OrderCreated #42`<br/>`offset 3: OrderPaid #42` | Bảng `orders`: `id=42, status='PAID'` (chỉ 1 dòng) |
| Dùng để | **Truyền thay đổi** giữa các service, lưu lịch sử | **Truy vấn** nhanh dữ liệu hiện tại |

> [!example] Hình dung đơn giản
> - **DB** giống **số dư tài khoản ngân hàng**: chỉ cho biết bây giờ có bao nhiêu tiền.
> - **Kafka** giống **sao kê giao dịch**: ghi lại từng lần nạp/rút theo thứ tự. Từ sao kê có thể **tính lại** được số dư, nhưng từ số dư thì không biết được lịch sử.

> [!warning] Kafka **không thay thế** DB của service
> Service vẫn cần DB riêng để truy vấn (vd "lấy tất cả đơn của user A"). Kafka không hỗ trợ kiểu truy vấn đó. Kafka chỉ là **đường ống + nhật ký** để các service **biết được thay đổi** của nhau.

---

## 5. Kafka có "nói chuyện" với service không?

**Không.** Kafka là bên **bị động**, giống một **bảng tin / kho chứa**:

- Kafka **không bao giờ tự gọi** (push) tới service nào.
- **Producer** (service gửi) **chủ động kết nối** tới Kafka và **đẩy** event vào topic.
- **Consumer** (service nhận) **chủ động kéo (poll)** event từ Kafka về, đọc theo tốc độ của chính nó, và **tự nhớ offset** đã đọc tới đâu.
- Producer và consumer **không biết nhau**. Chúng chỉ cùng biết **tên topic**.

### Ví dụ: shop online, khách thanh toán đơn #42

```mermaid
sequenceDiagram
    participant O as Order MS (Producer)
    participant ODB as MySQL của Order
    participant K as Kafka (topic "orders")
    participant W as Warehouse MS (Consumer)
    participant E as Email MS (Consumer)

    O->>ODB: (1) UPDATE orders SET status='PAID' WHERE id=42
    O->>K: (2) produce "OrderPaid #42"
    Note over K: Ghi vào cuối log, offset 3.<br/>Kafka KHÔNG gọi ai cả.
    W->>K: (3) poll: "có gì mới sau offset 2?"
    K-->>W: OrderPaid #42
    W->>W: trừ tồn kho, ghi DB riêng của Warehouse
    E->>K: (3) poll: "có gì mới sau offset 1?"
    K-->>E: OrderPaid #41, OrderPaid #42
    E->>E: gửi mail cảm ơn
```

Các bước:
1. Order MS cập nhật **DB riêng** của nó (trạng thái hiện tại).
2. Order MS gửi event `OrderPaid #42` vào Kafka. Gửi xong là xong, nó **không chờ** Warehouse hay Email.
3. Warehouse và Email **tự hỏi Kafka** xem có event mới không, mỗi service đọc ở offset của riêng mình.

> [!question] Nếu Warehouse MS bị sập 1 tiếng thì sao?
> Không mất gì cả. Event vẫn **nằm trong Kafka**. Khi Warehouse chạy lại, nó đọc tiếp từ offset cuối cùng đã xử lý. Order MS **không bị ảnh hưởng** vì nó chưa bao giờ gọi trực tiếp Warehouse.

> [!question] Muốn thêm Analytics MS thì sao?
> Chỉ cần cho Analytics MS subscribe vào topic `orders`. **Không phải sửa** Order MS. Nó còn có thể đọc lại từ offset 0 để lấy cả dữ liệu cũ (nếu chưa hết retention).

---

## 6. Kafka Connect: nối Kafka với DB mà không phải viết code

Có những hệ thống **không tự viết code Producer/Consumer được**, ví dụ một MySQL có sẵn, Elasticsearch, S3. **Kafka Connect** là một **tiến trình chạy riêng**, đứng giữa và làm hộ việc đọc/ghi.

| Connector | Hướng | Bản chất | Ví dụ |
|---|---|---|---|
| **Source** | DB → Kafka | Một **Producer viết sẵn** | Theo dõi binlog của MySQL; mỗi lần có dòng bị INSERT/UPDATE/DELETE thì biến thành event đẩy vào topic (kỹ thuật **CDC – Change Data Capture**) |
| **Sink** | Kafka → DB | Một **Consumer viết sẵn** | Đọc topic `orders` rồi ghi vào Elasticsearch để làm chức năng tìm kiếm |

```mermaid
flowchart LR
    DB1[("MySQL<br/>(DB của 1 service)")] -- "binlog thay đổi" --> SC["Source connector<br/>(= producer viết sẵn)"]
    SC -- "produce event" --> K[("Kafka")]
    K -- "poll event" --> SK["Sink connector<br/>(= consumer viết sẵn)"]
    SK -- "ghi document" --> ES[("Elasticsearch")]
    style K fill:#922B21,stroke:#641E16,color:#ffffff
```

> [!note] Ở đây Kafka cũng không tự nói chuyện với DB
> Chính **connector** chủ động đọc DB, chủ động gửi vào Kafka, chủ động kéo từ Kafka ra. Bạn chỉ cần **cấu hình** connector (tên DB, tên topic…), không phải viết code.

---

## 7. Tại sao lại thiết kế như vậy?

| Lý do | Giải thích |
|---|---|
| **Decoupling (giảm phụ thuộc)** | Service không gọi trực tiếp nhau → một service chết không kéo cả hệ thống chết theo. Producer không cần biết ai đang nghe. |
| **Mỗi service một DB riêng** | Nguyên tắc *database per service* của microservices. Kafka là đường ống để chia sẻ **thay đổi** giữa các DB đó mà không cho service đọc thẳng DB của nhau. |
| **Event được giữ lại** | Nhiều consumer cùng đọc; consumer chậm hoặc chết vẫn không mất dữ liệu; có thể **replay**. |
| **Consumer tự kéo (pull)** | Mỗi consumer xử lý theo tốc độ của mình, Kafka không bị "đẩy" quá tải vào service chậm. |
| **Tách Storage và Compute** | Storage (broker) scale bằng cách thêm broker; Compute (app, Streams, ksqlDB) scale riêng bằng cách thêm instance. Hai tầng không ảnh hưởng nhau. |

> [!summary] Ghi nhớ nhanh
> - **Broker** = nơi Kafka lưu **event** (log, append-only, giữ theo retention).
> - **DB trong sơ đồ** = DB **bên ngoài** của service, lưu **trạng thái hiện tại**.
> - **Kafka bị động**: producer **đẩy vào**, consumer **kéo ra**; Kafka không gọi service.
> - **Kafka Connect** = producer/consumer **viết sẵn** để nối Kafka với DB mà không cần code.

## 🔗 Liên kết kiến thức
- Bên trong storage: topic, partition, offset → [[w7/07-kafka/03-events-topics-partitions|Events, Topics, Partitions]]
- Broker trong lý thuyết MOM → [[w7/04-message-oriented-communication/02-message-brokers-and-pub-sub|Message Brokers]]
- Layered architecture (tách compute / storage) → [[w2/01-n-tier-architecture|W2 – N-tier]]
