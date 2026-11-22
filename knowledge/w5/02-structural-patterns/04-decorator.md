---
tags: [design-pattern, gof, structural-pattern, w5]
aliases: [Decorator, Wrapper, Decorator Pattern]
pattern-group: Structural
---
# 🎁 Decorator Pattern

> [!abstract] TL;DR
> **Decorator** gắn thêm hành vi mới cho một object **lúc runtime** bằng cách **bọc (wrap)** nó trong các object "trang trí" có **cùng interface**. Các lớp bọc có thể **xếp chồng** lên nhau như búp bê Nga — thay thế cho việc tạo hàng loạt subclass bằng kế thừa tĩnh.

**Điều hướng:** [[w5/00-index|🏠 W5 Index]] · [[w5/01-overview|📘 Overview]] · [[w5/02-structural-patterns/00-index|🧱 Structural Patterns]] · ← Prev [[w5/02-structural-patterns/03-composite|Composite]] · Next → [[w5/02-structural-patterns/05-facade|Facade]]

---

## 1. Overview — Định nghĩa & Phân loại

| Thuộc tính | Nội dung |
|---|---|
| **Định nghĩa** | Đính kèm động các trách nhiệm (hành vi) bổ sung cho một object bằng cách đặt nó vào trong các object bọc đặc biệt. Decorator là giải pháp mở rộng linh hoạt thay cho kế thừa. |
| **Tên khác** | Wrapper |
| **Nhóm (GoF)** | Structural — tổ chức cách các class/object ghép lại với nhau |
| **Phạm vi** | Object (composition + cùng interface → có thể bọc lồng nhiều lớp) |
| **Từ khóa nhận diện** | "Thêm tính năng tùy chọn", "kết hợp nhiều tùy chọn", "bùng nổ subclass", "thêm lúc runtime", "logging / caching / encryption / compression bọc quanh", "middleware", "HOC" |

```mermaid
%%{init: {"theme": "base", "themeVariables": {"git0": "#2C3E50", "gitBranchLabel0": "#ffffff", "cScale0": "#1F618D", "cScaleLabel0": "#ffffff", "cScale1": "#1E8449", "cScaleLabel1": "#ffffff", "cScale2": "#935116", "cScaleLabel2": "#ffffff", "cScale3": "#922B21", "cScaleLabel3": "#ffffff", "cScale4": "#6C3483", "cScaleLabel4": "#ffffff", "cScale5": "#117A65", "cScaleLabel5": "#ffffff", "cScale6": "#A04000", "cScaleLabel6": "#ffffff", "cScale7": "#1A5276", "cScaleLabel7": "#ffffff", "cScale8": "#7D6608", "cScaleLabel8": "#ffffff", "cScale9": "#4A235A", "cScaleLabel9": "#ffffff", "cScale10": "#0E6655", "cScaleLabel10": "#ffffff", "cScale11": "#2C3E50", "cScaleLabel11": "#ffffff"}}}%%
mindmap
  root((Design Patterns GoF))
    Creational
    Structural
      Adapter
      Bridge
      Composite
      [⭐ Decorator]
      Facade
      Flyweight
      Proxy
    Behavioral
```

---

## 2. Problem — Vấn đề

Quán cà phê có `Espresso`. Khách có thể thêm **sữa**, **đường**, **kem**… với **bất kỳ tổ hợp nào**, mỗi topping cộng thêm tiền. Nếu dùng kế thừa:

- `EspressoWithMilk`, `EspressoWithSugar`, `EspressoWithMilkAndSugar`, `EspressoWithDoubleMilk`… → **bùng nổ subclass** (2ⁿ tổ hợp).
- Kế thừa là **tĩnh**: không thể thêm/bớt topping lúc runtime theo lựa chọn của khách.
- Java không cho đa kế thừa → không thể "trộn" `WithMilk` và `WithSugar`.

```mermaid
flowchart TB
    E["☕ Espresso"]
    E --> M["EspressoWithMilk"]
    E --> S["EspressoWithSugar"]
    E --> MS["EspressoWithMilkAndSugar"]
    E --> MM["EspressoWithDoubleMilk"]
    E -.-> X["❓ ... 2ⁿ subclass"]

    style E fill:#d6eaf8,stroke:#2980b9,color:#1a1a1a
    style X fill:#fadbd8,stroke:#c0392b,stroke-dasharray: 5 5,color:#1a1a1a
```

---

## 3. Solution — Giải pháp

1. Định nghĩa interface chung `Coffee` (`cost()`, `description()`).
2. `Espresso` là **Concrete Component** — đồ uống gốc.
3. Tạo **Base Decorator** (`CoffeeDecorator`) cũng implement `Coffee` và **giữ tham chiếu** tới một `Coffee` khác (wrappee).
4. Mỗi **Concrete Decorator** (`Milk`, `Sugar`) gọi tới wrappee rồi **thêm hành vi của mình** trước/sau đó.
5. Client tự lắp ráp: `new Sugar(new Milk(new Espresso()))`.

```mermaid
sequenceDiagram
    autonumber
    participant C as Client
    participant S as Sugar
    participant M as Milk
    participant E as Espresso

    C->>S: cost()
    S->>M: cost()
    M->>E: cost()
    E-->>M: 30000
    Note right of M: + 10000 (sữa)
    M-->>S: 40000
    Note right of S: + 5000 (đường)
    S-->>C: 45000
```

> [!tip] Ý tưởng cốt lõi
> Vì Decorator **cũng là một `Coffee`**, nó có thể bọc **một Decorator khác** → xếp chồng không giới hạn. Client không phân biệt được đang cầm đồ uống gốc hay đồ uống đã được "trang trí".

---

## 4. Real-world Analogy — Minh họa đời thực

**Mặc quần áo**: trời lạnh bạn mặc áo len; mưa thì khoác thêm áo mưa bên ngoài. Mỗi lớp áo **thêm một khả năng** (giữ ấm, chống nước) nhưng **không thay đổi con người bạn**, và bạn có thể cởi ra/mặc vào bất cứ lúc nào.

```mermaid
flowchart LR
    P["🧍 Bạn"] --> SW["🧶 Áo len<br/>(+ giữ ấm)"] --> RC["🧥 Áo mưa<br/>(+ chống nước)"]

    P -.tương ứng.-> CC["Concrete Component"]
    SW -.tương ứng.-> D1["Decorator 1"]
    RC -.tương ứng.-> D2["Decorator 2"]

    style SW fill:#fdebd0,stroke:#e67e22,stroke-width:2px,color:#1a1a1a
    style RC fill:#fdebd0,stroke:#e67e22,stroke-width:2px,color:#1a1a1a
    style D1 fill:#fdebd0,stroke:#e67e22,color:#1a1a1a
    style D2 fill:#fdebd0,stroke:#e67e22,color:#1a1a1a
```

---

## 5. Structure — Cấu trúc

### 5.1 Class Diagram

```mermaid
classDiagram
    direction TB
    class Coffee {
        <<interface>>
        +cost() long
        +description() String
    }
    class Espresso {
        +cost() long
        +description() String
    }
    class CoffeeDecorator {
        <<abstract>>
        #Coffee wrappee
        +cost() long
        +description() String
    }
    class Milk {
        +cost() long
        +description() String
    }
    class Sugar {
        +cost() long
        +description() String
    }

    Coffee <|.. Espresso : implements
    Coffee <|.. CoffeeDecorator : implements
    CoffeeDecorator o--> Coffee : wraps
    CoffeeDecorator <|-- Milk : extends
    CoffeeDecorator <|-- Sugar : extends
```

### 5.2 Vai trò các thành phần

| Thành phần | Vai trò | Trong ví dụ |
|---|---|---|
| **Component** | Interface chung cho object gốc và decorator | `Coffee` |
| **Concrete Component** | Object gốc với hành vi cơ bản | `Espresso` |
| **Base Decorator** | Implement Component, giữ tham chiếu tới wrappee, mặc định ủy quyền hết | `CoffeeDecorator` |
| **Concrete Decorator** | Thêm hành vi trước/sau khi gọi wrappee | `Milk`, `Sugar` |
| **Client** | Lắp ráp các lớp bọc theo nhu cầu | `Main` |

### 5.3 Các lớp bọc lồng nhau ("búp bê Nga")

```mermaid
flowchart LR
    subgraph SG["Sugar"]
        subgraph MK["Milk"]
            ES["Espresso"]
        end
    end
    C["Client"] --> SG
    style SG fill:#fef9e7,stroke:#f1c40f,color:#1a1a1a
    style MK fill:#fdebd0,stroke:#e67e22,color:#1a1a1a
    style ES fill:#d6eaf8,stroke:#2980b9,color:#1a1a1a
```

---

## 6. Code mẫu (Java)

```java
// 1. Component
interface Coffee {
    long cost();
    String description();
}

// 2. Concrete Component
class Espresso implements Coffee {
    public long cost() { return 30_000; }
    public String description() { return "Espresso"; }
}

// 3. Base Decorator — cùng interface, giữ wrappee
abstract class CoffeeDecorator implements Coffee {
    protected final Coffee wrappee;
    CoffeeDecorator(Coffee wrappee) { this.wrappee = wrappee; }
    public long cost() { return wrappee.cost(); }
    public String description() { return wrappee.description(); }
}

// 4. Concrete Decorators — thêm hành vi
class Milk extends CoffeeDecorator {
    Milk(Coffee c) { super(c); }
    public long cost() { return super.cost() + 10_000; }
    public String description() { return super.description() + " + Milk"; }
}

class Sugar extends CoffeeDecorator {
    Sugar(Coffee c) { super(c); }
    public long cost() { return super.cost() + 5_000; }
    public String description() { return super.description() + " + Sugar"; }
}

// 5. Client — lắp ráp lúc runtime
public class Main {
    public static void main(String[] args) {
        Coffee order = new Sugar(new Milk(new Milk(new Espresso())));
        System.out.println(order.description()); // Output: Espresso + Milk + Milk + Sugar
        System.out.println(order.cost());        // Output: 55000
    }
}
```

> [!example] Trong thư viện chuẩn Java
> `new BufferedReader(new InputStreamReader(new FileInputStream("a.txt")))` — mỗi lớp bọc thêm một khả năng (đọc theo ký tự, buffer) quanh stream gốc.

---

## 7. Đánh giá & Liên kết kiến thức

| ✅ Ưu điểm | ❌ Nhược điểm |
|---|---|
| Mở rộng hành vi **không cần tạo subclass** | Khó **gỡ** một lớp bọc cụ thể ở giữa chồng |
| Thêm/bớt trách nhiệm **lúc runtime**; kết hợp nhiều hành vi bằng cách bọc lồng | Hành vi có thể **phụ thuộc thứ tự** bọc (vd. nén rồi mã hóa ≠ mã hóa rồi nén) |
| **Single Responsibility:** mỗi decorator chỉ lo một việc | Code khởi tạo nhiều tầng bọc trông rối; debug stack sâu |
| **Open/Closed:** thêm decorator mới không sửa code cũ | Nhiều class nhỏ, giống nhau |

```chart
type: radar
labels: [Phổ biến, Dễ hiểu, Linh hoạt, Giảm coupling, Ít phức tạp]
series:
  - title: Decorator
    data: [4, 3, 5, 4, 3]
width: 55%
beginAtZero: true
```

```mermaid
flowchart LR
    DE((Decorator))
    DE -- "cùng là wrapper, đổi interface" --- AD[["Adapter"]]
    DE -- "cùng interface, kiểm soát truy cập" --- PR[["Proxy"]]
    DE -- "cây đệ quy, nhưng chỉ 1 con" --- CO[["Composite"]]
    DE -- "đổi 'vỏ' vs đổi 'ruột'" --- ST[["Strategy"]]
    DE -- "chuỗi wrapper ~ chuỗi handler" --- CR[["Chain of Responsibility"]]
    DE -. "áp dụng thực tế" .-> MW["HOC / Middleware"]
```

**Liên kết kiến thức:**
- [[w3/03-headless-component|W3 – Headless Component]]: **Higher-Order Component** `withAuth(withLogger(Page))` và các wrapper component chính là Decorator — bọc component gốc để thêm hành vi mà không sửa nó.
- [[w2/06-backend-architecture-style|W2 – Backend Styles]]: **middleware** (logging, auth, compression) bọc quanh request handler là Decorator ở tầng framework.
- So sánh: [[w5/02-structural-patterns/01-adapter|Adapter]] · [[w5/02-structural-patterns/07-proxy|Proxy]] · [[w5/02-structural-patterns/03-composite|Composite]] · [[w5/03-behavioral-patterns/08-strategy|Strategy]] · [[w5/03-behavioral-patterns/01-chain-of-responsibility|Chain of Responsibility]]

## 🔗 Liên kết kiến thức
- [[knowledge/w5/02-structural-patterns/00-index|Mục lục thư mục]]
