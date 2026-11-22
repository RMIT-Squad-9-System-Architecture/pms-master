---
tags: [w7, communication, synchronization]
aliases: [Synchronization points]
---
# ⏱️ 3 điểm đồng bộ trong Client–Server

> [!abstract] TL;DR
> Client có thể "dừng chờ" ở **3 thời điểm**: (1) khi **vừa gửi** xong, (2) khi message **tới nơi** server, (3) khi server **xử lý xong**. Chờ càng muộn = càng "đồng bộ" = càng chậm nhưng càng chắc chắn.

**Điều hướng:** [[w7/00-index|🏠 W7]] · [[w7/02-types-of-communications/00-index|📂 Types of Communication]] · ← [[w7/02-types-of-communications/02-osi-models-examples|Ví dụ OSI]] · Next → [[w7/02-types-of-communications/04-persistent-communications|Persistent]]

![[Pasted image 20261102150002.png]]


Hình ảnh này minh họa **các mốc thời điểm đồng bộ hóa (Synchronization points) trong kiến trúc client-server truyền thống**, thể hiện mức độ "chờ đợi" (blocking) của Client khi gửi yêu cầu (Request) đến Server thông qua một hệ thống trung gian có khả năng lưu trữ (Storage facility).

____
Cụ thể, biểu đồ phân tích 3 mốc thời điểm mà Client có thể chọn đồng bộ hóa (dừng tiến trình lại để chờ):

1. **Synchronize at request submission (Đồng bộ ngay khi gửi yêu cầu):**
    - Client gửi yêu cầu đi và dừng lại chờ ngay tại thời điểm nộp yêu cầu. Sau khi yêu cầu được đưa vào hệ thống truyền tải/lưu trữ ban đầu, Client có thể tiếp tục làm việc mà không cần quan tâm khi nào Server sẽ nhận được.
2. **Synchronize at request delivery (Đồng bộ khi yêu cầu được chuyển giao):**
    - Client gửi yêu cầu và phải chờ đợi cho đến khi thông điệp thực sự được truyền đến và lưu trữ tại cơ sở lưu trữ phía gần Server (Storage facility) hoặc được Server tiếp nhận.
3. **Synchronize after processing by server (Đồng bộ sau khi Server xử lý xong):**
    - Đây chính là mô hình đồng bộ khắt khe nhất (giống như Remote Procedure Call - RPC). Client gửi yêu cầu đi và **bị chặn (block) hoàn toàn cho đến khi Server xử lý xong** nghiệp vụ và gửi toàn bộ thông điệp phản hồi (Reply) quay trở lại thì Client mới được phép chạy tiếp.

## 📊 Trực quan hóa 3 điểm đồng bộ

```mermaid
sequenceDiagram
    participant C as Client
    participant M as 🗄️ Middleware / Storage
    participant S as Server
    C->>M: Request
    Note left of C: ① Sync at SUBMISSION<br/>chờ tới đây là xong
    M->>S: deliver
    Note right of S: ② Sync at DELIVERY<br/>chờ message tới server
    S->>S: xử lý…
    S-->>C: Reply
    Note left of C: ③ Sync AFTER PROCESSING<br/>chờ kết quả (giống RPC)
```

```chart
type: bar
labels: [① Submission, ② Delivery, ③ After processing]
series:
  - title: Thời gian client bị block (tương đối)
    data: [1, 2, 4]
  - title: Mức chắc chắn client biết (tương đối)
    data: [1, 2, 4]
width: 65%
beginAtZero: true
```
> Thang tương đối để so sánh thứ tự, không phải số đo thực.

| Điểm đồng bộ | Client biết được gì khi hết chờ? | Tương ứng kiểu |
|---|---|---|
| ① Submission | "Hệ thống đã **nhận** request của tôi" | Persistent sync (b) |
| ② Delivery | "Request đã **tới** server" | Receipt/Delivery-based (d)(e) |
| ③ After processing | "Server đã **làm xong** và đây là kết quả" | Response-based (f) = RPC |

## 🔗 Liên kết kiến thức
- So sánh cả 6 kiểu → [[w7/02-types-of-communications/07-comparison-6-types|So sánh 6 kiểu]]
