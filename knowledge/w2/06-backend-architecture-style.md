---
tags: [architecture-style, backend, spring-boot, modular-monolith, microservices, w2]
aliases: [Backend Architecture Styles, W2 In-class]
---
# ⚙️ Backend Architecture Styles (W2 In-class)

> [!abstract] TL;DR
> Lộ trình tiến hóa backend: **Layer-based (N-tier)** → **Modular Monolith** (đóng gói bằng interface + DTO) → **Microservices** (+ API Gateway, Service Discovery, DB per service) → kết hợp **Event-Driven**.

**Điều hướng:** [[w2/00-index|🏠 W2 Index]] · ← Prev [[w2/05-4plus1-view-model|4+1 View Model]] · Next → [[w2/07-eda-event-driven-architecture|EDA]] · 📄 Slide: `learning-materials/w2/In-class/W2 In-Class - Backend Architecture Styles.pdf`

```mermaid
flowchart LR
    A["1️⃣ Layer-based<br/>(N-tier)"] -->|"spaghetti khi<br/>mọi thứ public"| B["2️⃣ Modular<br/>Monolith"]
    B -->|"cần scale &<br/>deploy độc lập"| C["3️⃣ Microservices"]
    C -->|"giảm coupling<br/>đồng bộ"| D["4️⃣ Event-Driven"]
    style A fill:#fdedec,stroke:#e74c3c,color:#1a1a1a
    style B fill:#fef9e7,stroke:#f1c40f,color:#1a1a1a
    style C fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
    style D fill:#eaf2f8,stroke:#3498db,color:#1a1a1a
```

---

## 1. Kiến trúc Phân tầng (N-Tier / Layer-based)

Chia hệ thống thành các tầng chức năng xếp chồng, tầng dưới phục vụ tầng trên. (Lý thuyết chi tiết → [[w2/01-n-tier-architecture|N-tier Architecture]])

| **Tầng** | **Vai trò** | **Ví dụ Spring Boot** |
|---|---|---|
| **Presentation / Web Tier** | Nhận request, trả dữ liệu cho client. | **Controller Layer** (`CustomerController`, `OrderController`, `ProductController`) |
| **Business / Service Tier** | Logic nghiệp vụ, tính toán, điều phối. | **Service Layer** (`CustomerService`, `OrderService`, `ProductService`) |
| **Data / Repository Tier** | Truy xuất DB. | **Repository & Model Layer** (`CustomerRepository`, `Order`, `Product`…) |

![[Pasted image 20261031173721.png|459]]

```mermaid
classDiagram
    direction TB
    class OrderController {
        +createOrder(dto)
    }
    class OrderService {
        +processOrder(dto)
    }
    class OrderRepository {
        +save(order)
    }
    class Order
    OrderController --> OrderService
    OrderService --> OrderRepository
    OrderRepository --> Order
```

**Quy tắc & Vấn đề:**
- **Strict Layering:** Tầng chỉ giao tiếp với tầng liền kề bên dưới.

![[Pasted image 20261031173749.png|657]]

- **Hạn chế:** Khi mọi class đều `public`, rất dễ gọi chéo tầng/chéo nghiệp vụ lung tung → **spaghetti code**, khó bảo trì, kém bảo mật, khó tái sử dụng.

![[Pasted image 20261031173832.png|700]]

```mermaid
flowchart TB
    subgraph C["Controllers"]
        OC[OrderController]
        PC[ProductController]
    end
    subgraph S["Services"]
        OS[OrderService]
        PS[ProductService]
        CS[CustomerService]
    end
    subgraph R["Repositories"]
        OR[OrderRepo]
        PR[ProductRepo]
        CR[CustomerRepo]
    end
    OC --> OS
    PC --> PS
    OS --> OR
    OS -. "❌ gọi chéo" .-> PR
    OS -. "❌ gọi chéo" .-> CS
    PS -. "❌" .-> CR
    PC -. "❌ nhảy cóc" .-> PR
    linkStyle 3,4,5,6 stroke:#e74c3c,stroke-width:2px
```

---

## 2. Tiến hóa lên Modular Monolith Architecture

Gom nhóm code theo **module nghiệp vụ** (chia dọc) thay vì chia ngang theo kỹ thuật. (Bối cảnh tổ chức → [[w2/02-modular-monolith-architecture|Modular Architecture & Teams]])

| **Khái niệm** | **Mô tả chi tiết & Giải pháp kỹ thuật** |
|---|---|
| **Modular Monolith là gì?** | Vẫn **một deployable**, nhưng bên trong chia rạch ròi thành các module độc lập (`Customer`, `Order`, `Product`). |
| **Ưu & Nhược** | • **Ưu:** Deploy đơn giản, giao tiếp nhất quán, cải thiện teamwork, dễ tái sử dụng, **bước đệm lên Microservices**.<br>• **Nhược:** Vẫn có rủi ro **tight coupling** nếu không kiểm soát biên giới module. |
| **Enforce Encapsulation** | • **Interfaces:** định nghĩa phương thức giao tiếp ngoài, ẩn service bên trong.<br>• **DTOs:** chỉ truyền dữ liệu cần thiết thay vì expose cả `Model` (tránh rò rỉ dữ liệu nhạy cảm như sự cố **Vodafone**).<br>• **Internal/External packages:** gói nội bộ vs gói public qua interface. |

```mermaid
flowchart LR
    subgraph OM["📦 Order Module"]
        direction TB
        subgraph OE["external (public)"]
            OI["OrderExternalInterface"]
            ODTO["OrderDTO"]
        end
        subgraph OIN["internal (private)"]
            OSV["OrderService"]
            ORP["OrderRepository"]
            OMD["Order (Model)"]
        end
        OI -.implemented by.-> OSV
    end
    subgraph PM["📦 Product Module"]
        direction TB
        subgraph PE["external (public)"]
            PI["ProductExternalInterface"]
            PDTO["ProductDTO"]
        end
        subgraph PIN["internal (private)"]
            PSV["ProductService"]
            PMD["Product (Model)"]
        end
        PI -.implemented by.-> PSV
    end
    OSV -- "✅ chỉ gọi qua interface,<br/>nhận về DTO" --> PI
    OSV -. "❌ cấm gọi trực tiếp" .-> PSV
    style OE fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
    style PE fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
    style OIN fill:#fdedec,stroke:#e74c3c,color:#1a1a1a
    style PIN fill:#fdedec,stroke:#e74c3c,color:#1a1a1a
```

*Các quy tắc xử lý cross-domain khi chia modular monolith:*

| **Quy tắc** | **Nội dung** | **Mục đích** |
|---|---|---|
| **Giao tiếp qua Interface** | Gọi chéo module tuyệt đối không gọi trực tiếp service class mà phải qua **External Interfaces**. | Ép tính đóng gói, dễ theo dõi ảnh hưởng thay đổi. |
| **Internal vs External Services** | • **Internal:** chỉ phục vụ nội bộ.<br>• **External:** public qua interface. | Phân định rõ quyền truy cập. |
| **DTOs thay vì Model** | Truyền giữa module hoặc trả client chỉ dùng **DTO**. | Tránh lộ cấu trúc DB, chặn **Excessive Data Exposure**. |

> [!tip] Liên hệ Design Patterns
> External Interface của module chính là một [[w5/02-structural-patterns/05-facade|Facade]]; DTO đóng vai trò lớp "dịch" giống [[w5/02-structural-patterns/01-adapter|Adapter]].

---

## 3. Chuyển dịch từ Modular Monolith sang Microservices

Khi cần scale lớn, tách **mỗi module thành một ứng dụng độc lập**. (Chi tiết → [[w2/03-microservice-architecture/02-microservice-architecture|Microservice Architecture]])

| **Đặc điểm** | **Ý nghĩa thực tiễn** |
|---|---|
| **Independently Deployable** | Build, test, deploy độc lập từng service. |
| **Loosely Coupled** | Không phụ thuộc DTO hay Interface nội bộ của nhau (giao tiếp qua API/message). |

```mermaid
flowchart LR
    subgraph MONO["Modular Monolith — 1 JAR"]
        m1[Order] --- m2[Product] --- m3[Customer]
    end
    MONO ==> MS
    subgraph MS["Microservices — 3 JAR"]
        s1["Order Service<br/>:8081"]
        s2["Product Service<br/>:8082"]
        s3["Customer Service<br/>:8083"]
    end
```

---

## 4. Các Thách thức lớn trong Microservices & Giải pháp

Microservices là **Distributed System**, kéo theo các bài toán:

| **Vấn đề** | **Giải pháp** |
|---|---|
| **1. Requesting Multiple Microservices** — Frontend phải nhớ quá nhiều URL/IP, khó bảo mật. | **API Gateway:** một cổng trung tâm; frontend gọi một URL, Gateway lo routing, auth, **rate limiting**. |
| **2. Dynamic IP** — Service reboot trên cloud đổi IP, kết nối đứt. | **Service Discovery:** service tự đăng ký tên + IP; Gateway/client hỏi registry để lấy IP mới nhất. |
| **3. One Database, One Bottleneck** — DB chung nghẽn cổ chai, khó scale riêng. | **Database per Microservice:** tối ưu truy vấn, bảng nhỏ hơn, chặn truy vấn trái phép giữa service. |

![[Pasted image 20261031174823.png]]

![[Pasted image 20261031174848.png]]

![[Pasted image 20261031174922.png]]

```mermaid
sequenceDiagram
    autonumber
    participant FE as Frontend
    participant GW as API Gateway
    participant SD as Service Discovery
    participant OS as Order Service
    participant DB as Order DB

    OS->>SD: register("order-service", 10.0.0.7)
    FE->>GW: GET /api/orders/1
    GW->>SD: lookup("order-service")
    SD-->>GW: 10.0.0.7
    GW->>OS: GET /orders/1
    OS->>DB: SELECT ...
    DB-->>OS: row
    OS-->>GW: OrderDTO
    GW-->>FE: 200 OK
```

---

## 5. Giới thiệu về Event-Driven Architecture (EDA)

Bên cạnh gọi API trực tiếp, **EDA** là phong cách quan trọng trong hệ phân tán. (Chi tiết + code → [[w2/07-eda-event-driven-architecture|EDA]])

| **Thành phần** | **Vai trò** |
|---|---|
| **Event Producers** | Ứng dụng (Mobile, E-commerce, POS) tạo sự kiện từ hành động người dùng. |
| **Event Brokers / Event Mesh** | Tiếp nhận, lọc, định tuyến sự kiện đến các bên đăng ký. |
| **Event Consumers** | Service đăng ký lắng nghe (Tài chính, Kho, CSKH) để phản hồi real-time. |

```mermaid
flowchart LR
    P1["📱 Mobile"] & P2["🛒 E-commerce"] & P3["🏪 POS"] --> B(("Event Mesh"))
    B --> C1["💰 Finance"] & C2["📦 Inventory"] & C3["🎧 Customer Care"]
    style B fill:#fdebd0,stroke:#e67e22,color:#1a1a1a
```

---

## 🔗 Liên kết kiến thức
- [[w2/01-n-tier-architecture|N-tier]] · [[w2/02-modular-monolith-architecture|Modular Architecture]] · [[w2/03-microservice-architecture/01-overview|Microservices]] · [[w2/07-eda-event-driven-architecture|EDA]]
- Áp dụng tương tự ở frontend (layered React) → [[w3/02-modularizing-react-applications|W3 – Modularizing React]]
- Pattern: API Gateway ≈ [[w5/02-structural-patterns/05-facade|Facade]] + [[w5/02-structural-patterns/07-proxy|Proxy]]; Gateway filters ≈ [[w5/03-behavioral-patterns/01-chain-of-responsibility|Chain of Responsibility]]
