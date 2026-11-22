---
tags: [design-pattern, gof, behavioral-pattern, w5]
aliases: [Mediator, Intermediary, Controller, Mediator Pattern]
pattern-group: Behavioral
---
# 🗼 Mediator Pattern

> [!abstract] TL;DR
> **Mediator** cấm các object **nói chuyện trực tiếp** với nhau; thay vào đó mọi giao tiếp đi qua **một object trung gian**. Mạng lưới phụ thuộc chằng chịt **N–N** được biến thành mô hình **hình sao N–1** → các component trở nên độc lập, dễ tái sử dụng.

**Điều hướng:** [[w5/00-index|🏠 W5 Index]] · [[w5/01-overview|📘 Overview]] · [[w5/03-behavioral-patterns/00-index|🧠 Behavioral Patterns]] · ← Prev [[w5/03-behavioral-patterns/03-iterator|Iterator]] · Next → [[w5/03-behavioral-patterns/05-memento|Memento]]

---

## 1. Overview — Định nghĩa & Phân loại

| Thuộc tính | Nội dung |
|---|---|
| **Định nghĩa** | Định nghĩa một object đóng gói cách một tập object tương tác với nhau. Mediator giảm coupling bằng cách ngăn các object tham chiếu trực tiếp tới nhau, và cho phép thay đổi cách chúng tương tác một cách độc lập. |
| **Tên khác** | Intermediary, Controller |
| **Nhóm (GoF)** | Behavioral — **tập trung hoá** luồng giao tiếp giữa nhiều object |
| **Phạm vi** | Object — component giữ tham chiếu tới mediator (interface), mediator giữ tham chiếu tới các component |
| **Từ khóa nhận diện** | "form có nhiều field phụ thuộc nhau", "chat room", "điều phối", "quá nhiều object gọi chéo nhau", "component khó tái sử dụng vì dính chặt" |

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
      [⭐ Mediator]
      Memento
      Observer
      State
      Strategy
      Template Method
      Visitor
```

---

## 2. Problem — Vấn đề

Bạn làm **form đăng ký**. Các field ảnh hưởng lẫn nhau:
- Tick checkbox **"Tôi là doanh nghiệp"** → hiện field **Mã số thuế**.
- Nhập **Mã số thuế** hợp lệ → bật nút **Submit**.
- Bấm **Submit** → validate tất cả field, disable chính nó.

Nếu mỗi component tự gọi trực tiếp component khác, chúng **dính chặt** vào nhau: checkbox phải biết textbox, textbox phải biết button... Muốn dùng lại `Checkbox` ở form khác? Không được — nó kéo theo cả form cũ.

```mermaid
flowchart LR
    CB["☑️ Checkbox"] <--> TX["⌨️ TaxId Field"]
    TX <--> BT["🔘 Submit"]
    BT <--> CB
    CB <--> NM["⌨️ Name Field"]
    NM <--> BT
    NM <--> TX

    style CB fill:#fadbd8,stroke:#c0392b,color:#1a1a1a
    style TX fill:#fadbd8,stroke:#c0392b,color:#1a1a1a
    style BT fill:#fadbd8,stroke:#c0392b,color:#1a1a1a
    style NM fill:#fadbd8,stroke:#c0392b,color:#1a1a1a
```

> Với N component, số kết nối có thể lên tới **N×(N−1)/2** — "spaghetti dependency".

---

## 3. Solution — Giải pháp

1. Tạo interface `Mediator` với method `notify(sender, event)`.
2. Mỗi component **chỉ biết mediator**; khi có chuyện gì xảy ra, nó báo cho mediator: `mediator.notify(this, "checked")`.
3. `ConcreteMediator` (ví dụ `RegistrationDialog`) chứa **toàn bộ logic phối hợp**: nhận event → quyết định component nào cần làm gì.

```mermaid
sequenceDiagram
    autonumber
    participant CB as Checkbox
    participant M as RegistrationDialog (Mediator)
    participant TX as TaxIdField
    participant BT as SubmitButton

    CB->>M: notify(this, "checked")
    M->>TX: show()
    M->>BT: disable()
    TX->>M: notify(this, "validInput")
    M->>BT: enable()
    Note over CB,BT: Các component KHÔNG biết nhau,<br/>chỉ biết Mediator
```

> [!tip] Ý tưởng cốt lõi
> Biến đồ thị **N–N** thành **hình sao**. Component trở nên "ngu" và tái sử dụng được; mọi "trí thông minh" về **sự phối hợp** nằm ở một chỗ.
>
> ⚠️ Cẩn thận: Mediator rất dễ phình to thành **God Object** — nên tách mediator theo từng màn hình / use-case.

---

## 4. Real-world Analogy — Minh họa đời thực

Các phi công **không nói chuyện trực tiếp** với nhau để quyết định ai hạ cánh trước. Tất cả liên lạc với **tháp không lưu (ATC tower)**. Tháp nắm toàn cảnh và điều phối. Không có tháp, mỗi phi công phải theo dõi mọi máy bay khác → hỗn loạn.

```mermaid
flowchart TB
    T["🗼 Tháp không lưu"]
    P1["✈️ Máy bay A"] <--> T
    P2["✈️ Máy bay B"] <--> T
    P3["🛩️ Máy bay C"] <--> T

    T -.tương ứng.-> M["Mediator"]
    P1 -.tương ứng.-> C["Components"]

    style T fill:#fdebd0,stroke:#e67e22,stroke-width:2px,color:#1a1a1a
    style M fill:#fdebd0,stroke:#e67e22,color:#1a1a1a
```

---

## 5. Structure — Cấu trúc

### 5.1 Class Diagram

```mermaid
classDiagram
    direction LR
    class Mediator {
        <<interface>>
        +notify(Component sender, String event)
    }
    class RegistrationDialog {
        -Checkbox businessBox
        -TextField taxId
        -Button submit
        +notify(Component sender, String event)
    }
    class Component {
        <<abstract>>
        #Mediator mediator
        +setMediator(Mediator m)
    }
    class Checkbox {
        +check()
    }
    class TextField {
        +show()
        +input(String text)
    }
    class Button {
        +enable()
        +disable()
    }

    Mediator <|.. RegistrationDialog
    Component <|-- Checkbox
    Component <|-- TextField
    Component <|-- Button
    Component --> Mediator : báo sự kiện
    RegistrationDialog --> Checkbox
    RegistrationDialog --> TextField
    RegistrationDialog --> Button
```

### 5.2 Vai trò các thành phần

| Thành phần | Vai trò | Trong ví dụ |
|---|---|---|
| **Mediator** | Interface giao tiếp, thường chỉ một method `notify(sender, event)` | `Mediator` |
| **Concrete Mediator** | Giữ tham chiếu tới các component, chứa logic phối hợp | `RegistrationDialog` |
| **Components** | Chứa business logic riêng; chỉ biết Mediator (qua interface), **không biết** component khác | `Checkbox`, `TextField`, `Button` |

### 5.3 Mediator vs Observer (Event Bus)

```mermaid
flowchart TB
    subgraph MED["Mediator — điều phối có chủ đích"]
        A1[Component A] --> M1((Mediator))
        M1 --> B1[Component B]
        M1 --> C1[Component C]
    end
    subgraph OBS["Observer / Event Bus — phát tán"]
        A2[Publisher] --> E2((Event Bus))
        E2 -.-> B2[Subscriber B]
        E2 -.-> C2[Subscriber C]
    end
    style MED fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
    style OBS fill:#fef9e7,stroke:#f1c40f,color:#1a1a1a
```

Mediator **biết** và **ra lệnh** cụ thể cho từng component; Event Bus chỉ **chuyển tiếp** event, không biết subscriber là ai. Trong thực tế, mediator thường được **cài đặt bằng** Observer.

---

## 6. Code mẫu (Java)

```java
// 1. Mediator interface
interface Mediator {
    void notify(Component sender, String event);
}

// 2. Base Component — chỉ biết Mediator
abstract class Component {
    protected Mediator mediator;
    void setMediator(Mediator m) { this.mediator = m; }
}

class Checkbox extends Component {
    void check() { mediator.notify(this, "checked"); }
}

class TextField extends Component {
    void show() { System.out.println("TaxId field: hiện"); }
}

class Button extends Component {
    void enable() { System.out.println("Submit: bật"); }
}

// 3. Concrete Mediator — toàn bộ logic phối hợp ở đây
class RegistrationDialog implements Mediator {
    private final Checkbox businessBox = new Checkbox();
    private final TextField taxId = new TextField();
    private final Button submit = new Button();

    RegistrationDialog() {
        businessBox.setMediator(this);
        taxId.setMediator(this);
        submit.setMediator(this);
    }

    Checkbox getBusinessBox() { return businessBox; }

    @Override
    public void notify(Component sender, String event) {
        if (sender == businessBox && event.equals("checked")) {
            taxId.show();
            submit.enable();
        }
    }
}

// 4. Client
public class Main {
    public static void main(String[] args) {
        RegistrationDialog dialog = new RegistrationDialog();
        dialog.getBusinessBox().check();
        // Output:
        // TaxId field: hiện
        // Submit: bật
    }
}
```

---

## 7. Đánh giá & Liên kết kiến thức

| ✅ Ưu điểm | ❌ Nhược điểm |
|---|---|
| **Giảm coupling** mạnh: component không biết nhau → **tái sử dụng** dễ | Mediator dễ phình to thành **God Object** |
| **Single Responsibility:** logic phối hợp gom về một chỗ | Mediator trở thành **điểm tập trung** — sửa nó ảnh hưởng nhiều component |
| **Open/Closed:** thêm mediator mới để đổi cách phối hợp, không sửa component | Luồng điều khiển kém trực quan hơn gọi trực tiếp |

```chart
type: radar
labels: [Phổ biến, Dễ hiểu, Linh hoạt, Giảm coupling, Ít phức tạp]
series:
  - title: Mediator
    data: [3, 4, 3, 5, 3]
width: 55%
beginAtZero: true
```

```mermaid
flowchart LR
    MED((Mediator))
    MED -- "thường được cài bằng" --- OBS[["Observer<br/>(giao tiếp 1-nhiều)"]]
    MED -- "cùng đứng giữa,<br/>Facade chỉ 1 chiều" --- FAC[["Facade"]]
    MED -- "cùng tách sender/receiver,<br/>khác topology" --- COR[["Chain of Responsibility"]]
    MED -- "có thể nhận command" --- CMD[["Command"]]
    MED -. "ở mức kiến trúc" .-> EB["Event Broker / Message Bus<br/>Orchestrator trong microservices"]
```

**Liên kết kiến thức:**
- [[w2/07-eda-event-driven-architecture|W2 – Event-Driven Architecture]]: **Event Broker / Message Bus** là "mediator" ở quy mô hệ thống — service không gọi nhau trực tiếp mà giao tiếp qua broker trung tâm; **Mediator topology** trong EDA (có event mediator điều phối các bước) chính là ý tưởng này.
- [[w3/01-architectural-styles/01-overview|W3 – Architectural Styles]]: **implicit invocation / pub-sub** — component không gọi trực tiếp nhau mà qua một cơ chế trung gian.
- [[w3/02-modularizing-react-applications|W3 – Modularizing React]]: component cha (hoặc store) điều phối state giữa các component con anh em thay vì chúng gọi lẫn nhau — "lifting state up" là một dạng Mediator.
- So sánh: [[w5/03-behavioral-patterns/06-observer|Observer]] · [[w5/02-structural-patterns/05-facade|Facade]] · [[w5/03-behavioral-patterns/01-chain-of-responsibility|Chain of Responsibility]] · [[w5/03-behavioral-patterns/02-command|Command]]

## 🔗 Liên kết kiến thức
- [[knowledge/w5/03-behavioral-patterns/00-index|Mục lục thư mục]]
