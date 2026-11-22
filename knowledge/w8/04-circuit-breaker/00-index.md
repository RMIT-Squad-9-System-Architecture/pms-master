---
tags: [moc, w8, circuit-breaker, resilience]
aliases: [Circuit Breaker Index]
---
# 📂 Circuit Breaker — Mục lục

> [!abstract] Folder này có gì?
> ***There is NO point requesting a service when you know it is likely to fail!*** Circuit Breaker là một object đứng giữa caller và service. Nó **đếm lỗi**; vượt ngưỡng thì **ngắt mạch** (OPEN) và trả lỗi/fallback **ngay lập tức** thay vì chờ timeout. Sau một lúc nó **thử lại** (HALF-OPEN): ổn thì đóng mạch (CLOSED), vẫn lỗi thì mở tiếp. Tutorial cài nó vào **Spring Cloud Gateway** bằng **Resilience4J**.

**Điều hướng:** ⬆ [[w8/00-index|🗂️ Week 8]] · ← [[w8/03-saga/00-index|📂 SAGA]]

## 📚 Danh sách

| # | Note | Nội dung | Nguồn |
|---|---|---|---|
| 01 | [[w8/04-circuit-breaker/01-why-circuit-breaker\|🤔 Why Circuit Breaker]] | Service chậm/chết → lãng phí CPU, băng thông, người dùng chờ; lỗi dây chuyền | p.18–19 |
| 02 | [[w8/04-circuit-breaker/02-circuit-breaker-states\|🔌 Cơ chế & 3 trạng thái]] | Trip theo threshold, CLOSED → OPEN → HALF-OPEN, giám sát service lỗi | p.20–22 + HTML |
| 03 | [[w8/04-circuit-breaker/03-pros-and-cons\|⚖️ Pros & Cons]] | Ưu, nhược, cách phản ứng khi lỗi (queue, dữ liệu thay thế, replica), chọn timeout | p.23–24 |
| 04 | [[w8/04-circuit-breaker/04-tutorial-resilience4j\|🧑‍💻 Tutorial Resilience4J]] | 6 bước: dependency, `application.yml`, route filter, fallback controller, test | Tutorial W8 |

## 🧭 Bản đồ

```mermaid
stateDiagram-v2
    [*] --> CLOSED
    CLOSED --> OPEN: lỗi ≥ threshold (trip!)
    OPEN --> HALF_OPEN: hết wait duration
    HALF_OPEN --> CLOSED: các request thử OK
    HALF_OPEN --> OPEN: request thử lỗi
```

> [!tip] Mẹo nhớ: cầu dao điện 🔌
> **CLOSED** = mạch đóng, điện chạy bình thường. **OPEN** = cầu dao nhảy, không cho điện qua. **HALF-OPEN** = thợ điện bật thử, ổn thì dùng tiếp, chập thì nhảy lại.
> ⚠️ Ngược với trực giác "open = mở cửa cho đi qua": ở đây **OPEN = chặn**.

## 🔗 Liên kết
- Đặt Circuit Breaker ở **API Gateway** → [[w6/02-api-gateway/00-index|W6 – API Gateway]]
- Gateway tìm service qua **Eureka** (`lb://BIRD-SERVICE`) → [[w6/03-service-discovery-pattern/00-index|W6 – Service Discovery]]
- Pattern GoF: [[w5/02-structural-patterns/07-proxy|Proxy]] (đứng giữa, kiểm soát truy cập) + [[w5/03-behavioral-patterns/07-state|State]] (3 trạng thái)
- Đặt breaker ở đâu (Gateway N–S vs trong service E–W) → [[w7/09-north-south-vs-east-west|W7 – North–South vs East–West]]
- K8s tự restart container khi chết → [[w11/04-kubernetes|W11 – Kubernetes]]
- Mô phỏng tương tác: `learning-materials/w8/In-class/circuitbreaker_illustration.html` (mở bằng trình duyệt)
