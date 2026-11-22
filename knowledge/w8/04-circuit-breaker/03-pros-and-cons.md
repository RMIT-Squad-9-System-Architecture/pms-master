---
tags: [w8, circuit-breaker, resilience, tradeoff]
aliases: [Circuit Breaker Pros and Cons, Fallback Strategies]
---
# ⚖️ Circuit Breaker — Pros & Cons

> [!abstract] TL;DR
> **Ưu**: xử lý lỗi **ngay**, tiết kiệm thời gian và tài nguyên, **chặn lỗi dây chuyền**, làm **lộ ra** vấn đề sâu hơn trong môi trường.
> **Nhược/khó**: phải quyết định **phản ứng thế nào khi lỗi** (queue lại, dữ liệu thay thế, gọi replica) và chọn **timeout/threshold** đúng để tránh **false positive** hoặc **độ trễ quá lớn**.

**Điều hướng:** [[w8/04-circuit-breaker/00-index|📂 Circuit Breaker]] · ← [[w8/04-circuit-breaker/02-circuit-breaker-states|Cơ chế & 3 trạng thái]] · Next → [[w8/04-circuit-breaker/04-tutorial-resilience4j|Tutorial Resilience4J]]

> 📄 Slide nguồn: In-class p.23–24.

---

## 1. Ưu điểm (slide 23)

| ➕ Ưu điểm | Giải thích | Ví dụ |
|---|---|---|
| **Promptly Handle Failures** | Biết ngay service lỗi, trả phản hồi trong vài ms | User thấy "Thanh toán tạm gián đoạn" ngay thay vì chờ 30s |
| **Save Wastage of Time & Resources** | Không giữ thread, không gửi dữ liệu vô ích | Gateway giữ được thread cho các route khỏe |
| **Prevent Cascading Failures** | Lỗi bị **cô lập** tại một service | Payment chết, Product/User vẫn chạy |
| **Can Reveal Deeper Problem** | Trạng thái OPEN là **tín hiệu cảnh báo** cho đội vận hành | Dashboard thấy mạch Payment mở liên tục → phát hiện DB của Payment đầy ổ cứng |

## 2. Khi mạch OPEN thì phản ứng thế nào? (slide 24)

> *How to react to failure?*

```mermaid
flowchart TB
    OPEN["🔴 Circuit OPEN<br/>request tới service X"] --> Q["📥 Queue lại<br/>xử lý sau"]
    OPEN --> ALT["🗂️ Hiện dữ liệu thay thế<br/>(cache, mặc định)"]
    OPEN --> REP["🔁 Gọi replica service"]
    OPEN --> ERR["⚠️ Trả lỗi thân thiện"]
    style OPEN fill:#922B21,stroke:#641E16,color:#ffffff
    style Q fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
    style ALT fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
    style REP fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
    style ERR fill:#fdebd0,stroke:#e67e22,color:#1a1a1a
```

| Chiến lược fallback | Khi nào hợp | Ví dụ |
|---|---|---|
| **Queue the failed operation for later processing** | Thao tác **ghi**, không cần kết quả ngay | Đơn hàng đẩy vào Kafka, Payment sống lại thì xử lý tiếp |
| **Show alternative data** | Thao tác **đọc**, dữ liệu cũ vẫn chấp nhận được | Recommendation chết → hiện "Sản phẩm bán chạy" lấy từ cache Redis |
| **Call the replica service** | Có bản dự phòng | Gọi Payment ở region khác |
| Trả lỗi thân thiện *(tutorial)* | Không có cách nào khác | `"Bird Microservice is temporarily unavailable"` |

## 3. Nhược điểm: chọn timeout đúng (slide 24)

> *Choosing the right timeout value to avoid (1) creating **false positives**, (2) **excessive latency**.*

```mermaid
flowchart LR
    T1["⏱️ Timeout QUÁ NGẮN<br/>/ threshold quá thấp"] --> FP["❌ False positive<br/>service chỉ hơi chậm<br/>mà bị coi là chết → mạch mở oan"]
    T2["⏱️ Timeout QUÁ DÀI<br/>/ threshold quá cao"] --> EL["❌ Excessive latency<br/>user chờ lâu, thread bị giữ<br/>trước khi mạch kịp mở"]
    style FP fill:#fdedec,stroke:#e74c3c,color:#1a1a1a
    style EL fill:#fdedec,stroke:#e74c3c,color:#1a1a1a
```

| Tham số | Đặt quá nhỏ | Đặt quá lớn |
|---|---|---|
| Timeout gọi service | Request bình thường (p99 = 3s) bị coi là lỗi | Phải chờ lâu mới biết lỗi |
| Failure threshold | Vài lỗi lẻ tẻ đã ngắt mạch | Mạch mở quá muộn, lỗi dây chuyền đã xảy ra |
| Wait duration (OPEN) | Thử lại liên tục, dồn tải lên service đang hồi phục | Service đã khỏe mà vẫn bị chặn lâu |

> [!tip] Ngoài slide: chọn số thế nào?
> Đo **latency thực tế** (p95/p99) của service rồi đặt timeout cao hơn một chút. Ví dụ p99 = 800ms thì timeout ≈ 1–2s. Bắt đầu với các giá trị trong tutorial rồi tinh chỉnh theo log/metrics.

```chart
type: radar
labels: [Tốc độ phản hồi khi lỗi, Tiết kiệm tài nguyên, Cô lập lỗi, Dễ cấu hình đúng, Dễ triển khai]
series:
  - title: Circuit Breaker
    data: [5, 5, 5, 2, 4]
  - title: Chỉ dùng timeout
    data: [2, 2, 2, 4, 5]
width: 60%
beginAtZero: true
```
> Thang 1–5, đánh giá định tính (ngoài slide).

## 🔗 Liên kết kiến thức
- Queue lại thao tác lỗi → [[w7/04-message-oriented-communication/01-mom-and-message-queuing|W7 – Message Queuing]]
- Dữ liệu thay thế từ cache → [[w9/05-caching-and-redis/00-index|W9 – Caching & Redis]]
- Cài đặt thực tế → [[w8/04-circuit-breaker/04-tutorial-resilience4j|Tutorial Resilience4J]]
