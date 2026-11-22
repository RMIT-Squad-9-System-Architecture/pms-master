---
tags: [week1, c4-model, microservices]
up: "[[c4-01-overview]]"
aliases: [C4 03 Microservice Ownership]
---
# Microservice: System hay Container?

> [!abstract] Tóm tắt
> Theo **Conway's Law**: microservice là **System** hay **Container** phụ thuộc vào **team nào sở hữu** nó, không phụ thuộc vào công nghệ.

**Điều hướng:** [[knowledge/w1/03-c4-model/00-index|Mục lục thư mục]]

## 1. Bối cảnh

Một **Web app** phục vụ **User** và gọi 4 service: **A, B, C, D**.

## 2. Hai cách vẽ tuỳ quyền sở hữu

> [!example] Trường hợp 1 — 4 service do 4 team KHÁC làm → vẽ là **External Systems**

```mermaid
flowchart LR
    u["👤 User"] --> w["📦 Web app<br/>[Software System]"]
    w --> A["Service A<br/>[Software System]<br/>Team A"]
    w --> B["Service B<br/>[Software System]<br/>Team B"]
    w --> C["Service C<br/>[Software System]<br/>Team C"]
    w --> D["Service D<br/>[Software System]<br/>Team D"]
    style w fill:#1168bd,color:#fff
    style A fill:#1e88e5,color:#1a1a1a
    style B fill:#43a047,color:#1a1a1a
    style C fill:#e53935,color:#1a1a1a
    style D fill:#fb8c00,color:#1a1a1a
```

> [!example] Trường hợp 2 — Team MÌNH làm cả 4 service → vẽ là **Containers** trong 1 System

```mermaid
flowchart LR
    u["👤 User"] --> w
    subgraph SYS["Hệ thống của team mình [Software System]"]
        w["Web app<br/>[Container]"]
        A["Service A<br/>[Container]"]
        B["Service B<br/>[Container]"]
        C["Service C<br/>[Container]"]
        D["Service D<br/>[Container]"]
        w --> A & B & C & D
    end
    classDef c fill:#438dd5,color:#1a1a1a
    class w,A,B,C,D c
```

## 3. Quy tắc rút ra

| Câu hỏi | Trả lời "Có" | Trả lời "Không" |
|---|---|---|
| Team mình **code & deploy** service này? | Container | External System |

> [!tip] Áp dụng vào Squad Project
> Phần do **team B** làm → trong sơ đồ của **team A** nên vẽ là External System, kèm mô tả API hai bên thống nhất. Xem [[course-01-introduction]].

---
⬅️ [[c4-02-L1-system-context]] · ➡️ [[c4-04-L2-container]]


## 🔗 Liên kết kiến thức
- [[knowledge/w1/03-c4-model/00-index|Mục lục thư mục]]