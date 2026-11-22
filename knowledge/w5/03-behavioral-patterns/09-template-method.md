---
tags: [design-pattern, gof, behavioral-pattern, w5]
aliases: [Template Method, Template Method Pattern]
pattern-group: Behavioral
---
# 📋 Template Method Pattern

> [!abstract] TL;DR
> **Template Method** định nghĩa **bộ khung (skeleton)** của một thuật toán trong lớp cha, chia thành các **bước**. Lớp con được **override một số bước** cụ thể nhưng **không được thay đổi thứ tự / cấu trúc** tổng thể của thuật toán.

**Điều hướng:** [[w5/00-index|🏠 W5 Index]] · [[w5/01-overview|📘 Overview]] · [[w5/03-behavioral-patterns/00-index|🧠 Behavioral Patterns]] · ← Prev [[w5/03-behavioral-patterns/08-strategy|Strategy]] · Next → [[w5/03-behavioral-patterns/10-visitor|Visitor]]

---

## 1. Overview — Định nghĩa & Phân loại

| Thuộc tính | Nội dung |
|---|---|
| **Định nghĩa** | Định nghĩa bộ khung của thuật toán ở lớp cha, nhưng cho phép các lớp con ghi đè (override) các bước cụ thể mà không làm thay đổi cấu trúc thuật toán. |
| **Tên khác** | — |
| **Nhóm (GoF)** | Behavioral — phân chia trách nhiệm và cách các object giao tiếp với nhau |
| **Phạm vi** | **Class** — dựa trên **kế thừa** (inheritance), cố định lúc compile-time |
| **Từ khóa nhận diện** | "Các class làm việc gần giống nhau, chỉ khác vài bước", "code trùng lặp giữa các lớp con", "framework gọi code của bạn", "hook method", "`abstract class` + `final` method" |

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
      [⭐ Template Method]
      Visitor
```

---

## 2. Problem — Vấn đề

Bạn viết công cụ **data mining** đọc tài liệu công ty. Phiên bản đầu chỉ hỗ trợ **CSV**, sau đó thêm **PDF**, rồi **DOC**. Ba class `CsvMiner`, `PdfMiner`, `DocMiner` có quy trình **giống hệt nhau**:

`openFile → extractData → parseData → analyze → sendReport → closeFile`

Chỉ có bước *open / extract / parse* khác nhau theo định dạng; bước *analyze* và *sendReport* thì **copy-paste y nguyên** ở cả 3 class → sửa bug ở `analyze()` phải sửa 3 chỗ, và client phải viết `if` để gọi đúng class.

```mermaid
flowchart TB
    subgraph CSV["CsvMiner"]
        C1["open CSV"] --> C2["extract CSV"] --> C3["parse CSV"] --> C4["analyze 📋"] --> C5["sendReport 📋"]
    end
    subgraph PDF["PdfMiner"]
        P1["open PDF"] --> P2["extract PDF"] --> P3["parse PDF"] --> P4["analyze 📋"] --> P5["sendReport 📋"]
    end
    C4 -. "code trùng lặp" .- P4
    style C4 fill:#fadbd8,stroke:#c0392b,color:#1a1a1a
    style P4 fill:#fadbd8,stroke:#c0392b,color:#1a1a1a
    style C5 fill:#fadbd8,stroke:#c0392b,color:#1a1a1a
    style P5 fill:#fadbd8,stroke:#c0392b,color:#1a1a1a
```

---

## 3. Solution — Giải pháp

1. Tạo lớp cha trừu tượng `DataMiner` chứa **template method** `mine()` — gọi các bước theo đúng thứ tự. Đánh dấu `final` để lớp con **không phá** được quy trình.
2. Các bước **khác nhau** → khai báo `abstract` (lớp con **bắt buộc** cài đặt): `openFile()`, `extractData()`, `parseData()`.
3. Các bước **giống nhau** → cài đặt sẵn ở lớp cha: `analyze()`.
4. Các bước **tùy chọn** → **hook method** có thân rỗng / mặc định, lớp con override nếu muốn: `shouldSendReport()`.

```mermaid
sequenceDiagram
    autonumber
    participant C as Client
    participant M as DataMiner (abstract)
    participant P as PdfMiner (subclass)

    C->>M: mine("report.pdf")
    Note over M: template method (final)
    M->>P: openFile()
    M->>P: extractData()
    M->>P: parseData()
    M->>M: analyze() — dùng chung
    M->>P: shouldSendReport() — hook
    P-->>M: true
    M->>M: sendReport()
```

> [!tip] Ý tưởng cốt lõi — "Hollywood Principle"
> **"Don't call us, we'll call you."** Lớp con **không** tự gọi quy trình; lớp cha (framework) giữ quyền điều khiển và **gọi xuống** các bước mà lớp con cung cấp.

---

## 4. Real-world Analogy — Minh họa đời thực

**Pha trà và pha cà phê** có cùng quy trình: *đun nước → ủ/pha → rót ra cốc → thêm topping*. Bước "đun nước" và "rót ra cốc" giống hệt nhau; chỉ "ủ trà" vs "pha cà phê" và "thêm chanh" vs "thêm sữa" là khác. Công thức chung là **template**, mỗi đồ uống chỉ điền vào phần riêng.

```mermaid
flowchart LR
    R["📜 Công thức chung<br/>đun → pha → rót → topping"] --> T["🍵 Trà<br/>ủ lá trà, thêm chanh"]
    R --> C["☕ Cà phê<br/>pha phin, thêm sữa"]

    R -.tương ứng.-> AC["AbstractClass + templateMethod()"]
    T -.tương ứng.-> CC["ConcreteClass"]

    style R fill:#fdebd0,stroke:#e67e22,stroke-width:2px,color:#1a1a1a
    style AC fill:#fdebd0,stroke:#e67e22,color:#1a1a1a
```

---

## 5. Structure — Cấu trúc

### 5.1 Class Diagram

```mermaid
classDiagram
    direction TB
    class DataMiner {
        <<abstract>>
        +mine(path) void
        #openFile(path)*
        #extractData()*
        #parseData()*
        #analyze()
        #shouldSendReport() boolean
        #sendReport()
    }
    class CsvMiner {
        #openFile(path)
        #extractData()
        #parseData()
    }
    class PdfMiner {
        #openFile(path)
        #extractData()
        #parseData()
        #shouldSendReport() boolean
    }

    DataMiner <|-- CsvMiner
    DataMiner <|-- PdfMiner
```

> `*` = abstract step (bắt buộc override) · không có `*` = step mặc định hoặc **hook** (tùy chọn override) · `mine()` là **template method** (`final`).

### 5.2 Vai trò các thành phần

| Thành phần | Vai trò | Trong ví dụ |
|---|---|---|
| **AbstractClass** | Khai báo template method và các bước (abstract / mặc định / hook) | `DataMiner` |
| **Template method** | Method `final` gọi các bước theo thứ tự cố định | `mine(path)` |
| **Hook** | Bước tùy chọn có cài đặt mặc định, lớp con có thể override | `shouldSendReport()` |
| **ConcreteClass** | Cài đặt các bước riêng, **không** override template method | `CsvMiner`, `PdfMiner` |

### 5.3 Các loại bước trong template

```mermaid
flowchart LR
    TM["mine() — final"] --> AB["Abstract step<br/>lớp con BẮT BUỘC viết"]
    TM --> DF["Default step<br/>dùng chung, ít khi override"]
    TM --> HK["Hook<br/>rỗng / mặc định, override nếu cần"]
    style AB fill:#fadbd8,stroke:#c0392b,color:#1a1a1a
    style DF fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
    style HK fill:#fef9e7,stroke:#f1c40f,color:#1a1a1a
```

---

## 6. Code mẫu (Java)

```java
// 1. Abstract class chứa template method
abstract class DataMiner {

    // Template method — final: lớp con không đổi được thứ tự
    public final void mine(String path) {
        openFile(path);
        String raw = extractData();
        String data = parseData(raw);
        analyze(data);
        if (shouldSendReport()) sendReport();   // hook
    }

    protected abstract void openFile(String path);
    protected abstract String extractData();
    protected abstract String parseData(String raw);

    // Bước dùng chung
    protected void analyze(String data) {
        System.out.println("Analyzing: " + data);
    }

    // Hook — mặc định không gửi report
    protected boolean shouldSendReport() { return false; }

    private void sendReport() { System.out.println("Report sent!"); }
}

// 2. Concrete classes chỉ viết phần khác biệt
class CsvMiner extends DataMiner {
    protected void openFile(String p) { System.out.println("Open CSV " + p); }
    protected String extractData()    { return "a,b,c"; }
    protected String parseData(String raw) { return "[CSV rows: " + raw + "]"; }
}

class PdfMiner extends DataMiner {
    protected void openFile(String p) { System.out.println("Open PDF " + p); }
    protected String extractData()    { return "%PDF text"; }
    protected String parseData(String raw) { return "[PDF text: " + raw + "]"; }
    @Override
    protected boolean shouldSendReport() { return true; }   // override hook
}

// 3. Client
public class Main {
    public static void main(String[] args) {
        new CsvMiner().mine("sales.csv");
        // Output:
        // Open CSV sales.csv
        // Analyzing: [CSV rows: a,b,c]

        new PdfMiner().mine("report.pdf");
        // Output:
        // Open PDF report.pdf
        // Analyzing: [PDF text: %PDF text]
        // Report sent!
    }
}
```

---

## 7. Đánh giá & Liên kết kiến thức

| ✅ Ưu điểm | ❌ Nhược điểm |
|---|---|
| **Loại bỏ code trùng lặp** — phần chung nằm ở lớp cha | Dựa trên **kế thừa** → coupling chặt giữa lớp cha và lớp con |
| Lớp con chỉ override **phần cần thiết** | Lớp con bị giới hạn bởi bộ khung có sẵn |
| Lớp cha **kiểm soát** quy trình (Hollywood Principle) | Có thể vi phạm **Liskov** nếu lớp con "tắt" một bước bắt buộc |
| Đơn giản, dễ hiểu, rất phổ biến trong framework | Càng nhiều bước → template càng khó bảo trì |

```chart
type: radar
labels: [Phổ biến, Dễ hiểu, Linh hoạt, Giảm coupling, Ít phức tạp]
series:
  - title: Template Method
    data: [5, 5, 2, 2, 5]
width: 55%
beginAtZero: true
```

```mermaid
flowchart LR
    TM((Template Method))
    TM -- "inheritance vs composition" --- SG[["Strategy<br/>(đổi cả thuật toán lúc runtime)"]]
    TM -- "1 bước có thể là factory method" --- FM[["Factory Method<br/>(Creational)"]]
    TM -. "áp dụng trong framework" .-> SP["Spring JdbcTemplate<br/>RestTemplate"]
    TM -. "áp dụng trong framework" .-> JU["JUnit setUp / test / tearDown"]
```

**Liên kết kiến thức:**
- [[w2/06-backend-architecture-style|W2 – Backend Styles]]: Spring `JdbcTemplate` / `RestTemplate` giữ phần khung (mở connection, xử lý exception, đóng resource), bạn chỉ cung cấp phần riêng (SQL + `RowMapper`). Các **abstract base controller / base service** dùng chung logic cũng là Template Method.
- So sánh: [[w5/03-behavioral-patterns/08-strategy|Strategy]] — Template Method đổi **một vài bước** qua **kế thừa** (compile-time); Strategy đổi **cả thuật toán** qua **composition** (runtime).
- Xem thêm: [[w5/03-behavioral-patterns/10-visitor|Visitor]] · [[w5/03-behavioral-patterns/01-chain-of-responsibility|Chain of Responsibility]]

## 🔗 Liên kết kiến thức
- [[knowledge/w5/03-behavioral-patterns/00-index|Mục lục thư mục]]
