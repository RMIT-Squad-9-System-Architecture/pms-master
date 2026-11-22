---
tags: [c4-model, visualization, w2]
aliases: [C4 Misconceptions, Misconceptions in C4 Modeling]
---
# 🗺️ Misconceptions in C4 Modeling

> [!abstract] TL;DR
> C4 = **Context → Container → Component → Code**, 4 mức "zoom" để mô tả kiến trúc phần mềm. Phần lớn sai lầm đến từ việc **hiểu sai từ "Container"**, **trộn lẫn các mức zoom** trong một sơ đồ, và **vẽ thiếu nhãn/ký hiệu**.

> [!warning] Nguồn
> File PDF `learning-materials/w2/Preclass/04-Misconceptions in C4 Modeling (Video).pdf` chỉ chứa link video. Note này tổng hợp từ tài liệu chính thức của C4 model (Simon Brown, c4model.com) — hãy đối chiếu lại với video và bổ sung ý riêng của giảng viên.

**Điều hướng:** [[w2/00-index|🏠 W2 Index]] · ← Prev [[w2/03-microservice-architecture/01-overview|Microservices]] · Next → [[w2/05-4plus1-view-model|4+1 View Model]] · Cheat sheet: [[cheat-sheet/lab-1-cheat-sheet-context-diagrams|Lab 1 – Context Diagrams]]

---

## 1. Nhắc lại: 4 mức zoom của C4

```mermaid
flowchart TB
    L1["🌍 Level 1 — System Context<br/>Hệ thống + người dùng + hệ thống bên ngoài"]
    L2["📦 Level 2 — Container<br/>App/DB/Queue… chạy riêng biệt bên trong hệ thống"]
    L3["🧩 Level 3 — Component<br/>Các khối logic bên trong 1 container"]
    L4["💻 Level 4 — Code<br/>Class / UML (thường tự sinh từ IDE)"]
    L1 -->|zoom in| L2 -->|zoom in| L3 -->|zoom in| L4
    style L1 fill:#d6eaf8,stroke:#2980b9,color:#1a1a1a
    style L2 fill:#d5f5e3,stroke:#27ae60,color:#1a1a1a
    style L3 fill:#fdebd0,stroke:#e67e22,color:#1a1a1a
    style L4 fill:#f4ecf7,stroke:#8e44ad,color:#1a1a1a
```

| Mức | Trả lời câu hỏi | Đối tượng xem | Bắt buộc? |
|---|---|---|---|
| **Context** | Hệ thống làm gì, ai dùng, tích hợp với ai? | Mọi người (kể cả non-tech) | ✅ Nên có |
| **Container** | Hệ thống gồm những khối triển khai nào, giao tiếp ra sao, công nghệ gì? | Dev, Architect, Ops | ✅ Nên có |
| **Component** | Bên trong 1 container chia thành những component nào? | Dev | ⚪ Tùy chọn |
| **Code** | Component được hiện thực bằng class nào? | Dev | ⚪ Hiếm khi cần |

---

## 2. Các hiểu lầm phổ biến

| # | ❌ Hiểu lầm | ✅ Thực tế |
|---|---|---|
| 1 | **"Container" = Docker container** | Container trong C4 là **bất kỳ thứ gì chạy riêng / lưu dữ liệu riêng**: web app, SPA, mobile app, API, database, message queue, file storage… Không liên quan Docker. |
| 2 | **Component = microservice** | Mỗi **microservice thường là một (hoặc vài) container**. Component là khối logic **bên trong** một container (vd. `OrderController`, `PaymentService`). |
| 3 | **Phải vẽ đủ cả 4 level** | Context + Container thường là đủ. Level Code hầu như không vẽ tay. |
| 4 | **Trộn nhiều mức zoom trên một sơ đồ** | Mỗi sơ đồ **một mức trừu tượng**. Không đặt class bên cạnh database và người dùng. |
| 5 | **C4 là một chuẩn ký hiệu (như UML)** | C4 là **tập hợp khái niệm + mức zoom**, không ép hình dạng/màu. Bù lại, **phải có legend (chú thích)**. |
| 6 | **Mũi tên không cần nhãn** | Mỗi quan hệ cần **nhãn mô tả ý nghĩa + công nghệ/giao thức** (vd. "Đọc/ghi dữ liệu [JDBC]", "Gọi API [HTTPS/JSON]"). |
| 7 | **Vẽ mũi tên hai chiều** | Nên dùng **mũi tên một chiều** thể hiện hướng phụ thuộc/khởi tạo request; nếu có 2 chiều, vẽ 2 mũi tên với 2 nhãn. |
| 8 | **Shared library / module là container** | Thư viện dùng chung **không chạy riêng** → không phải container; là component hoặc chi tiết code. |
| 9 | **Message queue/topic vẽ như một hộp trung tâm nối mọi thứ** | Có thể vẽ queue là container, nhưng **nên ghi rõ topic/message** trên quan hệ để thấy ai publish, ai consume. |
| 10 | **Context diagram liệt kê công nghệ** | Level 1 tập trung vào **người & hệ thống**, chưa nói tới công nghệ. |

```mermaid
flowchart LR
    subgraph WRONG["❌ Sai: Microservice = Component"]
        W1["Order Service<br/>[Component]"]
    end
    subgraph RIGHT["✅ Đúng: Microservice = Container(s)"]
        direction TB
        R1["Order Service API<br/>[Container: Spring Boot]"]
        R2[("Order DB<br/>[Container: PostgreSQL]")]
        R1 --> R2
        subgraph INSIDE["Zoom vào Order Service API → Components"]
            C1["OrderController"] --> C2["OrderService"] --> C3["OrderRepository"]
        end
    end
    style WRONG fill:#fdedec,stroke:#e74c3c,color:#1a1a1a
    style RIGHT fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
```

---

## 3. Ví dụ đúng — Container diagram

```mermaid
flowchart TB
    U(["👤 Customer<br/>[Person]"])
    subgraph SYS["Online Shop [Software System]"]
        SPA["Single-Page App<br/>[Container: React]"]
        API["API Application<br/>[Container: Spring Boot]"]
        DB[("Database<br/>[Container: PostgreSQL]")]
        MQ[["Message Broker<br/>[Container: RabbitMQ]"]]
    end
    EXT["Payment Provider<br/>[External System]"]

    U -- "Xem sản phẩm, đặt hàng [HTTPS]" --> SPA
    SPA -- "Gọi API [JSON/HTTPS]" --> API
    API -- "Đọc/ghi [JDBC]" --> DB
    API -- "Publish OrderCreated [AMQP]" --> MQ
    API -- "Thanh toán [HTTPS]" --> EXT

    style SYS fill:#f4f6f7,stroke:#34495e,stroke-dasharray: 5 5,color:#1a1a1a
    style EXT fill:#d5d8dc,stroke:#7f8c8d,color:#1a1a1a
```

> [!tip] Checklist trước khi nộp sơ đồ C4
> - [ ] Có **title** ghi rõ loại sơ đồ & phạm vi
> - [ ] Có **legend** (hình dạng, màu, đường nét)
> - [ ] Mỗi phần tử có **[loại: công nghệ]** + mô tả ngắn
> - [ ] Mỗi mũi tên có **nhãn + giao thức**, một chiều
> - [ ] Chỉ **một mức zoom** trên một sơ đồ

---

## 🔗 Liên kết kiến thức
- Cheat sheet vẽ Context diagram cho Lab 1 → [[cheat-sheet/lab-1-cheat-sheet-context-diagrams|Lab 1 Cheat Sheet]]
- Một góc nhìn kiến trúc khác (5 views) → [[w2/05-4plus1-view-model|4+1 View Model]] — Container ≈ Physical/Development view, Component ≈ Logical view
- Vẽ container cho microservices (Gateway, Service, DB per service) → [[w2/03-microservice-architecture/02-microservice-architecture|Microservice Architecture]]
- Component diagram của modular monolith → [[w2/06-backend-architecture-style|Backend Styles]]
