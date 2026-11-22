---
tags: [w9, caching, redis, performance]
aliases: [Caching, Cache, Cache-aside, Stack Overflow Cache]
---
# ⚡ Caching trong Web Development

> [!abstract] TL;DR
> - **Cache** = một **lớp lưu trữ tốc độ cao**, giữ **một phần** dữ liệu, **tồn tại tạm thời** (transient), trả lời **nhanh hơn query database**.
> - Cách dùng phổ biến nhất là **cache-aside**: hỏi cache trước; **hit** thì trả luôn, **miss** thì hỏi DB rồi ghi lại vào cache.
> - Ví dụ thực tế: **Stack Overflow** dùng Redis làm cache **3 tầng** (Local, Site, Global), CPU Redis gần như 0%, RAM dưới 0.5 GB.

**Điều hướng:** [[w9/05-caching-and-redis/00-index|📂 Caching & Redis]] · Next → [[w9/05-caching-and-redis/02-redis-data-model-and-operations|Redis Data Model]]

> 📄 Slide nguồn: In-class trang 27–29; Redis deck trang 31, 33–34.

---

## 1. Cache là gì? (In-class slide 27)

> ***High-speed Data Storage Layer***
> - *Store a **subset** of data*
> - ***Transient**, i.e., temporary existence*
> - ***Faster** than querying database*

| Ý | Giải thích |
|---|---|
| High-speed | Thường nằm trong **RAM** (nhanh hơn đĩa hàng trăm, hàng nghìn lần) |
| Subset of data | Chỉ giữ dữ liệu **hay dùng** (hot data), không phải toàn bộ |
| Transient | Có thể **mất** bất cứ lúc nào (hết hạn, bị đẩy ra, restart). **Nguồn sự thật vẫn là database** |
| Faster than DB | Tránh query, join, đọc đĩa |

> [!example] Ví dụ đời thường: tờ giấy note
> Số điện thoại của sếp bạn gọi 10 lần mỗi ngày. Thay vì mỗi lần mở danh bạ công ty (database) tra lại, bạn **ghi ra giấy note dán cạnh màn hình** (cache). Nếu sếp đổi số mà bạn quên sửa giấy note thì gọi nhầm: đó là bài toán **dữ liệu cũ (stale data)** của cache.

### 1.1 Vì sao lại nhanh hơn? *(độ trễ minh họa, ngoài slide)*

```chart
type: bar
labels: [Đọc RAM (Redis), Đọc SSD, Query DB qua mạng có join]
series:
  - title: "Độ trễ ước lượng (micro giây)"
    data: [1, 100, 5000]
width: 70%
beginAtZero: true
```

> Con số chỉ để **minh họa thứ bậc**: RAM ≪ SSD ≪ query DB qua mạng. Redis deck trang 31 nêu mục tiêu: **~100k request/giây trên một máy**, các thao tác GET/PUT/PUSH/POP là **O(1)**.

---

## 2. Cache-aside — mẫu dùng phổ biến nhất *(ngoài slide, dùng để hiểu "Redis Demo" trang 29)*

```mermaid
sequenceDiagram
    autonumber
    participant API as ⚙️ Room Service
    participant R as ⚡ Redis
    participant DB as 🐢 MongoDB
    API->>R: GET room:15
    alt Cache HIT
        R-->>API: {"id":15,...}
    else Cache MISS
        R-->>API: (nil)
        API->>DB: findById(15)
        DB-->>API: {"id":15,...}
        API->>R: SET room:15 {...} EX 60
    end
    Note over API,R: Khi UPDATE phòng 15 → ghi DB rồi DEL room:15<br/>để lần đọc sau lấy dữ liệu mới
```

> [!danger] Ba bẫy kinh điển của cache *(ngoài slide)*
> 1. **Stale data**: cập nhật DB mà quên xóa/cập nhật cache, nên người dùng thấy dữ liệu cũ. → Đặt **TTL** và **xóa key khi ghi**.
> 2. **Cache dữ liệu không nên cache**: số dư tài khoản, tồn kho lúc thanh toán. Những dữ liệu cần **chính xác tuyệt đối** thì đọc từ DB.
> 3. **Coi cache là database**: cache là **transient**. Redis restart mà không bật persistence thì mất sạch → [[w9/05-caching-and-redis/03-redis-architecture#3. Data Persistence (slide 22)|Persistence]].

---

## 3. Ví dụ thực tế: Stack Overflow (In-class slide 28, Redis deck slide 34)

Stack Overflow dùng Redis làm **giải pháp cache 3 tầng**:

```mermaid
flowchart TB
    subgraph GLOBAL["🌍 Global-Cache — chia sẻ cho MỌI site và MỌI server"]
        G1["Inbox · usage quotas"]
    end
    subgraph SITE["🏢 Site-Cache — mọi server của MỘT site"]
        S1["Danh sách câu hỏi hot · tỉ lệ accept của user"]
    end
    subgraph LOCAL["💻 Local-Cache — 1 cặp server/site"]
        L1["User session · lượt xem đang chờ cập nhật"]
    end
    LOCAL --> SITE --> GLOBAL
    style GLOBAL fill:#1F618D,stroke:#154360,color:#ffffff
    style SITE fill:#d6eaf8,stroke:#2980b9,color:#1a1a1a
    style LOCAL fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
```

| Số liệu (slide 34) | Giá trị |
|---|---|
| Số key trong cache | ~**120,000**, phần lớn **hết hạn trong vài phút** |
| Tải đỉnh | Vài trăm read/write mỗi giây |
| CPU máy Redis riêng | **~0%** |
| RAM máy Redis riêng | **< 0.5 GB** |

> [!tip] Bài học
> Phạm vi càng hẹp (local) thì càng nhanh nhưng ít được chia sẻ; phạm vi càng rộng (global) thì dùng chung nhiều nhưng xa hơn. Chọn tầng cache theo **ai cần dùng chung dữ liệu đó**.

### Ví dụ khác: The Guardian (Redis deck slide 33)

Ứng dụng crowd-sourcing để người dùng **review giấy tờ chi tiêu của nghị sĩ (MP)**:
- Ban đầu chọn ngẫu nhiên tài liệu bằng SQL `ORDER BY RAND()`, và câu lệnh này **chiếm 90% tải DB**.
- Chuyển sang Redis: lưu ID tài liệu trong một **Set** và dùng `SRANDMEMBER` để lấy ngẫu nhiên, **O(1)**.
- Redis còn được dùng cho quy trình đăng ký tài khoản reviewer.

> [!example] Bài học
> Có những bài toán **database quan hệ làm rất dở** (chọn ngẫu nhiên, đếm, xếp hạng) mà cấu trúc dữ liệu của Redis làm **rất tốt**. Redis không chỉ là "cache", nó còn là **data structure server**.

## 🔗 Liên kết kiến thức
- Các kiểu dữ liệu và lệnh của Redis → [[w9/05-caching-and-redis/02-redis-data-model-and-operations|Redis Data Model]]
- REST là mô hình *stateless + cache* → [[w9/04-rest-architecture|REST]]
- Pattern gần giống: [[w5/02-structural-patterns/07-proxy|Proxy]] (caching proxy)
