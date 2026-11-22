---
tags: [w7, communication, persistent]
aliases: [Persistent communication]
---
# 💾 Persistent Communication — (a) & (b)

> [!abstract] TL;DR
> **Persistent** = message được **lưu trong hệ thống** cho tới khi B bật lên đọc. B có thể đang tắt, A có thể đã tắt — vẫn không mất tin. (a) A gửi xong **đi luôn**; (b) A **đợi kho báo đã lưu** rồi mới đi.

**Điều hướng:** [[w7/00-index|🏠 W7]] · [[w7/02-types-of-communications/00-index|📂 Types of Communication]] · ← [[w7/02-types-of-communications/03-synchronization-points|Sync points]] · Next → [[w7/02-types-of-communications/05-transient-asynchronous-communications|Transient Async]]

![[Pasted image 20261102150205.png]]

### a) Persistent asynchronous communication (Giao tiếp bất đồng bộ bền vững)
- **Ý nghĩa:** Tiến trình A gửi thông điệp đi và tiếp tục công việc của mình ngay lập tức (không đứng chờ).
- **Diễn giải biểu đồ:**
    - Lúc A gửi tin, tiến trình B đang ở trạng thái `B is not running` (chưa hoạt động / tắt máy).
    - Thông điệp không bị mất mà được hệ thống lưu trữ lại.
    - Sau một khoảng thời gian, khi tiến trình B khởi động (`B starts and receives message`), nó sẽ lấy thông điệp đó ra để xử lý. Tiến trình A thậm chí có thể đã dừng chạy (`A stopped running`) từ lâu trước khi B đọc tin.
    - _Ví dụ thực tế:_ Gửi email hoặc tin nhắn qua hệ thống Message Queue (như Kafka, RabbitMQ).
____
### b) Persistent synchronous communication (Giao tiếp đồng bộ bền vững)
- **Ý nghĩa:** Tiến trình A gửi thông điệp và phải **đứng chờ (wait)** cho đến khi hệ thống xác nhận đã lưu trữ xong thông điệp đó.
- **Diễn giải biểu đồ:**
    - Tại thời điểm gửi, tiến trình A phát đi thông điệp và chờ tín hiệu `Accepted` (đã được hệ thống tiếp nhận và lưu trữ tại vị trí của B).
    - Ngay khi hệ thống báo đã lưu kho an toàn, tiến trình A mới được phép tiếp tục làm việc hoặc dừng chạy (`A stopped running`).
    - Tương tự như trường hợp trên, tiến trình B lúc đó vẫn chưa chạy (`B is not running`). Thông điệp vẫn được giữ nguyên trong hệ thống cho đến khi B khởi động lên để nhận và xử lý sau.

## 📊 Timeline trực quan

### (a) Persistent ASYNC — "thả thư vào hòm thư rồi đi"
```mermaid
sequenceDiagram
    participant A
    participant Q as 📬 Hệ thống lưu trữ
    participant B
    Note over B: 💤 B đang TẮT
    A->>Q: send(message)
    Note left of A: A đi làm việc khác NGAY
    Note over A: A có thể tắt luôn
    Note over B: … một lúc sau B bật lên
    Q->>B: deliver(message)
```

### (b) Persistent SYNC — "gửi thư bảo đảm, chờ biên nhận"
```mermaid
sequenceDiagram
    participant A
    participant Q as 📬 Lưu tại phía B
    participant B
    Note over B: 💤 B đang TẮT
    A->>Q: send(message)
    activate A
    Note left of A: A ĐỢI…
    Q-->>A: Accepted (đã lưu)
    deactivate A
    Note over B: … B bật lên sau
    Q->>B: deliver(message)
```

| | (a) Persistent Async | (b) Persistent Sync |
|---|---|---|
| A có đợi? | ❌ Không | ✅ Đợi tới khi **lưu xong** |
| B phải online? | ❌ Không | ❌ Không |
| Ví dụ | Email, Kafka `send()` không chờ ack | Kafka producer `acks=all` + `.get()` |

## 🔗 Liên kết kiến thức
- Hiện thực bằng MOM / Message Queue → [[w7/04-message-oriented-communication/01-mom-and-message-queuing|MOM & Queue]]
- Kafka đảm bảo "unread messages are not lost" → [[w7/07-kafka/01-why-kafka|Why Kafka]]
