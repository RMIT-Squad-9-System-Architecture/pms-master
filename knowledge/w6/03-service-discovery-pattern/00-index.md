---
tags: [moc, w6]
aliases: [Service Discovery Index]
---
# 🔎 Service Discovery — Mục lục

> [!abstract] Folder này có gì?
> **Service Discovery**: vì sao cần (IP động), Service Registry, client-side vs server-side discovery và các bước hoạt động.

**Điều hướng:** ⬆ [[w6/00-index|🗂️ Week 6]]

## 📚 Danh sách

| # | Note | Nội dung |
|---|---|---|
| 01 | [[w6/03-service-discovery-pattern/02-service-discovery-patterns\|Service Discovery patterns]] | Vấn đề dynamic URL, Service Registry, các pattern |
| 02 | [[w6/03-service-discovery-pattern/03-discovery-methods-and-steps\|Methods & steps]] | Đăng ký → heartbeat → tra cứu → gọi |

## 🧭 Bản đồ

```mermaid
sequenceDiagram
    autonumber
    participant S as Service Provider
    participant R as Service Registry
    participant C as Client / Gateway
    S->>R: register(name, ip:port)
    S->>R: heartbeat
    C->>R: lookup(name)
    R-->>C: ip:port
    C->>S: request
```

## 🔗 Liên kết
- So sánh với API Gateway → [[w6/04-api-gateway-vs-service-discovery|Gateway vs Discovery]]
