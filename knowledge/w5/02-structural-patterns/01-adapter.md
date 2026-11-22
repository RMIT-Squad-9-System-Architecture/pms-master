---
tags: [design-pattern, gof, structural-pattern, w5]
aliases: [Adapter, Wrapper, Adapter Pattern]
pattern-group: Structural
---
# 🔌 Adapter Pattern

> [!abstract] TL;DR
> **Adapter** là một "bộ chuyển đổi" bọc quanh một object có interface **không tương thích**, để client có thể dùng nó thông qua interface mà client **đã quen thuộc** — không cần sửa code của client lẫn code của object gốc.

**Điều hướng:** [[w5/00-index|🏠 W5 Index]] · [[w5/01-overview|📘 Overview]] · [[w5/02-structural-patterns/00-index|🧱 Structural Patterns]] · Next → [[w5/02-structural-patterns/02-bridge|Bridge]]

---

## 1. Overview — Định nghĩa & Phân loại

| Thuộc tính | Nội dung |
|---|---|
| **Định nghĩa** | Chuyển đổi interface của một class thành một interface khác mà client mong đợi. Adapter giúp các class vốn không thể làm việc cùng nhau (do lệch interface) có thể cộng tác. |
| **Tên khác** | Wrapper |
| **Nhóm (GoF)** | Structural — tổ chức cách các class/object ghép lại với nhau |
| **Phạm vi** | Cả **Object Adapter** (dùng composition – phổ biến) và **Class Adapter** (dùng đa kế thừa – ít dùng trong Java) |
| **Từ khóa nhận diện** | "Thư viện bên thứ 3", "legacy code", "định dạng dữ liệu khác nhau", "không được sửa source gốc" |

```mermaid
%%{init: {"theme": "base", "themeVariables": {"git0": "#2C3E50", "gitBranchLabel0": "#ffffff", "cScale0": "#1F618D", "cScaleLabel0": "#ffffff", "cScale1": "#1E8449", "cScaleLabel1": "#ffffff", "cScale2": "#935116", "cScaleLabel2": "#ffffff", "cScale3": "#922B21", "cScaleLabel3": "#ffffff", "cScale4": "#6C3483", "cScaleLabel4": "#ffffff", "cScale5": "#117A65", "cScaleLabel5": "#ffffff", "cScale6": "#A04000", "cScaleLabel6": "#ffffff", "cScale7": "#1A5276", "cScaleLabel7": "#ffffff", "cScale8": "#7D6608", "cScaleLabel8": "#ffffff", "cScale9": "#4A235A", "cScaleLabel9": "#ffffff", "cScale10": "#0E6655", "cScaleLabel10": "#ffffff", "cScale11": "#2C3E50", "cScaleLabel11": "#ffffff"}}}%%
mindmap
  root((Design Patterns GoF))
    Creational
    Structural
      [⭐ Adapter]
      Bridge
      Composite
      Decorator
      Facade
      Flyweight
      Proxy
    Behavioral
```

---

## 2. Problem — Vấn đề

Ứng dụng của bạn đã có sẵn interface `PaymentProcessor.pay(amountVnd)` và **hàng trăm chỗ** gọi nó. Nay công ty muốn tích hợp cổng thanh toán của bên thứ 3 (`StripeApi`) — nhưng thư viện này lại có method `charge(cents, currency)` hoàn toàn khác. Bạn:

- **Không thể** sửa thư viện của bên thứ 3 (không có quyền / sẽ bị ghi đè khi update).
- **Không muốn** sửa hàng trăm chỗ trong code client (rủi ro cao, vi phạm Open/Closed).

```mermaid
flowchart LR
    Client["🧑‍💻 Client code<br/>gọi pay(amountVnd)"]
    Stripe["💳 StripeApi<br/>charge(cents, currency)"]
    Client -- "❌ Interface không khớp" --x Stripe

    style Client fill:#d6eaf8,stroke:#2980b9,color:#1a1a1a
    style Stripe fill:#fadbd8,stroke:#c0392b,color:#1a1a1a
```

---

## 3. Solution — Giải pháp

Tạo một class **Adapter** đứng giữa:
1. Adapter **implement** interface mà client mong đợi (`PaymentProcessor`).
2. Adapter **giữ tham chiếu** tới object cần chuyển đổi (`StripeApi`) — gọi là *Adaptee*.
3. Khi client gọi `pay()`, Adapter **dịch** tham số (VND → cents + currency) rồi gọi `charge()` của Adaptee.

```mermaid
sequenceDiagram
    autonumber
    participant C as Client
    participant A as StripeAdapter
    participant S as StripeApi (Adaptee)

    C->>A: pay(250000 VND)
    Note right of A: Dịch dữ liệu:<br/>VND → USD cents
    A->>S: charge(1000, "USD")
    S-->>A: chargeId
    A-->>C: true (thành công)
```

> [!tip] Ý tưởng cốt lõi
> Client chỉ biết **interface của mình**. Mọi sự "lệch pha" được gói gọn trong **một chỗ duy nhất** là Adapter → khi đổi sang PayPal, chỉ cần viết thêm `PaypalAdapter`.

---

## 4. Real-world Analogy — Minh họa đời thực

Bạn mang laptop (phích cắm **chân dẹt kiểu Mỹ**) sang Úc (ổ cắm **chân chữ V**). Bạn không đập ổ cắm khách sạn, cũng không cắt dây laptop — bạn mua **một cục chuyển đổi (travel adapter)**.

```mermaid
flowchart LR
    Laptop["💻 Laptop<br/>(phích Mỹ)"] --> Plug["🔌 Travel Adapter"] --> Socket["🔋 Ổ cắm Úc"]

    Laptop -.tương ứng.-> C["Client"]
    Plug -.tương ứng.-> AD["Adapter"]
    Socket -.tương ứng.-> AE["Adaptee"]

    style Plug fill:#fdebd0,stroke:#e67e22,stroke-width:2px,color:#1a1a1a
    style AD fill:#fdebd0,stroke:#e67e22,color:#1a1a1a
```

---

## 5. Structure — Cấu trúc

### 5.1 Class Diagram (Object Adapter)

```mermaid
classDiagram
    direction LR
    class Client
    class PaymentProcessor {
        <<interface>>
        +pay(amountVnd) boolean
    }
    class StripeAdapter {
        -StripeApi stripe
        +pay(amountVnd) boolean
    }
    class StripeApi {
        +charge(cents, currency) String
    }

    Client --> PaymentProcessor : sử dụng
    PaymentProcessor <|.. StripeAdapter : implements
    StripeAdapter o--> StripeApi : wraps (adaptee)
```

### 5.2 Vai trò các thành phần

| Thành phần | Vai trò | Trong ví dụ |
|---|---|---|
| **Client** | Chứa business logic, chỉ làm việc với Target interface | `CheckoutService` |
| **Target** | Interface mà client mong đợi | `PaymentProcessor` |
| **Adaptee** | Class hữu ích nhưng interface không tương thích | `StripeApi` |
| **Adapter** | Implement Target, bọc Adaptee, dịch lời gọi | `StripeAdapter` |

### 5.3 Object Adapter vs Class Adapter

```mermaid
flowchart TB
    subgraph OA["Object Adapter (composition)"]
        A1[Adapter] -- "has-a" --> B1[Adaptee]
    end
    subgraph CA["Class Adapter (inheritance)"]
        A2[Adapter] -- "is-a" --> B2[Adaptee]
    end
    style OA fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
    style CA fill:#fef9e7,stroke:#f1c40f,color:#1a1a1a
```

---

## 6. Code mẫu (Java)

```java
// 1. Target — interface mà client đã dùng
interface PaymentProcessor {
    boolean pay(long amountVnd);
}

// 2. Adaptee — thư viện bên thứ 3, KHÔNG sửa được
class StripeApi {
    public String charge(long cents, String currency) {
        System.out.println("Stripe charged " + cents + " " + currency);
        return "ch_123";
    }
}

// 3. Adapter — dịch Target -> Adaptee
class StripeAdapter implements PaymentProcessor {
    private static final long VND_PER_USD = 25_000;
    private final StripeApi stripe;

    StripeAdapter(StripeApi stripe) { this.stripe = stripe; }

    @Override
    public boolean pay(long amountVnd) {
        long cents = amountVnd * 100 / VND_PER_USD;   // chuyển đổi dữ liệu
        return stripe.charge(cents, "USD") != null;
    }
}

// 4. Client — không hề biết Stripe tồn tại
public class Main {
    public static void main(String[] args) {
        PaymentProcessor processor = new StripeAdapter(new StripeApi());
        processor.pay(250_000);   // Output: Stripe charged 1000 USD
    }
}
```

---

## 7. Đánh giá & Liên kết kiến thức

| ✅ Ưu điểm | ❌ Nhược điểm |
|---|---|
| **Single Responsibility:** tách phần chuyển đổi dữ liệu khỏi business logic | Tăng số lượng class/interface |
| **Open/Closed:** thêm adapter mới mà không sửa client | Đôi khi sửa thẳng service cho khớp lại đơn giản hơn |

```chart
type: radar
labels: [Phổ biến, Dễ hiểu, Linh hoạt, Giảm coupling, Ít phức tạp]
series:
  - title: Adapter
    data: [5, 5, 3, 4, 4]
width: 55%
beginAtZero: true
```

```mermaid
flowchart LR
    AD((Adapter))
    AD -- "đổi interface của 1 object" --- F[["Facade<br/>(đơn giản hóa cả hệ thống)"]]
    AD -- "cùng là wrapper" --- D[["Decorator<br/>(giữ interface, thêm hành vi)"]]
    AD -- "cùng là wrapper" --- P[["Proxy<br/>(giữ interface, kiểm soát truy cập)"]]
    AD -. "áp dụng ở mức kiến trúc" .-> ACL["Anti-Corruption Layer"]
```

**Liên kết kiến thức:**
- [[w3/02-modularizing-react-applications|W3 – Modularizing React]]: tầng **Network Fetcher / Anti-Corruption Layer** chính là Adapter ở quy mô kiến trúc — chuyển JSON thô từ API thành Domain Object.
- [[w2/06-backend-architecture-style|W2 – Backend Styles]]: dùng **DTO** + interface giữa các module là một dạng "adapter" chặn rò rỉ model nội bộ.
- So sánh: [[w5/02-structural-patterns/05-facade|Facade]] · [[w5/02-structural-patterns/04-decorator|Decorator]] · [[w5/02-structural-patterns/07-proxy|Proxy]]

## 🔗 Liên kết kiến thức
- [[knowledge/w5/02-structural-patterns/00-index|Mục lục thư mục]]
