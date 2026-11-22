---
tags: [architecture-style, w3]
aliases: [Architectural Styles, Phong cách kiến trúc, Architecture Styles Overview]
---
# 🏛️ Architectural Styles — Overview

> [!abstract] TL;DR
> **Architectural style** = một "họ" hệ thống có chung **cách tổ chức cấu trúc**, chung **bộ từ vựng components + connectors** và chung **ràng buộc** về ranh giới component. Chọn style = chọn cách các phần **nói chuyện với nhau**: gọi hàm, dòng dữ liệu, gọi xuống tầng dưới, request/response qua mạng, phát sự kiện, hay ngang hàng. Mỗi style có **Qualities / Typical uses / Cautions** riêng — đề thi hay hỏi đúng 3 mục này.

**Điều hướng:** [[w3/00-index|🏠 W3 Index]] · [[w3/01-architectural-styles/00-index|📂 Styles Index]] · Next → [[w3/02-modularizing-react-applications|Modularizing React]]

**Nguồn:** `Preclass/01-Architecture Styles.pdf` (= `Inclass/3.1 In-Class - Architecture Styles.pdf`, 31 slide).

## 📑 Mục lục

| # | Phần | Nội dung chính |
|---|---|---|
| 1 | [[#1. Architectural style là gì?]] | Định nghĩa, 3 yếu tố, "khung" mô tả một style |
| 2 | [[#2. Bản đồ các style (slide 4–5)]] | 6 nhóm, 13 style |
| 3 | [[#3. Language-based styles]] | Main & subroutines · Object-oriented |
| 4 | [[#4. Dataflow styles]] | Batch-sequential · Pipe-and-filter |
| 5 | [[#5. Layered styles]] | Layered · Spring Boot layered vs Modular Monolith · Client-server |
| 6 | [[#6. Shared-state styles]] | Blackboard · Rule-based (chỉ có tên trên slide) |
| 7 | [[#7. Implicit invocation styles]] | Publish-subscribe · Event-based |
| 8 | [[#8. Peer-to-peer style]] | P2P, DHT, câu hỏi Chat app |
| 9 | [[#9. Bảng so sánh tổng hợp]] | Ôn nhanh tất cả style |
| 10 | [[#10. Câu hỏi thảo luận trên slide — gợi ý trả lời]] | Các câu "What are the PROS and CONS…?" |

---

## 1. Architectural style là gì?

Slide so sánh với **kiến trúc xây dựng**: nhìn một ngôi nhà ta nói "đây là kiểu Gothic / kiểu Pháp" vì nó có những **đặc điểm nhận diện**. Phần mềm cũng vậy.

| Khái niệm | Slide nói | Giải thích dễ hiểu |
|---|---|---|
| **Software architectural style** | *"a specific method of software construction characterized by the features that make it notable"* | Một **cách xây** phần mềm, nhận ra được nhờ các đặc điểm nổi bật (VD: "cái này là pipe-and-filter vì dữ liệu chảy qua chuỗi bộ lọc"). |
| ① **Family of systems** | *a family of systems possessing a pattern of structural organization* | Nhiều hệ thống khác nhau nhưng **cùng mẫu tổ chức** → cùng một style. Unix shell và compiler đều là pipe-and-filter. |
| ② **Vocabulary of components & connectors** | *a vocabulary of components and connectors* | Style quy định **gọi tên** các phần: *component* (filter, layer, peer, publisher…) và *connector* (pipe, function call, event bus, HTTP…). |
| ③ **Constraints** | *constraints on the components' boundary* | Luật ai được nói chuyện với ai. VD: strict layered → chỉ gọi tầng kề; client-server → client không gọi nhau. |

**Khung mô tả một style** (slide dùng lặp lại cho mỗi style — học thuộc khung này là trả lời được mọi câu "describe style X"):

| Mục | Câu hỏi nó trả lời |
|---|---|
| **Components** | Các khối xử lý là gì? |
| **Connections / Connectors** | Chúng nối với nhau bằng gì? |
| **Data elements** | Dữ liệu đi qua connector có dạng gì? |
| **Topology** | Hình dạng mạng kết nối (pipeline, cây, lưới…) |
| **Additional constraints** | Luật thêm |
| **Qualities** | Thuộc tính chất lượng đạt được (ưu điểm) |
| **Typical uses** | Dùng khi nào |
| **Cautions** | Cẩn thận điều gì (nhược điểm) |

> [!tip] Style ≠ Pattern ≠ Design pattern
> **Architectural style** (W3) nói về tổ chức *toàn hệ thống*; **design pattern** (W5, VD Strategy, Observer) nói về tổ chức *vài class*. Nhiều style có "anh em" ở mức code: Event-based ↔ Observer, Pipe-and-filter ↔ Chain of Responsibility.

---

## 2. Bản đồ các style (slide 4–5)

Slide 4–5 *"What styles do we have?"* liệt kê **6 nhóm** (chú ý: slide gom **Virtual machine** và **Client-server** vào nhóm **Layered**):

```mermaid
flowchart TB
    Root(("Architectural<br/>Styles"))
    Root --> Lang["Language-based"]
    Root --> Data["Dataflow"]
    Root --> Lay["Layered"]
    Root --> Sh["Shared-state"]
    Root --> Imp["Implicit invocation"]
    Root --> P2P["Peer-to-peer"]
    Lang --> M["Main & subroutines"]
    Lang --> OO["Object-oriented"]
    Data --> BS["Batch-sequential"]
    Data --> PF["Pipe-and-filter"]
    Lay --> VM["Virtual machine"]
    Lay --> CS["Client-server"]
    Sh --> BB["Blackboard"]
    Sh --> RB["Rule-based"]
    Imp --> PS["Publish-subscribe"]
    Imp --> EB["Event-based"]
    style Lang fill:#2C3E50,stroke:#1A252F,color:#ffffff
    style Data fill:#6C3483,stroke:#4A235A,color:#ffffff
    style Lay fill:#1E8449,stroke:#145A32,color:#ffffff
    style Sh fill:#935116,stroke:#7E5109,color:#ffffff
    style Imp fill:#1F618D,stroke:#154360,color:#ffffff
    style P2P fill:#922B21,stroke:#641E16,color:#ffffff
```

| Nhóm | Style | Connector đặc trưng | Ý tưởng 1 dòng |
|---|---|---|---|
| Language-based | Main & subroutines, Object-oriented | Lời gọi hàm / phương thức | Cấu trúc theo cấu trúc của ngôn ngữ lập trình |
| Dataflow | Batch-sequential, Pipe-and-filter | File / stream | **Dữ liệu sẵn có** quyết định khi nào tính toán |
| Layered | (Layered), Virtual machine, Client-server | Gọi xuống dưới / request-response | Phân cấp: tầng trên là client của tầng dưới |
| Shared-state | Blackboard, Rule-based | Kho dữ liệu chung | Các thành phần cùng đọc/ghi một trạng thái chung |
| Implicit invocation | Publish-subscribe, Event-based | Sự kiện / message | Không gọi trực tiếp; luồng điều khiển "đảo ngược" |
| Peer-to-peer | Peer-to-peer | Overlay network | Mỗi node vừa client vừa server |

---

## 3. Language-based styles

### 3.1 Main & subroutines

![[Pasted image 20261101112243.png|491]]

| Mục | Nội dung (slide 6–7) |
|---|---|
| **Ý tưởng** | Phân rã chức năng thành **một chương trình chính** và các **chương trình con (subroutine)**. |
| **Connectors** | Lời gọi **function/procedure call**. |
| **Typical use** | Chương trình **nhỏ**. |
| **Qualities** | **Modularity** — *miễn là giữ ổn định interface* của các hàm. |
| **Cautions** | ① **Poor scalability** · ② **Data structures are ill-defined** (dữ liệu thường là biến toàn cục / truyền lung tung, không có chủ sở hữu rõ) · ③ **Hardly maintainable when expanding** |

```mermaid
flowchart TB
    M["main()"] --> A["readInput()"]
    M --> B["compute()"]
    M --> C["printResult()"]
    B --> B1["helper()"]
```

**Ví dụ:** script C tính điểm sinh viên: `main()` gọi `readFile()`, `average()`, `print()`. Khi thêm 20 tính năng, mọi hàm cùng sửa chung một cấu trúc dữ liệu → khó bảo trì.

### 3.2 Object-oriented

![[Pasted image 20261101112311.png]]

| Mục | Nội dung (slide 8–10) |
|---|---|
| **Ý tưởng** | **Encapsulation of state and actions** — gói dữ liệu + hành vi vào object. |
| **Connections** | **Method calls** và **polymorphism**. |
| **Data elements** | **Method arguments** (tham số phương thức). |
| **Topology** | Dữ liệu được chia sẻ qua **lời gọi** và **kế thừa**. |
| **Additional constraints** | Thường dùng với **shared memory (pointers)**; object **giữ identity của representation** (mỗi object có danh tính riêng, ẩn cách biểu diễn bên trong). |
| **Qualities** | **Data integrity** · **Abstraction** · Chia bài toán thành **các phần tương tác** với nhau. |
| **Typical uses** | Dữ liệu **phức tạp, động**; cần **tương ứng với thực thể thế giới thật** (Customer, Order…). Slide minh họa bằng Unity *GameObject–Component*. |
| **Cautions** | ① **Distributed applications is hard** (object tham chiếu nhau qua pointer, khó tách qua mạng) · ② **Often inefficient for scientific computing** · ③ **Potential for high coupling via constructors** (`new A(new B(new C()))`) → **understanding can be difficult**. |

```mermaid
classDiagram
    class Shape {
        <<abstract>>
        -color
        +area()
    }
    class Circle {
        -radius
        +area()
    }
    class Rect {
        -w
        -h
        +area()
    }
    Shape <|-- Circle
    Shape <|-- Rect
```

> **Slide hỏi:** *"What are the PROS and CONS of Object-Oriented Style?"* → xem [[#10. Câu hỏi thảo luận trên slide — gợi ý trả lời]].

---

## 4. Dataflow styles

Định nghĩa chung (slide 11) — một hệ **dataflow** là hệ mà:

| Đặc điểm | Ý nghĩa |
|---|---|
| *The availability of data controls computation* | Có dữ liệu đến thì mới tính — không phải "ai gọi ai". |
| *Structure determined by the orderly motion of data between components* | Thiết kế = vẽ đường dữ liệu chảy. |
| *The data flow pattern is explicit* | Luồng dữ liệu được khai báo rõ ràng (pipe, file). |

### 4.1 Batch-sequential

![[Pasted image 20261101112341.png|700]]

| Mục | Nội dung (slide 12–13) |
|---|---|
| **Ý tưởng** | Các chương trình **riêng biệt chạy theo thứ tự**; bước sau chỉ chạy khi **bước trước chạy xong**. |
| **Components** | **Independent programs**. |
| **Data elements** | **Explicit output of complete program** từ bước trước (toàn bộ kết quả, thường là file). |
| **Additional constraints** | **One program runs at a time (to completion)**. |
| **Typical uses** | **Transaction processing in financial systems** (VD: đối soát giao dịch ngân hàng cuối ngày). |
| **Cautions** | ① **Interruptible execution** (một bước hỏng giữa chừng → cả lô dừng) · ② Không hợp **khi các component cần tương tác** · ③ **Programs cannot easily feedback into one another** (không có vòng phản hồi). |

```mermaid
flowchart LR
    I[("Input file")] --> P1["Validate<br/>chạy xong 100%"] --> F1[("batch 1")] --> P2["Sort<br/>chạy xong 100%"] --> F2[("batch 2")] --> P3["Report"]
```

### 4.2 Pipe-and-filter

![[Pasted image 20261101112433.png|700]]

| Mục | Nội dung (slide 14–15) |
|---|---|
| **Ý tưởng** | **Streams of data passed concurrently** từ process này sang process khác — khác batch ở chữ **concurrently**: filter sau bắt đầu xử lý ngay khi có dòng dữ liệu đầu tiên. |
| **Components** | Chương trình độc lập gọi là **filters** (ngoài ra có *pump* = nguồn, *sink* = đích). |
| **Connections** | **Explicitly routed by OS** (pipe `|` của shell). |
| **Data elements** | **Linear data streams, often text**. |
| **Topology** | **Typically pipeline** (có thể rẽ nhánh). |
| **Qualities** | **Filters are independent and can be composed in novel sequences** — ghép lại theo thứ tự mới mà không sửa filter. |
| **Typical uses** | **OS utilities** (Unix). |
| **Cautions** | **Not optimal for interactive programs or complex data structures**. |
| **Example** | Unix: output của chương trình này nối vào input của chương trình kia. |

```mermaid
flowchart LR
    S(["cat log.txt<br/>(pump)"]) -- pipe --> F1["grep ERROR"] -- pipe --> F2["sort"] -- pipe --> F3["uniq -c"] --> O(["stdout<br/>(sink)"])
```

| So sánh | Batch-sequential | Pipe-and-filter |
|---|---|---|
| Thời điểm chạy bước sau | Khi bước trước **xong hoàn toàn** | **Đồng thời**, xử lý từng phần stream |
| Dữ liệu | Toàn bộ output (file) | Stream tuyến tính |
| Số chương trình chạy cùng lúc | **1** | Nhiều |
| Ví dụ | Đối soát ngân hàng cuối ngày | `cat | grep | sort` |

> [!tip] Liên hệ pattern
> Mỗi filter xử lý rồi chuyển tiếp — giống [[w5/03-behavioral-patterns/01-chain-of-responsibility|Chain of Responsibility]] (khác ở chỗ CoR có thể *dừng* chuỗi).

---

## 5. Layered styles

### 5.1 Layered

![[Pasted image 20261101112458.png]]

| Mục | Nội dung (slide 16) |
|---|---|
| **Tổ chức** | **Hierarchically organized**: mỗi tầng **cung cấp dịch vụ cho tầng trên** và **là client của tầng dưới**. |
| **Mức độ tổng quát** | **Tầng dưới tổng quát hơn**, tầng trên cụ thể hơn (VD slide: User Interface / Commerce Transaction → Audit / Database → Exchange). |
| **Strict layered** | Tầng chỉ được **giao tiếp với tầng liền kề**. (Relaxed/open layer cho phép nhảy tầng — xem W2.) |

```mermaid
flowchart TB
    L4["Presentation"] --> L3["Business"] --> L2["Persistence"] --> L1[("Database")]
    style L4 fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
    style L1 fill:#fef9e7,stroke:#f1c40f,color:#1a1a1a
```

### 5.2 Ví dụ Spring Boot: Layered → Modular Monolith (slide 17–20)

![[Pasted image 20261101112526.png]]
![[Pasted image 20261101112538.png]]

**Slide 17 — Basic Spring Boot *Layer* Architecture:** 4 tầng nằm ngang (Controller → Service → Repository → Model), mỗi tầng chứa cả Customer, Order, Payment. Mũi tên đỏ: Controller/Service còn gọi thẳng xuống Model. Mũi tên **xanh**: `PaymentService → OrderService` gọi chéo trong cùng tầng.

**Slide 18–19 — Basic Spring Boot *Modular Monolith*:** cùng các class đó nhưng **đóng hộp dọc theo nghiệp vụ**: hộp Customer, hộp Order, hộp Payment; mỗi hộp có đủ Controller/Service/Repository/Model. Mũi tên xanh giờ là **giao tiếp giữa module** (`Payment Service → Order Service`) — cần đi qua interface công khai của module.

```mermaid
flowchart LR
    subgraph LAY["Layered: chia NGANG theo kỹ thuật"]
        direction TB
        C1["Controllers<br/>Customer · Order · Payment"] --> S1["Services<br/>Customer · Order · Payment"] --> R1["Repositories<br/>Customer · Order · Payment"] --> M1["Models<br/>Customer · Order · Payment"]
    end
    subgraph MOD["Modular Monolith: chia DỌC theo nghiệp vụ"]
        direction TB
        subgraph CU["Customer module"]
            direction TB
            a1["Controller"] --> a2["Service"] --> a3["Repository"] --> a4["Model"]
        end
        subgraph PA["Payment module"]
            direction TB
            b1["Controller"] --> b2["Service"] --> b3["Repository"] --> b4["Model"]
        end
        subgraph OR["Order module"]
            direction TB
            c1["Controller"] --> c2["Service"] --> c3["Repository"] --> c4["Model"]
        end
        b2 -- "gọi qua API công khai" --> c2
    end
    LAY ==> MOD
    style LAY fill:#fdebd0,stroke:#e67e22,color:#1a1a1a
    style MOD fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
```

**Slide 20 — Modular Monolith Pros & Cons:**

| ✅ Pros | ❌ Cons |
|---|---|
| **Simplified Deployment** (vẫn 1 deployable) | **Potential Tight Coupling** (vẫn chung process, dễ gọi tắt sang module khác) |
| **Stronger Data Consistency** (chung DB/transaction) | **Limited Scalability** (scale cả khối, không scale riêng từng module) |
| **Improved Team Collaboration** (mỗi team một module) | **Increased Complexity to fully implement encapsulation** (phải tự giữ ranh giới, ngôn ngữ không ép) |
| **Faster Development and Deployment** | |
| **Support Migration to a more scalable architecture (e.g., Microservice)** — mỗi module là ứng viên tách thành service | |

> Ba câu hỏi slide 19 được trả lời ở [[#10. Câu hỏi thảo luận trên slide — gợi ý trả lời]]. Chi tiết hơn → [[w2/02-modular-monolith-architecture|W2 – Modular Monolith]].

### 5.3 Client-server

![[Pasted image 20261101112558.png]]

**Slide 21 — Client-server cho internet search engine** (chia 3 *level*):

![[assets/w3/as-client-server-search-engine.png|650]]

```mermaid
flowchart TB
    subgraph UIL["User-interface level"]
        UI["User interface"]
    end
    subgraph PL["Processing level"]
        QG["Query generator"]
        RA["Ranking algorithm"]
        HG["HTML generator"]
    end
    subgraph DL["Data level"]
        DB[("Database with Web pages")]
    end
    UI -- "Keyword expression" --> QG
    QG -- "Database queries" --> DB
    DB -- "Web page titles with meta-information" --> RA
    RA -- "Ranked list of page titles" --> HG
    HG -- "HTML page containing list" --> UI
    style UIL fill:#d6eaf8,stroke:#2980b9,color:#1a1a1a
    style PL fill:#fdebd0,stroke:#e67e22,color:#1a1a1a
    style DL fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
```

**Slide 22 — Client-server (3): 5 cách chia 3 phần UI / Application / Database giữa *client machine* và *server machine*** (đường gạch đứt = ranh giới máy):

![[assets/w3/as-client-server-distributions.png|650]]

| Phương án | Trên Client | Trên Server | Ví dụ thực tế | Gọi là |
|---|---|---|---|---|
| **(a)** | Một phần UI | Phần UI còn lại + Application + Database | Terminal / remote desktop, server render cả giao diện | Thin client (rất mỏng) |
| **(b)** | Toàn bộ UI | Application + Database | Web truyền thống (server-side rendering), browser chỉ hiển thị | Thin client |
| **(c)** | UI + một phần Application | Phần Application còn lại + Database | **SPA React**: validate form, xử lý hiển thị ở client; nghiệp vụ chính ở server | Giữa |
| **(d)** | UI + toàn bộ Application | Database | App desktop kết nối thẳng DB server | Fat client |
| **(e)** | UI + Application + một phần Database | Phần Database còn lại | App mobile có cache/DB offline (SQLite) đồng bộ với server | Fat client (rất dày) |

**Slide 23 — Client-server (4):**

| Mục | Nội dung |
|---|---|
| **Additional constraints** | **Clients cannot communicate with each other** (muốn nói chuyện phải qua server). |
| **Qualities** | **Centralization of computation. Server can handle many clients.** |
| **Typical use when** | ① **client is simple** · ② **data integrity is important** (dữ liệu tập trung một chỗ) · ③ **computation is expensive** (đẩy về server mạnh). |
| **Cautions** | **Bandwidth, communication latency, lag** concerns. |

```mermaid
flowchart LR
    C1["💻 Client 1"] --> S[("🖥️ Server")]
    C2["📱 Client 2"] --> S
    C3["🌐 Client 3"] --> S
    C1 -. "❌ không nói chuyện trực tiếp" .- C2
```

> **Virtual machine** chỉ được nêu tên trên slide 5. Hiểu nhanh: một tầng **giả lập máy** (interpreter/JVM) chạy chương trình viết cho "máy ảo" đó — chương trình là tầng trên, VM là tầng dưới.

---

## 6. Shared-state styles

Slide 5 chỉ **nêu tên** Blackboard và Rule-based (không có slide chi tiết). Hiểu ở mức nhận diện:

| Style | Ý tưởng | Ví dụ |
|---|---|---|
| **Blackboard** | Nhiều "chuyên gia" (knowledge source) cùng đọc/ghi một **bảng đen dữ liệu chung**; ai thấy có thể đóng góp thì ghi thêm. | Nhận dạng giọng nói, hệ thống AI cổ điển |
| **Rule-based** | Một **bộ luật IF–THEN** + **kho sự kiện**; inference engine áp luật lên sự kiện để suy ra kết luận. | Hệ chuyên gia, engine duyệt khoản vay |

---

## 7. Implicit invocation styles

![[Pasted image 20261101112641.png]]

**Slide 24:** *"Unlike other patterns, the flow of control is **reversed**"* — thay vì A **gọi** B, A chỉ **thông báo** "có chuyện xảy ra", ai quan tâm thì tự phản ứng. A không biết B tồn tại.

Hình slide: **một model** (`a=50%, b=35%`) và **ba view** (bảng, cột, tròn).
- Mũi tên liền **Change notification**: model đổi → báo cho cả 3 view tự vẽ lại.
- Mũi tên đứt **Request, modification**: user sửa ở bảng → gửi yêu cầu sửa model.

```mermaid
flowchart TB
    M(("Model<br/>a=50%, b=35%"))
    T["View: bảng"]
    B["View: biểu đồ cột"]
    P["View: biểu đồ tròn"]
    M -- "change notification" --> T
    M -- "change notification" --> B
    M -- "change notification" --> P
    T -. "request / modification" .-> M
    style M fill:#1F618D,stroke:#154360,color:#ffffff
```

| Typical use case | Ví dụ |
|---|---|
| **UI applications** | **Model-View-Controller (MVC)** |
| **Enterprise systems** | **WebSphere** (IBM) |

### 7.1 Publish-subscribe

![[Pasted image 20261101112654.png|700]]

| Mục | Nội dung (slide 25) |
|---|---|
| **Subscribers** | **Register** cho các message/nội dung cụ thể (topic). |
| **Publishers** | **Maintain registrations** và **broadcast** message tới subscriber khi cần. |
| **Tools phổ biến** | **Kafka** (open-source) · **RabbitMQ** (open-source) · **Google Cloud Pub/Sub** · **Amazon SNS** |

```mermaid
flowchart LR
    P1["Publisher A"] -- "topic: orders" --> B{{"Broker"}}
    P2["Publisher B"] -- "topic: payments" --> B
    B -- orders --> S1["Subscriber 1"]
    B -- orders --> S2["Subscriber 2"]
    B -- payments --> S3["Subscriber 3"]
```

> Slide 26 hỏi *"Name two scenarios where Pub/Sub is useful? Pros and Cons?"* → [[#10. Câu hỏi thảo luận trên slide — gợi ý trả lời]].

### 7.2 Event-based

![[Pasted image 20261101112750.png]]

| Mục | Nội dung (slide 27–28) |
|---|---|
| **Ý tưởng** | **Independent components asynchronously emit and receive events**; giao tiếp **qua bus**, không trực tiếp. |
| **Variants** | **Push** hoặc **pull** based (với event bus). |
| **Qualities** | **Highly scalable** · **Easy to evolve** · Hiệu quả cho **heterogeneous applications** (nhiều công nghệ khác nhau). |
| **Typical uses** | **User interfaces** · **Distributed applications** (financial markets, sensor networks). |
| **Cautions** | **No guarantee event will be processed** · **Events can overwhelm clients**. |

```mermaid
sequenceDiagram
    participant A as Component A
    participant Bus as Event Bus
    participant B as Component B
    participant C as Component C
    A->>Bus: emit(ItemAdded)
    Bus->>B: ItemAdded
    Bus->>C: ItemAdded
    Note over A,C: A không biết B, C tồn tại — bất đồng bộ
```

| So sánh | Publish-subscribe | Event-based |
|---|---|---|
| Đơn vị | Message theo **topic** đã đăng ký | **Event** phát lên bus |
| Ai giữ danh sách người nhận | Publisher/broker giữ **registrations** | Bus |
| Điểm nhấn trên slide | Đăng ký + broadcast; tool Kafka, RabbitMQ… | Async, push/pull, scalable, có thể mất/ngập event |

---

## 8. Peer-to-peer style

![[Pasted image 20261101112820.png]]

| Mục | Nội dung (slide 29, 31) |
|---|---|
| **Ý tưởng** | Mạng các **peer liên kết lỏng**; **mỗi peer vừa là client vừa là server**; **state và logic phân tán** giữa các peer. |
| **Vấn đề cốt lõi** | **Resource discovery** — làm sao tìm được peer đang giữ thứ mình cần? |
| **Topology** | **Overlay network dùng Distributed Hash Table (DHT)**; có thể **thay đổi tùy ý và động** (peer vào/ra liên tục). |
| **Qualities** | **Decentralized computing & scalable** · **Robust to node failures**. |
| **Typical uses** | Khi **thông tin và thao tác đã phân tán sẵn**; **file sharing systems** (BitTorrent). |
| **Cautions** | **Security** · **Time criticality** (không đảm bảo thời gian phản hồi). |

**Ví dụ DHT trên slide** — bảng ánh xạ ID (hash) → vị trí:

| ID | Location |
|---|---|
| Node 1 Hash | 192.168.3.1 |
| Node 2 Hash | 192.168.3.2 |
| Node 3 Hash | 192.168.3.3 |

```mermaid
flowchart LR
    A(("Peer A")) <--> B(("Peer B"))
    B <--> C(("Peer C"))
    C <--> D(("Peer D"))
    D <--> A
    A <--> C
```

---

## 9. Bảng so sánh tổng hợp

| Style | Connector | Qualities (mạnh) | Cautions (yếu) | Typical use |
|---|---|---|---|---|
| Main & subroutines | Function call | Modularity (nếu giữ interface) | Scale kém, dữ liệu mơ hồ, khó mở rộng | Chương trình nhỏ |
| Object-oriented | Method call, polymorphism | Data integrity, abstraction | Khó phân tán, chậm cho tính toán khoa học, coupling qua constructor | Dữ liệu phức tạp, thực thể thật |
| Batch-sequential | File (toàn bộ output) | Đơn giản, tuần tự | Ngắt quãng, không tương tác, không feedback | Giao dịch tài chính theo lô |
| Pipe-and-filter | Pipe/stream (OS) | Filter độc lập, ghép tự do | Không hợp tương tác / dữ liệu phức tạp | Tiện ích OS (Unix) |
| Layered | Gọi tầng dưới | Tách trách nhiệm, thay tầng dễ | Gọi xuyên tầng, thay đổi dọc nhiều tầng | Web app, OS, network stack |
| Client-server | Request/response | Tập trung tính toán, nhiều client | Băng thông, độ trễ | Client đơn giản, cần toàn vẹn dữ liệu |
| Publish-subscribe | Topic/message broker | Tách rời người gửi/nhận | Khó trace, phụ thuộc broker | Thông báo, tích hợp hệ thống |
| Event-based | Event bus (async) | Scalable, dễ tiến hóa, đa công nghệ | Không đảm bảo xử lý, ngập event | UI, thị trường tài chính, cảm biến |
| Peer-to-peer | Overlay network (DHT) | Phi tập trung, chịu lỗi node | Bảo mật, thời gian | Chia sẻ file |

```chart
type: bar
labels: [Main & Sub, OO, Batch, Pipe-filter, Layered, Client-server, Event-based, P2P]
series:
  - title: Scalability (1-5)
    data: [1, 2, 2, 3, 3, 3, 5, 5]
  - title: Dễ hiểu / dễ triển khai (1-5)
    data: [5, 4, 4, 4, 5, 4, 2, 1]
width: 85%
beginAtZero: true
```

*Điểm 1–5 là đánh giá tương đối để ôn tập, không có trên slide.*

---

## 10. Câu hỏi thảo luận trên slide — gợi ý trả lời

| Câu hỏi (slide) | Gợi ý trả lời |
|---|---|
| **What are the PROS and CONS of Object-Oriented Style?** (slide 8) | **Pros:** data integrity (state chỉ đổi qua method), abstraction, chia bài toán thành object tương tác, map tự nhiên với thực thể thật, polymorphism giúp mở rộng. **Cons:** khó dùng cho hệ phân tán, kém hiệu quả cho tính toán khoa học, coupling cao qua constructor, chuỗi kế thừa/gọi khó hiểu. |
| **What problems in Layered Architectures can be solved with Modular Monoliths?** (slide 19) | Layered chia ngang → một tính năng (VD Payment) rải ở 4 tầng; mọi Service nằm chung tầng nên **gọi chéo tùy ý** (mũi tên xanh) → coupling ngầm; team nào cũng sửa cùng thư mục. Modular Monolith gom theo nghiệp vụ → tính năng nằm trọn một module, gọi chéo phải qua **interface công khai**, mỗi team sở hữu một module. |
| **What advantages does Modular Monolith offer?** | Như bảng Pros slide 20: deploy đơn giản (1 artifact), nhất quán dữ liệu mạnh, team cộng tác tốt, dev/deploy nhanh, dễ chuyển sang microservice sau này. |
| **What are the design concerns in Modular Monoliths?** | Vẽ **ranh giới module** đúng (theo bounded context); giữ **encapsulation** (cấm truy cập class nội bộ / bảng DB của module khác); định nghĩa **API giữa module**; xử lý **dữ liệu dùng chung**; tránh tight coupling; chấp nhận giới hạn scale. |
| **Name two scenarios where Pub/Sub is useful?** (slide 26) | ① Đơn hàng được tạo → nhiều dịch vụ cùng phản ứng (gửi email, trừ kho, tính điểm thưởng) mà Order không cần biết họ. ② Thông báo realtime / cập nhật giá cổ phiếu tới hàng nghìn subscriber. (Thêm: thu thập log/IoT sensor.) |
| **Pros and Cons of publish-subscribe?** | **Pros:** loose coupling, thêm subscriber không sửa publisher, scale tốt, hỗ trợ async. **Cons:** khó debug/trace luồng, không đảm bảo thứ tự/đã xử lý, broker là điểm phụ thuộc, dữ liệu eventual consistency, quản lý schema message. |
| **Can a Chat Messaging App rely only on P2P, without any server?** (slide 30) | Về lý thuyết được (hai máy online cùng lúc nói chuyện trực tiếp) nhưng thực tế **khó**: cần giải quyết 2 câu hỏi dưới. Đa số app chat dùng **hybrid**: server để tìm nhau/giữ tin, P2P cho cuộc gọi/truyền file. |
| **What happens when we send messages to an offline peer?** | Không có ai nhận → tin **mất** hoặc phải được **peer khác/ server lưu tạm** (store-and-forward) đến khi người nhận online. |
| **How do we locate the IP of the recipient when they reopen the app in a different network?** | IP đã đổi → cần cơ chế **resource discovery**: tra **DHT** (ID người dùng → địa chỉ hiện tại, peer tự cập nhật khi online) hoặc một **tracking/signaling server**. Đây chính là vấn đề *"Resource discovery a fundamental problem"* của slide 29. |

---

## 🔗 Liên kết kiến thức
- Layered / N-tier backend → [[w2/01-n-tier-architecture|W2 – N-tier]] · [[w2/02-modular-monolith-architecture|W2 – Modular Monolith]] · [[w2/06-backend-architecture-style|W2 – Backend Styles]]
- Event-based / Pub-sub → [[w2/07-eda-event-driven-architecture|W2 – EDA]] · [[w5/03-behavioral-patterns/06-observer|Observer]] · [[w5/03-behavioral-patterns/04-mediator|Mediator]]
- Layered áp dụng cho frontend → [[w3/04-frontend-architecture-styles|Frontend Architecture Styles]] · [[w3/02-modularizing-react-applications|Modularizing React]]
- OO là nền tảng của GoF → [[w5/01-overview|W5 – Design Patterns]]
- Ôn thi tổng hợp → [[w3/10-exam-cheat-sheet|W3 Cheat Sheet]]
