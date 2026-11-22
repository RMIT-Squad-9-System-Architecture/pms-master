---
tags: [design-pattern, gof, structural-pattern, w5]
aliases: [Flyweight, Cache, Flyweight Pattern]
pattern-group: Structural
---
# 🪶 Flyweight Pattern

> [!abstract] TL;DR
> **Flyweight** giúp nhét **nhiều object hơn** vào RAM bằng cách **chia sẻ phần trạng thái chung** (**intrinsic state** — bất biến, dùng chung) giữa nhiều object, thay vì mỗi object tự lưu một bản sao. Phần dữ liệu riêng của từng object (**extrinsic state**) được tách ra và truyền vào khi cần.

**Điều hướng:** [[w5/00-index|🏠 W5 Index]] · [[w5/01-overview|📘 Overview]] · [[w5/02-structural-patterns/00-index|🧱 Structural Patterns]] · ← Prev [[w5/02-structural-patterns/05-facade|Facade]] · Next → [[w5/02-structural-patterns/07-proxy|Proxy]]

---

## 1. Overview — Định nghĩa & Phân loại

| Thuộc tính | Nội dung |
|---|---|
| **Định nghĩa** | Dùng **chia sẻ (sharing)** để hỗ trợ hiệu quả một số lượng rất lớn các object nhỏ (fine-grained), bằng cách tách trạng thái thành **intrinsic** (dùng chung) và **extrinsic** (riêng theo ngữ cảnh). |
| **Tên khác** | Cache |
| **Nhóm (GoF)** | Structural — tổ chức cách các class/object ghép lại với nhau |
| **Phạm vi** | Object — gồm `Flyweight` (chứa intrinsic state), `FlyweightFactory` (quản lý pool/cache), `Context` (chứa extrinsic state) |
| **Từ khóa nhận diện** | "Hàng triệu object giống nhau", "hết RAM", "cây / hạt (particle) / viên đạn trong game", "ký tự trong text editor", "dữ liệu trùng lặp giữa nhiều object" |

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
      Facade
      [⭐ Flyweight]
      Proxy
    Behavioral
```

---

## 2. Problem — Vấn đề

Bạn làm game có một **khu rừng 1.000.000 cây**. Mỗi object `Tree` lưu: tọa độ `x, y` (vài byte) **và** `name`, `color`, `texture` (ảnh ~ vài KB). Nhưng thực ra chỉ có **3 loại cây** (Thông, Sồi, Phong)!

- 1.000.000 × texture vài KB → **hàng GB RAM**, game crash trên máy yếu.
- Hầu hết dữ liệu là **trùng lặp** — texture "Thông" bị copy hàng trăm nghìn lần.

```mermaid
pie
    title RAM của 1 object Tree (ước lượng, %)
    "Texture + color + name (trùng lặp)" : 95
    "Tọa độ x, y (riêng)" : 5
```

---

## 3. Solution — Giải pháp

1. Tách trạng thái của `Tree` làm hai:
   - **Intrinsic** (`name`, `color`, `texture`) → đưa vào object **`TreeType`** (flyweight), **bất biến** và **dùng chung**.
   - **Extrinsic** (`x`, `y`) → giữ lại trong object **`Tree`** (context) nhẹ, hoặc truyền vào method.
2. **`TreeFactory`** quản lý một **pool/cache**: nếu `TreeType` đã tồn tại thì trả về object cũ, chưa có mới tạo.
3. Kết quả: **1.000.000 `Tree` nhỏ** + **chỉ 3 `TreeType`** dùng chung.

```mermaid
sequenceDiagram
    autonumber
    participant C as Forest (Client)
    participant F as TreeFactory
    participant T as TreeType Pine

    C->>F: getType("Pine", green, "pine.png")
    alt chưa có trong cache
        F->>T: new TreeType(...)
        F->>F: cache.put("Pine", T)
    else đã có
        F->>F: cache.get("Pine")
    end
    F-->>C: TreeType (dùng chung)
    C->>T: draw(x=10, y=20)
    Note right of T: Extrinsic state<br/>được truyền vào
```

> [!tip] Ý tưởng cốt lõi
> Flyweight **phải bất biến (immutable)** — vì nhiều context đang dùng chung, nếu một nơi sửa `texture` thì mọi cây cùng loại đều bị ảnh hưởng. Chỉ áp dụng khi **thật sự** có vấn đề bộ nhớ.

### 3.1 Intrinsic vs Extrinsic State

```mermaid
flowchart LR
    T["🌲 Tree (ban đầu)<br/>x, y, name, color, texture"]
    T -- "tách" --> IN["🔒 Intrinsic state<br/>name, color, texture<br/>• giống nhau giữa nhiều object<br/>• bất biến, DÙNG CHUNG<br/>→ TreeType (Flyweight)"]
    T -- "tách" --> EX["📍 Extrinsic state<br/>x, y<br/>• riêng cho từng object<br/>• thay đổi theo ngữ cảnh<br/>→ Tree (Context)"]
    style IN fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
    style EX fill:#d6eaf8,stroke:#2980b9,color:#1a1a1a
```

---

## 4. Real-world Analogy — Minh họa đời thực

**Bộ chữ in (font) trong trình soạn thảo**: một tài liệu có hàng chục nghìn chữ "a", nhưng hình dạng (glyph) của chữ "a" trong font Arial chỉ được lưu **một lần**. Mỗi vị trí trên trang chỉ lưu "dùng glyph nào + đặt ở đâu".

```mermaid
flowchart LR
    G["🔤 Glyph 'a' (Arial)<br/>lưu 1 lần"]
    P1["vị trí (1,1)"] --> G
    P2["vị trí (1,7)"] --> G
    P3["vị trí (5,3)"] --> G

    G -.tương ứng.-> FW["Flyweight<br/>(intrinsic)"]
    P1 -.tương ứng.-> CT["Context<br/>(extrinsic)"]

    style G fill:#fdebd0,stroke:#e67e22,stroke-width:2px,color:#1a1a1a
    style FW fill:#fdebd0,stroke:#e67e22,color:#1a1a1a
```

---

## 5. Structure — Cấu trúc

### 5.1 Class Diagram

```mermaid
classDiagram
    direction LR
    class Forest {
        -List trees
        +plantTree(x, y, name, color, texture)
        +draw()
    }
    class Tree {
        -int x
        -int y
        -TreeType type
        +draw()
    }
    class TreeType {
        -String name
        -String color
        -String texture
        +draw(x, y)
    }
    class TreeFactory {
        -Map cache
        +getType(name, color, texture) TreeType
    }

    Forest o--> "*" Tree : context
    Tree --> TreeType : dùng chung
    Forest ..> TreeFactory : xin flyweight
    TreeFactory o--> "*" TreeType : pool
```

### 5.2 Vai trò các thành phần

| Thành phần | Vai trò | Trong ví dụ |
|---|---|---|
| **Flyweight** | Chứa intrinsic state, bất biến, dùng chung | `TreeType` |
| **Context** | Chứa extrinsic state + tham chiếu tới flyweight | `Tree` |
| **Flyweight Factory** | Quản lý pool, trả về flyweight có sẵn hoặc tạo mới | `TreeFactory` |
| **Client** | Tính/lưu extrinsic state, gọi flyweight | `Forest` |

### 5.3 Nhiều Context ↔ ít Flyweight

```mermaid
flowchart LR
    subgraph Contexts["1.000.000 Tree (nhẹ)"]
        T1["Tree (10,20)"]
        T2["Tree (55,8)"]
        T3["Tree (91,40)"]
        T4["Tree (3,77)"]
    end
    subgraph Pool["TreeFactory pool (chỉ vài object)"]
        PI["🌲 Pine"]
        OA["🌳 Oak"]
    end
    T1 --> PI
    T2 --> PI
    T3 --> OA
    T4 --> PI
    style Pool fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
```

---

## 6. Code mẫu (Java)

```java
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// 1. Flyweight — intrinsic state, bất biến
final class TreeType {
    private final String name, color, texture;
    TreeType(String name, String color, String texture) {
        this.name = name; this.color = color; this.texture = texture;
    }
    void draw(int x, int y) {   // extrinsic state truyền vào
        System.out.println("Draw " + name + " at (" + x + "," + y + ")");
    }
}

// 2. Flyweight Factory — pool/cache
class TreeFactory {
    private static final Map<String, TreeType> cache = new HashMap<>();
    static TreeType getType(String name, String color, String texture) {
        return cache.computeIfAbsent(name, k -> new TreeType(name, color, texture));
    }
    static int size() { return cache.size(); }
}

// 3. Context — extrinsic state
class Tree {
    private final int x, y;
    private final TreeType type;
    Tree(int x, int y, TreeType type) { this.x = x; this.y = y; this.type = type; }
    void draw() { type.draw(x, y); }
}

// 4. Client
public class Main {
    public static void main(String[] args) {
        List<Tree> forest = new ArrayList<>();
        forest.add(new Tree(10, 20, TreeFactory.getType("Pine", "green", "pine.png")));
        forest.add(new Tree(55, 8,  TreeFactory.getType("Pine", "green", "pine.png")));
        forest.add(new Tree(91, 40, TreeFactory.getType("Oak",  "dark",  "oak.png")));

        forest.forEach(Tree::draw);
        // Output:
        // Draw Pine at (10,20)
        // Draw Pine at (55,8)
        // Draw Oak at (91,40)
        System.out.println("Trees: " + forest.size() + ", TreeTypes: " + TreeFactory.size());
        // Output: Trees: 3, TreeTypes: 2
    }
}
```

> [!example] Trong thư viện chuẩn Java
> `Integer.valueOf(127)` trả về object được cache sẵn (-128..127); **String pool** cũng là Flyweight — các literal giống nhau dùng chung một object.

---

## 7. Đánh giá & Liên kết kiến thức

| ✅ Ưu điểm | ❌ Nhược điểm |
|---|---|
| **Tiết kiệm RAM đáng kể** khi có rất nhiều object tương tự | Đánh đổi RAM lấy **CPU**: phải tính/truyền extrinsic state mỗi lần gọi |
| Cho phép chạy được những hệ thống mà trước đó không vừa bộ nhớ | Code phức tạp hơn, khó hiểu với người mới (state bị tách đôi) |
| | Flyweight phải immutable; dùng chung giữa nhiều thread cần cẩn thận với factory |
| | Vô ích nếu không có vấn đề bộ nhớ → dễ bị **over-engineering** |

```chart
type: radar
labels: [Phổ biến, Dễ hiểu, Linh hoạt, Giảm coupling, Ít phức tạp]
series:
  - title: Flyweight
    data: [1, 2, 2, 2, 2]
width: 55%
beginAtZero: true
```

```mermaid
flowchart LR
    FW((Flyweight))
    FW -- "chia sẻ Leaf node của cây" --- CO[["Composite"]]
    FW -- "nhiều object nhỏ dùng chung<br/>vs 1 instance duy nhất" --- SI[["Singleton"]]
    FW -- "1 Facade vs nhiều object nhỏ" --- FA[["Facade"]]
    FW -- "State object không có field<br/>có thể là flyweight" --- ST[["State / Strategy"]]
    FW -. "cùng tinh thần" .-> CA["Caching / Object pool"]
```

**Liên kết kiến thức:**
- [[w2/06-backend-architecture-style|W2 – Backend Styles]]: ý tưởng **chia sẻ dữ liệu dùng chung thay vì sao chép** cũng xuất hiện ở caching tầng backend (cache entry dùng chung cho nhiều request).
- [[w3/02-modularizing-react-applications|W3 – Modularizing React]]: tách **dữ liệu dùng chung** (domain model, config) khỏi **dữ liệu riêng của từng instance** (props) — cùng tư duy intrinsic/extrinsic.
- So sánh: [[w5/02-structural-patterns/03-composite|Composite]] · [[w5/02-structural-patterns/05-facade|Facade]] · [[w5/03-behavioral-patterns/07-state|State]] · [[w5/03-behavioral-patterns/08-strategy|Strategy]]

## 🔗 Liên kết kiến thức
- [[knowledge/w5/02-structural-patterns/00-index|Mục lục thư mục]]
