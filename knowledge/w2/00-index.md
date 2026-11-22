---
tags: [moc, w2, backend-architecture]
aliases: [W2 Index, Week 2 - Backend Architecture]
---
# 🗂️ Week 2 — Backend Architecture (MOC)

> [!abstract] Mục tiêu tuần
> Hiểu các **phong cách kiến trúc backend** (N-tier → Modular Monolith → Microservices → Event-Driven) và các **cách mô tả kiến trúc** (C4, 4+1 View Model).


**Điều hướng:** ⬆ [[00-index|🏠 Vault Home]] · ← [[w1/00-index|W1]] · → [[w3/00-index|W3]]

## 🧭 Bản đồ kiến thức

```mermaid
flowchart TB
    subgraph STYLE["🏗️ Architecture Styles"]
        NT["01 · N-tier"] --> MM["02 · Modular Monolith"]
        MM --> MS["03 · Microservices"]
        MS --> SP["03.3 · Service Splitting"]
        MS --> EDA["07 · Event-Driven"]
        BE["06 · Backend Styles<br/>(In-class, Spring Boot)"]
        BE -.tổng hợp.-> NT & MM & MS & EDA
    end
    subgraph VIEW["👁️ Mô tả kiến trúc"]
        C4["04 · C4 Misconceptions"]
        V41["05 · 4+1 View Model"]
    end
    VIEW -. "dùng để vẽ" .-> STYLE
    STYLE ==> W3["➡️ W3: Frontend Architecture"]
    STYLE ==> W5["➡️ W5: Design Patterns"]

    style STYLE fill:#eaf2f8,stroke:#3498db,color:#1a1a1a
    style VIEW fill:#fef9e7,stroke:#f1c40f,color:#1a1a1a
```

## 📚 Danh sách note

| # | Note | Ý chính |
|---|---|---|
| 01 | [[w2/01-n-tier-architecture\|N-tier Architecture]] | Layer vs Tier, strict/relaxed, open/closed layer |
| 02 | [[w2/02-modular-monolith-architecture\|Modular Architecture & Teams]] | Conway's Law, Inverse Conway, Platform team, case study |
| 03 | [[w2/03-microservice-architecture/00-index\|📂 Microservices]] · [[w2/03-microservice-architecture/01-overview\|Overview]] | So sánh Monolith / Modular / Microservices |
| 03.2 | [[w2/03-microservice-architecture/02-microservice-architecture\|Microservice Architecture]] | Thành phần, ưu/nhược, best practices, anti-patterns |
| 03.3 | [[w2/03-microservice-architecture/03-service-splitting-methods\|Service Splitting Methods]] | 6 cách chia service |
| 04 | [[w2/04-misconceptions-in-c4-modeling\|Misconceptions in C4]] | Container ≠ Docker, không trộn mức zoom |
| 05 | [[w2/05-4plus1-view-model\|4+1 View Model]] | Logical, Process, Development, Physical + Scenarios |
| 06 | [[w2/06-backend-architecture-style\|Backend Architecture Styles]] | Spring Boot: layer → module → microservice, Gateway, Discovery |
| 07 | [[w2/07-eda-event-driven-architecture\|Event-Driven Architecture]] | Producer / Broker / Consumer, call stack, code Spring |

## ⚖️ So sánh nhanh các phong cách

```chart
type: radar
labels: [Đơn giản, Deploy độc lập, Scalability, Loose coupling, Nhất quán dữ liệu]
series:
  - title: N-tier
    data: [5, 1, 2, 2, 5]
  - title: Modular Monolith
    data: [4, 2, 2, 3, 4]
  - title: Microservices
    data: [1, 5, 5, 4, 2]
  - title: Event-Driven
    data: [2, 4, 5, 5, 2]
width: 65%
beginAtZero: true
```

## 🔗 Liên kết chéo
- Phân loại phong cách kiến trúc tổng quát → [[w3/01-architectural-styles/01-overview|W3 – Architectural Styles]]
- Pattern ở mức code → [[w5/00-index|W5 – Design Patterns]]
- Anti-patterns → [[terms/01-anti-patterns|Anti-patterns]]
- Lab 1 C4 → [[cheat-sheet/lab-1-cheat-sheet-context-diagrams|Lab 1 Cheat Sheet]]
