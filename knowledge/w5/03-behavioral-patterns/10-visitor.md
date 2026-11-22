---
tags: [design-pattern, gof, behavioral-pattern, w5]
aliases: [Visitor, Visitor Pattern, Double Dispatch]
pattern-group: Behavioral
---
# 🧳 Visitor Pattern

> [!abstract] TL;DR
> **Visitor** tách **thuật toán (thao tác)** ra khỏi **các object mà nó xử lý**. Mỗi thao tác mới (export XML, tính diện tích, xuất JSON…) là **một class Visitor**, còn các element chỉ cần một method `accept(visitor)` — nhờ kỹ thuật **double dispatch**, đúng method `visitXxx()` sẽ được gọi cho đúng loại element.

**Điều hướng:** [[w5/00-index|🏠 W5 Index]] · [[w5/01-overview|📘 Overview]] · [[w5/03-behavioral-patterns/00-index|🧠 Behavioral Patterns]] · ← Prev [[w5/03-behavioral-patterns/09-template-method|Template Method]] · Back → [[w5/00-index|W5 Index]]

---

## 1. Overview — Định nghĩa & Phân loại

| Thuộc tính | Nội dung |
|---|---|
| **Định nghĩa** | Tách biệt các thuật toán xử lý ra khỏi các object mà thuật toán đó thao tác trên, cho phép thêm thao tác mới mà không sửa class của các object. |
| **Tên khác** | Double Dispatch |
| **Nhóm (GoF)** | Behavioral — phân chia trách nhiệm và cách các object giao tiếp với nhau |
| **Phạm vi** | Object — thường áp dụng trên một **cấu trúc object** (list, cây [[w5/02-structural-patterns/03-composite\|Composite]], AST) |
| **Từ khóa nhận diện** | "Thêm thao tác mới trên các class **ít thay đổi**", "export sang nhiều định dạng", "không được / không muốn sửa class gốc", "duyệt cây cú pháp (AST)", "`instanceof` chain" |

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
      Strategy
      Template Method
      [⭐ Visitor]
```

---

## 2. Problem — Vấn đề

App vẽ hình có các class `Circle`, `Rectangle`, `Dot`. Sếp yêu cầu **export sang XML**. Rồi tuần sau: **export JSON**. Tháng sau: **tính tổng diện tích**…

- Cách 1: thêm `exportXml()`, `exportJson()`, `area()`… vào **từng** class hình → class hình (vốn đã ổn định, đã test kỹ) bị sửa liên tục, bị "ô nhiễm" bởi logic không thuộc về nó (vi phạm Single Responsibility).
- Cách 2: viết một hàm ngoài dùng chuỗi `if (shape instanceof Circle) ... else if (shape instanceof Rectangle) ...` → dễ quên một loại, không được compiler kiểm tra.

```mermaid
flowchart TB
    subgraph S["Các class hình (ổn định)"]
        C["Circle<br/>+ exportXml()<br/>+ exportJson()<br/>+ area() ..."]
        R["Rectangle<br/>+ exportXml()<br/>+ exportJson()<br/>+ area() ..."]
    end
    N["🆕 Yêu cầu thao tác mới"] -- "❌ sửa TẤT CẢ class" --> C
    N -- "❌ sửa TẤT CẢ class" --> R
    style C fill:#fadbd8,stroke:#c0392b,color:#1a1a1a
    style R fill:#fadbd8,stroke:#c0392b,color:#1a1a1a
```

---

## 3. Solution — Giải pháp

1. Đưa mỗi thao tác vào **một class Visitor** riêng (`XmlExportVisitor`, `AreaVisitor`), có **một method cho mỗi loại element**: `visitCircle(Circle)`, `visitRectangle(Rectangle)`.
2. Mỗi element thêm **duy nhất một lần** method `accept(Visitor v)` với thân là `v.visitCircle(this)` — element tự "giới thiệu" kiểu của mình.
3. Client chỉ việc gọi `shape.accept(visitor)`.

**Double dispatch:** method thực sự chạy phụ thuộc vào **2 kiểu runtime** — kiểu của *element* (lần dispatch 1: `accept`) và kiểu của *visitor* (lần dispatch 2: `visitXxx`).

```mermaid
sequenceDiagram
    autonumber
    participant Cl as Client
    participant S as shape (runtime Circle)
    participant V as XmlExportVisitor

    Cl->>S: accept(xmlVisitor)
    Note right of S: Dispatch 1: Java chọn<br/>Circle.accept theo kiểu element
    S->>V: visitCircle(this)
    Note right of V: Dispatch 2: chọn<br/>XmlExportVisitor.visitCircle theo kiểu visitor
    V-->>S: "circle xml"
    S-->>Cl: "circle xml"
```

> [!tip] Ý tưởng cốt lõi
> Java chỉ có **single dispatch** (chọn method theo kiểu runtime của **receiver**; overload chọn theo kiểu **compile-time** của tham số). `accept()` là "mẹo" để bắt chương trình dispatch **thêm một lần nữa** → thêm thao tác mới = thêm 1 Visitor, **không sửa** class element nào.

---

## 4. Real-world Analogy — Minh họa đời thực

Một **nhân viên bảo hiểm** đi chào hàng khắp thành phố. Với mỗi loại tòa nhà, anh ta mời một gói khác nhau:
- Nhà dân → bảo hiểm y tế.
- Ngân hàng → bảo hiểm trộm cắp.
- Quán cà phê → bảo hiểm cháy nổ.

Tòa nhà chỉ cần "**mở cửa đón khách**" (`accept`); việc chọn gói nào là kiến thức của **nhân viên** (visitor). Muốn bán thêm loại dịch vụ mới (ví dụ kiểm tra PCCC)? Cử thêm một **nhân viên khác** — không cần xây lại tòa nhà.

```mermaid
flowchart LR
    Agent["🧑‍💼 Nhân viên bảo hiểm"] -- "ghé thăm" --> H["🏠 Nhà dân"]
    Agent -- "ghé thăm" --> B["🏦 Ngân hàng"]
    Agent -- "ghé thăm" --> Cf["☕ Quán cà phê"]

    Agent -.tương ứng.-> V["Visitor"]
    H -.tương ứng.-> E["ConcreteElement"]
    D["🚪 Mở cửa đón khách"] -.tương ứng.-> AC["accept(visitor)"]

    style Agent fill:#fdebd0,stroke:#e67e22,stroke-width:2px,color:#1a1a1a
    style V fill:#fdebd0,stroke:#e67e22,color:#1a1a1a
```

---

## 5. Structure — Cấu trúc

### 5.1 Class Diagram

```mermaid
classDiagram
    direction LR
    class Shape {
        <<interface>>
        +accept(v) String
    }
    class Circle {
        +radius
        +accept(v) String
    }
    class Rectangle {
        +width
        +height
        +accept(v) String
    }
    class ShapeVisitor {
        <<interface>>
        +visitCircle(c) String
        +visitRectangle(r) String
    }
    class XmlExportVisitor {
        +visitCircle(c) String
        +visitRectangle(r) String
    }
    class JsonExportVisitor {
        +visitCircle(c) String
        +visitRectangle(r) String
    }

    Shape <|.. Circle
    Shape <|.. Rectangle
    ShapeVisitor <|.. XmlExportVisitor
    ShapeVisitor <|.. JsonExportVisitor
    Shape ..> ShapeVisitor : accept(v)
    ShapeVisitor ..> Circle : visits
    ShapeVisitor ..> Rectangle : visits
```

### 5.2 Vai trò các thành phần

| Thành phần | Vai trò | Trong ví dụ |
|---|---|---|
| **Visitor** | Interface khai báo một `visitXxx()` cho **mỗi** loại ConcreteElement | `ShapeVisitor` |
| **ConcreteVisitor** | Cài đặt **một thao tác** cho tất cả loại element | `XmlExportVisitor`, `JsonExportVisitor` |
| **Element** | Interface khai báo `accept(visitor)` | `Shape` |
| **ConcreteElement** | Cài đặt `accept()` bằng cách gọi đúng `visitXxx(this)` | `Circle`, `Rectangle` |
| **Client / Object Structure** | Giữ tập hợp element, cho visitor đi qua từng phần tử | `List<Shape>` / cây Composite |

### 5.3 Trade-off: thêm thao tác vs thêm element

```mermaid
flowchart LR
    V((Visitor))
    V -- "✅ Thêm THAO TÁC mới" --> OK["Chỉ thêm 1 ConcreteVisitor<br/>không sửa element"]
    V -- "❌ Thêm LOẠI ELEMENT mới" --> BAD["Phải thêm visitXxx()<br/>vào MỌI visitor"]
    style OK fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
    style BAD fill:#fadbd8,stroke:#c0392b,color:#1a1a1a
```

> [!warning] Khi nào KHÔNG nên dùng
> Khi tập class element **hay thay đổi**. Visitor chỉ phát huy khi cấu trúc element **ổn định** nhưng thao tác trên nó **thường xuyên được thêm**.

---

## 6. Code mẫu (Java)

```java
import java.util.List;

// 1. Visitor — mỗi loại element một method
interface ShapeVisitor {
    String visitCircle(Circle c);
    String visitRectangle(Rectangle r);
}

// 2. Element — chỉ thêm accept() một lần duy nhất
interface Shape {
    String accept(ShapeVisitor v);
}

class Circle implements Shape {
    final int radius;
    Circle(int radius) { this.radius = radius; }
    public String accept(ShapeVisitor v) { return v.visitCircle(this); }   // double dispatch
}

class Rectangle implements Shape {
    final int width, height;
    Rectangle(int w, int h) { this.width = w; this.height = h; }
    public String accept(ShapeVisitor v) { return v.visitRectangle(this); }
}

// 3. Concrete Visitors — mỗi thao tác một class
class XmlExportVisitor implements ShapeVisitor {
    public String visitCircle(Circle c) {
        return "<circle r=\"" + c.radius + "\"/>";
    }
    public String visitRectangle(Rectangle r) {
        return "<rect w=\"" + r.width + "\" h=\"" + r.height + "\"/>";
    }
}

class JsonExportVisitor implements ShapeVisitor {
    public String visitCircle(Circle c) {
        return "{\"type\":\"circle\",\"r\":" + c.radius + "}";
    }
    public String visitRectangle(Rectangle r) {
        return "{\"type\":\"rect\",\"w\":" + r.width + ",\"h\":" + r.height + "}";
    }
}

// 4. Client
public class Main {
    public static void main(String[] args) {
        List<Shape> shapes = List.of(new Circle(5), new Rectangle(2, 3));

        ShapeVisitor xml = new XmlExportVisitor();
        for (Shape s : shapes) System.out.println(s.accept(xml));
        // Output:
        // <circle r="5"/>
        // <rect w="2" h="3"/>

        ShapeVisitor json = new JsonExportVisitor();
        for (Shape s : shapes) System.out.println(s.accept(json));
        // Output:
        // {"type":"circle","r":5}
        // {"type":"rect","w":2,"h":3}
    }
}
```

---

## 7. Đánh giá & Liên kết kiến thức

| ✅ Ưu điểm | ❌ Nhược điểm |
|---|---|
| **Open/Closed:** thêm thao tác mới không sửa class element | Thêm **loại element mới** phải sửa **mọi** visitor |
| **Single Responsibility:** gom các biến thể của một thao tác vào một class | Visitor thường cần truy cập field của element → có thể **phá vỡ encapsulation** |
| Visitor có thể **tích lũy trạng thái** khi duyệt (ví dụ tổng diện tích) | Khó hiểu với người mới (double dispatch) |
| Hoạt động tốt với cấu trúc phức tạp như cây Composite / AST | Nhiều boilerplate (`accept`, `visitXxx`) |

```chart
type: radar
labels: [Phổ biến, Dễ hiểu, Linh hoạt, Giảm coupling, Ít phức tạp]
series:
  - title: Visitor
    data: [2, 2, 4, 3, 2]
width: 55%
beginAtZero: true
```

```mermaid
flowchart LR
    VI((Visitor))
    VI -- "thực thi thao tác trên cả cây" --- CO[["Composite<br/>(cấu trúc cây)"]]
    VI -- "dùng để duyệt các element" --- IT[["Iterator"]]
    VI -- "Visitor như một Command mạnh hơn" --- CM[["Command"]]
    VI -. "ứng dụng thực tế" .-> AST["Compiler AST<br/>Linter, ESLint, Babel"]
```

**Liên kết kiến thức:**
- [[w3/01-architectural-styles/01-overview|W3 – Architectural Styles]]: nhóm **Virtual machine** (interpreter, rule-based) — trình thông dịch / trình biên dịch duyệt cây cú pháp (AST) bằng Visitor — mỗi pass (type-check, optimize, codegen) là một visitor.
- So sánh: [[w5/02-structural-patterns/03-composite|Composite]] · [[w5/03-behavioral-patterns/03-iterator|Iterator]] · [[w5/03-behavioral-patterns/02-command|Command]]
- Quay lại: [[w5/03-behavioral-patterns/00-index|🧠 Behavioral Patterns]] · [[w5/00-index|🏠 W5 Index]]

## 🔗 Liên kết kiến thức
- [[knowledge/w5/03-behavioral-patterns/00-index|Mục lục thư mục]]
