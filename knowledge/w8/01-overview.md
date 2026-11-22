---
tags: [w8, microservice-patterns, cheat-sheet]
aliases: [W8 Overview, Microservice Patterns Cheat Sheet]
---
# 🧩 Microservice Design Patterns — Overview (Cheat sheet cả tuần)

> [!abstract] TL;DR
> Microservices được chọn vì **scale từng phần** và **chịu lỗi từng phần**. Muốn vậy thì phải (1) **tách dữ liệu** (Database-per-service), (2) xử lý giao dịch xuyên service bằng **SAGA** thay cho transaction phân tán, (3) chặn lỗi dây chuyền bằng **Circuit Breaker**. Mỗi pattern đều có **tradeoff**, nên chỉ dùng microservices khi thật sự cần.

**Điều hướng:** [[w8/00-index|🏠 W8 Index]] · Next → [[w8/02-data-management/00-index|Data Management]]

> 📄 Slide nguồn: In-class p.2 (Advantages), p.25–26 (Summary).

---

## 1. Hai lời hứa của Microservices (slide 2)

```mermaid
flowchart LR
    M["🧩 Microservices"] --> S["📈 Design for Scalability<br/>scale RIÊNG service đang nóng"]
    M --> F["🛡️ Design for Failure<br/>1 service chết ≠ cả hệ thống chết"]
    S --> P1["→ Database-per-service<br/>Partitioning + Replication"]
    F --> P2["→ SAGA (compensation)<br/>→ Circuit Breaker (monitoring)"]
    style M fill:#1F618D,stroke:#154360,color:#ffffff
    style S fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
    style F fill:#fdebd0,stroke:#e67e22,color:#1a1a1a
```

| Lời hứa | Nghĩa là | Ví dụ |
|---|---|---|
| **Design for Scalability** | Phần nào chịu tải cao thì scale **riêng** phần đó | Ngày sale chỉ cần thêm instance cho `Order Service`, không cần nhân bản cả `User Service` |
| **Design for Failure** | Chấp nhận là service **sẽ** chết; thiết kế sao cho lỗi **không lan** | `Recommendation Service` sập thì trang sản phẩm vẫn hiện, chỉ mất phần "gợi ý cho bạn" |

> [!warning] Hai lời hứa này **không tự có**
> Tách code thành nhiều service nhưng vẫn **dùng chung 1 DB** và **gọi REST đồng bộ dây chuyền** thì được gọi là *distributed monolith*: vừa phức tạp như microservices, vừa dễ sập như monolith.

---

## 2. Bảng tóm tắt 3 nhóm pattern

| Pattern | Giải quyết vấn đề gì | Ý tưởng 1 câu | Tradeoff chính | Chi tiết |
|---|---|---|---|---|
| **Shared Database** | Lưu dữ liệu đơn giản | Nhiều service dùng **1 DB** | ➕ dễ, nhất quán · ➖ SPOF, bottleneck, mất tự chủ | [[w8/02-data-management/01-shared-database\|→]] |
| **Database-per-service** | Scale & tự chủ | **1 service = 1 DB riêng**, chỉ nó được truy cập | ➕ scale riêng, partition, redundancy · ➖ giao dịch xuyên service khó | [[w8/02-data-management/02-database-per-service\|→]] |
| **SAGA** | Giao dịch xuyên nhiều DB | Chuỗi **local transaction**, lỗi thì chạy **compensating transaction** | ➖ không auto rollback, không có Isolation, phức tạp | [[w8/03-saga/00-index\|→]] |
| **Circuit Breaker** | Lỗi dây chuyền khi service chết/chậm | Đếm lỗi, vượt ngưỡng thì **ngắt mạch** và trả lỗi ngay | ➖ khó chọn timeout/threshold | [[w8/04-circuit-breaker/00-index\|→]] |

## 3. Một ví dụ xuyên suốt: hệ thống đặt hàng

```mermaid
sequenceDiagram
    autonumber
    participant U as 📱 React Client
    participant GW as 🚪 API Gateway<br/>+ Circuit Breaker
    participant O as Order Service<br/>(Order DB)
    participant I as Inventory Service<br/>(Inventory DB)
    participant P as Payment Service<br/>(Payment DB)
    U->>GW: POST /order
    GW->>O: forward (CB đang CLOSED)
    O->>O: tạo order status=PENDING
    O-->>U: 202 orderId=123 (SAGA chạy async)
    O->>I: OrderCreated
    I->>I: trừ kho ✅
    I->>P: StockReserved
    P->>P: trừ tiền ❌ không đủ tiền
    P->>I: PaymentFailed
    I->>I: compensate: cộng lại kho
    I->>O: StockReleased
    O->>O: compensate: status=REJECTED
```

| Bước | Pattern được dùng |
|---|---|
| Mỗi service có DB riêng (Order DB, Inventory DB, Payment DB) | **Database-per-service** |
| Đặt hàng đụng 3 DB, lỗi ở bước 3 thì hoàn tác bước 1–2 | **SAGA** + compensating transaction |
| Trả `orderId` ngay, client chờ kết quả sau | **Countermeasure** (b) polling / (c) socket |
| `status=PENDING` để người khác biết order đang xử lý | **Semantic lock** (countermeasure d) |
| Payment Service sập hẳn thì Gateway không gọi nữa, trả fallback | **Circuit Breaker** |

---

## 4. Summary — Khi nào dùng Microservices? (slide 25–26)

> *Designing Microservice Requires Thoughtful Analysis on **Tradeoffs, Performance, and Failover Strategy**.*

```mermaid
%%{init: {"theme": "base", "themeVariables": {"git0": "#2C3E50", "gitBranchLabel0": "#ffffff", "cScale0": "#1F618D", "cScaleLabel0": "#ffffff", "cScale1": "#1E8449", "cScaleLabel1": "#ffffff", "cScale2": "#935116", "cScaleLabel2": "#ffffff", "cScale3": "#922B21", "cScaleLabel3": "#ffffff", "cScale4": "#6C3483", "cScaleLabel4": "#ffffff", "cScale5": "#117A65", "cScaleLabel5": "#ffffff", "cScale6": "#A04000", "cScaleLabel6": "#ffffff", "cScale7": "#1A5276", "cScaleLabel7": "#ffffff", "cScale8": "#7D6608", "cScaleLabel8": "#ffffff", "cScale9": "#4A235A", "cScaleLabel9": "#ffffff", "cScale10": "#0E6655", "cScaleLabel10": "#ffffff", "cScale11": "#2C3E50", "cScaleLabel11": "#ffffff"}}}%%
mindmap
  root((Microservice Design))
    Scalability
      Partitioning
      Replication
    Resilience
      Redundancy
      Compensation
      Monitoring
    Dùng khi
      Cần scale cực lớn
      Cần hệ sinh thái chịu lỗi
```

| Mục tiêu | Kỹ thuật | Pattern tương ứng trong tuần |
|---|---|---|
| **Scalability** | Partitioning (chia dữ liệu) | Database-per-service, sharding |
| | Replication (nhân bản) | DB clones, nhiều instance service |
| **Resilience** | Redundancy (dư thừa) | Bản sao DB, replica service |
| | Compensation (bù trừ) | SAGA compensating transaction |
| | Monitoring (giám sát) | Circuit Breaker theo dõi lỗi |

> [!important] Kết luận của giảng viên
> Chỉ dùng microservices **khi thật sự cần**: *Extreme Scalability* và *Fail-tolerant Service Ecosystem*. Nếu không, một **Modular Monolith** thường tốt hơn (Simon Brown, Martin Fowler, Sam Newman, các nguồn [1–3] trên slide 26).

```chart
type: bar
labels: [Độ phức tạp vận hành, Khả năng scale từng phần, Chịu lỗi cục bộ, Dễ giữ nhất quán dữ liệu, Tốc độ phát triển ban đầu]
series:
  - title: Modular Monolith
    data: [2, 2, 2, 5, 5]
  - title: Microservices (đủ pattern)
    data: [5, 5, 5, 2, 2]
width: 80%
beginAtZero: true
```
> Thang 1–5, đánh giá định tính để so sánh (ngoài slide).

## 🔗 Liên kết kiến thức
- Modular Monolith → [[w2/02-modular-monolith-architecture|W2 – Modular Monolith]]
- Microservice vs Monolith → [[w6/01-microservice-vs-monolith|W6 – Microservice vs Monolith]]
- Event broker cho SAGA → [[w7/07-kafka/00-index|W7 – Kafka]]
