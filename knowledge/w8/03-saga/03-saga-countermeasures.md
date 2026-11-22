---
tags: [w8, saga, async, websocket, polling]
aliases: [SAGA Countermeasures, Semantic Lock]
---
# 🛠️ SAGA Countermeasures — Client đồng bộ, SAGA bất đồng bộ

> [!abstract] TL;DR
> Client (React) gửi request **đồng bộ** `POST /order` và muốn có kết quả. Nhưng SAGA chạy **bất đồng bộ** qua nhiều service nên không trả kết quả ngay được. Slide đưa 4 chiến lược, mỗi cái có tradeoff:
> - **(a)** Service nhận cuối gửi **event phản hồi** về caller (`OrderCompleted` / `OrderRejected`).
> - **(b)** Trả **ID** ngay, client **polling** định kỳ để hỏi trạng thái.
> - **(c)** Trả **ID** ngay, server **đẩy socket event** khi xong.
> - **(d)** **Semantic lock**: đánh dấu bản ghi đang trong SAGA (`status: BOOKING`) để giải quyết vấn đề Isolation.

**Điều hướng:** [[w8/03-saga/00-index|📂 SAGA]] · ← [[w8/03-saga/02-saga-concerns|SAGA Concerns]] · Next → [[w8/04-circuit-breaker/00-index|📂 Circuit Breaker]]

> 📄 Slide nguồn: In-class p.13–17.

---

## 0. Vấn đề (slide 13)

> *When a client sends a synchronous request (e.g., `POST /order` from React), SAGA execution is asynchronous → request **does not wait** for result.*

```mermaid
flowchart LR
    C["📱 React<br/>POST /order<br/>⏳ chờ kết quả…"] --> O["Order Service"]
    O -- "async event" --> I["Inventory"] -- "async" --> P["Payment"]
    O -. "trả gì cho client<br/>khi SAGA chưa xong?" .-> C
    style C fill:#fdebd0,stroke:#e67e22,color:#1a1a1a
```

---

## 1. (a) Recipient service gửi response về caller (slide 13)

Service cuối chuỗi phát event kết quả (`OrderCompleted`, `OrderRejected`). Order Service nghe event đó rồi mới trả lời client.

```mermaid
sequenceDiagram
    autonumber
    participant C as React
    participant O as Order Service
    participant P as Payment Service
    C->>O: POST /order (giữ kết nối)
    O->>P: OrderCreated …
    P->>O: OrderCompleted / OrderRejected
    O-->>C: 200 {status: COMPLETED}
```

| ➕ | ➖ |
|---|---|
| Client nhận **kết quả cuối** trong 1 request, code FE đơn giản | Request HTTP **treo lâu**, dễ timeout nếu SAGA dài |
| | Order Service phải giữ kết nối và ghép response với đúng request |

---

## 2. (b) Trả ID, client polling (slide 14)

Caller trả **object ID** ngay; client **định kỳ hỏi lại** (polling) để lấy cập nhật.

Ví dụ trên slide: app Group Chat gửi `GetMedia.v1` cho `Group#131`, nhận `MediaList.v1`, rồi hỏi lại để nhận `MediaListUpdate.v1`.

```mermaid
sequenceDiagram
    autonumber
    participant C as React
    participant O as Order Service
    C->>O: POST /order
    O-->>C: 202 Accepted {orderId: 123}
    loop mỗi 2 giây
        C->>O: GET /order/123
        O-->>C: {status: PENDING}
    end
    C->>O: GET /order/123
    O-->>C: {status: COMPLETED} ✅
```

| ➕ | ➖ |
|---|---|
| Đơn giản, chỉ cần REST, dễ qua firewall/proxy | **Lãng phí**: phần lớn request trả về "chưa xong" |
| Server stateless | Có **độ trễ** = khoảng polling; poll dày thì tốn tài nguyên |

---

## 3. (c) Trả ID, server đẩy socket event (slide 15)

Caller trả **object ID** ngay; khi SAGA xong, server **chủ động đẩy** cập nhật qua **WebSocket**.

```mermaid
sequenceDiagram
    autonumber
    participant C as React
    participant O as Order Service
    C->>O: POST /order
    O-->>C: 202 {orderId: 123}
    C->>O: WebSocket subscribe order/123
    Note over O: SAGA chạy…
    O->>C: push {orderId:123, status: COMPLETED} ✅
```

| ➕ | ➖ |
|---|---|
| **Realtime**, không request thừa | Phải duy trì kết nối socket (stateful) → scale khó hơn |
| UX tốt (hiện "Đang xử lý…" rồi đổi sang "Thành công") | Xử lý mất kết nối, reconnect |

> [!tip] So với W7
> (b) là **pull**, (c) là **push**. Đó chính là trục Persistent/Transient × Sync/Async ở [[w7/02-types-of-communications/00-index|W7 – Types of Communication]].

---

## 4. (d) Semantic lock (slide 16–17)

> *Uses an **application-level semantic-lock** for indicating the update progress of SAGA compensable transactions.*

Giải quyết vấn đề **Isolation** ở [[w8/03-saga/02-saga-concerns#2. Mất Isolation (slide 12)|Concerns §2]]: khi một SAGA đang xử lý bản ghi, ta gắn **cờ trạng thái trung gian** để SAGA khác biết và phản ứng phù hợp.

Ví dụ slide (Booking Room):
```json
Room {
  "id": 15,
  "customer": "Zapy",
  "status": "BOOKING"   // ← semantic lock: đang trong SAGA, chưa chốt
}
```
Khi khách **Zapin** cũng muốn đặt phòng 15:
> 💬 "*Room 15 is being booked!*" → hệ thống có thể **nói xin lỗi Zapin**, hoặc cho Zapin **vào hàng chờ** nếu Zapy hủy.

```mermaid
stateDiagram-v2
    [*] --> AVAILABLE
    AVAILABLE --> BOOKING: SAGA của Zapy bắt đầu (lock)
    BOOKING --> BOOKED: thanh toán OK (unlock, chốt)
    BOOKING --> AVAILABLE: thanh toán lỗi → compensate
    BOOKED --> [*]
    note right of BOOKING
        SAGA khác đọc thấy BOOKING
        → báo "đang được đặt"
        hoặc chờ / thử lại
    end note
```

| ➕ | ➖ |
|---|---|
| Ngăn dirty read, double booking | Thêm trạng thái trung gian, logic phức tạp hơn |
| Người dùng được báo rõ ràng | Lock "treo" nếu SAGA chết giữa chừng → cần **timeout** để tự mở khóa |

> [!warning] Semantic lock ≠ DB lock
> DB lock (`SELECT … FOR UPDATE`) chỉ sống trong **1 transaction, 1 DB**. Semantic lock là **dữ liệu nghiệp vụ** (cột `status`), sống xuyên suốt nhiều transaction và nhiều service.

---

## 5. Bảng chọn chiến lược — case nào dùng cái nào?

> [!important] Bước 0: tách đúng 2 câu hỏi trước khi chọn
> 4 countermeasure **không cùng một nhóm**, nên đừng chọn "1 trong 4":
> - **Câu hỏi 1, chọn đúng 1 trong (a)/(b)/(c):** *Client biết kết quả SAGA bằng cách nào?*
> - **Câu hỏi 2, có/không thêm (d):** *Trong lúc SAGA chưa xong, SAGA/người dùng khác thấy gì ở bản ghi đó?*
>
> Đáp án cuối luôn có dạng **`(a | b | c)` + `(d nếu có tranh chấp)`**, ví dụ "(c) + (d)".

### 5.1. Câu hỏi 1: chọn (a), (b) hay (c)?

#### Sơ đồ quyết định

```mermaid
flowchart TD
    S(["SAGA bắt đầu từ request của client"]) --> Q1{"SAGA thường xong<br/>trong vài giây?<br/>(dưới timeout của gateway)"}
    Q1 -- "Có" --> A["✅ (a) Response event<br/>giữ request, trả kết quả cuối"]
    Q1 -- "Không / không chắc" --> Q2{"Client cần thấy kết quả<br/>NGAY khi xong?<br/>và giữ được kết nối lâu<br/>(browser, mobile app)?"}
    Q2 -- "Có" --> C["✅ (c) Socket push"]
    Q2 -- "Không cần gấp, hoặc client<br/>không mở socket được<br/>(script, đối tác, batch)" --> B["✅ (b) Polling"]
    style A fill:#d5f5e3,stroke:#27ae60,color:#1a1a1a
    style B fill:#d6eaf8,stroke:#2980b9,color:#1a1a1a
    style C fill:#fdebd0,stroke:#e67e22,color:#1a1a1a
```

#### Bảng so sánh theo tiêu chí

| Tiêu chí | (a) Response event | (b) Polling | (c) Socket push |
|---|---|---|---|
| **Thời gian SAGA phù hợp** | Ngắn: dưới ~vài giây | Dài: phút → giờ đều được | Vừa → dài: giây → phút |
| **Độ trễ client thấy kết quả** | Ngay khi xong | Trễ tối đa = 1 chu kỳ poll | Ngay khi xong |
| **Server giữ state?** | Có (giữ request mở, ghép response) | **Không** (stateless) | Có (giữ kết nối socket) |
| **Tải lên server** | Mỗi request chiếm 1 kết nối/thread suốt SAGA | Nhiều request thừa ("chưa xong") | 1 kết nối lâu dài / client |
| **Hạ tầng cần thêm** | Correlation ID để ghép reply với request | Chỉ cần REST `GET /x/{id}` | WebSocket/SSE server, pub-sub giữa các instance |
| **Mất mạng giữa chừng** | Mất luôn kết quả, client không biết đơn đã tạo chưa | Tự phục hồi: cứ hỏi lại | Có thể lỡ event, phải reconnect rồi hỏi lại trạng thái |
| **Loại client hợp** | Mọi loại | Mọi loại, kể cả script/đối tác B2B | Browser, mobile app đang mở |
| **Code phía FE** | Dễ nhất (1 `await`) | Dễ (vòng lặp + điều kiện dừng) | Khó nhất (subscribe, reconnect) |

> [!tip] Mẹo nhớ
> **Nhanh → (a). Chậm và không gấp → (b). Chậm mà cần thấy ngay → (c). Có tranh giành tài nguyên → cộng thêm (d).**

### 5.2. Câu hỏi 2: có cần (d) Semantic lock không?

| Dấu hiệu | Cần (d)? | Lý do |
|---|---|---|
| Nhiều người **tranh cùng 1 tài nguyên có hạn** (phòng, ghế, vé, hàng flash sale, số dư tài khoản) | ✅ **Bắt buộc** | Không lock thì 2 SAGA cùng đọc "còn trống" → double booking / bán vượt tồn kho |
| SAGA có bước **compensate** làm thay đổi dữ liệu người khác có thể đã đọc | ✅ Nên có | Tránh dirty read: người khác thấy "đã đặt" rồi SAGA lại rollback |
| Mỗi SAGA chỉ đụng **dữ liệu riêng** của 1 user (xuất báo cáo của tôi, đổi avatar) | ❌ Không cần | Không ai tranh chấp nên không có vấn đề isolation |
| Chỉ đọc, thống kê, dashboard | ❌ Không cần | Không ghi nên không có xung đột |

Khi một SAGA khác **gặp lock** (`status = BOOKING`), có 3 cách phản ứng, chọn theo nghiệp vụ:

| Phản ứng | Khi nào chọn | Ví dụ |
|---|---|---|
| **Từ chối ngay** ("đang được đặt") | Tài nguyên có hàng thay thế, user tự chọn cái khác | Ghế xem phim: chọn ghế bên cạnh |
| **Cho vào hàng chờ** | Tài nguyên quý, đáng chờ người trước hủy | Phòng cuối cùng của khách sạn (slide: Zapin chờ Zapy) |
| **Chờ rồi thử lại** (retry + backoff) | Lock thường được nhả rất nhanh | Trừ số dư tài khoản đang có giao dịch khác |

### 5.3. Bảng tình huống thực tế (đáp án đầy đủ)

| # | Tình huống | Chọn | Vì sao chọn | Vì sao **không** chọn cái khác |
|---|---|---|---|---|
| 1 | Áp **mã giảm giá** lúc checkout (Order → Promotion, ~300ms) | **(a)** | SAGA rất ngắn, user cần biết ngay mã hợp lệ không | (b)/(c) phức tạp thừa cho việc vài trăm ms. Không ai tranh chấp nên không cần (d) |
| 2 | **Xuất báo cáo** PDF/Excel lớn (~5 phút) | **(b)** | Lâu, không gấp; user có thể chuyển trang rồi quay lại xem | (a) chắc chắn timeout. (c) tốn kết nối socket 5 phút chỉ để báo 1 lần. Dữ liệu riêng nên không cần (d) |
| 3 | **Đặt đồ ăn**: xác nhận → nhà hàng nhận → đang nấu → đang giao | **(c)** | Nhiều mốc trạng thái, user muốn thấy cập nhật tức thì | (a) không trả được nhiều mốc. (b) phải poll dày suốt 30–40 phút |
| 4 | **Đặt ghế xem phim / vé máy bay** | **(c) + (d)** | Ghế là tài nguyên khan hiếm (cần d); user đang nhìn sơ đồ ghế, cần biết ngay ghế nào vừa bị giữ (c) | Thiếu (d) thì 2 người cùng mua 1 ghế |
| 5 | **Đặt phòng khách sạn** (ví dụ slide) | **(c) hoặc (b)** **+ (d)** | Phòng có hạn nên `status: BOOKING`; thanh toán có thể mất vài chục giây | (a) rủi ro timeout khi cổng thanh toán chậm |
| 6 | Thanh toán qua **cổng bên thứ 3** (redirect sang VNPay/MoMo rồi quay về) | **(b) + (d)** | Sau khi redirect về, FE chỉ có `orderId` → poll `GET /order/{id}` cho tới khi hết `PENDING_PAYMENT` | (a) không giữ request được vì user đã rời trang. (d) để đơn ở `PENDING_PAYMENT`, không giao hàng sớm |
| 7 | **Flash sale**: 10.000 người tranh 100 sản phẩm | **(b) có backoff + (d)** | (d) giữ tồn kho chính xác; (b) stateless nên chịu tải đột biến tốt | (a) làm hàng nghìn request treo cùng lúc, sập gateway. (c) chi phí 10.000 socket cho vài giây |
| 8 | **API công khai cho đối tác** (B2B tạo đơn qua API) | **(b)** | Client là server/script của đối tác, chỉ chắc chắn gọi được REST | (c) đối tác không duy trì socket. (a) đối tác dính timeout |
| 9 | **Chuyển tiền** giữa 2 tài khoản (khác service) | **(a) hoặc (c)** **+ (d)** | Số dư là tài nguyên bị tranh chấp, cần trạng thái `PENDING` để không tiêu 2 lần. Nhanh thì (a), qua liên ngân hàng chậm thì (c) | Thiếu (d) thì có thể rút cùng 1 khoản tiền 2 lần |
| 10 | **Upload video rồi transcode** (vài phút) | **(c)**, fallback **(b)** | Hiện thanh tiến trình đẹp bằng push; nếu socket rớt thì quay về poll | (a) chắc chắn timeout |
| 11 | **App mobile mạng chập chờn** (đi tàu, 3G) | **(b)** | Mất mạng thì lần poll sau tự lấy lại trạng thái, không mất gì | (c) reconnect liên tục, dễ lỡ event |

### 5.4. Bẫy thường gặp

> [!warning] Bẫy 1: dùng (a) cho SAGA dài
> API Gateway/Load balancer thường cắt request sau **30–60 giây**. Khi bị timeout, client **không biết** đơn đã tạo hay chưa → bấm lại → **tạo đơn trùng**.
> **Cách chữa:** gửi kèm **idempotency key**, và để (a) có **fallback**: quá N giây thì trả `202 {orderId}` rồi chuyển sang (b)/(c).

> [!warning] Bẫy 2: dùng (c) mà không có (b) dự phòng
> Socket rớt **đúng lúc** server push `COMPLETED` → client lỡ mất event, kẹt ở "Đang xử lý…" mãi.
> **Cách chữa:** mỗi lần reconnect, gọi `GET /order/{id}` một lần để đồng bộ lại. Thực tế **(c) gần như luôn đi kèm 1 endpoint của (b)**.

> [!warning] Bẫy 3: polling không có điều kiện dừng và backoff
> Poll mỗi 200ms × 10.000 user = 50.000 req/s chỉ để nghe "chưa xong". Hãy dùng **backoff** (1s → 2s → 4s…), **dừng** khi gặp trạng thái cuối (`COMPLETED`/`REJECTED`) hoặc quá số lần thử.

> [!warning] Bẫy 4: semantic lock không có timeout
> Service chết giữa SAGA → phòng nằm ở `BOOKING` **vĩnh viễn**, không ai đặt được. Luôn lưu thêm `lockedAt` và có job **tự mở khóa / compensate** khi quá hạn (ví dụ giữ ghế 10 phút).

> [!warning] Bẫy 5: tưởng (d) là cách trả kết quả cho client
> (d) **không** giúp client biết SAGA xong chưa. Nó chỉ bảo vệ dữ liệu khỏi SAGA khác. Viết "dùng semantic lock để trả kết quả cho React" là **sai khái niệm**.

> [!example] Cách viết justification trong assignment
> *"Booking flow uses **(c) WebSocket push** because payment may take 10–30s and the user is actively waiting on the seat map; a **(b) `GET /bookings/{id}`** endpoint is kept as fallback on reconnect. Seats use a **(d) semantic lock** (`HELD` with 10-minute expiry) to prevent double booking while the SAGA is in progress."*
> Luôn nêu: **chọn gì + vì sao (thời gian SAGA, loại client, tranh chấp) + fallback/timeout**.

## 🔗 Liên kết kiến thức
- WebSocket, request–reply qua Kafka → [[w7/08-c4-communication-cheat-sheet|W7 – Always-go khi vẽ C4]]
- State pattern cho các trạng thái `AVAILABLE/BOOKING/BOOKED` → [[w5/03-behavioral-patterns/07-state|State]]
