---
tags: [design-pattern, gof, behavioral-pattern, w5]
aliases: [Memento, Snapshot, Token, Memento Pattern]
pattern-group: Behavioral
---
# 💾 Memento Pattern

> [!abstract] TL;DR
> **Memento** cho phép **chụp lại (snapshot)** trạng thái của một object và **khôi phục** về sau — mà **không phá vỡ encapsulation**: chỉ chính object đó mới đọc/ghi được nội dung snapshot, còn bên lưu trữ (Caretaker) chỉ cầm "chiếc hộp kín".

**Điều hướng:** [[w5/00-index|🏠 W5 Index]] · [[w5/01-overview|📘 Overview]] · [[w5/03-behavioral-patterns/00-index|🧠 Behavioral Patterns]] · ← Prev [[w5/03-behavioral-patterns/04-mediator|Mediator]] · Next → [[w5/03-behavioral-patterns/06-observer|Observer]]

---

## 1. Overview — Định nghĩa & Phân loại

| Thuộc tính | Nội dung |
|---|---|
| **Định nghĩa** | Không vi phạm encapsulation, nắm bắt và đưa ra ngoài trạng thái nội bộ của một object để object có thể được khôi phục về trạng thái đó sau này. |
| **Tên khác** | Snapshot, Token |
| **Nhóm (GoF)** | Behavioral — quản lý **lịch sử trạng thái** của object |
| **Phạm vi** | Object — Originator tạo Memento, Caretaker giữ danh sách Memento |
| **Từ khóa nhận diện** | "undo", "save game / checkpoint", "rollback", "khôi phục trạng thái trước", "không được lộ field private" |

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
      [⭐ Memento]
      Observer
      State
      Strategy
      Template Method
      Visitor
```

---

## 2. Problem — Vấn đề

Bạn làm **text editor** và cần tính năng **Undo**. Cách dễ nghĩ nhất: trước mỗi thao tác, một class `History` bên ngoài **đọc toàn bộ field** của `Editor` (text, vị trí con trỏ, selection, font...) rồi lưu lại. Nhưng:

- Các field đó là **private** → phải mở public/getter hết → **phá vỡ encapsulation**.
- Mỗi khi `Editor` thêm field mới → `History` cũng phải sửa theo (**coupling chặt**).
- Bên ngoài có thể **sửa lén** dữ liệu snapshot.

```mermaid
flowchart LR
    H["📚 History"] -- "đọc text, cursor,<br/>selection, font..." --> E["📝 Editor<br/>(field private)"]
    H --> X["❌ Phải public mọi field<br/>❌ Editor đổi = History đổi"]

    style E fill:#fadbd8,stroke:#c0392b,color:#1a1a1a
    style X fill:#fdedec,stroke:#c0392b,color:#1a1a1a
```

---

## 3. Solution — Giải pháp

Giao việc tạo snapshot cho **chính chủ** của trạng thái:
1. **Originator** (`Editor`) tự tạo **Memento** chứa bản sao trạng thái của nó: `save()`.
2. Memento là object **bất biến (immutable)**; chỉ Originator đọc được nội dung bên trong.
3. **Caretaker** (`History`) chỉ lưu các memento vào stack — **không nhìn, không sửa**.
4. Khi undo: Caretaker lấy memento ra, đưa lại cho Originator: `restore(memento)`.

```mermaid
sequenceDiagram
    autonumber
    participant U as User
    participant H as History (Caretaker)
    participant E as Editor (Originator)
    participant M as Memento

    U->>H: gõ chữ
    H->>E: save()
    E->>M: new Memento(text, cursor)
    E-->>H: memento
    H->>H: stack.push(memento)
    H->>E: type("World")
    U->>H: Ctrl+Z
    H->>H: stack.pop()
    H->>E: restore(memento)
    Note right of E: Tự đọc nội dung<br/>memento của chính mình
```

> [!tip] Ý tưởng cốt lõi
> Memento là "**chiếc hộp kín**": Caretaker cầm được hộp nhưng không mở được. Trong Java, cách gọn nhất là làm Memento thành **nested class** của Originator với field `private`/`final`.

---

## 4. Real-world Analogy — Minh họa đời thực

Chơi game, trước khi đánh boss bạn **save game**. Game (Originator) tự ghi trạng thái (máu, vũ khí, vị trí) ra **file save** (Memento). **Slot lưu game** (Caretaker) chỉ giữ các file — bạn không mở file ra sửa máu được. Thua boss → **load** lại file save.

```mermaid
flowchart LR
    G["🎮 Game đang chơi"] -- "save" --> F["💾 File save"] --> S["🗂️ Slot lưu game"]
    S -- "load" --> G

    G -.tương ứng.-> O["Originator"]
    F -.tương ứng.-> M["Memento"]
    S -.tương ứng.-> C["Caretaker"]

    style F fill:#fdebd0,stroke:#e67e22,stroke-width:2px,color:#1a1a1a
    style M fill:#fdebd0,stroke:#e67e22,color:#1a1a1a
```

---

## 5. Structure — Cấu trúc

### 5.1 Class Diagram (Nested class)

```mermaid
classDiagram
    direction LR
    class Editor {
        -String text
        -int cursor
        +type(String s)
        +save() Memento
        +restore(Memento m)
    }
    class Memento {
        -String text
        -int cursor
        -getText() String
        -getCursor() int
    }
    class History {
        -Stack mementos
        +backup()
        +undo()
    }

    Editor ..> Memento : tạo / đọc
    History o--> Memento : chỉ lưu giữ
    History --> Editor : gọi save/restore
```

### 5.2 Vai trò các thành phần

| Thành phần | Vai trò | Trong ví dụ |
|---|---|---|
| **Originator** | Object có trạng thái cần lưu; tự tạo memento và tự khôi phục từ memento | `Editor` |
| **Memento** | Value object **bất biến** chứa snapshot trạng thái; chỉ Originator truy cập nội dung | `Editor.Memento` |
| **Caretaker** | Biết **khi nào** và **tại sao** cần lưu/khôi phục; giữ stack memento, không đụng nội dung | `History` |

### 5.3 Ba cách cài đặt

```mermaid
flowchart TB
    subgraph N["1️⃣ Nested class"]
        N1["Memento là inner class<br/>của Originator"]
    end
    subgraph I["2️⃣ Interface trung gian"]
        I1["Caretaker chỉ thấy<br/>interface rỗng Memento"]
    end
    subgraph S["3️⃣ Strict encapsulation"]
        S1["Memento tự giữ link tới Originator<br/>và có method restore()"]
    end
    style N fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
    style I fill:#fef9e7,stroke:#f1c40f,color:#1a1a1a
    style S fill:#ebf5fb,stroke:#2980b9,color:#1a1a1a
```

---

## 6. Code mẫu (Java)

```java
import java.util.ArrayDeque;
import java.util.Deque;

// 1. Originator
class Editor {
    private String text = "";

    void type(String s) { text += s; }
    String getText()    { return text; }

    // 2. Memento — nested, immutable, field private
    static final class Memento {
        private final String text;
        private Memento(String text) { this.text = text; }
    }

    Memento save()            { return new Memento(text); }
    void restore(Memento m)   { this.text = m.text; }   // chỉ Editor đọc được m.text
}

// 3. Caretaker — chỉ cầm memento, không đọc nội dung
class History {
    private final Deque<Editor.Memento> stack = new ArrayDeque<>();
    private final Editor editor;
    History(Editor editor) { this.editor = editor; }

    void backup() { stack.push(editor.save()); }
    void undo()   { if (!stack.isEmpty()) editor.restore(stack.pop()); }
}

// 4. Client
public class Main {
    public static void main(String[] args) {
        Editor editor = new Editor();
        History history = new History(editor);

        editor.type("Hello ");
        history.backup();
        editor.type("World");
        System.out.println(editor.getText());   // Output: Hello World

        history.undo();
        System.out.println(editor.getText());   // Output: Hello
    }
}
```

---

## 7. Đánh giá & Liên kết kiến thức

| ✅ Ưu điểm | ❌ Nhược điểm |
|---|---|
| **Bảo vệ encapsulation:** snapshot mà không lộ field private | **Tốn RAM** nếu snapshot lớn và lưu thường xuyên |
| Đơn giản hoá Originator: Caretaker lo việc quản lý lịch sử | Caretaker phải tự **dọn** memento cũ (giới hạn số bước undo) |
| Dễ làm undo, rollback, checkpoint | Một số ngôn ngữ (JS, Python) khó đảm bảo memento thực sự "kín" |

```chart
type: radar
labels: [Phổ biến, Dễ hiểu, Linh hoạt, Giảm coupling, Ít phức tạp]
series:
  - title: Memento
    data: [3, 4, 2, 3, 4]
width: 55%
beginAtZero: true
```

```mermaid
flowchart LR
    MEM((Memento))
    MEM -- "Command lưu memento<br/>trước khi execute để undo" --- CMD[["Command"]]
    MEM -- "lưu vị trí duyệt hiện tại" --- IT[["Iterator"]]
    MEM -- "thay thế: clone toàn bộ object" --- PR[["Prototype"]]
    MEM -- "snapshot trạng thái của" --- ST[["State"]]
    MEM -. "ở mức kiến trúc" .-> TT["Redux time-travel,<br/>DB snapshot / Event Sourcing"]
```

**Liên kết kiến thức:**
- [[w3/02-modularizing-react-applications|W3 – Modularizing React]]: state **immutable** trong Redux/React — mỗi lần cập nhật tạo ra một **snapshot mới**; Redux DevTools lưu chuỗi snapshot để **time-travel** → đúng tinh thần Memento (store = Caretaker).
- [[w3/03-headless-component|W3 – Headless Component]]: hook quản lý state có thể giữ lịch sử state trước đó để **undo/reset** mà không lộ chi tiết state ra UI.
- [[w2/07-eda-event-driven-architecture|W2 – Event-Driven Architecture]]: **Event Sourcing** + **snapshot** định kỳ để khôi phục trạng thái nhanh mà không replay toàn bộ event.
- So sánh: [[w5/03-behavioral-patterns/02-command|Command]] · [[w5/03-behavioral-patterns/03-iterator|Iterator]] · [[w5/03-behavioral-patterns/07-state|State]]

## 🔗 Liên kết kiến thức
- [[knowledge/w5/03-behavioral-patterns/00-index|Mục lục thư mục]]
