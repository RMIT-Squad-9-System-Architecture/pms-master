---
tags: [design-pattern, gof, structural-pattern, w5]
aliases: [Bridge, Handle/Body, Bridge Pattern]
pattern-group: Structural
---
# 🌉 Bridge Pattern

> [!abstract] TL;DR
> **Bridge** tách một class "to" thành **hai hệ thống phân cấp độc lập** — **Abstraction** (phần điều khiển, "cái gì") và **Implementation** (phần thực thi, "làm thế nào") — rồi nối chúng bằng **composition** (một "cây cầu"). Nhờ vậy hai bên có thể phát triển, mở rộng riêng mà không gây **bùng nổ số lượng class**.

**Điều hướng:** [[w5/00-index|🏠 W5 Index]] · [[w5/01-overview|📘 Overview]] · [[w5/02-structural-patterns/00-index|🧱 Structural Patterns]] · ← Prev [[w5/02-structural-patterns/01-adapter|Adapter]] · Next → [[w5/02-structural-patterns/03-composite|Composite]]

---

## 1. Overview — Định nghĩa & Phân loại

| Thuộc tính | Nội dung |
|---|---|
| **Định nghĩa** | Chia một class lớn (hoặc một nhóm class liên quan chặt chẽ) thành hai hệ phân cấp riêng biệt — **Abstraction** và **Implementation** — để mỗi bên có thể thay đổi độc lập. |
| **Tên khác** | Handle/Body |
| **Nhóm (GoF)** | Structural — tổ chức cách các class/object ghép lại với nhau |
| **Phạm vi** | Object (dựa trên composition: Abstraction **has-a** Implementation) |
| **Từ khóa nhận diện** | "Mở rộng theo **2 chiều** (2 dimensions)", "bùng nổ class kiểu `A×B`", "đổi implementation lúc runtime", "cross-platform", "nhiều UI cho cùng một logic" |

```mermaid
%%{init: {"theme": "base", "themeVariables": {"git0": "#2C3E50", "gitBranchLabel0": "#ffffff", "cScale0": "#1F618D", "cScaleLabel0": "#ffffff", "cScale1": "#1E8449", "cScaleLabel1": "#ffffff", "cScale2": "#935116", "cScaleLabel2": "#ffffff", "cScale3": "#922B21", "cScaleLabel3": "#ffffff", "cScale4": "#6C3483", "cScaleLabel4": "#ffffff", "cScale5": "#117A65", "cScaleLabel5": "#ffffff", "cScale6": "#A04000", "cScaleLabel6": "#ffffff", "cScale7": "#1A5276", "cScaleLabel7": "#ffffff", "cScale8": "#7D6608", "cScaleLabel8": "#ffffff", "cScale9": "#4A235A", "cScaleLabel9": "#ffffff", "cScale10": "#0E6655", "cScaleLabel10": "#ffffff", "cScale11": "#2C3E50", "cScaleLabel11": "#ffffff"}}}%%
mindmap
  root((Design Patterns GoF))
    Creational
    Structural
      Adapter
      [⭐ Bridge]
      Composite
      Decorator
      Facade
      Flyweight
      Proxy
    Behavioral
```

---

## 2. Problem — Vấn đề

Bạn viết phần mềm điều khiển thiết bị. Có 2 loại remote (`BasicRemote`, `AdvancedRemote`) và 2 loại thiết bị (`TV`, `Radio`). Nếu dùng **kế thừa** cho mọi tổ hợp, bạn phải tạo `BasicTvRemote`, `BasicRadioRemote`, `AdvancedTvRemote`, `AdvancedRadioRemote`…

- Thêm 1 thiết bị mới (`Speaker`) → phải thêm **mỗi loại remote 1 class**.
- Thêm 1 loại remote mới → phải thêm **mỗi thiết bị 1 class**.
- Số class tăng theo **m × n** — vừa trùng lặp code, vừa khó bảo trì.

```mermaid
flowchart TB
    R["Remote"]
    R --> BT["BasicTvRemote"]
    R --> BR["BasicRadioRemote"]
    R --> AT["AdvancedTvRemote"]
    R --> AR["AdvancedRadioRemote"]
    R -.-> NEW["❓ BasicSpeakerRemote<br/>AdvancedSpeakerRemote<br/>... (m × n class)"]

    style R fill:#d6eaf8,stroke:#2980b9,color:#1a1a1a
    style NEW fill:#fadbd8,stroke:#c0392b,stroke-dasharray: 5 5,color:#1a1a1a
```

---

## 3. Solution — Giải pháp

Nhận ra rằng có **2 chiều thay đổi độc lập** (loại remote & loại thiết bị) và tách chúng ra:
1. **Abstraction** (`Remote`) chứa logic điều khiển cấp cao, **giữ tham chiếu** tới một `Device`.
2. **Implementation** (`Device`) là interface cho các thao tác cấp thấp (`enable()`, `setVolume()`…).
3. Abstraction **ủy quyền (delegate)** công việc thật cho Implementation qua "cây cầu" là field `device`.

Kết quả: chỉ cần **m + n** class, và có thể ghép bất kỳ remote nào với bất kỳ thiết bị nào — kể cả đổi lúc runtime.

```mermaid
sequenceDiagram
    autonumber
    participant C as Client
    participant R as AdvancedRemote (Abstraction)
    participant D as Tv (Implementation)

    C->>R: mute()
    Note right of R: Logic cấp cao:<br/>mute = setVolume(0)
    R->>D: setVolume(0)
    D-->>R: ok
    R-->>C: done
```

> [!tip] Ý tưởng cốt lõi
> "**Ưu tiên composition hơn inheritance**". Thay vì kế thừa theo 2 chiều cùng lúc, hãy để một chiều **chứa** chiều kia. Thêm `Speaker`? Chỉ viết 1 class implement `Device` — mọi remote dùng được ngay.

---

## 4. Real-world Analogy — Minh họa đời thực

Chiếc **remote đa năng** và các **thiết bị** trong nhà: bất kỳ remote nào (cơ bản hay cao cấp) cũng điều khiển được bất kỳ thiết bị nào (TV, loa, điều hòa) miễn là thiết bị tuân theo **cùng một chuẩn tín hiệu** (giao thức hồng ngoại). Hãng làm remote và hãng làm TV phát triển **độc lập** với nhau.

```mermaid
flowchart LR
    Remote["🎮 Remote<br/>(nút bấm, giao diện)"] -- "tín hiệu IR chuẩn<br/>(cây cầu)" --> Device["📺 TV / 📻 Radio / 🔊 Loa"]

    Remote -.tương ứng.-> A["Abstraction"]
    Device -.tương ứng.-> I["Implementation"]

    style Remote fill:#fdebd0,stroke:#e67e22,stroke-width:2px,color:#1a1a1a
    style A fill:#fdebd0,stroke:#e67e22,color:#1a1a1a
    style Device fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
    style I fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
```

---

## 5. Structure — Cấu trúc

### 5.1 Class Diagram

```mermaid
classDiagram
    direction LR
    class Remote {
        #Device device
        +togglePower()
        +volumeUp()
    }
    class AdvancedRemote {
        +mute()
    }
    class Device {
        <<interface>>
        +isEnabled() boolean
        +enable()
        +disable()
        +getVolume() int
        +setVolume(percent)
    }
    class Tv
    class Radio

    Remote <|-- AdvancedRemote : extends
    Remote o--> Device : bridge
    Device <|.. Tv : implements
    Device <|.. Radio : implements
```

### 5.2 Vai trò các thành phần

| Thành phần | Vai trò | Trong ví dụ |
|---|---|---|
| **Abstraction** | Logic điều khiển cấp cao, giữ tham chiếu tới Implementation | `Remote` |
| **Refined Abstraction** | Biến thể mở rộng của Abstraction | `AdvancedRemote` |
| **Implementation** | Interface chung cho mọi implementation cấp thấp | `Device` |
| **Concrete Implementation** | Code cụ thể cho từng nền tảng/thiết bị | `Tv`, `Radio` |
| **Client** | Ghép một Abstraction với một Implementation | `Main` |

### 5.3 Inheritance (m × n) vs Bridge (m + n)

```mermaid
flowchart TB
    subgraph INH["❌ Chỉ dùng kế thừa: 2 × 3 = 6 class"]
        direction LR
        X1[BasicTv]
        X2[BasicRadio]
        X3[BasicSpeaker]
        X4[AdvTv]
        X5[AdvRadio]
        X6[AdvSpeaker]
    end
    subgraph BR["✅ Bridge: 2 + 3 = 5 class"]
        direction LR
        subgraph ABS["Abstraction"]
            B1[Remote]
            B2[AdvancedRemote]
        end
        subgraph IMP["Implementation"]
            C1[Tv]
            C2[Radio]
            C3[Speaker]
        end
        ABS == "has-a" ==> IMP
    end
    style INH fill:#fadbd8,stroke:#c0392b,color:#1a1a1a
    style BR fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
```

---

## 6. Code mẫu (Java)

```java
// 1. Implementation — interface cấp thấp
interface Device {
    boolean isEnabled();
    void enable();
    void disable();
    int getVolume();
    void setVolume(int percent);
}

// 2. Concrete Implementation
class Tv implements Device {
    private boolean on = false;
    private int volume = 30;
    public boolean isEnabled() { return on; }
    public void enable()  { on = true;  System.out.println("TV: ON"); }
    public void disable() { on = false; System.out.println("TV: OFF"); }
    public int getVolume() { return volume; }
    public void setVolume(int p) { volume = p; System.out.println("TV volume = " + p); }
}

class Radio implements Device {
    private boolean on = false;
    private int volume = 50;
    public boolean isEnabled() { return on; }
    public void enable()  { on = true;  System.out.println("Radio: ON"); }
    public void disable() { on = false; System.out.println("Radio: OFF"); }
    public int getVolume() { return volume; }
    public void setVolume(int p) { volume = p; System.out.println("Radio volume = " + p); }
}

// 3. Abstraction — giữ "cây cầu" tới Device
class Remote {
    protected final Device device;
    Remote(Device device) { this.device = device; }

    void togglePower() {
        if (device.isEnabled()) device.disable(); else device.enable();
    }
    void volumeUp() { device.setVolume(device.getVolume() + 10); }
}

// 4. Refined Abstraction
class AdvancedRemote extends Remote {
    AdvancedRemote(Device device) { super(device); }
    void mute() { device.setVolume(0); }
}

// 5. Client — ghép tự do
public class Main {
    public static void main(String[] args) {
        Remote basic = new Remote(new Tv());
        basic.togglePower();   // Output: TV: ON
        basic.volumeUp();      // Output: TV volume = 40

        AdvancedRemote adv = new AdvancedRemote(new Radio());
        adv.togglePower();     // Output: Radio: ON
        adv.mute();            // Output: Radio volume = 0
    }
}
```

---

## 7. Đánh giá & Liên kết kiến thức

| ✅ Ưu điểm | ❌ Nhược điểm |
|---|---|
| **Tránh bùng nổ class:** m × n → m + n | Làm code phức tạp hơn nếu class vốn đã gắn kết cao (chỉ có 1 chiều thay đổi) |
| **Open/Closed:** thêm Abstraction hoặc Implementation mới độc lập | Khó nhận ra "2 chiều thay đổi" ngay từ đầu — thường phải thiết kế sớm |
| **Single Responsibility:** Abstraction lo logic cấp cao, Implementation lo chi tiết nền tảng | Thêm một lớp gián tiếp (indirection) |
| Client chỉ làm việc với Abstraction, **ẩn chi tiết platform**; có thể đổi Implementation lúc runtime | |

```chart
type: radar
labels: [Phổ biến, Dễ hiểu, Linh hoạt, Giảm coupling, Ít phức tạp]
series:
  - title: Bridge
    data: [2, 2, 5, 5, 2]
width: 55%
beginAtZero: true
```

```mermaid
flowchart LR
    BR((Bridge))
    BR -- "thiết kế TRƯỚC để tách 2 chiều" --- AD[["Adapter<br/>(vá SAU cho class không khớp)"]]
    BR -- "cấu trúc giống: context has-a interface" --- ST[["Strategy<br/>(hoán đổi thuật toán)"]]
    BR -- "cấu trúc giống" --- SA[["State<br/>(hoán đổi theo trạng thái)"]]
    BR -. "áp dụng ở UI" .-> HL["Headless Component<br/>(1 logic, nhiều UI)"]
```

**Liên kết kiến thức:**
- [[w3/03-headless-component|W3 – Headless Component]]: tách **logic/state** (hook headless) khỏi **phần render UI** — một logic dùng cho nhiều giao diện, hai bên phát triển độc lập đúng tinh thần Bridge.
- [[w2/01-n-tier-architecture|W2 – N-tier]]: tầng trên chỉ phụ thuộc **interface** của tầng dưới (vd. Repository interface ↔ MySQL/Postgres implementation) — Bridge ở quy mô kiến trúc.
- [[w3/02-modularizing-react-applications|W3 – Modularizing React]]: `PaymentStrategy` tách cách tính phí khỏi component — cùng ý tưởng "has-a interface" của Bridge/Strategy.
- So sánh: [[w5/02-structural-patterns/01-adapter|Adapter]] · [[w5/03-behavioral-patterns/08-strategy|Strategy]] · [[w5/03-behavioral-patterns/07-state|State]]

## 🔗 Liên kết kiến thức
- [[knowledge/w5/02-structural-patterns/00-index|Mục lục thư mục]]
