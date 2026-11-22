---
tags: [moc, w6]
aliases: [API Gateway Index]
---
# 🚪 API Gateway — Mục lục

> [!abstract] Folder này có gì?
> Mô hình **API Gateway** trong microservices: từ gọi trực tiếp đến Gateway, load balancing và nhiều Gateway / **BFF**.

**Điều hướng:** ⬆ [[w6/00-index|🗂️ Week 6]]

## 📚 Danh sách

| # | Note | Nội dung |
|---|---|---|
| 01 | [[w6/02-api-gateway/01-api-gateway-model\|API Gateway model]] | Direct client-to-microservice → Gateway → Load Balancing → Multiple Gateways/BFF |

## 🧭 Bản đồ

```mermaid
flowchart LR
    A["1 · Direct<br/>client → service"] --> B["2 · API Gateway"] --> C["3 · Load Balancing"] --> D["4 · Multiple Gateways / BFF"]
    style A fill:#fdedec,stroke:#e74c3c,color:#1a1a1a
    style D fill:#1E8449,stroke:#145A32,color:#ffffff
```

## 🔗 Liên kết
- So sánh với Service Discovery → [[w6/04-api-gateway-vs-service-discovery|Gateway vs Discovery]]
