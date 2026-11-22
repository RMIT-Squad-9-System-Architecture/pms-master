---
tags: [w7, c4-model, communication, cheat-sheet]
aliases: [C4 Communication Cheat Sheet, Always-go communication table, Chọn phương thức giao tiếp khi vẽ C4]
---
# 🧭 Always-go: Tình huống nào chọn phương thức giao tiếp nào khi vẽ C4

> [!abstract] TL;DR — 4 câu "thần chú"
> 1. **Cần câu trả lời NGAY để trả về cho user** → gọi **đồng bộ** (REST/gRPC) → **nét liền**.
> 2. **Báo một sự kiện ĐÃ XẢY RA, nhiều bên quan tâm** → **Kafka topic** (pub/sub) → **nét đứt**.
> 3. **Giao MỘT việc nặng/chậm cho worker làm sau** → **Queue** (RabbitMQ/SQS) → **nét đứt**.
> 4. **Server phải chủ động ĐẨY dữ liệu realtime xuống client** → **WebSocket/SSE**.

**Điều hướng:** [[w7/00-index|🏠 W7]] · ← [[w7/07-kafka/06-kafka-vs-rabbitmq-vs-sqs|Kafka vs RabbitMQ vs SQS]] · Quy ước nét vẽ: [[w1/03-c4-model/c4-08-line-types|C4 – Line types]] · Lý thuyết: [[w7/02-types-of-communications/07-comparison-6-types|6 kiểu giao tiếp]]

---

## 1. Cây quyết định 30 giây

```mermaid
flowchart TB
    START(["Vẽ một mũi tên A → B"]) --> Q0{"B là Database<br/>của chính A?"}
    Q0 -- Có --> DB["🗄️ SQL / JDBC / ORM<br/>━━ nét liền"]
    Q0 -- Không --> Q1{"A cần KẾT QUẢ của B<br/>để trả lời user ngay?"}
    Q1 -- Có --> Q1b{"Gọi từ ngoài vào<br/>hay nội bộ?"}
    Q1b -- "Client → hệ thống" --> REST["🌐 REST HTTPS/JSON<br/>qua API Gateway<br/>━━ nét liền"]
    Q1b -- "Service ↔ service" --> GRPC["⚡ REST hoặc gRPC<br/>+ timeout, circuit breaker<br/>━━ nét liền"]
    Q1 -- Không --> Q2{"Đây là SỰ KIỆN đã xảy ra,<br/>có thể ≥ 2 bên quan tâm?"}
    Q2 -- Có --> KAFKA["🧾 Kafka topic (pub/sub)<br/>┅┅ nét đứt"]
    Q2 -- Không --> Q3{"Là VIỆC cần 1 worker làm,<br/>chậm / cần retry?"}
    Q3 -- Có --> QUEUE["📬 Queue: RabbitMQ / SQS<br/>┅┅ nét đứt"]
    Q3 -- Không --> Q4{"Server đẩy realtime<br/>xuống browser/app?"}
    Q4 -- Có --> WS["🔌 WebSocket / SSE<br/>━━ nét liền + ghi rõ giao thức"]
    Q4 -- Không --> Q5{"Video / audio?"}
    Q5 -- Có --> STR["🎬 Streaming: HLS qua CDN / WebRTC"]
    Q5 -- Không --> OTHER["Xem bảng chi tiết bên dưới"]

    style DB fill:#1F618D,stroke:#154360,color:#ffffff
    style REST fill:#1F618D,stroke:#154360,color:#ffffff
    style GRPC fill:#1F618D,stroke:#154360,color:#ffffff
    style KAFKA fill:#1E8449,stroke:#145A32,color:#ffffff
    style QUEUE fill:#1E8449,stroke:#145A32,color:#ffffff
    style WS fill:#6C3483,stroke:#4A235A,color:#ffffff
    style STR fill:#935116,stroke:#6E2C00,color:#ffffff
```

> 🔵 Xanh dương = đồng bộ (nét liền) · 🟢 Xanh lá = bất đồng bộ qua broker (nét đứt) · 🟣 Tím = realtime push · 🟤 Nâu = media stream

---

## 2. 📋 BẢNG ALWAYS-GO (bảng chính)

### 2.1 Client ↔ Hệ thống

| # | Tình huống | Ví dụ | ✅ Luôn chọn | Kiểu (W7) | Nét C4 | Nhãn mũi tên mẫu |
|---|---|---|---|---|---|---|
| C1 | Người dùng dùng web/app | Customer → Web App | HTTPS | (f) sync | ━━ | `Xem sản phẩm, đặt hàng [HTTPS]` |
| C2 | SPA / Mobile gọi backend | React SPA → API | **REST** JSON/HTTPS **qua API Gateway** | (f) sync | ━━ | `Gọi API [JSON/HTTPS]` |
| C3 | Server cập nhật realtime xuống client (chat, trạng thái đơn, live score) | API → SPA | **WebSocket** (2 chiều) / **SSE** (1 chiều) | transient async | ━━ + ghi giao thức | `Đẩy trạng thái đơn [WebSocket]` |
| C4 | Thông báo khi app đang đóng | Notification → điện thoại | **Push qua hệ thống ngoài** (FCM / APNs) | persistent async | ┅┅ | `Gửi push notification [FCM/HTTPS]` |
| C5 | Upload / tải file lớn | SPA → Object storage | **Pre-signed URL** tới S3/Blob, không đi qua API | (f) sync | ━━ | `Upload ảnh [HTTPS, pre-signed URL]` |
| C6 | Xem video / nghe nhạc | Player → CDN | **HLS/DASH qua CDN**; gọi video 2 chiều dùng **WebRTC** | isochronous stream | ━━ | `Stream video [HLS/HTTPS]` |

### 2.2 Service ↔ Service (bên trong hệ thống)

| # | Tình huống | Ví dụ | ✅ Luôn chọn | Kiểu (W7) | Nét C4 | Nhãn mũi tên mẫu |
|---|---|---|---|---|---|---|
| S1 | Cần **dữ liệu** của service khác để **trả lời ngay** (query) | Order cần tên/địa chỉ User | **REST** (hoặc **gRPC** nếu gọi rất nhiều, cần nhanh) | (f) sync | ━━ | `Lấy thông tin khách [gRPC]` |
| S2 | **Sự kiện đã xảy ra**, nhiều service cần biết | `OrderPaid` → Kho, Giao hàng, Thống kê | **Kafka topic** (pub/sub) | (a) persistent async | ┅┅ | `Publish OrderPaid [Kafka: process.order.v1]` |
| S3 | **Giao việc** chậm/nặng cho **1** worker, cần retry | Gửi email, xuất PDF, resize ảnh | **Queue** — RabbitMQ / SQS | (a) persistent async | ┅┅ | `Gửi job gửi email [RabbitMQ]` |
| S4 | Thêm consumer mới **không được sửa** producer | Thêm Loyalty service nghe `OrderPaid` | **Kafka** (consumer group mới) | (a) | ┅┅ | `Subscribe OrderPaid [Kafka]` |
| S5 | Cần đọc lại **lịch sử** sự kiện / audit / rebuild dữ liệu | Rebuild báo cáo từ đầu năm | **Kafka** (retention dài, replay offset) | (a) | ┅┅ | `Đọc lại order events [Kafka]` |
| S6 | Request cần kết quả nhưng xử lý **lâu** (> vài giây) | Tạo báo cáo lớn | **202 Accepted + job id** rồi client poll/WebSocket; hoặc **request–reply qua Kafka** (correlation id) | async RPC (e) | ━━ trả 202 · ┅┅ phần xử lý | `Yêu cầu tạo báo cáo [HTTPS, 202]` |
| S7 | Giao dịch trải **nhiều service** (đặt hàng → trừ tiền → trừ kho) | Checkout | **Chuỗi event qua Kafka** (Saga), **không** dùng chuỗi REST đồng bộ | (a) | ┅┅ | `Publish PaymentCompleted [Kafka]` |
| S8 | Service tìm địa chỉ service khác | Gateway → Order Service | **Service Discovery** (Eureka/Consul) | — | ┅┅ (hoặc ghi chú) | `Đăng ký & tra cứu địa chỉ [HTTP]` |

### 2.3 Service ↔ Dữ liệu & Hệ thống ngoài

| # | Tình huống | Ví dụ | ✅ Luôn chọn | Kiểu (W7) | Nét C4 | Nhãn mũi tên mẫu |
|---|---|---|---|---|---|---|
| D1 | Service đọc/ghi **DB của chính nó** | Order API → Order DB | **SQL qua JDBC/ORM** (Database per service) | (f) sync | ━━ | `Đọc/ghi đơn hàng [JDBC]` |
| D2 | Cần dữ liệu nằm trong **DB của service khác** | Report cần dữ liệu Order | ❌ Không đọc thẳng DB → gọi **API** (S1) hoặc nghe **event** (S2) | — | — | — |
| D3 | Cache dữ liệu đọc nhiều | Product API → Redis | **Redis** (cache-aside) | (f) sync | ━━ | `Đọc/ghi cache [Redis protocol]` |
| D4 | Đồng bộ dữ liệu sang Search / Data warehouse | Order DB → Elasticsearch | **Kafka Connect / CDC** (source → topic → sink) | (a) | ┅┅ | `Stream thay đổi dữ liệu [Kafka Connect]` |
| D5 | Gọi **cổng thanh toán / API bên thứ 3** | Payment → Stripe/VNPay | **REST HTTPS** để tạo giao dịch **+ Webhook** để nhận kết quả | (f) + callback async | ━━ đi · ┅┅ webhook về | `Tạo thanh toán [HTTPS]` / `Kết quả thanh toán [Webhook]` |
| D6 | Gửi email / SMS cho khách | Notification → SendGrid/Twilio | **Queue nội bộ (S3) → gọi REST** hệ thống ngoài | (a) rồi (f) | ┅┅ rồi ━━ | `Gửi email [HTTPS/SendGrid API]` |
| D7 | Job chạy định kỳ / trao đổi file lô với đối tác | Báo cáo đêm, file đối soát ngân hàng | **Scheduled batch** + file (SFTP / object storage) | batch-sequential | ┅┅ | `Xuất file đối soát hằng đêm [SFTP]` |
| D8 | Gửi log / metrics / trace | Mọi service → monitoring | **OpenTelemetry → Collector** | (c) / (a) | ┅┅ (thường **lược bỏ** khỏi container diagram) | `Gửi telemetry [OTLP]` |
| D9 | Các node trong cluster biết trạng thái nhau | Cassandra, Consul | **Gossip** — do hạ tầng tự lo | gossip | Không vẽ ở mức Container | — |

---

## 3. 🚫 Bảng NEVER — những lựa chọn bị trừ điểm

| ❌ Đừng làm | Vì sao | ✅ Thay bằng |
|---|---|---|
| Frontend (SPA/mobile) **kết nối thẳng Kafka/RabbitMQ** | Lộ hạ tầng, không auth/rate-limit được | SPA → API Gateway (REST) → service publish event |
| Service A **đọc DB của service B** | Phá Database-per-service, coupling ngầm | Gọi API của B hoặc nghe event của B |
| **Chuỗi REST đồng bộ** A → B → C → D cho một nghiệp vụ | Một service chậm/chết → cả chuỗi chết, latency cộng dồn | Event-driven (Kafka) cho phần không cần trả lời ngay |
| Dùng Kafka cho việc **cần câu trả lời ngay** (lấy profile để render trang) | Phức tạp, chậm hơn REST | REST/gRPC |
| Order service **gọi REST lần lượt** Kho, Giao hàng, Thống kê sau khi thanh toán | Đúng ví dụ "REST at scale" trong slide | 1 event `OrderPaid` vào Kafka |
| Client **gọi trực tiếp từng microservice** | Lộ cấu trúc, khó bảo mật | API Gateway |
| Mũi tên **không nhãn**, **2 chiều**, không ghi công nghệ | Sai quy ước C4 | 1 chiều + `động từ + [công nghệ]` |
| Vẽ Kafka như hộp trung tâm mà **không ghi topic** | Không biết ai publish, ai consume cái gì | Ghi tên topic/event trên từng mũi tên |

---

## 4. 🖼️ Ví dụ áp bảng vào một Container diagram

```mermaid
flowchart LR
    U(["👤 Customer"])
    SPA["React SPA<br/>[Container]"]
    GW["API Gateway<br/>[Container: Spring Cloud Gateway]"]
    ORD["Order Service<br/>[Container: Spring Boot]"]
    USR["User Service<br/>[Container: Spring Boot]"]
    K[["Kafka<br/>[Container: topic process.order.v1]"]]
    INV["Inventory Service<br/>[Container]"]
    NOTI["Notification Worker<br/>[Container]"]
    MQ[["RabbitMQ<br/>[Container: email-jobs]"]]
    ODB[("Order DB<br/>[PostgreSQL]")]
    PAY["Payment Provider<br/>[External System]"]
    MAIL["Email Provider<br/>[External System]"]

    U -- "Đặt hàng [HTTPS]" --> SPA
    SPA -- "C2 · Gọi API [JSON/HTTPS]" --> GW
    GW -- "Route /orders [HTTP]" --> ORD
    ORD -- "D1 · Đọc/ghi [JDBC]" --> ODB
    ORD -- "S1 · Lấy địa chỉ [gRPC]" --> USR
    ORD -- "D5 · Tạo thanh toán [HTTPS]" --> PAY
    PAY -. "D5 · Kết quả [Webhook]" .-> ORD
    ORD -. "S2 · Publish OrderPaid [Kafka]" .-> K
    K -. "S2 · OrderPaid" .-> INV
    K -. "S2 · OrderPaid" .-> NOTI
    NOTI -. "S3 · Job gửi email [AMQP]" .-> MQ
    MQ -. "S3 · Lấy job" .-> NOTI
    NOTI -- "D6 · Gửi email [HTTPS]" --> MAIL
    GW -- "C3 · Đẩy trạng thái đơn [WebSocket]" --> SPA

    style K fill:#922B21,stroke:#641E16,color:#ffffff
    style MQ fill:#935116,stroke:#6E2C00,color:#ffffff
    style PAY fill:#7F8C8D,stroke:#566573,color:#1a1a1a
    style MAIL fill:#7F8C8D,stroke:#566573,color:#1a1a1a
```

> Nét liền `──▶` = đồng bộ · nét đứt `┄┄▶` = bất đồng bộ. Mã trên nhãn (C2, S1, D5…) trỏ về dòng tương ứng trong bảng ở mục 2.

---

## 5. ✍️ Công thức ghi nhãn mũi tên

```mermaid
flowchart LR
    A["Động từ + đối tượng"] --> B["[Công nghệ / giao thức]"] --> C["(tùy chọn) tên topic / queue / endpoint"]
    style A fill:#d6eaf8,stroke:#2980b9,color:#1a1a1a
    style B fill:#d5f5e3,stroke:#27ae60,color:#1a1a1a
    style C fill:#fdebd0,stroke:#e67e22,color:#1a1a1a
```

| Loại | Mẫu nhãn |
|---|---|
| REST | `Lấy danh sách sản phẩm [JSON/HTTPS]` |
| gRPC | `Kiểm tra tồn kho [gRPC]` |
| DB | `Đọc/ghi đơn hàng [JDBC/SQL]` |
| Kafka – publish | `Publish OrderPaid [Kafka: process.order.v1]` |
| Kafka – consume | `Consume OrderPaid [Kafka]` |
| Queue | `Gửi job resize ảnh [AMQP: image-jobs]` / `[SQS: image-jobs]` |
| WebSocket | `Đẩy tin nhắn mới [WebSocket]` |
| Webhook | `Báo kết quả thanh toán [Webhook/HTTPS]` |

---

## 6. ✅ Checklist trước khi nộp sơ đồ

- [ ] Mỗi mũi tên đã trả lời được: **A có cần đợi B không?** → chọn nét liền / nét đứt đúng
- [ ] Không có frontend nào nối thẳng broker hay DB
- [ ] Không service nào đọc DB của service khác
- [ ] Sự kiện có ≥ 2 consumer đi qua **Kafka**, không phải chuỗi REST
- [ ] Việc nặng/chậm/gửi email đi qua **queue**
- [ ] Mọi mũi tên có **nhãn + [công nghệ]**, chỉ **1 chiều**
- [ ] Có **legend** giải thích nét liền / nét đứt

## 🔗 Liên kết kiến thức
- Quy ước nét liền / nét đứt → [[w1/03-c4-model/c4-08-line-types|C4 – Line types]] · Container diagram → [[w1/03-c4-model/c4-04-L2-container|C4 – L2 Container]]
- Hiểu lầm khi vẽ C4 → [[w2/04-misconceptions-in-c4-modeling|W2 – C4 Misconceptions]]
- Vì sao REST không đủ khi scale → [[w7/07-kafka/01-why-kafka|Why Kafka]] · Chọn broker → [[w7/07-kafka/06-kafka-vs-rabbitmq-vs-sqs|Kafka vs RabbitMQ vs SQS]]
- API Gateway & Service Discovery → [[w6/00-index|W6]]
- Cheat sheet Lab 1 → [[cheat-sheet/lab-1-cheat-sheet-context-diagrams|Lab 1 – Context diagrams]]
