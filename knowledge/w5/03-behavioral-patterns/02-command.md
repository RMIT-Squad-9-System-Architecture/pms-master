---
tags: [design-pattern, gof, behavioral-pattern, w5]
aliases: [Command, Action, Transaction, Command Pattern]
pattern-group: Behavioral
---
# 🎮 Command Pattern

> [!abstract] TL;DR
> **Command** biến một **yêu cầu (request)** thành **một object độc lập** chứa đủ thông tin để thực thi nó. Nhờ vậy request có thể được **truyền như tham số, xếp hàng đợi, ghi log, trì hoãn** và **hoàn tác (undo)** — và người bấm nút (Invoker) không cần biết ai thực sự làm việc (Receiver).

**Điều hướng:** [[w5/00-index|🏠 W5 Index]] · [[w5/01-overview|📘 Overview]] · [[w5/03-behavioral-patterns/00-index|🧠 Behavioral Patterns]] · ← Prev [[w5/03-behavioral-patterns/01-chain-of-responsibility|Chain of Responsibility]] · Next → [[w5/03-behavioral-patterns/03-iterator|Iterator]]

---

## 1. Overview — Định nghĩa & Phân loại

| Thuộc tính | Nội dung |
|---|---|
| **Định nghĩa** | Đóng gói một request thành một object, cho phép tham số hoá client với các request khác nhau, xếp hàng đợi hoặc ghi log request, và hỗ trợ thao tác hoàn tác. |
| **Tên khác** | Action, Transaction |
| **Nhóm (GoF)** | Behavioral — tách **người ra lệnh** khỏi **người thực thi** |
| **Phạm vi** | Object — Invoker giữ tham chiếu tới Command (composition), Command giữ tham chiếu tới Receiver |
| **Từ khóa nhận diện** | "undo/redo", "nút bấm / menu / phím tắt", "hàng đợi tác vụ (job queue)", "macro", "ghi lại thao tác để phát lại" |

```mermaid
%%{init: {"theme": "base", "themeVariables": {"git0": "#2C3E50", "gitBranchLabel0": "#ffffff", "cScale0": "#1F618D", "cScaleLabel0": "#ffffff", "cScale1": "#1E8449", "cScaleLabel1": "#ffffff", "cScale2": "#935116", "cScaleLabel2": "#ffffff", "cScale3": "#922B21", "cScaleLabel3": "#ffffff", "cScale4": "#6C3483", "cScaleLabel4": "#ffffff", "cScale5": "#117A65", "cScaleLabel5": "#ffffff", "cScale6": "#A04000", "cScaleLabel6": "#ffffff", "cScale7": "#1A5276", "cScaleLabel7": "#ffffff", "cScale8": "#7D6608", "cScaleLabel8": "#ffffff", "cScale9": "#4A235A", "cScaleLabel9": "#ffffff", "cScale10": "#0E6655", "cScaleLabel10": "#ffffff", "cScale11": "#2C3E50", "cScaleLabel11": "#ffffff"}}}%%
mindmap
  root((Design Patterns GoF))
    Creational
    Structural
    Behavioral
      Chain of Responsibility
      [⭐ Command]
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

Bạn làm app **điều khiển nhà thông minh (smart home remote)**. Remote có nhiều nút, mỗi nút điều khiển một thiết bị khác nhau (đèn, quạt, TV...). Cách "ngây thơ":

- Viết subclass cho **mỗi nút**: `LightOnButton`, `FanOnButton`, `TvOffButton`... → **bùng nổ số class**.
- Hoặc nhét logic thiết bị thẳng vào remote → remote **phụ thuộc chặt** vào mọi thiết bị; thêm thiết bị mới là phải sửa remote.
- Không có cách nào **hoàn tác** ("lỡ tắt đèn, bấm Undo") hay **lên lịch** ("tắt quạt sau 30 phút").

```mermaid
flowchart LR
    R["📱 Remote"] --> L["💡 Light.turnOn()"]
    R --> F["🌀 Fan.setSpeed(3)"]
    R --> T["📺 TV.switchChannel(7)"]
    R --> X["❌ Không undo<br/>❌ Không xếp lịch<br/>❌ Coupling chặt"]

    style R fill:#fadbd8,stroke:#c0392b,color:#1a1a1a
    style X fill:#fdedec,stroke:#c0392b,color:#1a1a1a
```

---

## 3. Solution — Giải pháp

1. Định nghĩa interface `Command` với `execute()` (và `undo()` nếu cần).
2. Mỗi hành động là một **ConcreteCommand** — giữ tham chiếu tới **Receiver** (thiết bị) và các tham số cần thiết.
3. **Invoker** (remote) chỉ biết gọi `command.execute()` và lưu lịch sử command để `undo()`.
4. **Client** tạo command và gán vào nút của remote.

```mermaid
sequenceDiagram
    autonumber
    participant C as Client
    participant I as Remote (Invoker)
    participant Cmd as LightOnCommand
    participant R as Light (Receiver)

    C->>I: setCommand(slot 1, new LightOnCommand(light))
    Note over I: Người dùng bấm nút 1
    I->>Cmd: execute()
    Cmd->>R: turnOn()
    I->>I: history.push(cmd)
    Note over I: Người dùng bấm Undo
    I->>Cmd: undo()
    Cmd->>R: turnOff()
```

> [!tip] Ý tưởng cốt lõi
> Một khi hành động đã là **object**, bạn có thể làm mọi thứ với nó như dữ liệu: **lưu vào stack** (undo), **đưa vào queue** (job/worker), **serialize** gửi qua mạng (message), **gộp nhiều cái** thành một (macro command).

---

## 4. Real-world Analogy — Minh họa đời thực

Ở nhà hàng, bạn **gọi món** với người phục vụ. Người phục vụ **ghi order ra giấy**, kẹp lên quầy bếp. Đầu bếp đọc order và nấu. Người phục vụ **không cần biết nấu**, đầu bếp **không cần gặp khách**. Tờ order có thể **xếp hàng**, bị **huỷ**, hoặc được **làm lại**.

```mermaid
flowchart LR
    K["🧑 Khách"] --> W["🧑‍🍳 Phục vụ"] --> O["📝 Tờ order"] --> Chef["👨‍🍳 Đầu bếp"]

    K -.tương ứng.-> C["Client"]
    W -.tương ứng.-> I["Invoker"]
    O -.tương ứng.-> CMD["Command"]
    Chef -.tương ứng.-> R["Receiver"]

    style O fill:#fdebd0,stroke:#e67e22,stroke-width:2px,color:#1a1a1a
    style CMD fill:#fdebd0,stroke:#e67e22,color:#1a1a1a
```

---

## 5. Structure — Cấu trúc

### 5.1 Class Diagram

```mermaid
classDiagram
    direction LR
    class Client
    class Invoker {
        -List slots
        -Stack history
        +setCommand(slot, Command c)
        +pressButton(slot)
        +pressUndo()
    }
    class Command {
        <<interface>>
        +execute()
        +undo()
    }
    class LightOnCommand {
        -Light light
        +execute()
        +undo()
    }
    class FanSpeedCommand {
        -Fan fan
        -int prevSpeed
        +execute()
        +undo()
    }
    class Light {
        +turnOn()
        +turnOff()
    }
    class Fan {
        +setSpeed(int s)
        +getSpeed() int
    }

    Client --> Invoker : cấu hình
    Client ..> LightOnCommand : tạo
    Invoker o--> Command
    Command <|.. LightOnCommand
    Command <|.. FanSpeedCommand
    LightOnCommand --> Light : receiver
    FanSpeedCommand --> Fan : receiver
```

### 5.2 Vai trò các thành phần

| Thành phần | Vai trò | Trong ví dụ |
|---|---|---|
| **Command** | Interface khai báo `execute()` (và `undo()`) | `Command` |
| **Concrete Command** | Gói Receiver + tham số; uỷ quyền công việc cho Receiver | `LightOnCommand`, `FanSpeedCommand` |
| **Receiver** | Object thực sự làm việc (business logic) | `Light`, `Fan` |
| **Invoker** | Kích hoạt command, không biết chi tiết bên trong; thường giữ lịch sử | `Remote` |
| **Client** | Tạo ConcreteCommand, gắn Receiver, giao cho Invoker | `Main` / app cấu hình |

### 5.3 Undo/Redo với 2 stack

```mermaid
stateDiagram-v2
    direction LR
    [*] --> UndoStack : execute(cmd)
    UndoStack --> RedoStack : undo() — pop và cmd.undo()
    RedoStack --> UndoStack : redo() — pop và cmd.execute()
    UndoStack --> UndoStack : execute lệnh mới (xoá RedoStack)
```

---

## 6. Code mẫu (Java)

```java
import java.util.ArrayDeque;
import java.util.Deque;

// 1. Receiver — thiết bị thật
class Light {
    void turnOn()  { System.out.println("💡 Đèn BẬT"); }
    void turnOff() { System.out.println("💡 Đèn TẮT"); }
}

// 2. Command interface
interface Command {
    void execute();
    void undo();
}

// 3. Concrete Command
class LightOnCommand implements Command {
    private final Light light;
    LightOnCommand(Light light) { this.light = light; }
    public void execute() { light.turnOn(); }
    public void undo()    { light.turnOff(); }
}

// 4. Invoker — remote, không biết gì về Light
class Remote {
    private final Deque<Command> history = new ArrayDeque<>();

    void press(Command cmd) {
        cmd.execute();
        history.push(cmd);          // lưu để undo
    }

    void undo() {
        if (!history.isEmpty()) history.pop().undo();
    }
}

// 5. Client
public class Main {
    public static void main(String[] args) {
        Remote remote = new Remote();
        Command lightOn = new LightOnCommand(new Light());

        remote.press(lightOn);   // Output: 💡 Đèn BẬT
        remote.undo();           // Output: 💡 Đèn TẮT
    }
}
```

---

## 7. Đánh giá & Liên kết kiến thức

| ✅ Ưu điểm | ❌ Nhược điểm |
|---|---|
| **Single Responsibility:** tách object gọi lệnh khỏi object thực thi | Thêm một lớp trung gian → **nhiều class nhỏ** |
| **Open/Closed:** thêm command mới không sửa Invoker/Client | Undo phức tạp khi command có side-effect khó đảo ngược (gửi email, trừ tiền) |
| Hỗ trợ **undo/redo, queue, log, retry, macro** | Với thao tác đơn giản, dùng lambda/callback có thể đủ |

```chart
type: radar
labels: [Phổ biến, Dễ hiểu, Linh hoạt, Giảm coupling, Ít phức tạp]
series:
  - title: Command
    data: [5, 4, 5, 5, 3]
width: 55%
beginAtZero: true
```

```mermaid
flowchart LR
    CMD((Command))
    CMD -- "lưu trạng thái trước khi execute để undo" --- MEM[["Memento"]]
    CMD -- "macro command = cây command" --- CP[["Composite"]]
    CMD -- "handler trong chuỗi có thể là command" --- COR[["Chain of Responsibility"]]
    CMD -- "cùng đóng gói 1 hành vi,<br/>Command = 'làm gì', Strategy = 'làm thế nào'" --- ST[["Strategy"]]
    CMD -. "ở mức kiến trúc" .-> Q["Message / Event<br/>trong Queue, CQRS command"]
```

**Liên kết kiến thức:**
- [[w2/07-eda-event-driven-architecture|W2 – Event-Driven Architecture]]: command được **serialize thành message** đẩy vào queue (Kafka, RabbitMQ) để worker xử lý bất đồng bộ — Command ở quy mô hệ thống phân tán.
- [[w3/02-modularizing-react-applications|W3 – Modularizing React]]: **Redux action** `{ type: "ADD_TODO", payload }` chính là một command object; reducer là receiver; log các action → **time-travel debugging**.
- [[w3/03-headless-component|W3 – Headless Component]]: các hành vi (open/close/select) được tách thành action có thể gọi từ bàn phím, chuột hay code — cùng tinh thần "hành động là object".
- So sánh: [[w5/03-behavioral-patterns/05-memento|Memento]] · [[w5/03-behavioral-patterns/08-strategy|Strategy]] · [[w5/03-behavioral-patterns/01-chain-of-responsibility|Chain of Responsibility]] · [[w5/02-structural-patterns/03-composite|Composite]]

## 🔗 Liên kết kiến thức
- [[knowledge/w5/03-behavioral-patterns/00-index|Mục lục thư mục]]
