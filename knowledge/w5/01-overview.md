---
tags: [design-pattern, gof, w5]
aliases: [Design Patterns Overview, GoF Overview]
---
# 📘 Design Patterns & Gang of Four — Overview

> [!abstract] TL;DR
> Design pattern = **giải pháp mẫu, có tên gọi**, cho vấn đề thiết kế lặp lại ở mức **class/object**. GoF chia 23 pattern thành 3 nhóm: **Creational** (tạo object), **Structural** (ghép object), **Behavioral** (phân chia trách nhiệm & giao tiếp).

**Điều hướng:** [[w5/00-index|🏠 W5 Index]] · [[w5/02-structural-patterns/00-index|🧱 Structural]] · [[w5/03-behavioral-patterns/00-index|🧠 Behavioral]]

## 1. Tổng quan về Design Patterns

| **Khía cạnh**  | **Mô tả chi tiết**                                                                                                                                               |
| -------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Định nghĩa** | Giải pháp chung, trừu tượng cho các vấn đề thiết kế thường gặp lặp đi lặp lại. <br>Mỗi mẫu bao gồm 4 phần: <br>- Tên. <br>- Vấn đề.<br>- Giải pháp.<br>- Hệ quả. |
| **Lợi ích**    | Giúp giao tiếp dễ dàng qua từ vựng chung, tận dụng kiến thức sẵn có, tăng tính linh hoạt và khả năng tái sử dụng mã nguồn.                                       |
| **Phân loại**  | Gồm 3 nhóm chính: <br>- Khởi tạo (Creational).<br>- Cấu trúc (Structural). <br>- Hành vi (Behavioral).                                                           |

Các "patterns" (mẫu thiết kế) này chính là **những giải pháp mẫu (blueprints) để giải quyết các vấn đề thường gặp khi sắp xếp và tổ chức mã nguồn (code) phần mềm**. Nói cách khác, chúng là pattern của **cấu trúc tương tác giữa các Lớp (Classes) và Đối tượng (Objects)** trong lập trình.
```mermaid
flowchart LR
    N["🏷️ Name<br/>tên gọi chung"] --> P["❓ Problem<br/>khi nào áp dụng"] --> S["💡 Solution<br/>các thành phần & quan hệ"] --> C["⚖️ Consequences<br/>đánh đổi"]
```

```mermaid
%%{init: {"theme": "base", "themeVariables": {"git0": "#2C3E50", "gitBranchLabel0": "#ffffff", "cScale0": "#1F618D", "cScaleLabel0": "#ffffff", "cScale1": "#1E8449", "cScaleLabel1": "#ffffff", "cScale2": "#935116", "cScaleLabel2": "#ffffff", "cScale3": "#922B21", "cScaleLabel3": "#ffffff", "cScale4": "#6C3483", "cScaleLabel4": "#ffffff", "cScale5": "#117A65", "cScaleLabel5": "#ffffff", "cScale6": "#A04000", "cScaleLabel6": "#ffffff", "cScale7": "#1A5276", "cScaleLabel7": "#ffffff", "cScale8": "#7D6608", "cScaleLabel8": "#ffffff", "cScale9": "#4A235A", "cScaleLabel9": "#ffffff", "cScale10": "#0E6655", "cScaleLabel10": "#ffffff", "cScale11": "#2C3E50", "cScaleLabel11": "#ffffff"}}}%%
mindmap
  root((GoF 23 patterns))
    Creational - 5
      Factory Method
      Abstract Factory
      Builder
      Prototype
      Singleton
    Structural - 7
      Adapter
      Bridge
      Composite
      Decorator
      Facade
      Flyweight
      Proxy
    Behavioral - 11
      Chain of Responsibility
      Command
      Interpreter
      Iterator
      Mediator
      Memento
      Observer
      State
      Strategy
      Template Method
      Visitor
```

> [!note] Phạm vi ghi chú
> Vault hiện có note chi tiết cho **7 Structural** và **10 Behavioral** (theo slide W5; *Interpreter* và nhóm *Creational* chưa có note riêng).

___

## 2. Nhóm Structural Patterns (Mẫu Cấu Trúc)

| **Tên Pattern** | **Mục đích**                                                                                                                                                                       | **Đặc điểm & Thành phần chính**                                                                                                                     |
| --------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------- |
| **[[w5/02-structural-patterns/01-adapter\|Adapter]]** | Cho phép các đối tượng có giao diện không tương thích có thể hợp tác và làm việc cùng nhau.                                                                                        | Đóng vai trò như một bộ chuyển đổi, bọc một đối tượng gốc để tương thích với giao diện mà client mong đợi.                                          |
| **[[w5/02-structural-patterns/02-bridge\|Bridge]]** | Cho phép chia một lớp lớn hoặc một tập hợp các lớp có quan hệ chặt chẽ thành hai hệ thống phân cấp riêng biệt (trừu tượng và triển khai) để có thể phát triển độc lập.             | Tách biệt phần trừu tượng (Abstraction) khỏi phần triển khai (Implementation), giúp việc thay đổi một bên không làm ảnh hưởng đến bên còn lại.      |
| **[[w5/02-structural-patterns/03-composite\|Composite]]** | Cho phép nhóm các đối tượng thành cấu trúc cây; xử lý đối tượng đơn lẻ và nhóm một cách hoàn toàn giống nhau.                                                                      | Gồm: `Component` (lớp cơ sở), `Leaf` (nút lá), và `Composite` (nút chứa các nút con).                                                               |
| **[[w5/02-structural-patterns/04-decorator\|Decorator]]** | Cho phép đính kèm các hành vi mới cho đối tượng bằng cách đặt các đối tượng này vào bên trong các đối tượng bao bọc (wrapper) đặc biệt.                                            | Mở rộng tính năng linh hoạt tại thời điểm chạy (runtime) bằng các lớp bọc chứa các hành vi mới, thay vì dùng tính kế thừa tĩnh.                     |
| **[[w5/02-structural-patterns/05-facade\|Facade]]** | Cung cấp giao diện thống nhất, cấp cao để đơn giản hóa tương tác với hệ thống con phức tạp.                                                                                        | Che giấu độ phức tạp khỏi client, thúc đẩy liên kết lỏng lẻo (weak coupling) giữa các hệ thống con.                                                 |
| **[[w5/02-structural-patterns/06-flyweight\|Flyweight]]** | Cho phép đưa nhiều đối tượng hơn vào dung lượng RAM khả dụng bằng cách chia sẻ các phần trạng thái chung giữa nhiều đối tượng thay vì lưu trữ toàn bộ dữ liệu trong mỗi đối tượng. | Tối ưu hóa bộ nhớ bằng cách tách biệt trạng thái bên trong (intrinsic - dùng chung) và trạng thái bên ngoài (extrinsic - riêng biệt theo ngữ cảnh). |
| **[[w5/02-structural-patterns/07-proxy\|Proxy]]** | Cung cấp một vật thay thế hoặc vật giữ chỗ cho một đối tượng khác để kiểm soát quyền truy cập vào đối tượng gốc.                                                                   | Cho phép thực hiện một thao tác xử lý (như bảo mật, lazy loading, caching) trước hoặc sau khi yêu cầu được truyền tới đối tượng gốc.                |

```mermaid
flowchart TB
    Q{"Vấn đề của bạn là gì?"}
    Q -->|"Interface không khớp"| AD["Adapter"]
    Q -->|"Hệ thống con quá phức tạp"| FA["Facade"]
    Q -->|"Thêm hành vi lúc runtime"| DE["Decorator"]
    Q -->|"Kiểm soát truy cập / lazy / cache"| PR["Proxy"]
    Q -->|"Cấu trúc cây phần–tổng thể"| CO["Composite"]
    Q -->|"2 chiều thay đổi độc lập"| BR["Bridge"]
    Q -->|"Quá nhiều object giống nhau, tốn RAM"| FL["Flyweight"]
```

## 3. Nhóm Behavioral Patterns (Mẫu Hành Vi)

| **Tên Pattern**             | **Mục đích**                                                                                                                                                              | **Hệ quả & Thành phần**                                                                                                                  |
| --------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------- |
| **[[w5/03-behavioral-patterns/01-chain-of-responsibility\|Chain of Responsibility]]** | Truyền yêu cầu dọc theo một chuỗi các đối tượng xử lý (handlers); mỗi handler tự quyết định sẽ xử lý yêu cầu hay chuyển tiếp cho handler tiếp theo trong chuỗi.           | Giảm sự liên kết cứng nhắc giữa người gửi và người nhận. _Thành phần:_ Handler, ConcreteHandlers, Client.                                |
| **[[w5/03-behavioral-patterns/02-command\|Command]]** | Biến một yêu cầu thành một đối tượng độc lập chứa toàn bộ thông tin, cho phép truyền yêu cầu như tham số, trì hoãn, xếp hàng đợi và hỗ trợ các thao tác hoàn tác (undo).  | Tách biệt đối tượng gọi lệnh và đối tượng thực thi. _Thành phần:_ Command, Invoker, Receiver, Client.                                    |
| **[[w5/03-behavioral-patterns/03-iterator\|Iterator]]** | Duyệt qua các phần tử của một tập hợp (collection) mà không để lộ cấu trúc biểu diễn dữ liệu bên dưới (như list, stack, tree).                                            | Hỗ trợ nhiều chiến lược duyệt khác nhau thông qua một giao diện chung. _Thành phần:_ Iterator, ConcreteIterator, IterableCollection.     |
| **[[w5/03-behavioral-patterns/04-mediator\|Mediator]]** | Giảm sự phụ thuộc hỗn loạn bằng cách cấm các đối tượng giao tiếp trực tiếp, buộc chúng chỉ cộng tác thông qua một đối tượng trung gian (mediator).                        | Tập trung hóa luồng giao tiếp, nhưng có nguy cơ biến Mediator thành đối tượng phình to (God Object). _Thành phần:_ Mediator, Components. |
| **[[w5/03-behavioral-patterns/05-memento\|Memento]]** | Lưu và khôi phục trạng thái trước đó của một đối tượng mà không để lộ các chi tiết triển khai bên trong của đối tượng đó.                                                 | Bảo vệ nguyên tắc đóng gói (encapsulation). _Thành phần:_ Originator, Memento, Caretaker.                                                |
| **[[w5/03-behavioral-patterns/06-observer\|Observer]]** | Định nghĩa cơ chế đăng ký để thông báo cho nhiều đối tượng về bất kỳ sự kiện nào xảy ra với đối tượng mà chúng đang quan sát (quan hệ 1-nhiều).                           | Giảm phụ thuộc chặt chẽ, hỗ trợ broadcast (liên quan kiến trúc Pub-Sub). Nhược điểm là có thể tốn kém chi phí cập nhật.                  |
| **[[w5/03-behavioral-patterns/07-state\|State]]** | Cho phép một đối tượng thay đổi hành vi khi trạng thái nội bộ của nó thay đổi. Nó khiến đối tượng dường như đã thay đổi lớp (class).                                      | Nội địa hóa hành vi theo trạng thái, giảm dùng cờ điều kiện, làm rõ quá trình chuyển đổi trạng thái.                                     |
| **[[w5/03-behavioral-patterns/08-strategy\|Strategy]]** | Định nghĩa một họ thuật toán, đặt mỗi thuật toán vào một lớp riêng biệt và làm cho các đối tượng của chúng có thể hoán đổi cho nhau.                                      | Đóng gói thuật toán linh hoạt tại runtime. _Gồm:_ Context (chứa tham chiếu), Strategy Interface (giao diện chung), và ConcreteStrategy.  |
| **[[w5/03-behavioral-patterns/09-template-method\|Template Method]]** | Định nghĩa bộ khung (skeleton) của thuật toán ở lớp cha, nhưng cho phép các lớp con ghi đè (override) các bước cụ thể mà không làm thay đổi cấu trúc cấu trúc thuật toán. | Đảm bảo tái sử dụng mã nguồn và tránh trùng lặp. _Thành phần:_ AbstractClass (chứa template method) và ConcreteClasses.                  |
| **[[w5/03-behavioral-patterns/10-visitor\|Visitor]]** | Tách biệt các thuật toán xử lý ra khỏi các đối tượng mà thuật toán đó thao tác trên.                                                                                      | Hữu ích khi thêm thao tác mới trên cấu trúc ít thay đổi mà không làm ô nhiễm (sửa đổi) mã nguồn gốc.                                     |

```mermaid
flowchart TB
    Q{"Vấn đề của bạn là gì?"}
    Q -->|"Nhiều handler xử lý tuần tự"| CR["Chain of Responsibility"]
    Q -->|"Queue / undo thao tác"| CM["Command"]
    Q -->|"Duyệt collection"| IT["Iterator"]
    Q -->|"Nhiều object gọi chéo nhau"| ME["Mediator"]
    Q -->|"Lưu & khôi phục trạng thái"| MO["Memento"]
    Q -->|"Thông báo 1 → nhiều"| OB["Observer"]
    Q -->|"Hành vi đổi theo trạng thái"| ST["State"]
    Q -->|"Hoán đổi thuật toán"| SG["Strategy"]
    Q -->|"Khung thuật toán cố định"| TM["Template Method"]
    Q -->|"Thêm thao tác mới cho cấu trúc ổn định"| VI["Visitor"]
```

## 4. Kiến trúc Dữ liệu Bổ sung (Database Sharding)

| **Chiến lược / Khái niệm** | **Mô tả chi tiết**                                                                                                    | **Ưu điểm & Nhược điểm**                                                                           |
| -------------------------- | --------------------------------------------------------------------------------------------------------------------- | -------------------------------------------------------------------------------------------------- |
| **Khái niệm chung**        | Kỹ thuật chia nhỏ tập dữ liệu lớn thành các phân vùng (shards) trên nhiều máy chủ để tăng tốc độ phản hồi và mở rộng. | Không áp dụng.                                                                                     |
| **Lookup Sharding**        | Dùng bảng tra cứu để xác định vị trí shard.                                                                           | **Ưu:** Khả năng kiểm soát cao.<br>**Nhược:** Cần bảo trì bảng định tuyến.                         |
| **Range Sharding**         | Phân chia shard dựa trên phạm vi dữ liệu (VD: thời gian, tháng).                                                      | **Ưu:** Dễ quản lý.<br><br>**Nhược:** Nguy cơ mất cân bằng kích thước shard.                       |
| **Hash Sharding**          | Dùng hàm băm (Hash) để điều hướng dữ liệu mà không cần bảng tra cứu.                                                  | **Ưu:** Phân phối dữ liệu đồng đều.<br>**Nhược:** Rất khó cấu trúc lại (reorganize) shard sau này. |

```mermaid
flowchart LR
    subgraph LK["Lookup"]
        A1["key"] --> T[("Bảng tra cứu")] --> S1[("Shard X")]
    end
    subgraph RG["Range"]
        A2["Tháng 1-6"] --> S2[("Shard A")]
        A3["Tháng 7-12"] --> S3[("Shard B")]
    end
    subgraph HS["Hash"]
        A4["hash(id) mod 3"] --> S4[("Shard 0/1/2")]
    end
```

---

## 🔗 Liên kết với các tuần trước

| Pattern | Xuất hiện ở đâu trong kiến trúc | Note |
|---|---|---|
| Adapter | Anti-Corruption Layer / Network Fetcher, DTO | [[w3/02-modularizing-react-applications\|W3 – React]] |
| Facade / Proxy | API Gateway, External Interface của module | [[w2/06-backend-architecture-style\|W2 – Backend]] |
| Observer / Mediator | Event Broker, Pub-Sub, EDA | [[w2/07-eda-event-driven-architecture\|W2 – EDA]] |
| Strategy | `PaymentStrategy` thay `if/else` | [[w3/02-modularizing-react-applications\|W3 – React]] |
| Bridge / State | Headless hook tách logic khỏi UI | [[w3/03-headless-component\|W3 – Headless]] |
| Chain of Responsibility | Gateway filters, Pipe-and-filter | [[w3/01-architectural-styles/01-overview\|W3 – Styles]] |


## 🔗 Liên kết kiến thức
- [[knowledge/w5/00-index|Mục lục thư mục]]