---
tags: [moc, w6]
aliases: [W6 Index, Week 6 - API Gateway & Service Discovery]
---
# 🗂️ Week 6 — Microservice Communication (Mục lục)

> [!abstract] Folder này có gì?
> Giao tiếp trong **microservices**: so sánh với monolith, **API Gateway** (BFF, load balancing), **Service Discovery** và cách hai thành phần phối hợp.

**Điều hướng:** ⬆ [[00-index|🏠 Vault Home]] · ← [[w5/00-index|W5]] · → [[w7/00-index|W7]]

## 📚 Danh sách

| # | Note | Nội dung |
|---|---|---|
| 01 | [[w6/01-microservice-vs-monolith\|Microservice vs Monolith]] | Bản chất, ưu điểm, tradeoffs, language agnostic |
| 02 | [[w6/02-api-gateway/00-index\|📂 API Gateway]] | Direct client-to-service, Gateway, Load Balancing, BFF |
| 03 | [[w6/03-service-discovery-pattern/00-index\|📂 Service Discovery]] | Service Registry, các pattern & các bước discovery |
| 04 | [[w6/04-api-gateway-vs-service-discovery\|API Gateway vs Service Discovery]] | Khác biệt vai trò & cách phối hợp |

## 🧭 Bản đồ

```mermaid
flowchart LR
    C["📱 Client"] --> GW["🚪 API Gateway"]
    GW -- "1. hỏi địa chỉ" --> SR{{"📒 Service Registry"}}
    GW -- "2. gọi" --> S1["Order Service"]
    GW -- "2. gọi" --> S2["Product Service"]
    S1 -. "đăng ký" .-> SR
    S2 -. "đăng ký" .-> SR
    style GW fill:#1F618D,stroke:#154360,color:#ffffff
    style SR fill:#935116,stroke:#7E5109,color:#ffffff
```

## 🔗 Liên kết
- Bối cảnh từ W2 → [[w2/06-backend-architecture-style#4. Các Thách thức lớn trong Microservices & Giải pháp khắc phục|Backend Styles §4]] · [[w2/03-microservice-architecture/00-index|Microservices]]
- Pattern: Gateway ≈ [[w5/02-structural-patterns/05-facade|Facade]] + [[w5/02-structural-patterns/07-proxy|Proxy]]
