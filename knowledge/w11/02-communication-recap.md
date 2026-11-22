---
tags: [w11, communication, rpc, recap]
aliases: [W11 Communication Recap, Ôn tập Communication]
---
# 📡 Communication Recap (ôn lại W7)

> [!abstract] TL;DR
> Slide p.2–13 của W11 **lặp lại** phần Communication của W7: vì sao học communication, mô hình OSI, 6 kiểu giao tiếp (a→f) theo hai trục **Persistent/Transient × Async/Sync**, và **RPC** (stub, truyền tham số, Async RPC). Note này chỉ tóm tắt và dẫn link sang note chi tiết ở W7, kèm **2 câu trắc nghiệm** trong slide.

**Điều hướng:** [[w11/00-index|🏠 W11 Index]] · ← [[w11/01-overview|Overview]] · Next → [[w11/03-docker/00-index|Docker]]

---

## 1. Vì sao học Communication? (p.2)

- Vì **kiến trúc là chuyện các process giao tiếp với nhau**.
- Giao tiếp giữa các process trong hệ thống lớn đều dựa trên **trao đổi message**.
- Kỹ thuật giao tiếp hiện đại xây trên một kiến trúc được thiết kế cẩn thận.
- Mỗi ứng dụng cần một kiểu ngữ nghĩa giao tiếp riêng: **RPC**, **MOM** (Message-Oriented Middleware) hoặc **Data streaming**.

> [!tip] Liên hệ với W11
> Khi đóng gói app vào Docker và chạy trên K8s, các service **vẫn giao tiếp qua mạng** bằng REST/RPC hoặc Kafka. Docker và K8s không thay đổi *cách* giao tiếp. Chúng chỉ thay đổi *các service tìm thấy nhau ở đâu* (tên service thay cho IP cố định).

## 2. Bảng ôn tập — link sang note chi tiết

| Slide | Chủ đề | Ý cốt lõi | Note chi tiết |
|---|---|---|---|
| p.3 | Layered Protocols (OSI) | 7 tầng, mỗi tầng một giao thức và giao diện riêng | [[w7/02-types-of-communications/01-osi-models\|OSI Models]] · [[w7/02-types-of-communications/02-osi-models-examples\|Ví dụ OSI]] |
| p.4 | Types of Communication | Các *điểm đồng bộ* trong client–server | [[w7/02-types-of-communications/03-synchronization-points\|Synchronization Points]] |
| p.5 | (a) Persistent async · (b) Persistent sync | Message được **lưu** tới khi bên nhận active | [[w7/02-types-of-communications/04-persistent-communications\|Persistent]] |
| p.6 | (c) Transient async · (d) Receipt-based transient sync | Bên nhận phải online | [[w7/02-types-of-communications/05-transient-asynchronous-communications\|Transient Async]] |
| p.7 | (e) Delivery-based · (f) Response-based transient sync | Đợi tới lúc *giao* / tới lúc *có kết quả* | [[w7/02-types-of-communications/06-transient-synchronous-communications\|Transient Sync]] |
| — | So sánh 6 kiểu | Bảng tổng hợp | [[w7/02-types-of-communications/07-comparison-6-types\|So sánh 6 kiểu]] |
| p.8–12 | RPC, RMI, stub, truyền tham số, Async RPC | Gọi hàm ở máy khác *giống như* gọi hàm local | [[w7/03-rpc\|RPC]] |

### 2.1 Ma trận nhớ nhanh

```mermaid
flowchart TB
    subgraph P["💾 PERSISTENT (có lưu)"]
        direction LR
        A["(a) Async<br/>Email, Kafka"]
        B["(b) Sync<br/>đợi kho xác nhận đã lưu"]
    end
    subgraph T["⚡ TRANSIENT (B phải online)"]
        direction LR
        C["(c) Async<br/>UDP"]
        D["(d) Receipt-based<br/>đợi B nhận"]
        E["(e) Delivery-based<br/>đợi B bắt đầu xử lý"]
        F["(f) Response-based<br/>đợi B trả kết quả = RPC"]
    end
    style P fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
    style T fill:#fdedec,stroke:#e74c3c,color:#1a1a1a
    style F fill:#922B21,stroke:#641E16,color:#ffffff
    style A fill:#1E8449,stroke:#145A32,color:#ffffff
```

> [!info] Từ (d) đến (f), bên gửi **đợi ngày càng lâu hơn**: (d) tới khi B *nhận được*, (e) tới khi B *bắt đầu xử lý*, (f) tới khi B *xử lý xong và trả kết quả*.

### 2.2 RPC trong 1 hình (p.10–11)

```mermaid
sequenceDiagram
    participant C as Client
    participant CS as Client Stub
    participant SS as Server Stub
    participant S as Server
    C->>CS: add(i, j) — trông như gọi local
    CS->>SS: message đã pack (marshal)
    SS->>S: unpack rồi gọi add(i, j) local
    S-->>SS: kết quả
    SS-->>CS: reply message
    CS-->>C: return
```

**Async RPC (p.12):** server trả *"accept request"* ngay, client làm việc khác mà không đợi kết quả.

## 3. ✍️ Hai câu trắc nghiệm trong slide (p.13)

> [!question] Câu 1 — Một RPC được khởi tạo bởi bên nào?
> a) server  b) client  c) cả server và client  d) không bên nào

> [!success]- Đáp án: **b) client**
> RPC mô phỏng một **lời gọi hàm**. Bên *gọi* hàm là client, bên *thực thi* hàm là server. Server chỉ ngồi chờ request rồi phản hồi, không tự khởi tạo lời gọi. Xem [[w7/03-rpc|RPC]].

> [!question] Câu 2 — RPC chạy giữa hai process. Hai process này phải…
> a) cùng một máy  b) trên các máy khác nhau nối mạng  c) **cả** cùng máy **và** khác máy nối mạng  d) không phương án nào

> [!success]- Đáp án: **c) cả hai đều được**
> "Remote" nghĩa là *một process khác*, không bắt buộc là *một máy khác*. Hai process trên cùng một máy vẫn có thể gọi nhau qua RPC (qua loopback/IPC). Hai container Docker trên cùng một host cũng là ví dụ: cùng máy vật lý, nhưng là hai process tách biệt, gọi nhau qua mạng ảo.

> [!warning] Bẫy hay gặp
> Nhiều người chọn **b** vì nghĩ "remote = máy khác". Điểm mấu chốt của RPC là **tách biệt không gian địa chỉ (process)**, còn vị trí vật lý không quan trọng.

## 🔗 Liên kết kiến thức
- Toàn bộ chương Communication → [[w7/00-index|W7 Index]] · [[w7/01-overview|W7 Overview]]
- Message-oriented (MOM, Pub/Sub) → [[w7/04-message-oriented-communication/00-index|MOM]]
- Áp dụng thực tế → [[w7/07-kafka/00-index|Kafka]]
- RPC stub ≈ pattern [[w5/02-structural-patterns/07-proxy|Proxy]]
