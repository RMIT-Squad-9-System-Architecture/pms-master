---
tags: [w7, communication, api-gateway, traffic]
aliases: [North-South Traffic, East-West Traffic, North-South vs East-West, Luồng bắc-nam và đông-tây]
---
# 🧭 North–South vs East–West — chọn cơ chế giao tiếp theo luồng traffic

> [!abstract] TL;DR
> - **North–South (Bắc–Nam)** = client bên ngoài → hệ thống. Đi qua **API Gateway** — biên giới tin cậy. Mặc định: **REST/HTTPS**; realtime thì **WebSocket/SSE**.
> - **East–West (Đông–Tây)** = service ↔ service trong mạng nội bộ. **Không đi vòng qua Gateway**; tìm nhau bằng **Service Discovery**, rồi gọi **REST/gRPC** (cần kết quả ngay) hoặc bắn **event/queue** qua broker (không cần ngay).
> - Chốt một câu: **N–S trả lời "khách vào hệ thống bằng cửa nào?", E–W trả lời "các service phối hợp với nhau thế nào?"** Circuit Breaker bảo vệ **cả hai**; SAGA chỉ tồn tại ở **E–W**.

**Điều hướng:** [[w7/00-index|🏠 W7]] · ← [[w7/08-c4-communication-cheat-sheet|🧭 C4 Cheat Sheet]] · Next → [[w8/00-index|W8]]

> 📌 Note này là **mô hình tư duy** (chia 2 luồng). Bảng "tình huống nào chọn gì" chi tiết vẫn ở [[w7/08-c4-communication-cheat-sheet|Always-go cheat sheet]].

---

## 1. Hai luồng traffic là gì?

- **North–South**: trục **dọc** trên sơ đồ mạng — client (browser, mobile, đối tác) ở "phía bắc", data center ở "phía nam". Mọi request **từ ngoài vào** đều qua **một cửa**: API Gateway.
- **East–West**: trục **ngang** — service nói chuyện với service **bên trong** hệ thống. Không qua Gateway; địa chỉ lấy từ **Service Discovery**.

```mermaid
flowchart LR
    EXT["🌍 Client bên ngoài<br/>web · mobile · đối tác"] -- "NORTH–SOUTH<br/>REST/HTTPS · WebSocket" --> GW["🚪 API Gateway"]

    subgraph CORE["Mạng nội bộ — EAST–WEST"]
        O["🛒 Order Service"]
        U["👤 User Service"]
        P["💳 Payment Service"]
        I["📦 Inventory Service"]
        K[["🧾 Kafka"]]
        S["🚚 Shipping Service"]
        O -- "REST/gRPC" --> P
        O -- "REST/gRPC" --> I
        O -. "publish OrderPaid" .-> K
        K -. "consume" .-> S
    end

    GW -- "route /orders" --> O
    GW -- "route /users" --> U

    style GW fill:#935116,stroke:#6E2C00,color:#ffffff
    style EXT fill:#d6eaf8,stroke:#2980b9,color:#1a1a1a
    style K fill:#922B21,stroke:#641E16,color:#ffffff
    style CORE fill:#f8f9f9,stroke:#95a5a6,color:#1a1a1a
```

| Tiêu chí | 🧭 North–South | ↔️ East–West |
|---|---|---|
| Ai gọi ai | Client ngoài → hệ thống | Service ↔ service |
| Đi qua Gateway? | ✅ Luôn | ❌ Thường **không** |
| Biên giới tin cậy | Public ↔ private | Bên trong mạng nội bộ |
| Ai biết địa chỉ? | Client chỉ biết domain của Gateway | Service tra **Service Discovery** (Eureka/Consul) |
| Mục tiêu chính | Bảo mật, rate limit, ổn định cho client | Ghép nghiệp vụ, nhất quán dữ liệu |
| Pattern tiêu biểu | Gateway, **BFF**, auth, circuit breaker | RPC/event, **SAGA**, circuit breaker |

> [!warning] Đừng nhầm "Gateway routing" với "service gọi nhau"
> Gateway chỉ là **hop đầu tiên**. Sau đó Order Service vẫn gọi trực tiếp Payment/Inventory — đó là **E–W**, không quay lại Gateway. Xem [[w8/04-circuit-breaker/01-why-circuit-breaker|chuỗi cascading failure]]: `Gateway → Order → Payment`.

---

## 2. Chọn cơ chế cho North–South

**Mặc định: REST/JSON trên HTTPS, đi qua API Gateway.** Chỉ đổi khi kiểu tương tác của client khác đi.

| Nhu cầu của client | ✅ Chọn | Vì sao |
|---|---|---|
| CRUD, query thông thường | **REST/JSON/HTTPS** | Phổ quát, cache được, qua firewall dễ, tooling nhiều |
| Server đẩy dữ liệu **1 chiều** (trạng thái đơn, live score) | **SSE** | Nhẹ hơn WebSocket, tự reconnect |
| Tương tác **2 chiều** realtime (chat, game, cùng sửa file) | **WebSocket** | Giữ kết nối, độ trễ thấp |
| Một màn hình cần dữ liệu từ **nhiều service** | **BFF / aggregation ở Gateway** | Giảm round-trip cho mobile, che topology |
| Upload/download file lớn | **Pre-signed URL** (S3/Blob) | Không đẩy file qua Gateway |
| Video/audio | **HLS/DASH qua CDN** | Gateway không phù hợp để stream |
| Đối tác B2B | REST + API key/OAuth + **webhook** | Chuẩn de-facto, dễ tích hợp |

Gateway gánh các việc **cross-cutting** ([[w6/02-api-gateway/01-api-gateway-model|W6 – API Gateway]]):

- **Routing** theo path/host, **load balancing** giữa các instance.
- **AuthN/AuthZ**, TLS termination, **rate limiting**, caching.
- **Circuit breaker** theo từng route.
- **Observability**: access log, trace id, metrics.

> [!danger] Bẫy N–S
> - Client gọi **thẳng** service hoặc thẳng Kafka/RabbitMQ → lộ hạ tầng, không auth/rate-limit được.
> - Cho service nội bộ gọi **vòng qua Gateway** → thêm 1 hop, Gateway thành **bottleneck/SPOF** cho cả traffic nội bộ.

---

## 3. Chọn cơ chế cho East–West

**Mặc định: REST + Service Discovery cho query cần kết quả ngay; Kafka cho sự kiện; Queue cho job nặng.**

```mermaid
flowchart TB
    Q1{"Cần kết quả NGAY<br/>để trả cho user?"}
    Q1 -- "Có" --> Q2{"Gọi rất nhiều /<br/>cần streaming?"}
    Q2 -- "Không" --> REST["🌐 REST/JSON<br/>+ discovery + timeout + CB"]
    Q2 -- "Có" --> GRPC["⚡ gRPC<br/>HTTP/2 · protobuf"]

    Q1 -- "Không" --> Q3{"1 sự kiện cho NHIỀU bên<br/>hoặc cần replay?"}
    Q3 -- "Có" --> KAFKA["🧾 Kafka topic<br/>pub/sub · event log"]
    Q3 -- "Không" --> Q4{"1 việc cho 1 worker,<br/>cần retry / DLQ?"}
    Q4 -- "Có" --> QUEUE["📬 Queue<br/>RabbitMQ / SQS"]
    Q4 -- "Không" --> ASYNC["📨 Async nhẹ<br/>fire-and-forget"]

    style REST fill:#1F618D,stroke:#154360,color:#ffffff
    style GRPC fill:#1F618D,stroke:#154360,color:#ffffff
    style KAFKA fill:#1E8449,stroke:#145A32,color:#ffffff
    style QUEUE fill:#935116,stroke:#6E2C00,color:#ffffff
    style ASYNC fill:#d6eaf8,stroke:#2980b9,color:#1a1a1a
```

| Cơ chế | Chọn khi | Đánh đổi |
|---|---|---|
| **REST/JSON** | Query/command đơn giản, cần kết quả ngay, team đa ngôn ngữ | Chatty, overhead JSON, không streaming |
| **gRPC** | Gọi nội bộ tần suất cao, cần nhanh/nhỏ, streaming 2 chiều | Khó debug bằng mắt, ít hỗ trợ browser, cần quản lý `.proto` |
| **Kafka (pub/sub)** | Sự kiện đã xảy ra, nhiều consumer, cần replay/audit | Eventual consistency, khó trace, phải idempotent |
| **Queue (RabbitMQ/SQS)** | Giao **1 việc** cho **1 worker**, cần retry/DLQ | Không replay lịch sử, không fan-out |
| **Service Discovery + client-side LB** | Instance lên/xuống liên tục (K8s, autoscaling) | Phải có registry khỏe; cấu hình `lb://` đúng |
| **Service mesh** (Istio/Linkerd) | Nhiều service, cần mTLS/retry/tracing **không sửa code** | Thêm sidecar, độ phức tạp vận hành |

Mọi call E–W nên có **bộ tối thiểu** sau (nếu thiếu, lỗi sẽ lan thành cascading failure):

- **Timeout** ngắn hơn SLA của caller.
- **Retry + exponential backoff** — chỉ với thao tác **idempotent** (hoặc kèm idempotency key).
- **Circuit breaker** cho từng dependency (xem §5.1).
- **Bulkhead** (giới hạn thread pool/connection pool) để 1 dependency chết không kéo hết tài nguyên.
- **Trace id** xuyên service để debug chuỗi gọi.

---

## 4. Chốt nhanh: 4 câu hỏi

| # | Câu hỏi | Nếu **Có** | Nếu **Không** |
|---|---|---|---|
| 1 | Request đi từ **ngoài** vào hệ thống? | **N–S**: qua Gateway, REST/HTTPS | **E–W**: discovery + gọi nội bộ |
| 2 | Cần **kết quả ngay** để trả cho user? | Sync: **REST** (hoặc **gRPC**) | Async: **Kafka / Queue** |
| 3 | **Nhiều bên** quan tâm / cần replay lịch sử? | **Kafka topic** (pub/sub) | **Queue** (1 việc → 1 worker) |
| 4 | Server phải **đẩy realtime** xuống client? | **WebSocket / SSE** | REST thường |

> [!tip] Mẹo nhớ
> **N–S = cửa chính có bảo vệ.** **E–W = hành lang nội bộ, đi thẳng, nhưng phải có biển chỉ đường (discovery) và cầu dao (circuit breaker).**

---

## 5. Circuit Breaker & SAGA nằm ở đâu?

### 5.1 Circuit Breaker — bảo vệ **cả hai** luồng

Circuit breaker chỉ "nhìn thấy" đúng cái call mà nó bọc. Vì vậy:

- **N–S**: đặt ở **Gateway**, mỗi route một breaker (tutorial W8: `lb://BIRD-SERVICE`).
- **E–W**: đặt **trong service**, mỗi dependency downstream một breaker (Resilience4J `@CircuitBreaker`).

```mermaid
flowchart LR
    C["📱 Client"] --> GW["🚪 API Gateway<br/>CB #1 — route /orders"]
    GW --> O["🛒 Order Service<br/>CB #2 — gọi Payment"]
    O --> P["💳 Payment Service<br/>💀 chết / treo"]
    style GW fill:#935116,stroke:#6E2C00,color:#ffffff
    style O fill:#d6eaf8,stroke:#2980b9,color:#1a1a1a
    style P fill:#922B21,stroke:#641E16,color:#ffffff
```

| Breaker | Bảo vệ ai | Nếu thiếu |
|---|---|---|
| **CB #1 ở Gateway** | Client khỏi chờ Order | Client bị treo theo Order |
| **CB #2 trong Order** | Order khỏi chờ Payment | Order giữ thread chờ Payment → hết thread → Gateway cũng chết (cascading) |

> Vì thế câu "đã có Gateway rồi thì không cần breaker trong service" là **sai**. Chi tiết: [[w8/04-circuit-breaker/02-circuit-breaker-states|3 trạng thái]] · [[w8/04-circuit-breaker/03-pros-and-cons|Pros & Cons]].

### 5.2 SAGA — chỉ tồn tại ở **E–W**

SAGA giải quyết **nhất quán dữ liệu qua nhiều DB của nhiều service** ⇒ bản chất là chuyện **service ↔ service**, không phải chuyện client ↔ gateway.

- Client vẫn gọi **N–S sync** (REST), nhưng SAGA chạy **E–W async** và trả kết quả **sau** → cần countermeasure: (a) response event, (b) polling, (c) socket, (d) semantic lock ([[w8/03-saga/03-saga-countermeasures|SAGA Countermeasures]]).
- **Choreography** = các service nghe event của nhau qua **Kafka** (không có chỉ huy).
- **Orchestration** = orchestrator gửi **command** cho từng service. Orchestrator có thể nằm sau Gateway, nhưng các bước SAGA vẫn là **E–W**.

| Pattern | Luồng | Bảo vệ điều gì | Cơ chế đi kèm |
|---|---|---|---|
| **API Gateway** | N–S | Cửa vào, auth, rate limit | Reverse proxy, BFF |
| **Service Discovery** | E–W | Tìm địa chỉ instance động | Registry (Eureka/Consul) |
| **Circuit Breaker** | **Cả hai** | Lỗi/timeout của **một** dependency | Proxy + bộ đếm lỗi |
| **SAGA** | **E–W** | Nhất quán dữ liệu qua nhiều DB | Event/command + compensating transaction |

> [!note] Một câu phân biệt
> **Gateway không phải service bus.** Nó không điều phối nghiệp vụ; nghiệp vụ phân tán (SAGA) diễn ra giữa các service, còn Gateway chỉ mở/đóng cửa cho client.

---

## 6. Bẫy thường gặp

| ❌ Đừng làm | Vì sao | ✅ Thay bằng |
|---|---|---|
| Cho service gọi nhau **vòng qua Gateway** | Thêm hop, Gateway thành bottleneck/SPOF | Gọi trực tiếp qua discovery (`lb://`) |
| Cho client gọi thẳng service/broker | Lộ topology, không auth/rate-limit | Chỉ mở API Gateway |
| Dùng **chuỗi REST đồng bộ** cho nghiệp vụ nhiều bước | Một service chậm → cả chuỗi chết, latency cộng dồn | Event-driven (Kafka) + SAGA |
| Chỉ đặt circuit breaker ở Gateway | Service nội bộ vẫn chết vì chờ downstream | Breaker ở cả 2 phía |
| Dùng Kafka cho **query cần ngay** | Phức tạp, chậm hơn REST | REST/gRPC + timeout |
| Coi SAGA là việc của Gateway | Gateway không giữ transaction, không compensate được | SAGA ở tầng service (E–W) |

## 🔗 Liên kết kiến thức
- Chọn cơ chế theo tình huống cụ thể → [[w7/08-c4-communication-cheat-sheet|Always-go cheat sheet]]
- 6 kiểu giao tiếp (a–f) → [[w7/02-types-of-communications/07-comparison-6-types|So sánh 6 kiểu]]
- RPC = transient sync → [[w7/03-rpc|W7 – RPC]]
- Message queue / pub-sub → [[w7/04-message-oriented-communication/01-mom-and-message-queuing|W7 – Message Queuing]] · [[w7/07-kafka/00-index|W7 – Kafka]]
- API Gateway & Service Discovery → [[w6/02-api-gateway/00-index|W6 – API Gateway]] · [[w6/03-service-discovery-pattern/00-index|W6 – Service Discovery]]
- Circuit Breaker → [[w8/04-circuit-breaker/00-index|W8 – Circuit Breaker]]
- SAGA → [[w8/03-saga/00-index|W8 – SAGA]]
