---
tags: [design-pattern, gof, behavioral-pattern, w5]
aliases: [State, State Pattern, Objects for States]
pattern-group: Behavioral
---
# 🚦 State Pattern

> [!abstract] TL;DR
> **State** cho phép một object **thay đổi hành vi khi trạng thái nội bộ thay đổi** — trông như thể object đã "đổi class". Thay vì một đống `if/else`/`switch` theo cờ trạng thái, mỗi trạng thái được tách thành **một class riêng**, và object chỉ việc **ủy quyền (delegate)** cho state hiện tại.

**Điều hướng:** [[w5/00-index|🏠 W5 Index]] · [[w5/01-overview|📘 Overview]] · [[w5/03-behavioral-patterns/00-index|🧠 Behavioral Patterns]] · ← Prev [[w5/03-behavioral-patterns/06-observer|Observer]] · Next → [[w5/03-behavioral-patterns/08-strategy|Strategy]]

---

## 1. Overview — Định nghĩa & Phân loại

| Thuộc tính | Nội dung |
|---|---|
| **Định nghĩa** | Cho phép một object thay đổi hành vi khi trạng thái nội bộ của nó thay đổi. Object dường như đã thay đổi class của nó. |
| **Tên khác** | Objects for States |
| **Nhóm (GoF)** | Behavioral — phân chia trách nhiệm và cách các object giao tiếp với nhau |
| **Phạm vi** | Object — dùng composition: Context giữ tham chiếu tới một State object, đổi được lúc runtime |
| **Từ khóa nhận diện** | "Finite State Machine", "workflow nhiều bước", "cùng một hành động nhưng kết quả khác nhau tùy trạng thái", "`switch (status)` lặp lại ở nhiều method" |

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
      [⭐ State]
      Strategy
      Template Method
      Visitor
```

---

## 2. Problem — Vấn đề

Một CMS có class `Document` với 3 trạng thái: **Draft → Moderation → Published**. Method `publish()` hành xử khác nhau theo trạng thái và theo vai trò người dùng:

- **Draft:** chuyển sang Moderation.
- **Moderation:** nếu là admin thì chuyển sang Published, nếu không thì từ chối.
- **Published:** không làm gì.

Cách viết phổ biến (và tệ): một `switch (state)` trong **mỗi** method (`publish()`, `reject()`, `edit()`, `render()`…). Thêm trạng thái mới (ví dụ `Archived`) → phải sửa **tất cả** các `switch` → vi phạm Open/Closed, dễ sót, khó đọc.

```mermaid
flowchart TB
    P["publish()"] --> SW{"switch (state)"}
    SW -- "DRAFT" --> A["state = MODERATION"]
    SW -- "MODERATION" --> B{"isAdmin?"}
    B -- "yes" --> C["state = PUBLISHED"]
    B -- "no" --> D["throw error"]
    SW -- "PUBLISHED" --> E["do nothing"]
    SW -. "thêm ARCHIVED?<br/>sửa mọi switch" .-> X["❌"]

    style SW fill:#fadbd8,stroke:#c0392b,color:#1a1a1a
    style X fill:#fadbd8,stroke:#c0392b,color:#1a1a1a
```

---

## 3. Solution — Giải pháp

1. Tạo interface `DocumentState` khai báo các hành động phụ thuộc trạng thái (`publish()`, `reject()`…).
2. Mỗi trạng thái là **một class** implement interface đó: `DraftState`, `ModerationState`, `PublishedState`.
3. `Document` (*Context*) giữ tham chiếu `state` hiện tại và **delegate** mọi lời gọi cho nó.
4. Chính các State quyết định **chuyển sang state nào tiếp theo** bằng cách gọi `document.setState(...)`.

```mermaid
sequenceDiagram
    autonumber
    participant C as Client
    participant D as Document (Context)
    participant S1 as DraftState
    participant S2 as ModerationState

    C->>D: publish()
    D->>S1: publish(doc)
    S1->>D: setState(new ModerationState)
    C->>D: publish()
    D->>S2: publish(doc)
    Note right of S2: Admin duyệt
    S2->>D: setState(new PublishedState)
```

> [!tip] Ý tưởng cốt lõi
> `if/else` theo trạng thái được thay bằng **đa hình (polymorphism)**. Mỗi class State chỉ lo hành vi của **chính nó** → thêm `ArchivedState` = thêm một class, không đụng tới các state khác.

### 3.1 State Machine

```mermaid
stateDiagram-v2
    [*] --> Draft
    Draft --> Moderation : publish()
    Moderation --> Published : publish() bởi admin
    Moderation --> Draft : reject()
    Published --> Draft : expire()
    Published --> [*]
```

---

## 4. Real-world Analogy — Minh họa đời thực

**Đèn giao thông**: cùng một sự kiện "hết giờ" (`next()`), nhưng đèn **Xanh** chuyển sang **Vàng**, **Vàng** sang **Đỏ**, **Đỏ** sang **Xanh**. Hành vi (cho xe đi / chuẩn bị dừng / dừng) phụ thuộc hoàn toàn vào trạng thái hiện tại. Cột đèn không cần một mớ `if` — mỗi màu tự biết màu tiếp theo.

```mermaid
flowchart LR
    T["🚦 Cột đèn"] --> G["🟢 Xanh"] --> Y["🟡 Vàng"] --> R["🔴 Đỏ"] --> G

    T -.tương ứng.-> CX["Context"]
    G -.tương ứng.-> CS["ConcreteState"]
    E["⏱️ Sự kiện hết giờ"] -.tương ứng.-> M["Method gọi trên Context"]

    style T fill:#fdebd0,stroke:#e67e22,stroke-width:2px,color:#1a1a1a
    style CX fill:#fdebd0,stroke:#e67e22,color:#1a1a1a
```

---

## 5. Structure — Cấu trúc

### 5.1 Class Diagram

```mermaid
classDiagram
    direction LR
    class Document {
        -DocumentState state
        +setState(s)
        +publish()
        +reject()
    }
    class DocumentState {
        <<interface>>
        +publish(doc)
        +reject(doc)
    }
    class DraftState {
        +publish(doc)
        +reject(doc)
    }
    class ModerationState {
        +publish(doc)
        +reject(doc)
    }
    class PublishedState {
        +publish(doc)
        +reject(doc)
    }

    Document o--> DocumentState : delegates
    DocumentState <|.. DraftState
    DocumentState <|.. ModerationState
    DocumentState <|.. PublishedState
    DraftState ..> Document : setState()
    ModerationState ..> Document : setState()
```

### 5.2 Vai trò các thành phần

| Thành phần | Vai trò | Trong ví dụ |
|---|---|---|
| **Context** | Giữ tham chiếu tới state hiện tại, delegate hành vi, cho phép đổi state | `Document` |
| **State** | Interface khai báo các hành vi phụ thuộc trạng thái | `DocumentState` |
| **ConcreteState** | Cài đặt hành vi cho một trạng thái; **biết** và **kích hoạt** chuyển trạng thái | `DraftState`, `ModerationState`, `PublishedState` |
| **Client** | Chỉ làm việc với Context, không thấy các State | `Main` |

### 5.3 State vs Strategy — "anh em sinh đôi"

Hai pattern có **class diagram gần như giống hệt** (Context + interface + nhiều implementation), nhưng **ý đồ khác nhau**:

```mermaid
flowchart LR
    subgraph ST["State"]
        S1["DraftState"] -- "tự chuyển sang" --> S2["ModerationState"]
        S2 -- "tự chuyển sang" --> S3["PublishedState"]
    end
    subgraph SG["Strategy"]
        CL["Client"] -- "chọn" --> G1["CarRoute"]
        CL -- "hoặc chọn" --> G2["WalkRoute"]
    end
    style ST fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
    style SG fill:#d6eaf8,stroke:#2980b9,color:#1a1a1a
```

| Tiêu chí | State | [[w5/03-behavioral-patterns/08-strategy\|Strategy]] |
|---|---|---|
| Ai đổi object bên trong? | **Chính các State** (tự chuyển) | **Client** (chọn từ bên ngoài) |
| Các implementation biết nhau? | **Có** — biết state kế tiếp | **Không** — độc lập hoàn toàn |
| Mục đích | Mô hình hóa **vòng đời / state machine** | Hoán đổi **thuật toán** |

---

## 6. Code mẫu (Java)

```java
// 1. State interface
interface DocumentState {
    void publish(Document doc);
}

// 2. Concrete States — mỗi state tự quyết định state tiếp theo
class DraftState implements DocumentState {
    public void publish(Document doc) {
        System.out.println("Draft -> gửi kiểm duyệt");
        doc.setState(new ModerationState());
    }
}

class ModerationState implements DocumentState {
    public void publish(Document doc) {
        if (doc.isAdmin()) {
            System.out.println("Moderation -> đã xuất bản");
            doc.setState(new PublishedState());
        } else {
            System.out.println("Moderation -> cần admin duyệt");
        }
    }
}

class PublishedState implements DocumentState {
    public void publish(Document doc) {
        System.out.println("Published -> đã xuất bản rồi, bỏ qua");
    }
}

// 3. Context — không còn if/else theo trạng thái
class Document {
    private DocumentState state = new DraftState();
    private final boolean admin;

    Document(boolean admin) { this.admin = admin; }

    void setState(DocumentState s) { this.state = s; }
    boolean isAdmin() { return admin; }

    public void publish() { state.publish(this); }   // delegate
}

// 4. Client
public class Main {
    public static void main(String[] args) {
        Document doc = new Document(true);
        doc.publish();   // Output: Draft -> gửi kiểm duyệt
        doc.publish();   // Output: Moderation -> đã xuất bản
        doc.publish();   // Output: Published -> đã xuất bản rồi, bỏ qua
    }
}
```

---

## 7. Đánh giá & Liên kết kiến thức

| ✅ Ưu điểm | ❌ Nhược điểm |
|---|---|
| **Single Responsibility:** code của mỗi trạng thái nằm ở một class riêng | **Overkill** nếu chỉ có 2–3 trạng thái và hiếm khi đổi |
| **Open/Closed:** thêm state mới không sửa state cũ / Context | Tăng số lượng class |
| Loại bỏ các `switch`/cờ điều kiện cồng kềnh | Logic chuyển trạng thái **phân tán** ở nhiều class, khó nhìn toàn cảnh |
| Chuyển trạng thái trở nên **tường minh** | Các ConcreteState coupling với nhau (biết state kế tiếp) |

```chart
type: radar
labels: [Phổ biến, Dễ hiểu, Linh hoạt, Giảm coupling, Ít phức tạp]
series:
  - title: State
    data: [4, 4, 4, 3, 3]
width: 55%
beginAtZero: true
```

```mermaid
flowchart LR
    ST((State))
    ST -- "cùng cấu trúc, khác ý đồ" --- SG[["Strategy<br/>(client chọn thuật toán)"]]
    ST -- "state có thể là Singleton / Flyweight" --- FW[["Flyweight<br/>(chia sẻ state object)"]]
    ST -- "đổi state rồi thông báo" --- OB[["Observer"]]
    ST -- "lưu / khôi phục state" --- MM[["Memento"]]
    ST -. "thay thế" .-> IF["if/else + flags"]
```

**Liên kết kiến thức:**
- [[w3/02-modularizing-react-applications|W3 – Modularizing React]]: tinh thần giống nhau — dùng **đa hình thay cho if/else** rải rác; State áp dụng ý tưởng đó cho các cờ trạng thái (`isLoading`, `status === ...`).
- [[w3/03-headless-component|W3 – Headless Component]]: dropdown có các trạng thái `isOpen` / `selectedIndex` — logic chuyển trạng thái (open → navigating → selected → closed) chính là một state machine nhỏ được tách khỏi UI.
- So sánh: [[w5/03-behavioral-patterns/08-strategy|Strategy]] · [[w5/03-behavioral-patterns/06-observer|Observer]] · [[w5/03-behavioral-patterns/05-memento|Memento]] · [[w5/02-structural-patterns/06-flyweight|Flyweight]]

## 🔗 Liên kết kiến thức
- [[knowledge/w5/03-behavioral-patterns/00-index|Mục lục thư mục]]
