---
tags: [design-pattern, gof, structural-pattern, w5]
aliases: [Facade, Facade Pattern]
pattern-group: Structural
---
# 🏛️ Facade Pattern

> [!abstract] TL;DR
> **Facade** cung cấp **một interface đơn giản, cấp cao** ("mặt tiền") cho một **hệ thống con phức tạp** gồm nhiều class. Client chỉ cần gọi `placeOrder()` thay vì tự điều phối kho, thanh toán, vận chuyển, email… — giúp **che giấu độ phức tạp** và **giảm coupling** giữa client và subsystem.

**Điều hướng:** [[w5/00-index|🏠 W5 Index]] · [[w5/01-overview|📘 Overview]] · [[w5/02-structural-patterns/00-index|🧱 Structural Patterns]] · ← Prev [[w5/02-structural-patterns/04-decorator|Decorator]] · Next → [[w5/02-structural-patterns/06-flyweight|Flyweight]]

---

## 1. Overview — Định nghĩa & Phân loại

| Thuộc tính | Nội dung |
|---|---|
| **Định nghĩa** | Cung cấp một giao diện thống nhất, cấp cao cho một tập các interface trong hệ thống con, giúp hệ thống con dễ sử dụng hơn. |
| **Tên khác** | — |
| **Nhóm (GoF)** | Structural — tổ chức cách các class/object ghép lại với nhau |
| **Phạm vi** | Object (Facade giữ tham chiếu tới nhiều object của subsystem và điều phối chúng) |
| **Từ khóa nhận diện** | "Hệ thống con phức tạp", "thư viện có quá nhiều class", "client chỉ cần vài chức năng", "một điểm vào (entry point)", "chia hệ thống thành các layer/module" |

```mermaid
%%{init: {"theme": "base", "themeVariables": {"git0": "#2C3E50", "gitBranchLabel0": "#ffffff", "cScale0": "#1F618D", "cScaleLabel0": "#ffffff", "cScale1": "#1E8449", "cScaleLabel1": "#ffffff", "cScale2": "#935116", "cScaleLabel2": "#ffffff", "cScale3": "#922B21", "cScaleLabel3": "#ffffff", "cScale4": "#6C3483", "cScaleLabel4": "#ffffff", "cScale5": "#117A65", "cScaleLabel5": "#ffffff", "cScale6": "#A04000", "cScaleLabel6": "#ffffff", "cScale7": "#1A5276", "cScaleLabel7": "#ffffff", "cScale8": "#7D6608", "cScaleLabel8": "#ffffff", "cScale9": "#4A235A", "cScaleLabel9": "#ffffff", "cScale10": "#0E6655", "cScaleLabel10": "#ffffff", "cScale11": "#2C3E50", "cScaleLabel11": "#ffffff"}}}%%
mindmap
  root((Design Patterns GoF))
    Creational
    Structural
      Adapter
      Bridge
      Composite
      Decorator
      [⭐ Facade]
      Flyweight
      Proxy
    Behavioral
```

---

## 2. Problem — Vấn đề

Để đặt một đơn hàng, controller của bạn phải tự gọi: `InventoryService.reserve()`, `PaymentService.charge()`, `ShippingService.createShipment()`, `NotificationService.sendEmail()` — **đúng thứ tự**, xử lý lỗi từng bước.

- Logic điều phối bị **lặp lại** ở web controller, mobile API, admin tool…
- Client **phụ thuộc chặt** vào chi tiết của 4 service → đổi một service là phải sửa khắp nơi.
- Người mới đọc code khó hiểu "đặt hàng" thực sự gồm những gì.

```mermaid
flowchart LR
    W["🌐 Web Controller"]
    M["📱 Mobile API"]
    I["📦 Inventory"]
    P["💳 Payment"]
    S["🚚 Shipping"]
    N["✉️ Notification"]
    W --> I & P & S & N
    M --> I & P & S & N

    style W fill:#fadbd8,stroke:#c0392b,color:#1a1a1a
    style M fill:#fadbd8,stroke:#c0392b,color:#1a1a1a
```

---

## 3. Solution — Giải pháp

1. Tạo class **`OrderFacade`** với một method cấp cao `placeOrder(productId, qty, email)`.
2. Facade **biết** subsystem nào cần gọi, theo thứ tự nào, và cách xử lý kết quả.
3. Client chỉ phụ thuộc vào Facade. Subsystem **vẫn có thể được dùng trực tiếp** khi cần tính năng nâng cao.

```mermaid
sequenceDiagram
    autonumber
    participant C as Client
    participant F as OrderFacade
    participant I as Inventory
    participant P as Payment
    participant S as Shipping
    participant N as Notification

    C->>F: placeOrder("P01", 2, "a@x.com")
    F->>I: reserve("P01", 2)
    F->>P: charge(200000)
    P-->>F: paymentId
    F->>S: createShipment("P01")
    S-->>F: trackingCode
    F->>N: sendEmail("a@x.com", trackingCode)
    F-->>C: trackingCode
```

> [!tip] Ý tưởng cốt lõi
> Facade **không thêm chức năng mới** — nó chỉ **gom & điều phối** những gì đã có. Hãy giữ Facade mỏng; nếu nó phình to, tách thành nhiều Facade nhỏ để tránh biến nó thành **God Object**.

---

## 4. Real-world Analogy — Minh họa đời thực

Gọi điện **đặt hàng qua tổng đài**: nhân viên tổng đài là "mặt tiền" của cửa hàng. Bạn chỉ nói "tôi muốn mua X giao tới Y" — nhân viên lo kiểm kho, thanh toán, gọi shipper. Bạn **không cần biết** cửa hàng có bao nhiêu phòng ban.

```mermaid
flowchart LR
    K["🧑 Khách hàng"] --> T["☎️ Tổng đài viên"]
    T --> K1["Kho"]
    T --> K2["Kế toán"]
    T --> K3["Giao hàng"]

    K -.tương ứng.-> CL["Client"]
    T -.tương ứng.-> FA["Facade"]
    K2 -.tương ứng.-> SU["Subsystem classes"]

    style T fill:#fdebd0,stroke:#e67e22,stroke-width:2px,color:#1a1a1a
    style FA fill:#fdebd0,stroke:#e67e22,color:#1a1a1a
```

---

## 5. Structure — Cấu trúc

### 5.1 Class Diagram

```mermaid
classDiagram
    direction LR
    class Client
    class OrderFacade {
        -InventoryService inventory
        -PaymentService payment
        -ShippingService shipping
        -NotificationService notifier
        +placeOrder(productId, qty, email) String
    }
    class InventoryService {
        +reserve(productId, qty)
    }
    class PaymentService {
        +charge(amount) String
    }
    class ShippingService {
        +createShipment(productId) String
    }
    class NotificationService {
        +sendEmail(to, msg)
    }

    Client --> OrderFacade : chỉ biết Facade
    OrderFacade --> InventoryService
    OrderFacade --> PaymentService
    OrderFacade --> ShippingService
    OrderFacade --> NotificationService
```

### 5.2 Vai trò các thành phần

| Thành phần | Vai trò | Trong ví dụ |
|---|---|---|
| **Facade** | Cung cấp API đơn giản, điều phối subsystem | `OrderFacade` |
| **Additional Facade** (tùy chọn) | Tách bớt trách nhiệm để Facade chính không phình to | `RefundFacade` |
| **Subsystem classes** | Làm việc thật; **không biết** Facade tồn tại | `InventoryService`, `PaymentService`, … |
| **Client** | Dùng Facade thay vì gọi trực tiếp subsystem | `OrderController` |

### 5.3 Facade ở mức kiến trúc

```mermaid
flowchart TB
    subgraph Clients
        WEB["🌐 Web"]
        MOB["📱 Mobile"]
    end
    GW["🚪 API Gateway<br/>(Facade cho cả hệ thống)"]
    subgraph Services["Microservices / Modules"]
        OS["Order Service"]
        PS["Payment Service"]
        SS["Shipping Service"]
    end
    WEB --> GW
    MOB --> GW
    GW --> OS & PS & SS
    style GW fill:#fdebd0,stroke:#e67e22,stroke-width:2px,color:#1a1a1a
```

---

## 6. Code mẫu (Java)

```java
// 1. Subsystem — các service phức tạp
class InventoryService {
    void reserve(String productId, int qty) {
        System.out.println("Reserved " + qty + " x " + productId);
    }
}
class PaymentService {
    String charge(long amount) {
        System.out.println("Charged " + amount);
        return "pay_01";
    }
}
class ShippingService {
    String createShipment(String productId) {
        System.out.println("Shipment created");
        return "TRK-777";
    }
}
class NotificationService {
    void sendEmail(String to, String msg) {
        System.out.println("Email to " + to + ": " + msg);
    }
}

// 2. Facade — một method cấp cao
class OrderFacade {
    private final InventoryService inventory = new InventoryService();
    private final PaymentService payment = new PaymentService();
    private final ShippingService shipping = new ShippingService();
    private final NotificationService notifier = new NotificationService();

    String placeOrder(String productId, int qty, String email) {
        inventory.reserve(productId, qty);
        payment.charge(qty * 100_000L);
        String tracking = shipping.createShipment(productId);
        notifier.sendEmail(email, "Your order " + tracking);
        return tracking;
    }
}

// 3. Client — chỉ một dòng
public class Main {
    public static void main(String[] args) {
        new OrderFacade().placeOrder("P01", 2, "a@x.com");
        // Output:
        // Reserved 2 x P01
        // Charged 200000
        // Shipment created
        // Email to a@x.com: Your order TRK-777
    }
}
```

---

## 7. Đánh giá & Liên kết kiến thức

| ✅ Ưu điểm | ❌ Nhược điểm |
|---|---|
| **Che giấu độ phức tạp**, client code ngắn gọn, dễ đọc | Facade dễ phình thành **God Object** gắn với mọi class |
| **Weak coupling:** client không phụ thuộc chi tiết subsystem → dễ thay đổi/thay thế subsystem | Có thể che mất tính năng nâng cao nếu client bị buộc chỉ dùng Facade |
| Tạo **điểm vào rõ ràng** cho mỗi layer/module | Thêm một tầng gián tiếp |

```chart
type: radar
labels: [Phổ biến, Dễ hiểu, Linh hoạt, Giảm coupling, Ít phức tạp]
series:
  - title: Facade
    data: [5, 5, 3, 4, 5]
width: 55%
beginAtZero: true
```

```mermaid
flowchart LR
    FA((Facade))
    FA -- "đơn giản hóa CẢ subsystem vs bọc 1 object" --- AD[["Adapter"]]
    FA -- "client → subsystem (1 chiều)<br/>vs component ↔ component" --- ME[["Mediator"]]
    FA -- "thường chỉ cần 1 instance" --- SI[["Singleton"]]
    FA -- "cũng đứng trước object khác" --- PR[["Proxy"]]
    FA -. "áp dụng ở mức kiến trúc" .-> GW["API Gateway /<br/>Module public interface"]
```

**Liên kết kiến thức:**
- [[w2/06-backend-architecture-style|W2 – Backend Styles]]: **API Gateway** là Facade ở quy mô hệ thống — một điểm vào duy nhất che giấu nhiều microservice; trong **modular monolith**, **external interface** của mỗi module (chỉ lộ vài method + DTO) cũng chính là một Facade.
- [[w2/01-n-tier-architecture|W2 – N-tier]]: **Service layer** đóng vai trò Facade cho tầng Presentation, che giấu Repository/DB phía dưới.
- [[w2/03-microservice-architecture/02-microservice-architecture|W2 – Microservices]]: BFF / API composition gom nhiều lời gọi service thành một response cho client.
- [[w3/02-modularizing-react-applications|W3 – Modularizing React]]: custom hook / service module gom nhiều lời gọi API thành một hàm đơn giản cho component.
- So sánh: [[w5/02-structural-patterns/01-adapter|Adapter]] · [[w5/02-structural-patterns/07-proxy|Proxy]] · [[w5/03-behavioral-patterns/04-mediator|Mediator]]

## 🔗 Liên kết kiến thức
- [[knowledge/w5/02-structural-patterns/00-index|Mục lục thư mục]]
