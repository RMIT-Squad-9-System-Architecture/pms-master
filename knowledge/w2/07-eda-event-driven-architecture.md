---
tags: [architecture-style, event-driven, eda, spring-boot, w2]
aliases: [EDA, Event-Driven Architecture, Kiến trúc hướng sự kiện]
---
# 📣 Event-Driven Architecture (EDA)

> [!abstract] TL;DR
> Service giao tiếp bằng cách **publish** và **consume** event qua một **broker**, thay vì gọi API trực tiếp. Producer không biết consumer là ai → **loose coupling**, dễ mở rộng, lỗi ở consumer không làm hỏng request của client.

**Điều hướng:** [[w2/00-index|🏠 W2 Index]] · ← Prev [[w2/06-backend-architecture-style|Backend Styles]] · Next → [[w3/00-index|W3 Index]]

---

**Event-Driven Architecture (EDA)** - _Kiến trúc hướng sự kiện_ là một mô hình thiết kế hệ thống mà ở đó các dịch vụ giao tiếp với nhau thông qua việc **phát hành (produce)** và **lắng nghe (consume) các sự kiện (events)** thay vì gọi API trực tiếp (synchronous call).

### 1. Cấu trúc và Các thành phần cốt lõi của EDA

Một hệ thống EDA chuẩn mực gồm 3 thành phần chính:

|**Thành phần**|**Vai trò chi tiết trong hệ thống**|**Ví dụ thực tế**|
|---|---|---|
|**1. Event Producer (Nhà phát hành sự kiện)**|Nơi khởi phát hành động. Khi có một sự kiện xảy ra trong nghiệp vụ của nó, nó sẽ tạo ra một gói dữ liệu (Event) và bắn lên hệ thống trung gian.|`OrderService` (Khi khách đặt hàng thành công).|
|**2. Event Broker / Bus (Trục sự kiện trung gian)**|Đóng vai trò như "bưu điện" trung chuyển. Nó nhận sự kiện từ Producer, lưu trữ tạm thời (nếu cần) và phân phối (route) đến đúng những ai cần nghe.|Spring `ApplicationEventPublisher`, Apache Kafka, RabbitMQ, hoặc Azure Service Bus.|
|**3. Event Consumer (Bên tiêu thụ sự kiện)**|Các service/module lắng nghe sự kiện từ Broker. Khi có sự kiện bay đến, nó tự động kích hoạt logic xử lý riêng của mình mà không cần ai gọi trực tiếp.|`ProductService` (Nhận được tin có đơn hàng để tự động trừ tồn kho sản phẩm).|

### 2. Sơ đồ minh họa luồng hoạt động (Mermaid Diagram)

Sơ đồ dưới đây minh họa cách `Order Module` phát sự kiện để `Product Module` lắng nghe mà **không hề có lời gọi hàm trực tiếp nào giữa hai bên** (giải quyết triệt để bài toán phụ thuộc chéo):


```mermaid
graph LR
    A[Order Service <br/> Producer] -->|1. Publish Event: OrderCreatedEvent| B((Event Broker / Bus <br/> Trung gian))
    B -->|2. Broadcast / Route Event| C[Product Service <br/> Consumer]
    B -->|2. Broadcast / Route Event| D[Email Service <br/> Consumer]
    
    style A fill:#4CAF50,stroke:#333,stroke-width:2px,color:#1a1a1a
    style B fill:#FF9800,stroke:#333,stroke-width:2px,color:#1a1a1a
    style C fill:#2196F3,stroke:#333,stroke-width:2px,color:#1a1a1a
    style D fill:#9C27B0,stroke:#333,stroke-width:2px,color:#fff
```

____
### 3. Code Snippet thực tế (Minh họa bằng Spring Boot)
Dưới đây là mã nguồn mô tả cách bạn thiết lập một cơ chế EDA thu nhỏ ngay trong một ứng dụng (Modular Monolith) hoặc mở rộng ra Microservices:
#### Bước 0: Sơ đồ Structure (Minh Họa)
Áp dụng quy tắc phân chia Internal/External, cấu trúc thư mục của `Order Module` sẽ trông như thế này:

```text
order-module/
├── external/          <-- Vùng công khai cho module khác gọi
│   ├── interfaces/    <-- Chứa OrderExternalInterface
│   ├── dtos/          <-- Chứa OrderDTO
│   └── events/        <-- Chứa OrderCreatedEvent 
│
└── internal/          <-- nội bộ chỉ module này được dùng
    ├── controllers/   <-- OrderController (Nhận HTTP Request)
    ├── services/      <-- OrderService (Chứa logic và đóng vai trò Event Producer)
    ├── listeners/     <-- OrderEventListener (Đóng vai trò Event Consumer lắng nghe module khác)
    ├── repositories/  <-- OrderRepository (Tương tác DB)
    └── models/        <-- Order Model (Giấu kín, không lộ ra ngoài)
```

- Layer Call Stack với kiến trúc modules monolith thông thường:
```mermaid
sequenceDiagram
    autonumber
    actor Client
    participant Controller as Controller Layer
    participant Service as Service Layer
    participant Repo as Repository Layer
    participant DB as Database

    Client->>Controller: HTTP POST /order (Push)
    activate Controller
    
    Controller->>Service: processOrder() (Push)
    activate Service
    
    Service->>Repo: save() (Push)
    activate Repo
    
    Repo->>DB: Thực thi SQL (Chờ đợi...)
    activate DB
    
    Note over Controller, DB: Lúc này Call Stack đang chứa 3 hàm.<br/>Nếu DB treo, toàn bộ Stack bị treo theo!
    
    DB-->>Repo: SQL Success (Pop)
    deactivate DB
    
    Repo-->>Service: Return Data (Pop)
    deactivate Repo
    
    Service-->>Controller: Return Result (Pop)
    deactivate Service
    
    Controller-->>Client: HTTP 200 OK (Pop)
    deactivate Controller
    Note over Client, Controller: Call Stack trống. Kết thúc luồng.
```

- Call Stack với sự "Cắt đứt" Call Stack trong Kiến trúc Hướng sự kiện (EDA)
```mermaid
sequenceDiagram
    autonumber
    actor Client
    
    box rgb(230, 245, 230) Call Stack 1 (Order Module)
        participant OC as Order Controller
        participant OS as Order Service
    end
    
    participant Broker as Event Broker
    
    box rgb(230, 240, 255) Call Stack 2 (Product Module)
        participant PL as Product Listener
        participant PS as Product Service
    end

    %% CALL STACK 1
    Client->>OC: HTTP POST /order
    activate OC
    OC->>OS: processOrder()
    activate OS
    OS->>Broker: publish(OrderCreatedEvent)
    
    Note right of OS: Bắn sự kiện xong là trả về ngay,<br/>không đứng đợi Product xử lý!
    
    OS-->>OC: Done
    deactivate OS
    OC-->>Client: HTTP 200 OK
    deactivate OC
    
    Note over Client, OS: --- Call Stack 1 kết thúc. Hủy Stack. ---<br/>Khách hàng đã nhận phản hồi thành công.

    %% CALL STACK 2 (Bất đồng bộ)
    Broker-->>PL: Đẩy OrderCreatedEvent
    activate PL
    Note right of Broker: Bắt đầu một Call Stack hoàn toàn mới<br/>chạy ngầm (Background)
    PL->>PS: updateStock()
    activate PS
    
    Note over PL, PS: Nếu đoạn này bị lỗi Crash (Exception),<br/>nó chỉ phá hủy Call Stack 2.<br/>Khách hàng (Stack 1) không bị ảnh hưởng.
    
    PS-->>PL: Done
    deactivate PS
    deactivate PL
    
    Note over Broker, PS: --- Call Stack 2 kết thúc. Hủy Stack. ---
```


#### Bước 1: Định nghĩa Sự kiện (Event Object)
Sự kiện là một đối tượng dữ liệu mang tính chất thông báo "việc gì đã xảy ra trong quá khứ" (thường đặt tên theo thì quá khứ).

```java
// Đây là Event DTO chứa thông tin tối thiểu cần thiết
public record OrderCreatedEvent(
    Long orderId,
    Long productId,
    int quantityOrdered
) {}
```
____
#### Bước 2: Viết Event Producer (Bên phát hành)

Khi đơn hàng tạo thành công, thay vì gọi sang `ProductService`, `OrderService` chỉ việc "bắn" sự kiện đi qua `ApplicationEventPublisher`.

```java
@Service
public class OrderService {

    @Autowired
    private ApplicationEventPublisher eventPublisher; // Trục trung gian trong Spring

    public void createOrder(Long productId, int quantity) {
        // 1. Xử lý logic lưu Order vào Database của riêng Order Module
        System.out.println("[OrderService] Đã tạo đơn hàng thành công trong DB!");

        // 2. Tạo gói sự kiện thông báo
        OrderCreatedEvent event = new OrderCreatedEvent(999L, productId, quantity);

        // 3. Phát hành sự kiện lên hệ thống (Producer bắn tin)
        eventPublisher.publishEvent(event);
        System.out.println("[OrderService] Đã bắn sự kiện OrderCreatedEvent lên broker!");
    }
}
```

#### Bước 3: Viết Event Consumer (Bên lắng nghe và xử lý)

`ProductService` nằm ở một module/domain hoàn toàn độc lập. Nó chỉ việc lắng nghe sự kiện bằng annotation `@EventListener` để tự cập nhật kho hàng của mình.

```java
@Service
public class ProductService {

    // Lắng nghe sự kiện OrderCreatedEvent do ai đó bắn lên
    @EventListener
    public void handleOrderCreatedEvent(OrderCreatedEvent event) {
        System.out.println("[ProductService] Nhận được sự kiện đơn hàng cho Product ID: " + event.productId());
        
        // Tự động thực hiện logic nghiệp vụ của Product (ví dụ: trừ tồn kho)
        updateStock(event.productId(), event.quantityOrdered());
    }

    private void updateStock(Long productId, int quantity) {
        System.out.println("[ProductService] Đã trừ " + quantity + " sản phẩm ra khỏi kho của Product ID: " + productId);
    }
}
```

### 4. Tóm tắt ưu điểm cốt lõi của cách làm này

- **Loose Coupling (Lỏng lẻo tuyệt đối):** `OrderService` không hề biết `ProductService` là ai, nằm ở đâu hay làm gì. Nó chỉ việc bắn tin lên, ai muốn nghe thì tự bắt lấy.
    
- **Dễ mở rộng (Extensibility):** Sau này nếu bạn muốn thêm tính năng _Gửi email xác nhận_ hoặc _Tích điểm thành viên_ khi mua hàng, bạn chỉ cần viết thêm một Consumer mới lắng nghe `OrderCreatedEvent` mà **không phải sửa một dòng code nào** trong `OrderService`.

---

## 5. EDA vs Gọi trực tiếp (Request/Response)

| Tiêu chí | Gọi trực tiếp (sync) | Event-Driven (async) |
|---|---|---|
| **Coupling** | Producer phải biết consumer (URL, interface) | Producer chỉ biết **event** |
| **Thời gian phản hồi client** | Chờ toàn bộ chuỗi xử lý | Trả về ngay sau khi publish |
| **Lỗi ở downstream** | Lan ngược về client | Cô lập trong call stack của consumer |
| **Thêm tính năng mới** | Sửa producer để gọi thêm | Thêm consumer mới, **không sửa producer** |
| **Nhất quán dữ liệu** | Dễ (cùng transaction) | **Eventual consistency** |
| **Debug / trace** | Dễ | Khó hơn (cần distributed tracing) |

```chart
type: radar
labels: [Loose coupling, Mở rộng, Fault isolation, Dễ debug, Nhất quán tức thì]
series:
  - title: Sync call
    data: [2, 2, 2, 5, 5]
  - title: Event-Driven
    data: [5, 5, 4, 2, 2]
width: 55%
beginAtZero: true
```

> [!warning] Đánh đổi cần nhớ
> - Không có gì đảm bảo event chắc chắn được xử lý → cần retry, dead-letter queue, idempotent consumer.
> - Không dùng **database entity làm event** (lộ chi tiết nội bộ) → xem [[terms/01-anti-patterns|Anti-patterns]].

---

## 🔗 Liên kết kiến thức
- EDA trong bức tranh microservices (MOM: Kafka, Service Bus) → [[w2/03-microservice-architecture/02-microservice-architecture|Microservice Architecture]]
- Cấu trúc `external/internal` của module → [[w2/06-backend-architecture-style#2. Tiến hóa lên Modular Monolith Architecture|Backend Styles §2]]
- Phong cách **Implicit invocation / Publish-Subscribe / Event-based** → [[w3/01-architectural-styles/01-overview#5. Nhóm kiến trúc Gọi ẩn (Implicit Invocation Styles)|W3 – Architectural Styles §5]]
- Design pattern gốc: [[w5/03-behavioral-patterns/06-observer|Observer]] (producer–consumer trong cùng process) · Broker ≈ [[w5/03-behavioral-patterns/04-mediator|Mediator]] · Event là một dạng [[w5/03-behavioral-patterns/02-command|Command]] gửi qua queue
