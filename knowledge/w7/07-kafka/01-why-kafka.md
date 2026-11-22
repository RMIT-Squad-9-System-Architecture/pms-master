---
tags: [w7, kafka, microservices, rest]
aliases: [Why Kafka, REST vs Kafka]
---
# 🤔 Vì sao cần Kafka? — REST vs Messaging

> [!abstract] TL;DR
> REST giữa 2 service thì **đơn giản và tốt**. Nhưng khi **một sự kiện** (đơn hàng đã thanh toán) cần **báo cho nhiều service**, REST bắt Order MS phải **gọi lần lượt từng service** → chậm, dễ lỗi, coupling chặt, khó scale. Kafka đổi cách nghĩ: Order MS **ghi 1 message vào topic** rồi đi; các service khác **tự đọc khi sẵn sàng**, và **message chưa đọc không bị mất**.

**Điều hướng:** [[w7/00-index|🏠 W7]] · [[w7/07-kafka/00-index|📂 Kafka]] · Next → [[w7/07-kafka/02-kafka-architecture|Kafka Architecture]]

> 📄 Slide nguồn: In-class trang 2–4.

---

## 1. Microservice qua REST API — trường hợp đơn giản (slide 2)

```mermaid
sequenceDiagram
    participant O as Order MS
    participant U as User MS
    O->>U: GET /user/203
    activate O
    U-->>O: { id: 203, name: "Abi" }
    deactivate O
```

| ✅ Ưu điểm của REST | Giải thích |
|---|---|
| Simple to setup | Chỉ cần HTTP client |
| Reuse REST endpoints | Endpoint cho frontend dùng lại được |
| try/catch thẳng trên Request/Response | Lỗi trả về ngay, dễ xử lý |
| Thêm dữ liệu qua Cookies, Headers | Auth token, trace id… |
| Mã hóa qua HTTPS | Bảo mật sẵn |
| Lọc request đáng tin | Kiểm tra token/IP |

> REST = **transient synchronous** (kiểu (f), giống RPC) → [[w7/03-rpc|RPC]].

---

## 2. REST khi scale — vấn đề xuất hiện (slide 3)

Kịch bản: khách mua hàng online ở siêu thị. Sau khi **thanh toán thành công**, Order MS phải báo cho **Statistics**, **Logistics**, **Warehouse**.

```mermaid
sequenceDiagram
    autonumber
    participant O as Order MS
    participant S as Statistics
    participant L as Logistics MS
    participant W as Warehouse MS
    O->>S: POST /stat/order/123
    activate O
    S-->>O: 200
    O->>L: POST /logi/order/123
    L-->>O: 200
    O->>W: POST /prod/reduce/1
    W--xO: 💥 timeout
    deactivate O
    Note over O: Đơn đã thanh toán nhưng kho chưa trừ?<br/>Retry? Rollback? Ai lo?
```

| ❌ Vấn đề | Giải thích dễ hiểu |
|---|---|
| **Concurrent requests** → phức tạp multi-threading | Gọi song song cho nhanh thì phải quản lý thread, gộp kết quả, xử lý lỗi từng nhánh |
| **Sequential requests** → chậm | Gọi lần lượt thì tổng thời gian = cộng dồn |
| **Latency**: handshake, network hops, request dở dang | Mỗi call mở kết nối, đi qua gateway… |
| **Tốn kém**: TCP connection + headers + JSON + cookies | Overhead lớn cho mỗi lần gọi |
| Mỗi MS cần **Service Discovery, Rate Limiting, Authorization** | Order MS phải biết địa chỉ & quyền của từng service |
| **Rate limiting** → request vượt ngưỡng **bị bỏ** | Lúc cao điểm, sự kiện bị mất |
| **Không dễ scale Producer & Consumer** | Thêm service mới = sửa code Order MS |

```chart
type: bar
labels: [1 consumer, 3 consumers, 5 consumers, 10 consumers]
series:
  - title: Số request Order MS phải tự gửi — REST
    data: [1, 3, 5, 10]
  - title: Số message Order MS phải gửi — Kafka
    data: [1, 1, 1, 1]
width: 70%
beginAtZero: true
```
> Với REST, chi phí và rủi ro của Order MS **tăng theo số service cần báo**. Với Kafka, Order MS **luôn chỉ ghi 1 message**.

---

## 3. Kafka Messaging — giải pháp (slide 4)

```mermaid
flowchart LR
    O["🛒 Order MS"] -->|"1 message<br/>{ id: 123, custId: c045,<br/>total: 221.25, items: [...] }"| T[("🧾 Topic<br/>process.order.v1")]
    T --> S["📊 Statistics"]
    T --> L["🚚 Logistics MS"]
    T --> W["🏬 Warehouse MS"]
    style T fill:#922B21,stroke:#641E16,color:#ffffff
    style O fill:#1F618D,stroke:#154360,color:#ffffff
```

| ✅ Lợi ích | Nghĩa |
|---|---|
| **One message → multiple services** | Ghi 1 lần, nhiều service cùng đọc |
| **Recipient consumes when available** | Consumer bận/tắt? Đọc sau cũng được (**persistent async**) |
| **Unread messages are not lost** | Message nằm trong topic tới hết thời gian lưu (retention) |

```mermaid
sequenceDiagram
    participant O as Order MS
    participant K as 🧾 Kafka topic
    participant W as Warehouse MS
    Note over W: 💤 đang deploy lại
    O->>K: publish(order 123)
    Note left of O: trả 200 cho khách NGAY
    Note over W: … 2 phút sau khởi động lại
    W->>K: poll()
    K-->>W: order 123 (vẫn còn nguyên)
    W->>W: trừ tồn kho
```

## 4. So sánh nhanh

```chart
type: radar
labels: [Dễ setup, Có kết quả ngay, Chịu lỗi khi consumer tắt, Loose coupling, Scale producer & consumer, Thêm consumer không sửa producer]
series:
  - title: REST
    data: [5, 5, 1, 2, 2, 1]
  - title: Kafka
    data: [2, 1, 5, 5, 5, 5]
width: 65%
beginAtZero: true
```

> [!tip] Không phải chọn một bỏ một
> Dùng **REST** khi cần **câu trả lời ngay** (lấy thông tin user để hiển thị). Dùng **Kafka** khi cần **báo một sự kiện đã xảy ra** cho nhiều bên (order paid → kho, giao hàng, thống kê).

## 🔗 Liên kết kiến thức
- Lý thuyết: REST = transient sync (f); Kafka = persistent async (a) → [[w7/02-types-of-communications/07-comparison-6-types|So sánh 6 kiểu]]
- Phiên bản in-process của ý tưởng này → [[w2/07-eda-event-driven-architecture|W2 – EDA]]
