---
tags: [moc, w8, microservice-patterns]
aliases: [W8 Index, Week 8 - Microservice Design Patterns]
---
# 🗂️ Week 8 — Microservice Design Patterns (Mục lục)

> [!abstract] Tuần này học gì? (đọc câu này trước)
> Microservices có 2 lời hứa: **Design for Scalability** (scale từng phần) và **Design for Failure** (một phần chết, hệ thống vẫn sống). Tuần này học các **pattern** để giữ lời hứa đó:
> - **Dữ liệu chia thế nào?** → Shared Database vs **Database-per-service**
> - **Chia DB rồi, giao dịch xuyên nhiều service làm sao?** → **SAGA** (Choreography / Orchestration)
> - **Một service chết thì sao để không kéo sập cả hệ thống?** → **Circuit Breaker**

**Điều hướng:** ⬆ [[00-index|🏠 Vault Home]] · ← [[w7/00-index|W7]] · → [[w9/00-index|W9]]

> 📄 Nguồn: `learning-materials/w8/In-class/8.1 Microservice Design Patterns.pdf` (26 trang) · `circuitbreaker_illustration.html` · `Tutorial/Week 8 Tutorial - Circuit Breaker.pdf`

---

## 🧭 Bản đồ tư duy — các pattern sinh ra từ nhau

```mermaid
flowchart TB
    G["🎯 Microservice Advantages<br/>Scalability + Failure"] --> D{"❓ Dữ liệu<br/>để ở đâu?"}
    D -- "1 DB chung" --> SH["🗄️ Shared Database<br/>đơn giản nhưng coupling"]
    D -- "mỗi service 1 DB" --> DPS["🧱 Database-per-service<br/>tự chủ, scale riêng"]
    DPS --> Q2{"❓ Giao dịch đụng<br/>nhiều service?"}
    Q2 --> SAGA["🔁 SAGA<br/>chuỗi local transaction<br/>+ compensating"]
    SAGA --> CH["💃 Choreography"]
    SAGA --> OR["🎼 Orchestration"]
    G --> F{"❓ Service gọi tới<br/>bị chết/chậm?"}
    F --> CB["⚡ Circuit Breaker<br/>fail fast + fallback"]
    style G fill:#1F618D,stroke:#154360,color:#ffffff
    style SH fill:#fdedec,stroke:#e74c3c,color:#1a1a1a
    style DPS fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
    style SAGA fill:#935116,stroke:#6E2C00,color:#ffffff
    style CB fill:#922B21,stroke:#641E16,color:#ffffff
```

## 📚 Danh sách (đọc theo thứ tự)

| # | Note | Trả lời câu hỏi | Slide |
|---|---|---|---|
| 01 | [[w8/01-overview\|Overview — cheat sheet]] | Toàn bộ tuần trong 1 trang + Summary "khi nào dùng microservices" | p.2, 25–26 |
| 02 | [[w8/02-data-management/00-index\|📂 Data Management]] | Một DB chung hay mỗi service một DB? Được gì, mất gì? | p.3–7 |
| 03 | [[w8/03-saga/00-index\|📂 SAGA Pattern]] | Đặt hàng = trừ kho + trừ tiền ở 3 DB khác nhau, lỗi giữa chừng thì rollback thế nào? | p.8–17 |
| 04 | [[w8/04-circuit-breaker/00-index\|📂 Circuit Breaker]] | Service chết thì đừng gọi nữa — cơ chế CLOSED/OPEN/HALF-OPEN + code Resilience4J | p.18–24 + Tutorial |

## 🧗 Lộ trình học đề xuất

```mermaid
flowchart LR
    A["1 · Overview<br/>2 mục tiêu"] --> B["2 · Shared DB<br/>vs DB-per-service"]
    B --> C["3 · SAGA<br/>Choreo / Orches"]
    C --> D["3 · Concerns &<br/>Countermeasures"]
    A --> E["4 · Circuit Breaker<br/>3 trạng thái"]
    E --> F["4 · Tutorial<br/>Resilience4J"]
    style A fill:#1F618D,stroke:#154360,color:#ffffff
    style C fill:#935116,stroke:#6E2C00,color:#ffffff
    style F fill:#1E8449,stroke:#145A32,color:#ffffff
```

> [!tip] Mẹo nhớ cả tuần bằng 3 hình ảnh đời thường
> - 🍳 **Mỗi đầu bếp một tủ lạnh riêng** = Database-per-service: không ai lấy nhầm đồ của ai, nhưng muốn nấu món cần nguyên liệu 2 tủ thì phải **phối hợp**.
> - ✈️ **Đặt tour du lịch** (vé máy bay + khách sạn + xe) = SAGA: đặt từng phần; khách sạn hết phòng thì phải **hủy vé máy bay đã đặt** (compensating), chứ không có nút "undo" thần kỳ.
> - 🔌 **Cầu dao điện (aptomat)** = Circuit Breaker: chập điện thì **nhảy cầu dao** ngay, không để cháy cả nhà; sửa xong thì bật lại thử.

## 🔗 Liên kết chéo
- Shared Database là **anti-pattern** trong microservices → [[terms/01-anti-patterns|Anti-patterns]]
- Thách thức microservices (dữ liệu phân tán, lỗi dây chuyền) → [[w2/06-backend-architecture-style#4. Các Thách thức lớn trong Microservices & Giải pháp|W2 – Backend Styles §4]]
- Circuit Breaker gắn vào **API Gateway** + **Service Discovery** (Eureka) → [[w6/00-index|W6]]
- SAGA Choreography chạy trên event broker → [[w7/07-kafka/00-index|W7 – Kafka]]
- Database sharding / replication → [[w5/01-overview#4. Kiến trúc Dữ liệu Bổ sung (Database Sharding)|W5 – Database Sharding]]
- Kubernetes tự restart container (resilience ở tầng hạ tầng) → [[w11/04-kubernetes|W11 – Kubernetes]]
