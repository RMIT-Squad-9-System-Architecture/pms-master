---
tags: [w9, redis, architecture, replication, cap]
aliases: [Redis Architecture, Redis Persistence, RDB, AOF, Redis Replication, Redis CAP]
---
# 🏗️ Redis — Kiến trúc, Lưu bền vững, Nhân bản & CAP

> [!abstract] TL;DR
> - Redis là **database trong RAM**, chạy **một luồng duy nhất với event loop**, nên **không cần lock** và mọi lệnh tự nhiên là atomic. **Sharding là việc của ứng dụng** (theo slide).
> - **Persistence** có 2 cách: **RDB** (snapshot định kỳ bằng `fork()` + copy-on-write) và **AOF** (ghi log mỗi lần write, chọn lịch `fsync`).
> - Bên trong: hash table tự giãn; collection nhỏ (< 512 phần tử) dùng cấu trúc **gọn** (zipmap, intset, ziplist), lớn thì đổi sang cấu trúc nhanh.
> - **Replication** dạng **cây**: ghi lan **xuống** dưới, **bất đồng bộ**, master "gần như không biết" slave. Theo **CAP**, Redis thiên về C&A (đọc mọi node, ghi một master) và phải chọn C&P hay A&P khi có lỗi.

**Điều hướng:** [[w9/05-caching-and-redis/00-index|📂 Caching & Redis]] · ← [[w9/05-caching-and-redis/02-redis-data-model-and-operations|Redis Data Model]] · ⬆ [[w9/00-index|W9]]

> 📄 Slide nguồn: Redis deck (`mar07-redis.pdf`) trang 21–28, 31–32, 36.

> [!warning] Tài liệu này khá cũ (2010)
> Slide nói "*Redis Cluster is in development but not currently available*" và còn nhắc tới **Virtual Memory**. Ở Redis hiện đại *(ngoài slide)*: **Redis Cluster** đã có từ bản 3.0 (2015), **Virtual Memory đã bị bỏ**, thuật ngữ slave đổi thành **replica**, và có **Redis Sentinel** để tự bầu master mới. Khi thi, trả lời **theo slide**, nhưng nên biết bối cảnh hiện tại.

---

## 1. Kiến trúc hệ thống (slide 21)

```mermaid
flowchart LR
    C1["👤 Client 1"] --> Q
    C2["👤 Client 2"] --> Q
    C3["👤 Client 3"] --> Q
    Q["📥 Hàng đợi sự kiện"] --> EL(("🔁 Event loop<br/>1 thread"))
    EL --> MEM[("🧠 Dữ liệu trong RAM")]
    EL -. "fork() để lưu đĩa" .-> DISK[("💾 Đĩa")]
    style EL fill:#922B21,stroke:#641E16,color:#ffffff
    style MEM fill:#1F618D,stroke:#154360,color:#ffffff
    style DISK fill:#d6eaf8,stroke:#2980b9,color:#1a1a1a
```

| Ý trong slide | Giải thích |
|---|---|
| **Main memory database** | Toàn bộ dữ liệu nằm trong **RAM**, nên rất nhanh |
| **Single-threaded event loop (no locks!)** | Một luồng xử lý **lần lượt từng lệnh**. Không có 2 lệnh chạy song song nên **không cần lock**, không có race condition |
| **Virtual Memory**: evicts "values" rather than "pages" | Khi thiếu RAM, Redis tự đẩy **giá trị** ít dùng ra đĩa (thông minh hơn OS vốn đẩy cả **trang bộ nhớ**). *Tính năng này đã bị bỏ ở bản mới* |
| **Sharding: application's job!** | Redis (thời đó) **không tự chia dữ liệu** ra nhiều máy; ứng dụng phải tự quyết key nào nằm ở máy nào |

> [!question] Một luồng mà sao nhanh?
> Vì mỗi lệnh chỉ thao tác trên RAM và phần lớn là **O(1)**, nên một lệnh mất vài **micro giây**. Thời gian chủ yếu tốn ở **mạng**, không phải CPU. Một luồng còn **tránh được chi phí lock và chuyển ngữ cảnh**. Ví dụ đời thường: một thu ngân cực nhanh xử lý lần lượt, đôi khi nhanh hơn ba thu ngân phải tranh nhau một máy tính tiền.

> [!danger] Bẫy: một lệnh chậm làm nghẽn tất cả
> Vì chỉ có một luồng, một lệnh **O(N)** trên tập lớn (vd `KEYS *`, `SMEMBERS` một set triệu phần tử) sẽ **chặn mọi client khác** trong lúc chạy. Đây là lý do bảng độ phức tạp ở [[w9/05-caching-and-redis/02-redis-data-model-and-operations#4. Các lệnh nguyên tử và độ phức tạp (slide 15–17)|note trước]] rất quan trọng.

---

## 2. Cấu trúc dữ liệu bên trong (slide 23–24)

Redis chọn cấu trúc **gọn bộ nhớ** khi collection **nhỏ**, và chuyển sang cấu trúc **nhanh** khi collection **lớn**:

| Kiểu | Nhỏ (< 512) | Lớn |
|---|---|---|
| **Key-value toàn cục** | Hash table: tự giãn theo **lũy thừa của 2**, đụng độ xử lý bằng **chaining** | (như bên trái) |
| **Hash** | **zipmap**: tra O(N), thêm/xóa O(mem_size) | **Hash table** |
| **Set** | **intset** (nếu toàn số nguyên): tra O(N) | **Hash table** |
| **Sorted Set** | — | **Skip list có index** (score + key → value) **+ hash table** (key → score); thêm/xóa O(log N) |
| **List** | **ziplist**: thêm/xóa O(mem_size) | **Danh sách liên kết đôi**: push/pop hai đầu O(1) |

> [!tip] Vì sao lại có 2 cấu trúc?
> Với 10 phần tử, quét tuần tự O(N) **vẫn rất nhanh** và tiết kiệm RAM hơn nhiều so với hash table (vốn tốn con trỏ, ô trống). Khi đã lớn thì O(N) trở nên chậm, nên Redis đổi sang cấu trúc O(1)/O(log N). Đây là đánh đổi **bộ nhớ ↔ tốc độ**.

> [!example] Vì sao Sorted Set cần cả skip list lẫn hash table?
> - Hỏi "**điểm của alice** là bao nhiêu?" → hash table trả lời O(1).
> - Hỏi "**top 10** người điểm cao nhất?" → skip list (đã sắp xếp) trả lời O(log N + 10).
> Hai cấu trúc phục vụ hai kiểu câu hỏi.

---

## 3. Data Persistence (slide 22)

RAM mất điện là mất dữ liệu, nên Redis có 2 cách ghi xuống đĩa:

```mermaid
flowchart TB
    subgraph RDB["📸 Periodic Dump — RDB (Background Save)"]
        direction TB
        R1["Sau X giây và Y thay đổi<br/>hoặc lệnh BGSAVE"] --> R2["fork() tiến trình con<br/>Copy-on-Write"] --> R3["Con ghi TOÀN BỘ DB ra file"]
    end
    subgraph AOF["📜 Append Only File — AOF"]
        direction TB
        A1["Mỗi lệnh WRITE"] --> A2["Ghi thêm vào cuối file log"] --> A3["fsync: always / every second / never"]
        A3 --> A4["File phình to → nén bằng BGREWRITEAOF"]
    end
    style RDB fill:#d6eaf8,stroke:#2980b9,color:#1a1a1a
    style AOF fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
```

| Tiêu chí | RDB (snapshot) | AOF (log) |
|---|---|---|
| Ghi khi nào | Định kỳ (X giây + Y thay đổi) hoặc `BGSAVE` | **Mỗi lần write** |
| Cách làm | `fork()` + **copy-on-write**, tiến trình con ghi cả DB | Nối lệnh vào cuối file |
| Mất dữ liệu khi sập | Mất mọi thay đổi **từ lần snapshot gần nhất** (có thể vài phút) | Tùy `fsync`: **always** ≈ không mất · **every second** ≈ mất tối đa 1 giây · **never** để OS quyết |
| Kích thước file | Gọn | Lớn dần, phải **nén lại** bằng `BGREWRITEAOF` |
| Khởi động lại | Nhanh (nạp một file) | Chậm hơn (chạy lại các lệnh) |

> [!question] Copy-on-Write là gì?
> Sau `fork()`, tiến trình con **dùng chung** trang bộ nhớ với tiến trình cha, nên không phải copy cả GB dữ liệu. Chỉ khi tiến trình cha **sửa** một trang thì trang đó mới được copy ra. Nhờ vậy tiến trình con thấy một **ảnh chụp cố định** của DB để ghi ra đĩa, trong khi tiến trình cha vẫn phục vụ client bình thường.

> [!example] Giống chụp ảnh và quay phim *(ví dụ minh họa)*
> - **RDB** = chụp ảnh căn phòng mỗi 5 phút: nhẹ, nhưng mất những gì xảy ra giữa hai lần chụp.
> - **AOF** = quay phim liên tục mọi hành động: đầy đủ, nhưng file lớn và xem lại lâu.

```chart
type: radar
labels: [Ít mất dữ liệu, Khởi động nhanh, File gọn, Ít ảnh hưởng hiệu năng]
series:
  - title: RDB
    data: [2, 5, 5, 4]
  - title: "AOF (fsync every second)"
    data: [4, 3, 2, 3]
width: 55%
beginAtZero: true
```

> Thang 1–5, minh họa định tính *(ngoài slide)*. Thực tế thường **bật cả hai**.

---

## 4. Replication (slide 25, 32)

### 4.1 Topology dạng cây (slide 25)

```mermaid
flowchart TB
    M["👑 Master<br/>ghi dữ liệu TOÀN CỤC ở đây"] --> S1["Slave 1"]
    M --> S2["Slave 2"]
    S1 --> S11["Slave 1.1<br/>(cũng là master của nhánh dưới)"]
    S1 --> S12["Slave 1.2"]
    S2 --> S21["Slave 2.1<br/>ghi dữ liệu CỤC BỘ ở đây"]
    style M fill:#922B21,stroke:#641E16,color:#ffffff
    style S1 fill:#fdebd0,stroke:#e67e22,color:#1a1a1a
    style S2 fill:#fdebd0,stroke:#e67e22,color:#1a1a1a
    style S11 fill:#f4ecf7,stroke:#8e44ad,color:#1a1a1a
    style S12 fill:#f4ecf7,stroke:#8e44ad,color:#1a1a1a
    style S21 fill:#f4ecf7,stroke:#8e44ad,color:#1a1a1a
```

**Vai trò của slave:**
- Gánh việc **lưu đĩa** thay master (offload save-to-disk).
- Gánh việc **đọc** (load balancing, nhưng **client phải tự chia**).
- **Dư thừa dữ liệu** (redundancy).

**Đặc điểm (slide 25):**

| Ý | Hệ quả |
|---|---|
| Master **gần như không biết** về slave | Không có **quorum**: chỉ cần master nhận ghi là xong |
| **Chọn master là việc của client** | Redis (thời đó) **không tự bầu** master mới |
| **Mọi node đều nhận ghi**; mỗi node là master của các slave dưới nó | Ghi vào slave thì chỉ là ghi **cục bộ** cho nhánh đó |
| Ghi lan **chỉ xuống dưới**, **bất đồng bộ** | Slave có thể **chậm hơn** master một chút |

> [!danger] Bẫy: ghi vào slave
> Ghi vào một slave thì dữ liệu chỉ lan xuống **nhánh con của nó**, **không lan ngược lên** master. Muốn dữ liệu thống nhất toàn hệ thống thì **phải ghi vào master gốc**.

### 4.2 Quy trình đồng bộ một slave mới (slide 32)

```mermaid
sequenceDiagram
    autonumber
    participant S as 🧩 Slave
    participant M as 👑 Master
    S->>M: Kết nối, gửi SYNC
    Note over M: Bắt đầu background save DB ra đĩa
    Note over M: Đồng thời GHI LẠI mọi write mới
    M->>S: Gửi file snapshot
    Note over S: Lưu snapshot xuống đĩa
    Note over S: Nạp snapshot vào RAM
    M->>S: Gửi các write đã ghi lại trong lúc chờ
    Note over S: Áp dụng các write đó
    Note over S: Go live, bắt đầu nhận request
```

> [!tip] Vì sao phải "ghi lại các write mới"?
> Trong lúc master đang chụp và gửi snapshot (có thể mất vài giây đến vài phút), client vẫn tiếp tục ghi. Nếu chỉ gửi snapshot thì slave sẽ **thiếu** các thay đổi trong khoảng đó. Gửi thêm phần "đuôi" này giúp slave bắt kịp chính xác.

---

## 5. Redis và định lý CAP (slide 26, 36)

> *(ngoài slide)* **CAP**: khi mạng bị chia cắt (**P**artition), hệ phân tán chỉ có thể chọn **một** trong hai: **C**onsistency (mọi node thấy cùng dữ liệu) hoặc **A**vailability (node nào cũng trả lời).

| Lựa chọn | Cấu hình (slide 26) | Hệ quả |
|---|---|---|
| **C & A** | Ghi: **một master**. Đọc: **bất kỳ node nào** | **Eventually consistent**, **không đảm bảo đọc được chính thứ mình vừa ghi** (no read-your-own-writes) |
| **C & P** | Khi có lỗi: **chặn ghi** | **Giảm availability** |
| **A & P** | Khi có lỗi: **bầu master mới** | **Dữ liệu không nhất quán**, khó hòa giải |

Slide 36 giải thích thêm:

| Thuộc tính | Redis đạt được thế nào |
|---|---|
| **Consistency** | **Một node** cho nhất quán cao nhất. Ghi lan xuống cây, nên **ghi nhất quán phải ghi thẳng vào master**; đọc nhất quán phụ thuộc **tốc độ đồng bộ** |
| **Availability** | **Thêm node** tăng availability cho đọc và ghi, nhưng làm **khó giữ nhất quán** vì ghi chỉ lan "xuống dốc" |
| **Partition tolerance** | **Điểm yếu lớn**: logic phát hiện lỗi, nâng slave thành master, cấu hình lại cây đều **do lập trình viên ứng dụng tự lo** |

> [!example] "No read-your-own-writes" trông như thế nào?
> 1. User đổi tên → ghi vào **master**.
> 2. Ngay sau đó trang profile đọc từ **slave**, mà slave chưa nhận bản cập nhật.
> 3. User thấy **tên cũ** và tưởng lưu không thành công.
> Cách xử lý *(ngoài slide)*: đọc từ master ngay sau khi ghi, hoặc chấp nhận độ trễ ngắn với dữ liệu không quan trọng.

---

## 6. Benchmarks (slide 27–28)

Slide có biểu đồ so sánh tốc độ theo **thư viện client** và **phần cứng**. Ý chính: hiệu năng phụ thuộc nhiều vào **client và mạng**, phù hợp với nhận xét "một luồng vẫn nhanh vì nút thắt nằm ở mạng" ở mục 1.

## 🔗 Liên kết kiến thức
- Eventually consistent và replication cũng gặp ở Kafka → [[w7/07-kafka/04-kafka-scaling|W7 – Kafka Scaling]]
- Sharding giống chia partition → [[w7/07-kafka/03-events-topics-partitions|W7 – Partitions]]
- Chạy Redis bằng Docker Compose → [[w11/00-index|W11 – Docker]]
- Database per service, nhân bản dữ liệu → [[w8/00-index|W8 – Microservice Data Patterns]]
