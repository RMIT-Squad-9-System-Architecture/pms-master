---
tags: [w9, redis, nosql, key-value]
aliases: [Redis Data Model, Redis Commands, Redis Transactions, MULTI EXEC WATCH]
---
# 🗃️ Redis — Mô hình dữ liệu, Lệnh & Transaction

> [!abstract] TL;DR
> - **Redis** = *REmote DIctionary Server*: một **key-value store** trong RAM. **Key** là chuỗi ASCII; **value** có thể là **String** hoặc một container chứa string: **Hash, List, Set, Sorted Set**.
> - Mỗi lệnh là **nguyên tử (atomic)**, phần lớn **O(1)**, các lệnh có thứ tự là **O(log N)**.
> - **Transaction** (`MULTI` … `EXEC`): các lệnh được **xếp hàng và chạy tuần tự**, **tất cả hoặc không gì cả**; `WATCH` để phát hiện xung đột.
> - Không có schema: đặt tên key theo **namespace** tự do, vd `user:1000:pwd`.

**Điều hướng:** [[w9/05-caching-and-redis/00-index|📂 Caching & Redis]] · ← [[w9/05-caching-and-redis/01-caching|Caching]] · Next → [[w9/05-caching-and-redis/03-redis-architecture|Redis Architecture]]

> 📄 Slide nguồn: Redis deck (`mar07-redis.pdf`) trang 3–20, 35.

---

## 1. Lịch sử ngắn (slide 3)

| Thời điểm | Sự kiện |
|---|---|
| Đầu 2009 | **Salvatore Sanfilippo** (Ý) bắt đầu Redis khi làm hệ thống **web analytics real-time** và thấy **MySQL không đủ nhanh** |
| 06/2009 | Redis chạy production cho website LLOOGG |
| 03/2010 | **VMware** thuê Sanfilippo làm Redis toàn thời gian (vẫn giấy phép BSD), sau đó thuê thêm Pieter Noordhuis |

> Bài học: Redis sinh ra từ đúng bài toán **"database quan hệ quá chậm cho dữ liệu real-time"**.

---

## 2. Mô hình dữ liệu logic (slide 7–12)

```mermaid
flowchart LR
    K["🔑 Key<br/>printable ASCII<br/>vd user:1000"] --> V{"Value"}
    V --> S["📝 String<br/>(primitive)"]
    V --> H["🗂️ Hash<br/>field → value"]
    V --> L["📜 List<br/>danh sách có thứ tự"]
    V --> ST["🎲 Set<br/>tập không trùng"]
    V --> Z["🏆 Sorted Set<br/>tập có điểm số"]
    style K fill:#922B21,stroke:#641E16,color:#ffffff
    style S fill:#d6eaf8,stroke:#2980b9,color:#1a1a1a
    style H fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
    style L fill:#fdebd0,stroke:#e67e22,color:#1a1a1a
    style ST fill:#f4ecf7,stroke:#8e44ad,color:#1a1a1a
    style Z fill:#fdedec,stroke:#e74c3c,color:#1a1a1a
```

| Kiểu | Hình dung | Dùng khi *(ví dụ ngoài slide)* |
|---|---|---|
| **String** | Một ô chứa giá trị | Cache JSON của một object, bộ đếm (`INCR`) |
| **Hash** | Một object có nhiều field | Giỏ hàng, profile user |
| **List** | Hàng đợi / ngăn xếp | Feed mới nhất, hàng đợi job đơn giản |
| **Set** | Túi các phần tử **không trùng** | Danh sách tag, user đang online, chọn ngẫu nhiên |
| **Sorted Set** | Set + **điểm số** để xếp hạng | Bảng xếp hạng game, top câu hỏi hot |

> [!warning] Container chỉ chứa **string**
> Slide ghi rõ *Containers (of strings)*: phần tử trong Hash/List/Set **là string**, **không lồng** container vào container (không có "list chứa hash"). Muốn lưu object lồng nhau thì serialize ra JSON và cất vào String.

---

## 3. Ví dụ giỏ hàng: Relational vs Redis (slide 13–14)

### 3.1 Mô hình quan hệ

```mermaid
flowchart LR
    subgraph REL["🐬 Relational"]
        direction TB
        C["carts<br/>CartID | User<br/>1 | james<br/>2 | chris<br/>3 | james"]
        CL["cart_lines<br/>Cart | Product | Qty<br/>1 | 28 | 1<br/>1 | 372 | 2<br/>2 | 15 | 1<br/>2 | 160 | 5<br/>2 | 201 | 7"]
        C --- CL
    end
    style REL fill:#d6eaf8,stroke:#2980b9,color:#1a1a1a
```

```sql
UPDATE cart_lines SET Qty = Qty + 2
WHERE Cart = 1 AND Product = 28;
```

### 3.2 Mô hình Redis

```
set  carts_james ( 1 3 )          ← Set: các giỏ của james
set  carts_chris ( 2 )

hash cart_1 {                     ← Hash: một giỏ hàng
  user        : "james"
  product_28  : 1
  product_372 : 2
}
hash cart_2 {
  user        : "chris"
  product_15  : 1
  product_160 : 5
  product_201 : 7
}
```

```
HINCRBY cart_1 product_28 2       ← tương đương câu UPDATE ở trên
```

| Tiêu chí | Relational | Redis |
|---|---|---|
| Cấu trúc | 2 bảng + khóa ngoại | Set (giỏ của user) + Hash (nội dung giỏ) |
| Cập nhật số lượng | `UPDATE … WHERE` (tìm theo index, ghi đĩa) | `HINCRBY` **O(1)**, trong RAM, atomic |
| Truy vấn linh hoạt | ✅ JOIN, GROUP BY tùy ý | ❌ Phải **thiết kế key theo cách đọc** |

> [!tip] Tư duy thiết kế Redis
> Với SQL, bạn thiết kế **theo dữ liệu** rồi viết query gì cũng được. Với Redis, bạn thiết kế **theo câu hỏi sẽ hỏi**: "lấy các giỏ của james" → cần Set `carts_james`; "lấy nội dung giỏ 1" → cần Hash `cart_1`.

---

## 4. Các lệnh nguyên tử và độ phức tạp (slide 15–17)

### 4.1 String và Hash (key-value store)

| Lệnh | Ý nghĩa | Độ phức tạp |
|---|---|---|
| `GET key` / `SET key value` | Đọc / ghi | O(1) |
| `EXISTS key` / `DEL key` | Kiểm tra / xóa | O(1) |
| `SETNX key value` | **Set if not exists**: chỉ ghi khi key chưa có | O(1) |
| `GETSET key value` | Lấy giá trị cũ, ghi giá trị mới | O(1) |
| `HGET` / `HSET` / `HEXISTS` / `HDEL key field` | Thao tác một field của hash | O(1) |
| `HMGET key f1 f2 …` | Lấy nhiều field | O(N) |
| `HKEYS key` / `HVALS key` | Mọi field / mọi value của hash | O(N) |

### 4.2 Set và Sorted Set

| Lệnh | Ý nghĩa | Độ phức tạp |
|---|---|---|
| `SADD`, `SREM`, `SCARD` | Thêm, xóa, đếm | O(1) |
| `SPOP key` | Lấy ra **ngẫu nhiên** một phần tử | O(1) |
| `SDIFF`, `SUNION` | Hiệu, hợp nhiều set | O(N) |
| `SINTER` | Giao nhiều set | O(C·M) |
| `ZCARD key` | Đếm | O(1) |
| `ZADD key score member`, `ZREM`, `ZRANK` | Thêm, xóa, xếp hạng | O(log N) |
| `ZRANGE key start stop`, `ZRANGEBYSCORE key min max` | Lấy theo khoảng | O(log N + M) |

> [!example] Bảng xếp hạng game với Sorted Set *(ngoài slide)*
> ```
> ZADD leaderboard 1500 "alice"
> ZADD leaderboard 2300 "bob"
> ZADD leaderboard 1800 "carol"
> ZREVRANGE leaderboard 0 2 WITHSCORES   → bob 2300, carol 1800, alice 1500
> ```
> Trong SQL phải `ORDER BY score DESC LIMIT 3` trên cả bảng; Redis giữ sẵn thứ tự nên rất nhanh.

> [!question] "Atomic" ở đây nghĩa là gì?
> Mỗi lệnh chạy **trọn vẹn, không bị chen ngang**. Hai client cùng `HINCRBY cart_1 product_28 1` thì kết quả chắc chắn tăng 2, không bao giờ bị "mất một lần cộng" như khi đọc-sửa-ghi thủ công. Lý do: Redis chạy **single-thread** → [[w9/05-caching-and-redis/03-redis-architecture|Architecture]].

---

## 5. Transactions (slide 18)

- Mọi lệnh trong transaction được **tuần tự hóa và chạy liên tiếp** (không client nào chen vào giữa).
- **Tất cả hoặc không gì cả** được xử lý.
- Key phải được **chỉ rõ** (overtly specified).
- Lệnh: `WATCH`, `MULTI`, `DISCARD`, `EXEC`, `UNWATCH`.

```mermaid
sequenceDiagram
    participant C as 👤 Client
    participant R as ⚡ Redis
    C->>R: WATCH cart_1
    C->>R: HGET cart_1 product_28
    R-->>C: 1
    C->>R: MULTI
    R-->>C: OK
    C->>R: HINCRBY cart_1 product_28 2
    R-->>C: QUEUED
    C->>R: HSET cart_1 updated_at 1730600000
    R-->>C: QUEUED
    C->>R: EXEC
    alt Không ai sửa cart_1 kể từ WATCH
        R-->>C: [3, 1] ✅ chạy cả 2 lệnh
    else Client khác đã sửa cart_1
        R-->>C: (nil) ❌ hủy cả transaction, tự thử lại
    end
```

| Lệnh | Vai trò |
|---|---|
| `MULTI` | Bắt đầu transaction; các lệnh sau đó được **xếp hàng (QUEUED)** |
| `EXEC` | Chạy **toàn bộ** hàng đợi |
| `DISCARD` | Bỏ hàng đợi, không chạy gì |
| `WATCH key` | **Theo dõi** key: nếu key bị sửa trước `EXEC` thì transaction **bị hủy** (optimistic locking) |
| `UNWATCH` | Bỏ theo dõi |

> [!danger] Redis transaction KHÁC transaction SQL *(ngoài slide, rất hay bị hỏi)*
> - **Không có rollback**: nếu một lệnh trong hàng đợi **lỗi lúc chạy** (vd `HINCRBY` lên một String), các lệnh khác **vẫn chạy**. "All or nothing" ở đây nghĩa là **cả hàng đợi được thực thi hoặc không lệnh nào được thực thi** (khi `DISCARD` hoặc `WATCH` phát hiện xung đột).
> - Không đọc được kết quả giữa chừng: lệnh trong `MULTI` chỉ trả về `QUEUED`. Muốn "đọc rồi quyết định" thì đọc **trước** `MULTI` và dùng `WATCH`.

---

## 6. API ngôn ngữ (slide 19–20)

Redis có client cho rất nhiều ngôn ngữ: C, C#, C++, Java, Python, Ruby, PHP, Go, Erlang, Haskell, Scala, Lua, Perl… Với Spring Boot *(ngoài slide)* thường dùng **Spring Data Redis** (`RedisTemplate`, `@Cacheable`).

## 7. Schema: namespace tự do (slide 35)

Redis **không có schema**, chỉ có quy ước đặt tên key **không chính thức, tự do**:

| Key | Ý nghĩa |
|---|---|
| `user:1000:pwd` | Mật khẩu của user 1000 |
| `user.next.id` | ID tiếp theo sẽ cấp cho user mới |

> [!tip] Quy ước nên dùng *(ngoài slide)*
> `<service>:<entity>:<id>[:<field>]`, vd `room-service:room:15`. Có prefix theo service thì nhiều microservice dùng chung một Redis cũng không đè key của nhau.

## 🔗 Liên kết kiến thức
- Vì sao lệnh atomic mà không cần lock → [[w9/05-caching-and-redis/03-redis-architecture|Redis Architecture]]
- Dùng Redis làm cache → [[w9/05-caching-and-redis/01-caching|Caching]]
- So sánh với "compensating transaction" trong microservices → [[w8/00-index|W8 – SAGA]]
