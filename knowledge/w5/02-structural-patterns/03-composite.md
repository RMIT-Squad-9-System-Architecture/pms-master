---
tags: [design-pattern, gof, structural-pattern, w5]
aliases: [Composite, Object Tree, Composite Pattern]
pattern-group: Structural
---
# 🌳 Composite Pattern

> [!abstract] TL;DR
> **Composite** cho phép gom các object thành **cấu trúc cây** và xử lý **object đơn lẻ (Leaf)** lẫn **nhóm object (Composite)** theo **cùng một cách** thông qua một interface chung. Client gọi `getSize()` trên một file hay một thư mục chứa hàng nghìn file đều như nhau — phần đệ quy do cây tự lo.

**Điều hướng:** [[w5/00-index|🏠 W5 Index]] · [[w5/01-overview|📘 Overview]] · [[w5/02-structural-patterns/00-index|🧱 Structural Patterns]] · ← Prev [[w5/02-structural-patterns/02-bridge|Bridge]] · Next → [[w5/02-structural-patterns/04-decorator|Decorator]]

---

## 1. Overview — Định nghĩa & Phân loại

| Thuộc tính | Nội dung |
|---|---|
| **Định nghĩa** | Tổ chức các object thành cấu trúc cây để biểu diễn quan hệ "**bộ phận – toàn thể**" (part–whole); cho phép client đối xử với object đơn lẻ và tổ hợp object một cách đồng nhất. |
| **Tên khác** | Object Tree |
| **Nhóm (GoF)** | Structural — tổ chức cách các class/object ghép lại với nhau |
| **Phạm vi** | Object — gồm `Component` (interface chung), `Leaf` (nút lá), `Composite` (nút chứa các con) |
| **Từ khóa nhận diện** | "Cấu trúc cây", "thư mục – file", "menu lồng menu", "đơn hàng chứa hộp chứa sản phẩm", "tính tổng đệ quy", "UI component tree" |

```mermaid
%%{init: {"theme": "base", "themeVariables": {"git0": "#2C3E50", "gitBranchLabel0": "#ffffff", "cScale0": "#1F618D", "cScaleLabel0": "#ffffff", "cScale1": "#1E8449", "cScaleLabel1": "#ffffff", "cScale2": "#935116", "cScaleLabel2": "#ffffff", "cScale3": "#922B21", "cScaleLabel3": "#ffffff", "cScale4": "#6C3483", "cScaleLabel4": "#ffffff", "cScale5": "#117A65", "cScaleLabel5": "#ffffff", "cScale6": "#A04000", "cScaleLabel6": "#ffffff", "cScale7": "#1A5276", "cScaleLabel7": "#ffffff", "cScale8": "#7D6608", "cScaleLabel8": "#ffffff", "cScale9": "#4A235A", "cScaleLabel9": "#ffffff", "cScale10": "#0E6655", "cScaleLabel10": "#ffffff", "cScale11": "#2C3E50", "cScaleLabel11": "#ffffff"}}}%%
mindmap
  root((Design Patterns GoF))
    Creational
    Structural
      Adapter
      Bridge
      [⭐ Composite]
      Decorator
      Facade
      Flyweight
      Proxy
    Behavioral
```

---

## 2. Problem — Vấn đề

Bạn viết tính năng "**Tính dung lượng**" cho một trình quản lý file. Một `Folder` có thể chứa `File` **và** các `Folder` con khác, lồng nhau nhiều cấp. Nếu client phải tự xử lý:

- Phải liên tục kiểm tra `if (item instanceof File) ... else if (item instanceof Folder) ...`.
- Phải tự viết vòng lặp đệ quy ở **mọi nơi** cần duyệt cây (tính size, đếm file, tìm kiếm…).
- Thêm loại node mới (vd. `Shortcut`) → sửa tất cả những chỗ `instanceof` đó.

```mermaid
flowchart TB
    Client["🧑‍💻 Client<br/>if File... else if Folder..."]
    Client --> R["📁 root"]
    R --> F1["📄 a.txt"]
    R --> D1["📁 photos"]
    D1 --> F2["🖼️ cat.png"]
    D1 --> D2["📁 2024"]
    D2 --> F3["🖼️ dog.png"]

    style Client fill:#fadbd8,stroke:#c0392b,color:#1a1a1a
```

---

## 3. Solution — Giải pháp

1. Định nghĩa interface chung **`Component`** (`FileSystemItem`) với method `getSize()`.
2. **Leaf** (`File`) trả về kích thước của chính nó.
3. **Composite** (`Folder`) giữ danh sách `children` kiểu `Component` và **ủy quyền** cho từng con rồi cộng kết quả lại.
4. Client chỉ gọi `root.getSize()` — **không cần biết** đang làm việc với file hay folder.

```mermaid
sequenceDiagram
    autonumber
    participant C as Client
    participant R as Folder root
    participant A as File a.txt
    participant P as Folder photos
    participant X as File cat.png

    C->>R: getSize()
    Note over R,X: (giản lược: bỏ qua thư mục 2024)
    R->>A: getSize()
    A-->>R: 10
    R->>P: getSize()
    P->>X: getSize()
    X-->>P: 200
    P-->>R: 200
    R-->>C: 210
```

> [!tip] Ý tưởng cốt lõi
> Leaf và Composite **cùng implement một interface** → Composite có thể chứa cả Leaf lẫn Composite khác. Đệ quy xảy ra **tự nhiên** qua đa hình, client không cần viết `instanceof`.

---

## 4. Real-world Analogy — Minh họa đời thực

**Quân đội**: Tổng tư lệnh ra lệnh cho các sư đoàn → sư đoàn ra lệnh cho các trung đoàn → … → tới từng người lính. Mệnh lệnh "hành quân!" được truyền **giống nhau** cho một nhóm hay một cá nhân; mỗi cấp chỉ việc chuyển tiếp xuống cấp dưới.

```mermaid
flowchart TB
    G["🎖️ Tổng tư lệnh"] --> S1["Sư đoàn 1"]
    G --> S2["Sư đoàn 2"]
    S1 --> L1["🪖 Lính A"]
    S1 --> L2["🪖 Lính B"]
    S2 --> L3["🪖 Lính C"]

    S1 -.tương ứng.-> CO["Composite"]
    L1 -.tương ứng.-> LE["Leaf"]
    G -.tương ứng.-> CL["Client gọi trên root"]

    style S1 fill:#fdebd0,stroke:#e67e22,stroke-width:2px,color:#1a1a1a
    style CO fill:#fdebd0,stroke:#e67e22,color:#1a1a1a
    style L1 fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
    style LE fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
```

---

## 5. Structure — Cấu trúc

### 5.1 Class Diagram

```mermaid
classDiagram
    direction TB
    class Client
    class FileSystemItem {
        <<interface>>
        +getName() String
        +getSize() long
    }
    class File {
        -String name
        -long size
        +getSize() long
    }
    class Folder {
        -String name
        -List children
        +add(item)
        +remove(item)
        +getSize() long
    }

    Client --> FileSystemItem : sử dụng
    FileSystemItem <|.. File : implements
    FileSystemItem <|.. Folder : implements
    Folder o--> "0..*" FileSystemItem : children
```

### 5.2 Vai trò các thành phần

| Thành phần | Vai trò | Trong ví dụ |
|---|---|---|
| **Component** | Interface chung cho mọi node trong cây | `FileSystemItem` |
| **Leaf** | Node không có con, làm công việc thật | `File` |
| **Composite** (Container) | Node chứa danh sách con (Leaf hoặc Composite), ủy quyền & tổng hợp kết quả | `Folder` |
| **Client** | Làm việc với mọi node qua `Component` | `Main` |

### 5.3 Transparency vs Safety

```mermaid
flowchart LR
    Q{"Đặt add/remove<br/>ở đâu?"}
    Q -- "Trong Component" --> T["Transparency<br/>✅ Client đối xử đồng nhất<br/>❌ Leaf.add() vô nghĩa"]
    Q -- "Chỉ trong Composite" --> S["Safety<br/>✅ Type-safe<br/>❌ Client đôi khi phải cast"]
    style T fill:#fef9e7,stroke:#f1c40f,color:#1a1a1a
    style S fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
```

---

## 6. Code mẫu (Java)

```java
import java.util.ArrayList;
import java.util.List;

// 1. Component
interface FileSystemItem {
    String getName();
    long getSize();
}

// 2. Leaf
class File implements FileSystemItem {
    private final String name;
    private final long size;
    File(String name, long size) { this.name = name; this.size = size; }
    public String getName() { return name; }
    public long getSize() { return size; }
}

// 3. Composite
class Folder implements FileSystemItem {
    private final String name;
    private final List<FileSystemItem> children = new ArrayList<>();
    Folder(String name) { this.name = name; }

    Folder add(FileSystemItem item) { children.add(item); return this; }

    public String getName() { return name; }
    public long getSize() {
        long total = 0;
        for (FileSystemItem child : children) total += child.getSize(); // đệ quy qua đa hình
        return total;
    }
}

// 4. Client
public class Main {
    public static void main(String[] args) {
        Folder y2024 = new Folder("2024").add(new File("dog.png", 300));
        Folder photos = new Folder("photos").add(new File("cat.png", 200)).add(y2024);
        Folder root = new Folder("root").add(new File("a.txt", 10)).add(photos);

        System.out.println(root.getSize());              // Output: 510
        System.out.println(new File("b.txt", 5).getSize()); // Output: 5  (cùng cách gọi)
    }
}
```

---

## 7. Đánh giá & Liên kết kiến thức

| ✅ Ưu điểm | ❌ Nhược điểm |
|---|---|
| Xử lý cây phức tạp dễ dàng nhờ **đa hình + đệ quy** | Khó tạo interface chung nếu Leaf và Composite khác nhau quá nhiều (interface bị "quá chung chung") |
| **Open/Closed:** thêm loại node mới không sửa client | Khó **giới hạn** loại con được phép (vd. Folder chỉ chứa ảnh) bằng type system |
| Client code đơn giản, không cần `instanceof` | Duyệt cây sâu có thể tốn hiệu năng nếu không cache |

```chart
type: radar
labels: [Phổ biến, Dễ hiểu, Linh hoạt, Giảm coupling, Ít phức tạp]
series:
  - title: Composite
    data: [4, 4, 4, 3, 3]
width: 55%
beginAtZero: true
```

```mermaid
flowchart LR
    CO((Composite))
    CO -- "duyệt cây" --- IT[["Iterator"]]
    CO -- "thêm thao tác trên cây" --- VI[["Visitor"]]
    CO -- "chia sẻ Leaf để tiết kiệm RAM" --- FW[["Flyweight"]]
    CO -- "cấu trúc đệ quy giống nhau" --- DE[["Decorator<br/>(chỉ 1 con)"]]
    CO -- "request đi từ lá lên gốc" --- CR[["Chain of Responsibility"]]
    CO -. "áp dụng ở UI" .-> RT["React component tree"]
```

**Liên kết kiến thức:**
- [[w3/03-headless-component|W3 – Headless Component]]: **React component tree** là Composite — một `<Menu>` chứa `<MenuItem>` hoặc `<SubMenu>` lồng nhau, tất cả đều là "component" và được render đồng nhất.
- [[w3/02-modularizing-react-applications|W3 – Modularizing React]]: việc chia UI thành các component nhỏ lồng nhau (page → section → item) dựa trên cấu trúc cây part–whole.
- Behavioral liên quan: [[w5/03-behavioral-patterns/03-iterator|Iterator]] (duyệt cây) · [[w5/03-behavioral-patterns/10-visitor|Visitor]] (thêm thao tác cho cả cây) · [[w5/03-behavioral-patterns/01-chain-of-responsibility|Chain of Responsibility]] (truyền request theo quan hệ cha–con)
- So sánh: [[w5/02-structural-patterns/04-decorator|Decorator]] · [[w5/02-structural-patterns/06-flyweight|Flyweight]]

## 🔗 Liên kết kiến thức
- [[knowledge/w5/02-structural-patterns/00-index|Mục lục thư mục]]
