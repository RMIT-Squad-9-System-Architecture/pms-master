---
tags: [design-pattern, gof, behavioral-pattern, w5]
aliases: [Strategy, Policy, Strategy Pattern]
pattern-group: Behavioral
---
# 🧭 Strategy Pattern

> [!abstract] TL;DR
> **Strategy** định nghĩa một **họ thuật toán**, đặt mỗi thuật toán vào **một class riêng** có chung interface, để chúng có thể **hoán đổi cho nhau lúc runtime**. Object chính (*Context*) không tự tính toán mà **ủy quyền** cho strategy đang được gắn vào.

**Điều hướng:** [[w5/00-index|🏠 W5 Index]] · [[w5/01-overview|📘 Overview]] · [[w5/03-behavioral-patterns/00-index|🧠 Behavioral Patterns]] · ← Prev [[w5/03-behavioral-patterns/07-state|State]] · Next → [[w5/03-behavioral-patterns/09-template-method|Template Method]]

---

## 1. Overview — Định nghĩa & Phân loại

| Thuộc tính | Nội dung |
|---|---|
| **Định nghĩa** | Định nghĩa một họ thuật toán, đóng gói từng thuật toán vào một class riêng biệt và làm cho các object của chúng có thể hoán đổi cho nhau. |
| **Tên khác** | Policy |
| **Nhóm (GoF)** | Behavioral — phân chia trách nhiệm và cách các object giao tiếp với nhau |
| **Phạm vi** | Object — dùng **composition** (Context *has-a* Strategy), đổi được lúc runtime |
| **Từ khóa nhận diện** | "Nhiều cách để làm cùng một việc", "chọn thuật toán theo cấu hình / lựa chọn người dùng", "`if (type == ...)` để chọn cách tính", "phương thức thanh toán", "cách sắp xếp / nén / tính giá" |

```mermaid
%%{init: {"theme": "base", "themeVariables": {"git0": "#2C3E50", "gitBranchLabel0": "#ffffff", "cScale0": "#1F618D", "cScaleLabel0": "#ffffff", "cScale1": "#1E8449", "cScaleLabel1": "#ffffff", "cScale2": "#935116", "cScaleLabel2": "#ffffff", "cScale3": "#922B21", "cScaleLabel3": "#ffffff", "cScale4": "#6C3483", "cScaleLabel4": "#ffffff", "cScale5": "#117A65", "cScaleLabel5": "#ffffff", "cScale6": "#A04000", "cScaleLabel6": "#ffffff", "cScale7": "#1A5276", "cScaleLabel7": "#ffffff", "cScale8": "#7D6608", "cScaleLabel8": "#ffffff", "cScale9": "#4A235A", "cScaleLabel9": "#ffffff", "cScale10": "#0E6655", "cScaleLabel10": "#ffffff", "cScale11": "#2C3E50", "cScaleLabel11": "#ffffff"}}}%%
mindmap
  root((Design Patterns GoF))
    Creational
    Structural
    Behavioral
      Chain of Responsibility
      Command
      Iterator
      Mediator
      Memento
      Observer
      State
      [⭐ Strategy]
      Template Method
      Visitor
```

---

## 2. Problem — Vấn đề

Bạn làm app bản đồ. Ban đầu chỉ có chỉ đường **ô tô**. Sau đó thêm **đi bộ**, rồi **xe buýt**, rồi **xe đạp**… Mọi logic tìm đường đều nhồi vào class `Navigator`:

- Class `Navigator` phình to thành hàng nghìn dòng với `if/else` theo loại phương tiện.
- Sửa thuật toán đi bộ có thể **vô tình làm hỏng** thuật toán ô tô (cùng file, cùng class).
- Nhiều team cùng sửa một class → **merge conflict** liên tục.

```mermaid
flowchart TB
    N["🗺️ Navigator.buildRoute(a, b, mode)"] --> IF{"if mode == ?"}
    IF -- "CAR" --> C["thuật toán ô tô"]
    IF -- "WALK" --> W["thuật toán đi bộ"]
    IF -- "BUS" --> B["thuật toán xe buýt"]
    IF -. "thêm BIKE?<br/>lại sửa Navigator" .-> X["❌"]

    style N fill:#fadbd8,stroke:#c0392b,color:#1a1a1a
    style X fill:#fadbd8,stroke:#c0392b,color:#1a1a1a
```

---

## 3. Solution — Giải pháp

1. Tách mỗi thuật toán thành một class riêng (`CarStrategy`, `WalkStrategy`, `BusStrategy`) cùng implement interface `RouteStrategy`.
2. `Navigator` (*Context*) giữ một tham chiếu `RouteStrategy` và chỉ gọi `strategy.buildRoute(a, b)` — **không biết** thuật toán cụ thể là gì.
3. **Client** chọn strategy phù hợp và gắn vào Context qua `setStrategy()` (có thể đổi bất kỳ lúc nào).

```mermaid
sequenceDiagram
    autonumber
    participant U as Client (UI)
    participant N as Navigator (Context)
    participant C as CarStrategy
    participant W as WalkStrategy

    U->>N: setStrategy(new CarStrategy)
    U->>N: buildRoute(A, B)
    N->>C: buildRoute(A, B)
    C-->>N: route 15 phút
    Note over U: Người dùng bấm "Đi bộ"
    U->>N: setStrategy(new WalkStrategy)
    U->>N: buildRoute(A, B)
    N->>W: buildRoute(A, B)
    W-->>N: route 40 phút
```

> [!tip] Ý tưởng cốt lõi
> "**Favor composition over inheritance**" — thay vì tạo `CarNavigator`, `WalkNavigator` kế thừa nhau, ta **cắm** thuật toán vào Context như cắm một module. Thêm `BikeStrategy` = thêm 1 class, **không sửa** `Navigator`.

> [!note] Strategy trong Java hiện đại
> Nếu strategy chỉ có 1 method, interface đó là một *functional interface* → có thể truyền **lambda**: `navigator.setStrategy((a, b) -> "...")`. `Comparator` trong `list.sort(comparator)` chính là Strategy.

---

## 4. Real-world Analogy — Minh họa đời thực

Bạn cần ra **sân bay**. Mục tiêu giống nhau, nhưng có nhiều "chiến lược": đi **Grab**, đi **xe buýt**, hoặc **xe máy**. Bạn chọn tùy theo ngân sách và thời gian — và có thể đổi ý vào phút chót. Bản thân "chuyến đi" không thay đổi, chỉ có **cách đi** thay đổi.

```mermaid
flowchart LR
    Me["🧑 Bạn<br/>(chọn cách đi)"] --> Trip["✈️ Chuyến ra sân bay"]
    Trip --> G["🚗 Grab"]
    Trip --> B["🚌 Xe buýt"]
    Trip --> M["🛵 Xe máy"]

    Me -.tương ứng.-> CL["Client"]
    Trip -.tương ứng.-> CX["Context"]
    G -.tương ứng.-> CS["ConcreteStrategy"]

    style Trip fill:#fdebd0,stroke:#e67e22,stroke-width:2px,color:#1a1a1a
    style CX fill:#fdebd0,stroke:#e67e22,color:#1a1a1a
```

---

## 5. Structure — Cấu trúc

### 5.1 Class Diagram

```mermaid
classDiagram
    direction LR
    class Navigator {
        -RouteStrategy strategy
        +setStrategy(s)
        +buildRoute(a, b) String
    }
    class RouteStrategy {
        <<interface>>
        +buildRoute(a, b) String
    }
    class CarStrategy {
        +buildRoute(a, b) String
    }
    class WalkStrategy {
        +buildRoute(a, b) String
    }
    class BusStrategy {
        +buildRoute(a, b) String
    }
    class Client

    Client --> Navigator : configures
    Client ..> CarStrategy : creates
    Navigator o--> RouteStrategy : delegates
    RouteStrategy <|.. CarStrategy
    RouteStrategy <|.. WalkStrategy
    RouteStrategy <|.. BusStrategy
```

### 5.2 Vai trò các thành phần

| Thành phần | Vai trò | Trong ví dụ |
|---|---|---|
| **Context** | Giữ tham chiếu tới một strategy, delegate công việc cho nó | `Navigator` |
| **Strategy** | Interface chung cho mọi thuật toán | `RouteStrategy` |
| **ConcreteStrategy** | Cài đặt một biến thể thuật toán | `CarStrategy`, `WalkStrategy`, `BusStrategy` |
| **Client** | Chọn & tạo strategy, gắn vào Context | `Main` / UI |

### 5.3 Strategy vs State

Class diagram gần như **giống hệt** [[w5/03-behavioral-patterns/07-state|State]], khác ở **ai** quyết định đổi:

```mermaid
flowchart LR
    subgraph SG["Strategy"]
        CL["Client"] -- "chọn từ bên ngoài" --> CX1["Context"]
        CX1 --> A1["StrategyA"]
    end
    subgraph ST["State"]
        CX2["Context"] --> S1["StateA"]
        S1 -- "tự đổi sang" --> S2["StateB"]
    end
    style SG fill:#d6eaf8,stroke:#2980b9,color:#1a1a1a
    style ST fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
```

| Tiêu chí | Strategy | State |
|---|---|---|
| Ai đổi implementation? | **Client** | **Chính các State** |
| Các implementation biết nhau? | Không | Có (biết state kế tiếp) |
| Câu hỏi trả lời | "Làm việc này **bằng cách nào**?" | "Object đang **ở trạng thái nào**?" |

---

## 6. Code mẫu (Java)

```java
// 1. Strategy interface
interface RouteStrategy {
    String buildRoute(String from, String to);
}

// 2. Concrete Strategies
class CarStrategy implements RouteStrategy {
    public String buildRoute(String from, String to) {
        return "Car: " + from + " -> " + to + " via highway (15 min)";
    }
}

class WalkStrategy implements RouteStrategy {
    public String buildRoute(String from, String to) {
        return "Walk: " + from + " -> " + to + " via park (40 min)";
    }
}

// 3. Context — không có if/else nào theo loại phương tiện
class Navigator {
    private RouteStrategy strategy;

    void setStrategy(RouteStrategy s) { this.strategy = s; }

    String buildRoute(String from, String to) {
        return strategy.buildRoute(from, to);   // delegate
    }
}

// 4. Client chọn strategy lúc runtime
public class Main {
    public static void main(String[] args) {
        Navigator nav = new Navigator();

        nav.setStrategy(new CarStrategy());
        System.out.println(nav.buildRoute("RMIT", "Airport"));
        // Output: Car: RMIT -> Airport via highway (15 min)

        nav.setStrategy(new WalkStrategy());
        System.out.println(nav.buildRoute("RMIT", "Airport"));
        // Output: Walk: RMIT -> Airport via park (40 min)

        // Strategy dạng lambda
        nav.setStrategy((a, b) -> "Bus: " + a + " -> " + b + " (30 min)");
        System.out.println(nav.buildRoute("RMIT", "Airport"));
        // Output: Bus: RMIT -> Airport (30 min)
    }
}
```

---

## 7. Đánh giá & Liên kết kiến thức

| ✅ Ưu điểm | ❌ Nhược điểm |
|---|---|
| **Open/Closed:** thêm thuật toán mới không sửa Context | Client phải **biết sự khác nhau** giữa các strategy để chọn |
| Hoán đổi thuật toán **lúc runtime** | Tăng số class nếu chỉ có 2 thuật toán ít đổi |
| Tách chi tiết thuật toán khỏi code sử dụng nó; dễ **unit test** từng strategy | Với ngôn ngữ hỗ trợ lambda, một hàm đơn giản có thể đủ — class là thừa |
| Thay **kế thừa** bằng **composition** | |

```chart
type: radar
labels: [Phổ biến, Dễ hiểu, Linh hoạt, Giảm coupling, Ít phức tạp]
series:
  - title: Strategy
    data: [5, 5, 5, 4, 4]
width: 55%
beginAtZero: true
```

```mermaid
flowchart LR
    SG((Strategy))
    SG -- "cùng cấu trúc, State tự chuyển" --- ST[["State"]]
    SG -- "composition vs inheritance" --- TM[["Template Method<br/>(đổi từng bước qua lớp con)"]]
    SG -- "Strategy đổi ruột, Decorator đổi vỏ" --- DC[["Decorator"]]
    SG -- "cùng tách implementation ra ngoài" --- BR[["Bridge"]]
    SG -. "thay thế" .-> IF["if/else chọn thuật toán"]
```

**Liên kết kiến thức:**
- [[w3/02-modularizing-react-applications|W3 – Modularizing React]]: **Stage 4** dùng chính **`PaymentStrategy`** — đa hình thay cho `if/else` theo quốc gia/phương thức thanh toán, khắc phục "**Shotgun Surgery**" (một thay đổi phải sửa nhiều nơi). Đây là ví dụ Strategy trực tiếp nhất trong môn.
- [[w2/06-backend-architecture-style|W2 – Backend Styles]]: trong Spring, inject một `interface` và để container chọn bean cụ thể (`@Qualifier`, profile) chính là chọn Strategy qua Dependency Injection.
- So sánh: [[w5/03-behavioral-patterns/07-state|State]] · [[w5/03-behavioral-patterns/09-template-method|Template Method]] · [[w5/02-structural-patterns/04-decorator|Decorator]] · [[w5/02-structural-patterns/02-bridge|Bridge]]

## 🔗 Liên kết kiến thức
- [[knowledge/w5/03-behavioral-patterns/00-index|Mục lục thư mục]]
