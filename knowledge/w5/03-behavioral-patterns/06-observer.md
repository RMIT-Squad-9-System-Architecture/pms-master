---
tags: [design-pattern, gof, behavioral-pattern, w5]
aliases: [Observer, Event-Subscriber, Listener, Observer Pattern]
pattern-group: Behavioral
---
# 🔔 Observer Pattern

> [!abstract] TL;DR
> **Observer** định nghĩa một cơ chế **đăng ký (subscribe)** để một object (*Subject/Publisher*) tự động **thông báo** cho nhiều object khác (*Observers/Subscribers*) mỗi khi trạng thái của nó thay đổi — quan hệ **1-nhiều**, và Subject không cần biết cụ thể các observer là ai.

**Điều hướng:** [[w5/00-index|🏠 W5 Index]] · [[w5/01-overview|📘 Overview]] · [[w5/03-behavioral-patterns/00-index|🧠 Behavioral Patterns]] · ← Prev [[w5/03-behavioral-patterns/05-memento|Memento]] · Next → [[w5/03-behavioral-patterns/07-state|State]]

---

## 1. Overview — Định nghĩa & Phân loại

| Thuộc tính | Nội dung |
|---|---|
| **Định nghĩa** | Định nghĩa một cơ chế đăng ký để thông báo cho nhiều object về bất kỳ sự kiện nào xảy ra với object mà chúng đang quan sát (quan hệ 1-nhiều). |
| **Tên khác** | Event-Subscriber, Listener, Dependents |
| **Nhóm (GoF)** | Behavioral — phân chia trách nhiệm và cách các object giao tiếp với nhau |
| **Phạm vi** | Object — quan hệ giữa các object được thiết lập **lúc runtime** (subscribe/unsubscribe động) |
| **Từ khóa nhận diện** | "Khi X thay đổi thì báo cho Y, Z…", "event listener", "subscribe/notify", "broadcast", "không biết trước có bao nhiêu bên quan tâm" |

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
      [⭐ Observer]
      State
      Strategy
      Template Method
      Visitor
```

---

## 2. Problem — Vấn đề

Bạn xây một hệ thống video kiểu YouTube. Khi một **Channel** đăng video mới, nhiều bên cần biết: người xem đăng ký qua email, app mobile cần push notification, hệ thống thống kê cần ghi log…

Có 2 cách "ngây thơ", cả hai đều tệ:

- **Polling:** mỗi người xem cứ vài phút lại hỏi "có video mới chưa?" → lãng phí tài nguyên, phần lớn câu trả lời là "chưa".
- **Hard-code:** trong `Channel.upload()` gọi trực tiếp `emailService.send()`, `pushService.push()`, `analytics.log()`… → Channel bị **coupling chặt** với mọi bên; thêm một bên mới (ví dụ Discord bot) lại phải sửa `Channel`.

```mermaid
flowchart LR
    subgraph P1["❌ Polling"]
        U1["👤 Viewer A"] -- "có video mới chưa?" --> C1["📺 Channel"]
        U2["👤 Viewer B"] -- "có video mới chưa?" --> C1
        U3["👤 Viewer C"] -- "có video mới chưa?" --> C1
    end
    subgraph P2["❌ Hard-code"]
        C2["📺 Channel.upload()"] --> E["EmailService"]
        C2 --> M["PushService"]
        C2 --> A["Analytics"]
        C2 -. "thêm bên mới = sửa Channel" .-> X["DiscordBot ?"]
    end
    style P1 fill:#fadbd8,stroke:#c0392b,color:#1a1a1a
    style P2 fill:#fadbd8,stroke:#c0392b,color:#1a1a1a
```

---

## 3. Solution — Giải pháp

Đảo ngược chiều phụ thuộc: thay vì Channel đi tìm từng bên, **các bên tự đăng ký** với Channel.

1. Định nghĩa interface chung `Subscriber` với một method `update(event)`.
2. **Subject** (Channel) giữ một **danh sách** `Subscriber` và cung cấp `subscribe()` / `unsubscribe()`.
3. Khi có sự kiện, Subject **duyệt danh sách** và gọi `update()` trên từng subscriber — chỉ thông qua interface, không biết class cụ thể.

```mermaid
sequenceDiagram
    autonumber
    participant E as EmailSubscriber
    participant M as MobileAppSubscriber
    participant C as Channel (Subject)

    E->>C: subscribe(this)
    M->>C: subscribe(this)
    Note over C: Đăng video mới
    C->>C: notifySubscribers("Video mới")
    C->>E: update("Video mới")
    C->>M: update("Video mới")
    M->>C: unsubscribe(this)
    Note over C: Lần sau chỉ còn<br/>EmailSubscriber nhận
```

> [!tip] Ý tưởng cốt lõi
> Subject chỉ phụ thuộc vào **interface** `Subscriber`. Thêm Discord bot? Viết class `DiscordSubscriber implements Subscriber` rồi `subscribe()` — **không sửa một dòng nào** trong `Channel` (Open/Closed).

### 3.1 Push vs Pull model

```mermaid
flowchart LR
    subgraph PUSH["Push model"]
        S1["Subject"] -- "update(data đầy đủ)" --> O1["Observer"]
    end
    subgraph PULL["Pull model"]
        S2["Subject"] -- "update(this)" --> O2["Observer"]
        O2 -- "getState()" --> S2
    end
    style PUSH fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
    style PULL fill:#fef9e7,stroke:#f1c40f,color:#1a1a1a
```

- **Push:** Subject gửi kèm dữ liệu → đơn giản, nhưng có thể gửi thừa.
- **Pull:** Subject chỉ báo "có thay đổi", observer tự lấy phần cần → linh hoạt hơn nhưng observer phải biết Subject.

---

## 4. Real-world Analogy — Minh họa đời thực

Bạn **đăng ký báo** (newsletter / tạp chí). Bạn không cần ra sạp mỗi sáng hỏi "số mới ra chưa?" — tòa soạn **tự gửi** báo tới tất cả người trong danh sách đăng ký. Hủy đăng ký thì không nhận nữa. Tòa soạn không cần biết bạn là sinh viên hay giám đốc — chỉ cần có **địa chỉ** (interface).

```mermaid
flowchart LR
    Pub["🏢 Tòa soạn báo"] -- "gửi số mới" --> R1["📬 Độc giả A"]
    Pub -- "gửi số mới" --> R2["📬 Độc giả B"]
    Pub -- "gửi số mới" --> R3["📬 Độc giả C"]

    Pub -.tương ứng.-> S["Subject / Publisher"]
    R1 -.tương ứng.-> O["Observer / Subscriber"]
    L["📋 Danh sách đăng ký"] -.tương ứng.-> LS["List of Subscribers"]

    style Pub fill:#fdebd0,stroke:#e67e22,stroke-width:2px,color:#1a1a1a
    style S fill:#fdebd0,stroke:#e67e22,color:#1a1a1a
```

---

## 5. Structure — Cấu trúc

### 5.1 Class Diagram

```mermaid
classDiagram
    direction LR
    class Channel {
        -List subscribers
        +subscribe(s)
        +unsubscribe(s)
        +notifySubscribers(event)
        +uploadVideo(title)
    }
    class Subscriber {
        <<interface>>
        +update(event)
    }
    class EmailSubscriber {
        -String email
        +update(event)
    }
    class MobileAppSubscriber {
        -String deviceId
        +update(event)
    }

    Channel o--> Subscriber : notifies 0..*
    Subscriber <|.. EmailSubscriber : implements
    Subscriber <|.. MobileAppSubscriber : implements
```

### 5.2 Vai trò các thành phần

| Thành phần | Vai trò | Trong ví dụ |
|---|---|---|
| **Subject / Publisher** | Giữ danh sách observer, cung cấp subscribe/unsubscribe, phát thông báo khi có sự kiện | `Channel` |
| **Observer / Subscriber** | Interface khai báo method nhận thông báo | `Subscriber.update(event)` |
| **ConcreteObserver** | Phản ứng cụ thể với thông báo | `EmailSubscriber`, `MobileAppSubscriber` |
| **Client** | Tạo subject & observers, đăng ký observer vào subject | `Main` |

### 5.3 Observer vs Publish-Subscribe (Pub-Sub)

```mermaid
flowchart LR
    subgraph OB["Observer (in-process)"]
        SJ["Subject"] -- "gọi trực tiếp update()" --> OB1["Observer 1"]
        SJ --> OB2["Observer 2"]
    end
    subgraph PS["Pub-Sub (có broker)"]
        PB["Publisher"] -- "publish(topic)" --> BR[["Message Broker<br/>Kafka / RabbitMQ"]]
        BR -- "deliver" --> SB1["Subscriber 1"]
        BR -- "deliver" --> SB2["Subscriber 2"]
    end
    style OB fill:#d6eaf8,stroke:#2980b9,color:#1a1a1a
    style PS fill:#e8daef,stroke:#8e44ad,color:#1a1a1a
```

| Tiêu chí | Observer | Pub-Sub |
|---|---|---|
| Subject biết observer? | **Có** (giữ danh sách tham chiếu) | **Không** — chỉ biết broker/topic |
| Giao tiếp | Đồng bộ, cùng process | Thường bất đồng bộ, qua mạng |
| Coupling | Lỏng (qua interface) | Lỏng hơn nữa (qua topic) |

---

## 6. Code mẫu (Java)

```java
import java.util.ArrayList;
import java.util.List;

// 1. Observer interface
interface Subscriber {
    void update(String event);
}

// 2. Concrete Observers
class EmailSubscriber implements Subscriber {
    private final String email;
    EmailSubscriber(String email) { this.email = email; }

    @Override
    public void update(String event) {
        System.out.println("Email to " + email + ": " + event);
    }
}

class MobileAppSubscriber implements Subscriber {
    @Override
    public void update(String event) {
        System.out.println("Push notification: " + event);
    }
}

// 3. Subject / Publisher
class Channel {
    private final List<Subscriber> subscribers = new ArrayList<>();

    public void subscribe(Subscriber s)   { subscribers.add(s); }
    public void unsubscribe(Subscriber s) { subscribers.remove(s); }

    private void notifySubscribers(String event) {
        for (Subscriber s : subscribers) s.update(event);
    }

    public void uploadVideo(String title) {
        System.out.println("Uploaded: " + title);
        notifySubscribers("New video - " + title);
    }
}

// 4. Client
public class Main {
    public static void main(String[] args) {
        Channel channel = new Channel();
        Subscriber email = new EmailSubscriber("an@gmail.com");
        Subscriber app   = new MobileAppSubscriber();

        channel.subscribe(email);
        channel.subscribe(app);
        channel.uploadVideo("Observer Pattern");
        // Output:
        // Uploaded: Observer Pattern
        // Email to an@gmail.com: New video - Observer Pattern
        // Push notification: New video - Observer Pattern

        channel.unsubscribe(app);
        channel.uploadVideo("State Pattern");
        // Output:
        // Uploaded: State Pattern
        // Email to an@gmail.com: New video - State Pattern
    }
}
```

> [!example] Trong Spring Boot
> `ApplicationEventPublisher.publishEvent(new OrderPlacedEvent(...))` + method có `@EventListener` chính là Observer do framework quản lý danh sách subscriber giúp bạn.

---

## 7. Đánh giá & Liên kết kiến thức

| ✅ Ưu điểm | ❌ Nhược điểm |
|---|---|
| **Open/Closed:** thêm observer mới mà không sửa Subject | Thứ tự thông báo **không được đảm bảo** |
| **Loose coupling:** Subject chỉ biết interface Observer | Chi phí cập nhật có thể lớn khi có nhiều observer / cập nhật dây chuyền |
| Thiết lập quan hệ động lúc **runtime** | Dễ **memory leak** nếu quên `unsubscribe` (lapsed listener) |
| Hỗ trợ **broadcast** 1-nhiều tự nhiên | Khó debug: luồng chạy "ẩn" (implicit invocation) |

```chart
type: radar
labels: [Phổ biến, Dễ hiểu, Linh hoạt, Giảm coupling, Ít phức tạp]
series:
  - title: Observer
    data: [5, 4, 4, 5, 3]
width: 55%
beginAtZero: true
```

```mermaid
flowchart LR
    OB((Observer))
    OB -- "trung gian tập trung vs phát tán trực tiếp" --- ME[["Mediator<br/>(điều phối giao tiếp)"]]
    OB -- "observer có thể là 1 Command" --- CM[["Command<br/>(đóng gói hành động)"]]
    OB -- "chuyển trạng thái rồi notify" --- ST[["State"]]
    OB -. "mở rộng ra ngoài process" .-> PS["Pub-Sub / EDA"]
    OB -. "UI framework" .-> RX["React state / useEffect"]
```

**Liên kết kiến thức:**
- [[w2/07-eda-event-driven-architecture|W2 – Event-Driven Architecture]]: Observer là "tổ tiên" in-process của EDA / Pub-Sub (Spring `@EventListener`, `ApplicationEventPublisher`). Khác biệt: Observer thì **Subject biết trực tiếp** observers; Pub-Sub có **broker ở giữa** nên publisher và subscriber hoàn toàn không biết nhau.
- [[w3/01-architectural-styles/01-overview|W3 – Architectural Styles]]: Observer chính là cơ chế của style **implicit invocation / publish-subscribe / event-based**.
- [[w3/03-headless-component|W3 – Headless Component]]: React re-render khi state đổi và `useEffect` "lắng nghe" dependency — bản chất là subscribe vào thay đổi state.
- So sánh: [[w5/03-behavioral-patterns/04-mediator|Mediator]] · [[w5/03-behavioral-patterns/02-command|Command]] · [[w5/03-behavioral-patterns/07-state|State]]

## 🔗 Liên kết kiến thức
- [[knowledge/w5/03-behavioral-patterns/00-index|Mục lục thư mục]]
