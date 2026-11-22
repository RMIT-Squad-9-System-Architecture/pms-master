---
tags: [design-pattern, gof, behavioral-pattern, w5]
aliases: [Chain of Responsibility, CoR, Chain of Command, Chain of Responsibility Pattern]
pattern-group: Behavioral
---
# ⛓️ Chain of Responsibility Pattern

> [!abstract] TL;DR
> **Chain of Responsibility** truyền một request **dọc theo một chuỗi handler**. Mỗi handler tự quyết định: **xử lý** request, hoặc **chuyển tiếp** cho handler kế tiếp — sender không cần biết ai sẽ là người xử lý cuối cùng.

**Điều hướng:** [[w5/00-index|🏠 W5 Index]] · [[w5/01-overview|📘 Overview]] · [[w5/03-behavioral-patterns/00-index|🧠 Behavioral Patterns]] · ← Prev [[w5/02-structural-patterns/07-proxy|Proxy]] · Next → [[w5/03-behavioral-patterns/02-command|Command]]

---

## 1. Overview — Định nghĩa & Phân loại

| Thuộc tính | Nội dung |
|---|---|
| **Định nghĩa** | Cho phép truyền request dọc theo một chuỗi các handler. Khi nhận request, mỗi handler quyết định tự xử lý hoặc chuyển nó cho handler tiếp theo trong chuỗi. |
| **Tên khác** | CoR, Chain of Command |
| **Nhóm (GoF)** | Behavioral — tổ chức cách các object **giao tiếp & phân chia trách nhiệm** |
| **Phạm vi** | Object — chuỗi được ghép bằng composition (mỗi handler giữ tham chiếu `next`), có thể lắp ráp lại lúc runtime |
| **Từ khóa nhận diện** | "middleware", "filter chain", "pipeline kiểm tra", "escalation nhiều cấp", "không biết trước ai sẽ xử lý" |

```mermaid
%%{init: {"theme": "base", "themeVariables": {"git0": "#2C3E50", "gitBranchLabel0": "#ffffff", "cScale0": "#1F618D", "cScaleLabel0": "#ffffff", "cScale1": "#1E8449", "cScaleLabel1": "#ffffff", "cScale2": "#935116", "cScaleLabel2": "#ffffff", "cScale3": "#922B21", "cScaleLabel3": "#ffffff", "cScale4": "#6C3483", "cScaleLabel4": "#ffffff", "cScale5": "#117A65", "cScaleLabel5": "#ffffff", "cScale6": "#A04000", "cScaleLabel6": "#ffffff", "cScale7": "#1A5276", "cScaleLabel7": "#ffffff", "cScale8": "#7D6608", "cScaleLabel8": "#ffffff", "cScale9": "#4A235A", "cScaleLabel9": "#ffffff", "cScale10": "#0E6655", "cScaleLabel10": "#ffffff", "cScale11": "#2C3E50", "cScaleLabel11": "#ffffff"}}}%%
mindmap
  root((Design Patterns GoF))
    Creational
    Structural
    Behavioral
      [⭐ Chain of Responsibility]
      Command
      Iterator
      Mediator
      Memento
      Observer
      State
      Strategy
      Template Method
      Visitor
```

---

## 2. Problem — Vấn đề

Bạn xây một API đặt hàng. Mỗi request phải qua nhiều bước kiểm tra: **xác thực (authentication)** → **kiểm tra dữ liệu (validation)** → **giới hạn tần suất (rate limit)** → rồi mới tới business logic. Cách "ngây thơ" là nhét tất cả vào một method `handleOrder()`:

- Method phình to với hàng loạt `if/else` lồng nhau → khó đọc, khó test.
- Muốn **thêm** bước (ví dụ: cache) hoặc **đổi thứ tự** → phải sửa thẳng vào code lõi (vi phạm Open/Closed).
- Các endpoint khác muốn **tái sử dụng** một vài bước kiểm tra → copy-paste.

```mermaid
flowchart TB
    R["📨 Request"] --> M["😵 handleOrder()<br/>if auth...<br/>if validate...<br/>if rateLimit...<br/>business logic"]
    M --> X["❌ Khó mở rộng<br/>❌ Khó tái sử dụng<br/>❌ Khó đổi thứ tự"]

    style M fill:#fadbd8,stroke:#c0392b,color:#1a1a1a
    style X fill:#fdedec,stroke:#c0392b,color:#1a1a1a
```

---

## 3. Solution — Giải pháp

Tách mỗi bước kiểm tra thành **một handler riêng** có chung interface:
1. Mỗi handler có method `handle(request)` và giữ tham chiếu tới **handler kế tiếp** (`next`).
2. Handler làm việc của mình; nếu **thất bại** thì dừng chuỗi, nếu **ổn** thì gọi `next.handle(request)`.
3. Client chỉ việc gửi request vào **đầu chuỗi** — không cần biết chuỗi dài bao nhiêu hay ai xử lý.

```mermaid
sequenceDiagram
    autonumber
    participant C as Client
    participant A as AuthHandler
    participant V as ValidationHandler
    participant L as RateLimitHandler

    C->>A: handle(request)
    Note right of A: Token hợp lệ? ✅
    A->>V: next.handle(request)
    Note right of V: Body hợp lệ? ✅
    V->>L: next.handle(request)
    Note right of L: Quá 100 req/phút? ❌
    L-->>V: reject 429
    V-->>A: reject 429
    A-->>C: 429 Too Many Requests
```

> [!tip] Ý tưởng cốt lõi
> Có 2 biến thể phổ biến:
> - **Classic GoF:** chỉ **một** handler xử lý rồi dừng (ví dụ: escalation hỗ trợ khách hàng).
> - **Pipeline / Middleware:** **mọi** handler đều xử lý một phần, bất kỳ handler nào cũng có thể **cắt ngang** chuỗi (ví dụ: Express middleware, Servlet Filter).

---

## 4. Real-world Analogy — Minh họa đời thực

Bạn gọi **tổng đài hỗ trợ kỹ thuật**. Đầu tiên là **bot tự động** trả lời câu hỏi thường gặp. Không giải quyết được → chuyển sang **nhân viên tuyến 1**. Vẫn không được → chuyển lên **kỹ sư tuyến 2**. Bạn (sender) chỉ gọi **một số điện thoại duy nhất**, không cần biết ai sẽ giải quyết vấn đề.

```mermaid
flowchart LR
    U["📞 Khách hàng"] --> B["🤖 Bot FAQ"] -- "không xử lý được" --> S1["👩‍💼 Nhân viên tuyến 1"] -- "không xử lý được" --> S2["👨‍🔧 Kỹ sư tuyến 2"]

    U -.tương ứng.-> C["Client"]
    B -.tương ứng.-> H1["ConcreteHandler A"]
    S1 -.tương ứng.-> H2["ConcreteHandler B"]
    S2 -.tương ứng.-> H3["ConcreteHandler C"]

    style B fill:#fdebd0,stroke:#e67e22,color:#1a1a1a
    style S1 fill:#fdebd0,stroke:#e67e22,color:#1a1a1a
    style S2 fill:#fdebd0,stroke:#e67e22,color:#1a1a1a
```

---

## 5. Structure — Cấu trúc

### 5.1 Class Diagram

```mermaid
classDiagram
    direction LR
    class Client
    class Handler {
        <<interface>>
        +setNext(Handler h) Handler
        +handle(Request r) boolean
    }
    class BaseHandler {
        <<abstract>>
        -Handler next
        +setNext(Handler h) Handler
        +handle(Request r) boolean
    }
    class AuthHandler {
        +handle(Request r) boolean
    }
    class ValidationHandler {
        +handle(Request r) boolean
    }
    class RateLimitHandler {
        +handle(Request r) boolean
    }

    Client --> Handler : gửi request vào đầu chuỗi
    Handler <|.. BaseHandler
    BaseHandler <|-- AuthHandler
    BaseHandler <|-- ValidationHandler
    BaseHandler <|-- RateLimitHandler
    BaseHandler o--> Handler : next
```

### 5.2 Vai trò các thành phần

| Thành phần | Vai trò | Trong ví dụ |
|---|---|---|
| **Handler** | Interface chung cho mọi handler: `handle()` và (tuỳ chọn) `setNext()` | `Handler` |
| **Base Handler** | (Tuỳ chọn) Lớp trừu tượng giữ `next` và code chuyển tiếp mặc định → tránh lặp code | `BaseHandler` |
| **Concrete Handlers** | Chứa logic xử lý thật; quyết định xử lý / dừng / chuyển tiếp | `AuthHandler`, `ValidationHandler`, `RateLimitHandler` |
| **Client** | Lắp ráp chuỗi (một lần hoặc động) và gửi request vào **bất kỳ** handler nào | `OrderController` |

### 5.3 Chuỗi tuyến tính vs Chuỗi trên cây (Composite)

```mermaid
flowchart TB
    subgraph L["Chuỗi tuyến tính (middleware)"]
        L1[Auth] --> L2[Validate] --> L3[RateLimit] --> L4[Controller]
    end
    subgraph T["Chuỗi theo cây cha (GUI event bubbling)"]
        T1["Button"] --> T2["Panel"] --> T3["Window"]
    end
    style L fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
    style T fill:#fef9e7,stroke:#f1c40f,color:#1a1a1a
```

---

## 6. Code mẫu (Java)

```java
// 1. Handler + Base Handler
abstract class Handler {
    private Handler next;

    public Handler setNext(Handler next) {   // trả về next để nối chuỗi kiểu fluent
        this.next = next;
        return next;
    }

    public boolean handle(String user, int requestsPerMin) {
        if (next == null) return true;       // hết chuỗi -> cho qua
        return next.handle(user, requestsPerMin);
    }
}

// 2. Concrete Handlers
class AuthHandler extends Handler {
    @Override
    public boolean handle(String user, int rpm) {
        if (user == null) { System.out.println("Auth: ❌ chưa đăng nhập"); return false; }
        System.out.println("Auth: ✅");
        return super.handle(user, rpm);       // chuyển tiếp
    }
}

class RateLimitHandler extends Handler {
    @Override
    public boolean handle(String user, int rpm) {
        if (rpm > 100) { System.out.println("RateLimit: ❌ quá tải"); return false; }
        System.out.println("RateLimit: ✅");
        return super.handle(user, rpm);
    }
}

class OrderHandler extends Handler {
    @Override
    public boolean handle(String user, int rpm) {
        System.out.println("Order: tạo đơn cho " + user);
        return true;
    }
}

// 3. Client — lắp ráp chuỗi
public class Main {
    public static void main(String[] args) {
        Handler chain = new AuthHandler();
        chain.setNext(new RateLimitHandler()).setNext(new OrderHandler());

        chain.handle("alice", 10);
        // Output: Auth: ✅ / RateLimit: ✅ / Order: tạo đơn cho alice
        chain.handle("bob", 500);
        // Output: Auth: ✅ / RateLimit: ❌ quá tải
        chain.handle(null, 1);
        // Output: Auth: ❌ chưa đăng nhập
    }
}
```

---

## 7. Đánh giá & Liên kết kiến thức

| ✅ Ưu điểm | ❌ Nhược điểm |
|---|---|
| **Giảm coupling** giữa sender và receiver — sender không biết ai xử lý | Request có thể **không được ai xử lý** (rơi khỏi cuối chuỗi) |
| **Single Responsibility:** mỗi handler chỉ làm một việc | Khó debug/trace khi chuỗi dài, luồng đi "ẩn" |
| **Open/Closed:** thêm/bớt/đổi thứ tự handler mà không sửa client | Thứ tự handler sai → bug khó thấy (ví dụ: log trước auth) |

```chart
type: radar
labels: [Phổ biến, Dễ hiểu, Linh hoạt, Giảm coupling, Ít phức tạp]
series:
  - title: Chain of Responsibility
    data: [4, 4, 4, 4, 3]
width: 55%
beginAtZero: true
```

```mermaid
flowchart LR
    COR((Chain of<br/>Responsibility))
    COR -- "thường đi trên cây" --- CP[["Composite<br/>(chuyển request lên node cha)"]]
    COR -- "handler có thể là" --- CMD[["Command<br/>(request đóng gói thành object)"]]
    COR -- "cấu trúc giống, ý đồ khác" --- DEC[["Decorator<br/>(không được cắt ngang chuỗi)"]]
    COR -- "gửi tuần tự vs qua trung gian" --- MED[["Mediator"]]
    COR -. "ở mức kiến trúc" .-> PF["Pipe-and-Filter /<br/>API Gateway filters"]
```

**Liên kết kiến thức:**
- [[w2/06-backend-architecture-style|W2 – Backend Styles]]: **API Gateway filters**, **Spring Security filter chain**, Express/Koa **middleware** chính là CoR dạng pipeline.
- [[w3/01-architectural-styles/01-overview|W3 – Architectural Styles]]: **Pipe-and-Filter** là "người anh" ở mức kiến trúc — dữ liệu chảy qua chuỗi filter độc lập.
- [[w2/01-n-tier-architecture|W2 – N-tier]]: kiến trúc phân tầng strict, request đi lần lượt xuống từng tầng — giống một chuỗi cố định.
- So sánh: [[w5/02-structural-patterns/04-decorator|Decorator]] · [[w5/02-structural-patterns/03-composite|Composite]] · [[w5/03-behavioral-patterns/02-command|Command]] · [[w5/03-behavioral-patterns/04-mediator|Mediator]]

## 🔗 Liên kết kiến thức
- [[knowledge/w5/03-behavioral-patterns/00-index|Mục lục thư mục]]
