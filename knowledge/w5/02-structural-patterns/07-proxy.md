---
tags: [design-pattern, gof, structural-pattern, w5]
aliases: [Proxy, Surrogate, Proxy Pattern]
pattern-group: Structural
---
# 🛡️ Proxy Pattern

> [!abstract] TL;DR
> **Proxy** là một **vật thay thế (placeholder)** có **cùng interface** với object thật. Client tưởng mình đang nói chuyện với object thật, nhưng mọi lời gọi đi qua Proxy trước — nhờ đó Proxy có thể **kiểm soát truy cập**: lazy loading, caching, kiểm tra quyền, logging, gọi từ xa… **trước hoặc sau** khi chuyển request tới object gốc.

**Điều hướng:** [[w5/00-index|🏠 W5 Index]] · [[w5/01-overview|📘 Overview]] · [[w5/02-structural-patterns/00-index|🧱 Structural Patterns]] · ← Prev [[w5/02-structural-patterns/06-flyweight|Flyweight]] · Next → [[w5/03-behavioral-patterns/01-chain-of-responsibility|Chain of Responsibility]]

---

## 1. Overview — Định nghĩa & Phân loại

| Thuộc tính | Nội dung |
|---|---|
| **Định nghĩa** | Cung cấp một object thay thế hoặc giữ chỗ cho một object khác để **kiểm soát quyền truy cập** vào object gốc. |
| **Tên khác** | Surrogate |
| **Nhóm (GoF)** | Structural — tổ chức cách các class/object ghép lại với nhau |
| **Phạm vi** | Object — Proxy implement cùng interface và giữ tham chiếu tới **Real Subject** (thường tự quản lý vòng đời của nó) |
| **Từ khóa nhận diện** | "Object nặng, chỉ tạo khi cần (lazy)", "cache kết quả", "kiểm tra quyền trước khi gọi", "object ở máy khác (remote)", "đếm số lần gọi / logging" |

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
      Flyweight
      [⭐ Proxy]
    Behavioral
```

### 1.1 Các loại Proxy thường gặp

```mermaid
%%{init: {"theme": "base", "themeVariables": {"git0": "#2C3E50", "gitBranchLabel0": "#ffffff", "cScale0": "#1F618D", "cScaleLabel0": "#ffffff", "cScale1": "#1E8449", "cScaleLabel1": "#ffffff", "cScale2": "#935116", "cScaleLabel2": "#ffffff", "cScale3": "#922B21", "cScaleLabel3": "#ffffff", "cScale4": "#6C3483", "cScaleLabel4": "#ffffff", "cScale5": "#117A65", "cScaleLabel5": "#ffffff", "cScale6": "#A04000", "cScaleLabel6": "#ffffff", "cScale7": "#1A5276", "cScaleLabel7": "#ffffff", "cScale8": "#7D6608", "cScaleLabel8": "#ffffff", "cScale9": "#4A235A", "cScaleLabel9": "#ffffff", "cScale10": "#0E6655", "cScaleLabel10": "#ffffff", "cScale11": "#2C3E50", "cScaleLabel11": "#ffffff"}}}%%
mindmap
  root((Proxy))
    Virtual Proxy
      Lazy loading object nặng
    Cache Proxy
      Lưu kết quả, trả lại cho request lặp
    Protection Proxy
      Kiểm tra quyền truy cập
    Remote Proxy
      Đại diện object ở server khác, RPC
    Logging Proxy
      Ghi log, đếm số lần gọi
    Smart Reference
      Đếm tham chiếu, giải phóng khi không dùng
```

---

## 2. Problem — Vấn đề

Ứng dụng gallery hiển thị danh sách 500 ảnh độ phân giải cao. Class `HighResImage` **tải ảnh từ disk ngay trong constructor** (mất ~1 giây/ảnh).

- Mở gallery → tạo 500 object → **chờ 500 giây**, dù người dùng chỉ xem 5 ảnh đầu.
- Người dùng xem lại một ảnh → **tải lại** từ disk lần nữa.
- Không thể sửa `HighResImage` (thư viện bên thứ 3) và không muốn rải logic "lazy/cache" khắp client.

```mermaid
flowchart LR
    Client["🧑‍💻 Gallery"] -- "new HighResImage() × 500" --> Disk[("💾 Disk<br/>tải ngay, 1s/ảnh")]
    Client -. "⏳ chờ 500s" .-> User["😩 User"]

    style Client fill:#d6eaf8,stroke:#2980b9,color:#1a1a1a
    style Disk fill:#fadbd8,stroke:#c0392b,color:#1a1a1a
```

---

## 3. Solution — Giải pháp

1. Tạo **`ImageProxy`** implement cùng interface `Image` với `HighResImage`.
2. Proxy chỉ lưu `filename` — **chưa tải gì** khi được tạo (Virtual Proxy).
3. Lần đầu `display()` được gọi → Proxy mới tạo `HighResImage` thật và **giữ lại** (Cache).
4. Những lần sau → dùng lại object đã tải, không đụng tới disk.

```mermaid
sequenceDiagram
    autonumber
    participant C as Client
    participant P as ImageProxy
    participant R as HighResImage (Real Subject)

    C->>P: new ImageProxy("cat.png")
    Note right of P: Chưa tải gì cả
    C->>P: display()
    alt lần đầu (real == null)
        P->>R: new HighResImage("cat.png")
        R-->>P: loaded from disk
    end
    P->>R: display()
    C->>P: display()
    Note right of P: Dùng lại object đã tải
    P->>R: display()
```

> [!tip] Ý tưởng cốt lõi
> Proxy **giữ nguyên interface** nên client **không cần thay đổi gì**. Khác với Decorator (client tự lắp ráp các lớp bọc để thêm tính năng), Proxy thường **tự quản lý** object thật và tập trung vào việc **kiểm soát truy cập** tới nó.

---

## 4. Real-world Analogy — Minh họa đời thực

**Thẻ tín dụng** là proxy của **tài khoản ngân hàng**: cả hai đều "dùng để thanh toán" (cùng interface). Thẻ thêm lớp kiểm soát (PIN, hạn mức) và tránh việc bạn phải mang theo cả xấp tiền mặt (object nặng).

```mermaid
flowchart LR
    Shop["🏪 Cửa hàng"] --> Card["💳 Thẻ tín dụng<br/>(PIN, hạn mức)"] --> Bank["🏦 Tài khoản ngân hàng"]

    Shop -.tương ứng.-> CL["Client"]
    Card -.tương ứng.-> PX["Proxy"]
    Bank -.tương ứng.-> RS["Real Subject"]

    style Card fill:#fdebd0,stroke:#e67e22,stroke-width:2px,color:#1a1a1a
    style PX fill:#fdebd0,stroke:#e67e22,color:#1a1a1a
```

---

## 5. Structure — Cấu trúc

### 5.1 Class Diagram

```mermaid
classDiagram
    direction LR
    class Client
    class Image {
        <<interface>>
        +display()
    }
    class HighResImage {
        -String filename
        +display()
        -loadFromDisk()
    }
    class ImageProxy {
        -String filename
        -HighResImage real
        +display()
    }

    Client --> Image : sử dụng
    Image <|.. HighResImage : implements
    Image <|.. ImageProxy : implements
    ImageProxy o--> HighResImage : lazy tạo & cache
```

### 5.2 Vai trò các thành phần

| Thành phần | Vai trò | Trong ví dụ |
|---|---|---|
| **Subject** (Service Interface) | Interface chung của Proxy và object thật | `Image` |
| **Real Subject** (Service) | Object thật làm công việc chính (thường nặng / nhạy cảm / ở xa) | `HighResImage` |
| **Proxy** | Cùng interface, giữ tham chiếu Real Subject, thêm xử lý trước/sau khi ủy quyền | `ImageProxy` |
| **Client** | Làm việc qua Subject, không biết có Proxy | `Gallery` |

### 5.3 Proxy ở mức kiến trúc — API Gateway

```mermaid
flowchart LR
    U["📱 Client"] --> GW["🚪 API Gateway<br/>(Proxy)"]
    GW -- "1. Auth?" --> AU["🔐 Protection"]
    GW -- "2. Rate limit?" --> RL["⏱️ Throttling"]
    GW -- "3. Cache hit?" --> CA[("⚡ Cache")]
    GW -- "4. Forward" --> SV["⚙️ Backend Service<br/>(Real Subject)"]
    style GW fill:#fdebd0,stroke:#e67e22,stroke-width:2px,color:#1a1a1a
```

---

## 6. Code mẫu (Java)

```java
// 1. Subject
interface Image {
    void display();
}

// 2. Real Subject — nặng, tải ngay khi tạo
class HighResImage implements Image {
    private final String filename;
    HighResImage(String filename) {
        this.filename = filename;
        System.out.println("Loading " + filename + " from disk...");
    }
    public void display() { System.out.println("Displaying " + filename); }
}

// 3. Proxy — lazy loading + cache (+ có thể thêm kiểm tra quyền)
class ImageProxy implements Image {
    private final String filename;
    private HighResImage real;          // chưa tạo
    ImageProxy(String filename) { this.filename = filename; }

    public void display() {
        if (real == null) real = new HighResImage(filename); // chỉ tạo khi cần
        real.display();
    }
}

// 4. Client — không biết đang dùng Proxy
public class Main {
    public static void main(String[] args) {
        Image img = new ImageProxy("cat.png");  // (không in gì — chưa tải)
        img.display();
        // Output: Loading cat.png from disk...
        //         Displaying cat.png
        img.display();
        // Output: Displaying cat.png   (không tải lại)
    }
}
```

> [!example] Trong thực tế
> Hibernate/JPA dùng **lazy-loading proxy** cho quan hệ `@OneToMany`; Spring AOP tạo proxy để thêm `@Transactional`, `@Cacheable`; Java RMI dùng **remote proxy (stub)**.

---

## 7. Đánh giá & Liên kết kiến thức

| ✅ Ưu điểm | ❌ Nhược điểm |
|---|---|
| Kiểm soát object thật mà **client không hay biết** | Thêm class và một tầng gián tiếp → code phức tạp hơn |
| Quản lý **vòng đời** object thật (lazy tạo, giải phóng) | Có thể làm **chậm phản hồi** (thêm bước kiểm tra, lần đầu lazy load) |
| Hoạt động cả khi object thật chưa sẵn sàng / ở xa | Dữ liệu cache có thể bị **cũ (stale)** nếu không có chiến lược invalidation |
| **Open/Closed:** thêm proxy mới không sửa service/client | |

```chart
type: radar
labels: [Phổ biến, Dễ hiểu, Linh hoạt, Giảm coupling, Ít phức tạp]
series:
  - title: Proxy
    data: [4, 4, 3, 3, 4]
width: 55%
beginAtZero: true
```

```mermaid
flowchart LR
    PR((Proxy))
    PR -- "cùng interface, nhưng thêm tính năng<br/>do client lắp ráp" --- DE[["Decorator"]]
    PR -- "đổi interface" --- AD[["Adapter"]]
    PR -- "đơn giản hóa nhiều class" --- FA[["Facade"]]
    PR -- "cùng giữ chỗ / tái sử dụng object" --- FW[["Flyweight"]]
    PR -. "áp dụng ở mức kiến trúc" .-> GW["API Gateway /<br/>Reverse proxy / CDN"]
```

**Liên kết kiến thức:**
- [[w2/06-backend-architecture-style|W2 – Backend Styles]]: **API Gateway** hoạt động như Protection/Cache Proxy — xác thực, **rate limiting**, caching trước khi chuyển request tới service thật.
- [[w2/03-microservice-architecture/02-microservice-architecture|W2 – Microservices]]: client stub gọi service khác qua mạng là **Remote Proxy**; reverse proxy / sidecar đứng trước mỗi service.
- [[w3/02-modularizing-react-applications|W3 – Modularizing React]]: tầng **Network Fetcher** có thể thêm cache / lazy fetch trước khi gọi API thật — một dạng Proxy phía frontend.
- So sánh: [[w5/02-structural-patterns/04-decorator|Decorator]] · [[w5/02-structural-patterns/01-adapter|Adapter]] · [[w5/02-structural-patterns/05-facade|Facade]]
- Tiếp theo: [[w5/03-behavioral-patterns/01-chain-of-responsibility|Chain of Responsibility]] — một chuỗi "proxy-like" handler, mỗi bước quyết định xử lý hay chuyển tiếp.

## 🔗 Liên kết kiến thức
- [[knowledge/w5/02-structural-patterns/00-index|Mục lục thư mục]]
