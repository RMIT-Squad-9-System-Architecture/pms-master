---
tags: [w7, communication, cheat-sheet]
aliases: [W7 Overview, Communication Cheat Sheet]
---
# 📡 Communication — Overview (Cheat sheet cả tuần)

> [!abstract] TL;DR
> Có **2 câu hỏi** để phân loại mọi kiểu giao tiếp: 
> (1) tin nhắn có được **lưu lại** khi bên nhận đang tắt không? 
> (2) bên gửi có phải **đứng đợi** không? Từ đó sinh ra 4 nhóm. Sau đó là 4 "công cụ": **RPC** (gọi hàm từ xa), **MOM** (hàng đợi/broker), **Stream** (dữ liệu theo thời gian), **Multicast/Gossip** (gửi cho nhiều node).

**Điều hướng:** [[w7/00-index|🏠 W7 Index]] · Next → [[w7/02-types-of-communications/00-index|Types of Communication]]

> [!question] Vì sao lại học Communication? (slide 2)
> - Vì **kiến trúc = cách các process giao tiếp với nhau**.
> - Giao tiếp giữa các process trong hệ thống lớn đều dựa trên **trao đổi message**.
> - Mỗi ứng dụng cần một "ngữ nghĩa giao tiếp" khác nhau: **RPC**, **MOM**, **Data streaming**.

## 1. Phân loại Giao tiếp (Types of Communication)
Giao tiếp giữa các tiến trình được xây dựng trên Mô hình OSI (7 tầng) và được phân loại dựa trên hai khía cạnh chính: tính đồng bộ và khả năng lưu trữ.

|**Khía cạnh**|**Phân loại**|**Đặc điểm cốt lõi**|
|---|---|---|
|**Khả năng lưu trữ (State)**|**Persistent (Bền vững)**|Tin nhắn được lưu trữ lại trong hệ thống cho đến khi người nhận sẵn sàng hoặc bắt đầu hoạt động. Ví dụ: Email.|
||**Transient (Tạm thời)**|Cả máy gửi và máy nhận đều bắt buộc phải đang hoạt động (active) cùng lúc thì thông điệp mới truyền đi được. Ví dụ: TCP, UDP.|
|**Tính đồng bộ (Synchronicity)**|**Asynchronous (Bất đồng bộ)**|Người gửi gửi tin nhắn xong sẽ tiếp tục làm việc khác ngay lập tức mà không cần chờ đợi.|
||**Synchronous (Đồng bộ)**|Người gửi sẽ bị chặn (block/wait) cho đến khi tin nhắn được chấp nhận, được chuyển giao, hoặc cho đến khi máy chủ xử lý xong và trả về kết quả.|
Với tổ hợp này thì chúng ta có thể chia làm 4 nhóm

|**Nhóm mô hình giao tiếp**|**Khả năng lưu trữ (Persistence)**|**Tính đồng bộ (Synchronicity)**|**Đặc điểm cốt lõi & Ví dụ thực tế**|
|---|---|---|---|
|**1. Transient Asynchronous**|**Tạm thời** (Không lưu trữ, mất tin nếu bên nhận tắt máy)|**Bất đồng bộ** (Gửi xong đi luôn, không chờ)|Người gửi phát thông điệp đi và tiếp tục làm việc ngay lập tức, nhưng bên nhận **bắt buộc phải đang online** thì tin mới tới được (nếu bên nhận sập nguồn thì tin mất).|
|**2. Transient Synchronous**|**Tạm thời** (Không lưu trữ)|**Đồng bộ** (Gửi xong phải đứng chờ)|Cả hai bên bắt buộc phải cùng hoạt động, và người gửi **phải đứng chờ** (chờ nhận biên nhận ACK, chờ chấp nhận, hoặc chờ kết quả trả về như mô hình RPC).|
|**3. Persistent Asynchronous**|**Bền vững** (Có hệ thống lưu trữ/hàng đợi giữ tin lại)|**Bất đồng bộ** (Gửi vào kho rồi đi làm việc khác, không chờ xử lý)|Mô hình tối ưu cho Microservices (như Message Queue / Kafka). Người gửi đẩy tin vào hàng đợi và đi về luôn; người nhận lúc nào rảnh hoặc bật máy lên thì tự vào kho lấy ra xử lý sau, không sợ mất tin.|
|**4. Persistent Synchronous**|**Bền vững** (Có hệ thống lưu trữ giữ tin)|**Đồng bộ** (Gửi xong phải đứng chờ xác nhận đã lưu kho)|Người gửi đẩy tin vào hệ thống và **đứng chờ cho đến khi nhận được xác nhận "kho đã lưu trữ thành công"** thì mới được đi tiếp. Tin nhắn vẫn nằm đó chờ người nhận xử lý sau khi sẵn sàng.|

### 🧩 Ma trận 2 × 2 (nhìn là nhớ)

```mermaid
flowchart TB
    subgraph ROW1["💾 PERSISTENT — có hộp thư giữ hộ"]
        direction LR
        PA["📧 Persistent ASYNC<br/>Gửi vào kho rồi đi luôn<br/>👉 Email, Kafka, RabbitMQ, SQS"]
        PS["📮 Persistent SYNC<br/>Gửi rồi đợi kho báo 'đã lưu'<br/>👉 Gửi thư bảo đảm, chờ biên nhận"]
    end
    subgraph ROW2["⚡ TRANSIENT — B phải online"]
        direction LR
        TA["📢 Transient ASYNC<br/>Bắn đi, không chờ, B tắt thì mất<br/>👉 UDP, loa phát thanh"]
        TS["📞 Transient SYNC<br/>Gửi rồi đứng chờ B<br/>👉 RPC, REST, gọi điện"]
    end
    style ROW1 fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
    style ROW2 fill:#fdedec,stroke:#e74c3c,color:#1a1a1a
    style PA fill:#1E8449,stroke:#145A32,color:#ffffff
    style TS fill:#922B21,stroke:#641E16,color:#ffffff
```

> [!tip] Cột trái = ASYNC (không đợi), cột phải = SYNC (đợi). Hàng trên = có lưu, hàng dưới = không lưu.
> Microservices hiện đại thường dùng **ô xanh đậm** (Persistent Async) để giảm coupling, và **ô đỏ đậm** (Transient Sync – REST) khi cần câu trả lời ngay.

## 2. Remote Procedure Call (RPC - Gọi thủ tục từ xa)

RPC là cơ chế giao tiếp đồng bộ và tạm thời (synchronous and transient), giúp việc gọi một chức năng trên máy chủ từ xa trông giống hệt như đang gọi một hàm cục bộ.

|**Thành phần / Khái niệm**|**Chi tiết hoạt động**|
|---|---|
|**Cơ chế hoạt động**|Client gọi một hàm, hệ thống sẽ gửi yêu cầu (Request) sang Server. Server thực thi hàm nội bộ và gửi trả kết quả (Reply) về cho Client.|
|**Client Stub & Server Stub**|Đóng vai trò là người đại diện. Chúng chịu trách nhiệm đóng gói (pack) các tham số thành tin nhắn để truyền qua mạng và mở gói (unpack) khi nhận được.|
|**Thách thức dữ liệu**|Các máy tính khác nhau có thể biểu diễn dữ liệu khác nhau (ví dụ: cách sắp xếp byte Little Endian vs Big Endian), do đó tin nhắn cần được dịch chuẩn xác giữa các hệ điều hành.|
|**Asynchronous RPC**|Biến thể bất đồng bộ của RPC: Client gửi yêu cầu, Server xác nhận đã nhận (Accept request), sau đó Client có thể tiếp tục làm việc khác mà không cần đợi kết quả trả về ngay.|


```mermaid
sequenceDiagram
    autonumber
    participant C as Client
    participant CS as Client Stub
    participant N as 🌐 Network
    participant SS as Server Stub
    participant S as Server add()
    C->>CS: k = add(i, j)
    Note over CS: pack (marshal) thành message
    CS->>N: proc "add", val(i), val(j)
    N->>SS: message
    Note over SS: unpack (unmarshal)
    SS->>S: add(i, j) — gọi LOCAL
    S-->>SS: kết quả
    SS-->>N: reply
    N-->>CS: reply
    CS-->>C: return k
```
> Chi tiết → [[w7/03-rpc|RPC]]

## 3. Message-Oriented Middleware (MOM - Giao tiếp hướng tin nhắn)

MOM giải quyết bài toán giao tiếp bất đồng bộ và bền vững (persistent asynchronous), thường dùng khi không thể đảm bảo cả hai bên đều đang online.

|**Khái niệm**|**Chi tiết kiến trúc**|
|---|---|
|**Message-Queuing (Hàng đợi)**|Ứng dụng giao tiếp bằng cách đưa tin nhắn vào hàng đợi (queues). Mỗi ứng dụng có một hàng đợi riêng, nhưng hệ thống không đảm bảo chính xác thời gian tin nhắn sẽ được giao hoặc đọc.|
|**Message Broker (Bộ môi giới)**|Đóng vai trò trung gian để chuyển đổi định dạng tin nhắn từ chuẩn của người gửi sang chuẩn của người nhận. Ví dụ tiêu biểu: IBM WebSphere MQ.|
|**Publish/Subscribe (Pub-Sub)**|Broker ghép nối các ứng dụng thông qua nội dung tin nhắn thay vì địa chỉ đích. Một bên "Sản xuất" (Producer) phát hành tin nhắn, các bên "Tiêu thụ" (Subscribers) đăng ký nhận tin theo bộ lọc (ví dụ: Giá > 12.50).|


```mermaid
flowchart LR
    P["📤 Producer"] -->|"publish"| B{{"🏤 Broker<br/>lưu + lọc + chuyển đổi"}}
    B -->|"Price > 12.50 ✅"| S1["Subscriber 1"]
    B -->|"Security == BHP ✅"| S2["Subscriber 2"]
    B -.->|"Exchange == nasdaq ❌"| S3["Subscriber 3"]
    style B fill:#935116,stroke:#6E2C00,color:#ffffff
```
> Chi tiết → [[w7/04-message-oriented-communication/00-index|Message-Oriented Communication]]

## 4. Stream-oriented Communication (Giao tiếp luồng dữ liệu)

Được sử dụng cho các ứng dụng phụ thuộc vào thời gian (time-dependent) như truyền phát video hoặc âm thanh liên tục (Continuous media).

|**Chế độ truyền (Transmission)**|**Đặc điểm Chất lượng dịch vụ (QoS)**|
|---|---|
|**Asynchronous**|Truyền dữ liệu tuần tự mà không có bất kỳ ràng buộc nào về thời gian giao hàng (Ví dụ: truyền file).|
|**Synchronous**|Có quy định giới hạn độ trễ tối đa (Max end-to-end delay) cho mỗi đơn vị dữ liệu (Ví dụ: truyền dữ liệu cảm biến).|
|**Isochronous (Luồng - Streams)**|Dữ liệu bị ràng buộc bởi cả độ trễ tối đa và tối thiểu (đảm bảo _bounded jitter_ - không bị giật lag). Rất quan trọng cho truyền phát âm thanh/video.|
|**QoS (Quality of Service)**|Để truyền luồng tốt, hệ thống phải kiểm soát: Tốc độ bit (bit rate), độ trễ thiết lập, độ trễ hai chiều, và sự biến thiên độ trễ (jitter). Đôi khi cần cơ chế đồng bộ hóa (synchronization) giữa các luồng phức tạp như khớp âm thanh với hình ảnh.|


```mermaid
flowchart LR
    A["📁 Asynchronous<br/>không ràng buộc thời gian<br/>(file transfer)"] --> B["🌡️ Synchronous<br/>có độ trễ TỐI ĐA<br/>(cảm biến)"] --> C["🎬 Isochronous<br/>độ trễ TỐI ĐA + TỐI THIỂU<br/>(audio/video)"]
    style A fill:#d6eaf8,stroke:#2980b9,color:#1a1a1a
    style B fill:#5DADE2,stroke:#2471A3,color:#1a1a1a
    style C fill:#1A5276,stroke:#154360,color:#ffffff
```
> Ràng buộc thời gian tăng dần từ trái sang phải. Chi tiết → [[w7/05-stream-oriented-communication|Stream]]

## 5. Multicast & Lan truyền dữ liệu (Data Dissemination)

Sử dụng khi cần gửi dữ liệu cho rất nhiều người nhận trong mạng ngang hàng (Peer-to-peer).

|**Mô hình**|**Nguyên lý hoạt động**|
|---|---|
|**Overlay Network (Mạng phủ)**|Các node ứng dụng tự tổ chức thành một mạng riêng (dạng cây hoặc lưới) nằm đè lên trên mạng Internet vật lý để tự phân phối thông tin.|
|**Gossip-based / Epidemic**|Giao thức lan truyền kiểu "dịch bệnh": Không có máy chủ trung tâm. Một node có dữ liệu mới ("bị nhiễm") sẽ phát tán cho các node chưa có dữ liệu ("dễ mắc bệnh").|
|**Anti-entropy Model**|Một node P chọn ngẫu nhiên một node Q để trao đổi cập nhật (P đẩy dữ liệu cho Q, P kéo dữ liệu từ Q về, hoặc cả hai trao đổi qua lại|

```mermaid
flowchart LR
    I(("🦠 P<br/>infected")) -->|"push"| Q1(("Q1"))
    I -->|"push"| Q2(("Q2"))
    Q1 -->|"push"| R1(("R1"))
    Q2 -->|"push"| R2(("R2"))
    Q2 -->|"push"| R3(("R3"))
    style I fill:#922B21,stroke:#641E16,color:#ffffff
    style Q1 fill:#CD6155,stroke:#922B21,color:#1a1a1a
    style Q2 fill:#CD6155,stroke:#922B21,color:#1a1a1a
```
> Chi tiết → [[w7/06-multicast-and-gossip|Multicast & Gossip]]

---

## 6. Tổng kết (slide Summary)

```mermaid
%%{init: {"theme": "base", "themeVariables": {"git0": "#2C3E50", "gitBranchLabel0": "#ffffff", "cScale0": "#1F618D", "cScaleLabel0": "#ffffff", "cScale1": "#1E8449", "cScaleLabel1": "#ffffff", "cScale2": "#935116", "cScaleLabel2": "#ffffff", "cScale3": "#922B21", "cScaleLabel3": "#ffffff", "cScale4": "#6C3483", "cScaleLabel4": "#ffffff", "cScale5": "#117A65", "cScaleLabel5": "#ffffff", "cScale6": "#A04000", "cScaleLabel6": "#ffffff", "cScale7": "#1A5276", "cScaleLabel7": "#ffffff", "cScale8": "#7D6608", "cScaleLabel8": "#ffffff", "cScale9": "#4A235A", "cScaleLabel9": "#ffffff", "cScale10": "#0E6655", "cScaleLabel10": "#ffffff", "cScale11": "#2C3E50", "cScaleLabel11": "#ffffff"}}}%%
mindmap
  root((Communication))
    Không có mô hình nào hợp mọi bài toán
    Cần trừu tượng cao hơn transport layer
    RPC
      Đồng bộ, phổ biến
      RMI hợp với OO
    Message-oriented
      Async + Persistent
    Stream
      Continuous media
    Multicast
      Gửi cho nhiều receiver
```

| Ý chính | Nghĩa là |
|---|---|
| One model is not suitable for all | Chọn kiểu giao tiếp theo bài toán, không có "best" |
| Cần abstraction cao hơn transport (TCP/UDP) | Dev không muốn tự xử lý socket → dùng RPC, MOM, Kafka |
| RPC phổ biến, RMI hợp OO | RPC gọi *hàm*, RMI gọi *method của object* |
| Message-oriented ⇒ async + persistent | Queue/Broker giữ hộ message |
| Continuous media ⇒ stream | Video/audio cần QoS về thời gian |
| Nhiều receiver ⇒ multicast | Overlay network, gossip |

## 🔗 Liên kết kiến thức
- Áp dụng thực tế với Kafka → [[w7/07-kafka/00-index|Kafka]]
- Persistent Async trong Spring (in-process) → [[w2/07-eda-event-driven-architecture|W2 – EDA]]
