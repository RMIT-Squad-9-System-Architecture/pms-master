---
tags: [w8, circuit-breaker, resilience, cascading-failure]
aliases: [Why Circuit Breaker, Cascading Failure]
---
# 🤔 Why Circuit Breaker? — Vấn đề khi service chậm/chết

> [!abstract] TL;DR
> Một service có thể **chết** hoặc **chậm tới mức không dùng được**. Request gửi tới nó gần như chắc chắn thất bại, nhưng chỉ **sau khi chờ timeout** (vd > 2 giây). Trong lúc chờ, hệ thống **phí CPU, phí băng thông, phí thời gian người dùng**, và tệ nhất là thread bị giữ, gây **lỗi dây chuyền** (cascading failure) lên service gọi nó.

**Điều hướng:** [[w8/04-circuit-breaker/00-index|📂 Circuit Breaker]] · Next → [[w8/04-circuit-breaker/02-circuit-breaker-states|Cơ chế & 3 trạng thái]]

> 📄 Slide nguồn: In-class p.18–19 (Chris Richardson 2024; Martin Fowler 2014).

---

## 1. Kịch bản trên slide (slide 19)

```mermaid
sequenceDiagram
    autonumber
    participant C as 📱 Client
    participant GW as 🚪 API Gateway
    participant SD as 📒 Service Discovery
    participant S as 💀 Service (chậm/chết)
    C->>GW: Request
    GW->>SD: tìm địa chỉ
    GW->>S: Request
    Note over GW,S: ⏳ chờ… chờ… > 2 giây
    S--xGW: Timeout
    GW-->>C: "Sorry" (sau 2+ giây)
```

## 2. Ba sự lãng phí (slide 19)

| Lãng phí | Giải thích | Ví dụ cụ thể |
|---|---|---|
| 🔥 **CPU / tài nguyên** | Thread của Gateway bị **giữ** suốt thời gian chờ timeout | 200 thread, mỗi request giữ 2s → chỉ phục vụ được 100 req/s, sau đó **hết thread** |
| 📡 **Băng thông** | Gửi dữ liệu lớn tới một service đang chết | Upload file 50MB tới Media Service đã sập |
| 😤 **Thời gian người dùng** | *Nobody likes to wait for seeing a failure message* | Chờ 30 giây chỉ để thấy "Lỗi, thử lại sau" |

## 3. Lỗi dây chuyền (Cascading Failure)

Đây là điều nguy hiểm nhất (Fowler gọi là *cascading failures*):

```mermaid
flowchart LR
    U["👥 1000 users"] --> GW["🚪 Gateway<br/>thread pool 200"]
    GW --> O["🛒 Order<br/>thread pool 100"]
    O --> P["💀 Payment<br/>(treo)"]
    P -. "giữ thread Order" .-> O
    O -. "giữ thread Gateway" .-> GW
    GW -. "hết thread →<br/>cả Product, User cũng lỗi!" .-> X["💥 Toàn hệ thống"]
    style P fill:#922B21,stroke:#641E16,color:#ffffff
    style O fill:#fdebd0,stroke:#e67e22,color:#1a1a1a
    style GW fill:#fdebd0,stroke:#e67e22,color:#1a1a1a
    style X fill:#922B21,stroke:#641E16,color:#ffffff
```

1. Payment Service **treo**.
2. Mọi thread của Order Service gọi Payment đều **đứng chờ**, Order Service hết thread.
3. Gateway gọi Order cũng chờ, Gateway hết thread.
4. Request tới **Product, User** (vốn khỏe mạnh) cũng không được phục vụ vì Gateway đã hết thread.

> [!danger] Một service chết kéo sập cả hệ thống
> Điều này **phá vỡ** lời hứa "Design for Failure" của microservices ([[w8/01-overview#1. Hai lời hứa của Microservices (slide 2)|Overview §1]]).

## 4. Ý tưởng giải quyết (slide 18)

> ***There is NO point requesting a service when you know it is likely to fail!***

Nếu **đã biết** service đang chết (vì 5 request vừa rồi đều lỗi) thì request thứ 6 nên **trả lỗi ngay** (fail fast), đừng gửi đi rồi ngồi chờ.

```mermaid
flowchart LR
    C["Client"] --> CB{"⚡ Circuit Breaker<br/>service đang chết?"}
    CB -- "Không" --> S["Service"]
    CB -- "Có → fail fast<br/>trả fallback ngay (vài ms)" --> F["🛟 Fallback"]
    style CB fill:#935116,stroke:#6E2C00,color:#ffffff
    style F fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
```

> [!example] Ví dụ đời thường
> Bạn gọi tổng đài ngân hàng 3 lần đều "máy bận". Lần thứ 4 bạn **không gọi nữa**, đợi 10 phút rồi mới thử lại. Bạn vừa làm Circuit Breaker bằng tay.

```chart
type: bar
labels: [Thời gian user chờ khi service chết (ms), Thread bị giữ mỗi request (ms)]
series:
  - title: Không có Circuit Breaker
    data: [2000, 2000]
  - title: Có Circuit Breaker (OPEN)
    data: [5, 5]
width: 70%
beginAtZero: true
```
> Số minh họa (timeout 2s theo slide; fail fast ~ vài ms).

## 🔗 Liên kết kiến thức
- Cách Circuit Breaker hoạt động → [[w8/04-circuit-breaker/02-circuit-breaker-states|Cơ chế & 3 trạng thái]]
- Gọi đồng bộ (transient sync) là nguồn gốc vấn đề → [[w7/02-types-of-communications/06-transient-synchronous-communications|W7 – Transient Sync]]
