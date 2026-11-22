---
tags: [w7, communication, rpc]
aliases: [RPC, Remote Procedure Call, RMI, Remote Method Invocation]
---
# 📞 Remote Procedure Call (RPC)

> [!abstract] TL;DR
> RPC giúp **gọi một hàm nằm trên máy khác y như gọi hàm local**: `k = add(i, j)`. Bí mật nằm ở 2 "người đóng vai" là **Client Stub** và **Server Stub**: chúng **đóng gói tham số thành message**, gửi qua mạng, **mở gói** và gọi hàm thật. RPC mặc định là **transient + synchronous** (kiểu (f)).

**Điều hướng:** [[w7/00-index|🏠 W7]] · ← [[w7/02-types-of-communications/07-comparison-6-types|So sánh 6 kiểu]] · Next → [[w7/04-message-oriented-communication/00-index|Message-Oriented Communication]]

> 📄 Slide nguồn: PreClass trang 8–14.

---

## 1. Vì sao cần RPC?

Giao tiếp **không chỉ là gửi message**. Thứ ta thực sự muốn thường là:
- một **hành động** server phải làm,
- một message cần **chuyển tiếp**,
- một **lời gọi hàm**.

→ Cần một cơ chế để **diễn đạt & điều khiển một lời gọi hàm trên máy từ xa**: **RPC** (gọi *thủ tục/hàm*) và **RMI – Remote Method Invocation** (gọi *method của object*, hợp với hướng đối tượng hơn).

```mermaid
flowchart LR
    subgraph LOCAL["💻 Gọi LOCAL"]
        L1["main()"] -->|"add(i, j)"| L2["add()"]
    end
    subgraph REMOTE["🌐 Gọi REMOTE bằng RPC"]
        R1["main()"] -->|"add(i, j)<br/>(trông y hệt!)"| R2["Client stub"]
        R2 -. "network" .-> R3["Server stub"] --> R4["add() thật"]
    end
    style LOCAL fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
    style REMOTE fill:#eaf2f8,stroke:#3498db,color:#1a1a1a
```

---

## 2. Nhắc lại: một lời gọi hàm LOCAL hoạt động thế nào? (slide 9)

Khi gọi `read(fd, buf, bytes)`, chương trình **đẩy tham số lên stack**, kèm **return address**, rồi hàm `read` cấp phát biến local phía trên.

```mermaid
flowchart TB
    subgraph BEFORE["(a) Trước khi gọi"]
        direction TB
        a1["Main program's local variables"]
        a2["⬅ stack pointer"]
    end
    subgraph DURING["(b) Khi read() đang chạy"]
        direction TB
        b1["Main program's local variables"]
        b2["bytes"]
        b3["buf"]
        b4["fd"]
        b5["return address"]
        b6["read's local variables"]
        b7["⬅ stack pointer"]
        b1 --- b2 --- b3 --- b4 --- b5 --- b6 --- b7
    end
    style b5 fill:#935116,stroke:#6E2C00,color:#ffffff
```

> [!question] Vậy vấn đề là gì?
> Gọi hàm từ xa thì **không có stack chung**, không có bộ nhớ chung → phải **chuyển tham số thành message** để gửi qua mạng. Đó là việc của **stub**.

---

## 3. Nguyên lý RPC — Client & Server Stubs (slide 10–11)

### 3.1 Timeline
```mermaid
sequenceDiagram
    participant C as Client
    participant S as Server
    C->>S: Request (call remote procedure)
    activate C
    Note left of C: ⏳ Wait for result
    S->>S: Call local procedure
    S-->>C: Reply (return results)
    deactivate C
    Note left of C: Return from call
```

### 3.2 Sáu bước của một lời gọi `k = add(i, j)`

```mermaid
sequenceDiagram
    autonumber
    participant CP as Client process
    participant CSt as Client stub
    participant COS as Client OS
    participant SOS as Server OS
    participant SSt as Server stub
    participant SP as Server add()
    CP->>CSt: k = add(i, j)
    Note over CSt: Stub build message<br/>proc "add" · int val(i) · int val(j)
    CSt->>COS: message
    COS->>SOS: Message sent across network
    SOS->>SSt: OS hands message to server stub
    Note over SSt: Stub unpacks message
    SSt->>SP: local call add(i, j)
    SP-->>SSt: result
    SSt-->>CP: reply (đi ngược lại các bước)
```

| Bước | Ai làm | Việc gì |
|---|---|---|
| 1 | Client | Gọi `add(i, j)` như hàm bình thường (thực ra gọi vào **client stub**) |
| 2 | Client stub | **Marshalling**: đóng gói tên hàm + tham số thành message |
| 3 | OS + network | Gửi message qua mạng |
| 4 | Server OS | Giao message cho **server stub** |
| 5 | Server stub | **Unmarshalling**: mở gói lấy tham số |
| 6 | Server stub | Gọi **local** `add(i, j)`, rồi gửi kết quả về theo chiều ngược lại |

> [!tip] Liên hệ Design Pattern
> Client stub chính là một **Remote Proxy**: cùng interface với object thật, nhưng thật ra chuyển lời gọi qua mạng → [[w5/02-structural-patterns/07-proxy|Proxy]]. Nó cũng "dịch" dữ liệu giữa 2 định dạng giống [[w5/02-structural-patterns/01-adapter|Adapter]].

---

## 4. Vấn đề biểu diễn dữ liệu — Little vs Big Endian (slide 12)

Hai máy có thể **lưu số theo thứ tự byte khác nhau**:
- **Intel Pentium** = *little endian* (byte thấp ở địa chỉ thấp).
- **SPARC** = *big endian* (byte cao ở địa chỉ thấp).

Message gồm số nguyên `5` và chuỗi `"JILL"`:

| | Byte 0–3 (số 5) | Byte 4–7 (chuỗi) | Kết quả |
|---|---|---|---|
| (a) Gốc trên Pentium | `5 0 0 0` | `J I L L` | ✅ 5, "JILL" |
| (b) SPARC đọc nguyên văn | `5 0 0 0` | `J I L L` | ❌ số thành **5 × 2²⁴ = 83 886 080** |
| (c) Đảo byte toàn bộ | `0 0 0 5` | `L L I J` | ✅ số đúng nhưng ❌ chuỗi thành **"LLIJ"** |

```mermaid
flowchart LR
    A["Pentium gửi<br/>int 5 + 'JILL'"] --> B{"SPARC nhận"}
    B -->|"Không đảo"| X1["❌ int sai"]
    B -->|"Đảo hết byte"| X2["❌ string sai"]
    B -->|"Biết KIỂU từng field<br/>→ chỉ đảo int"| OK["✅ Đúng cả hai"]
    style X1 fill:#922B21,stroke:#641E16,color:#ffffff
    style X2 fill:#922B21,stroke:#641E16,color:#ffffff
    style OK fill:#1E8449,stroke:#145A32,color:#ffffff
```

> [!important] Bài học
> Stub phải **biết kiểu dữ liệu** của từng tham số → cần một **định dạng chuẩn trung gian** (IDL, Protocol Buffers trong gRPC, JSON trong REST).

---

## 5. Asynchronous RPC (slide 13)

```mermaid
sequenceDiagram
    participant C as Client
    participant S as Server
    rect rgba(231, 76, 60, 0.15)
    Note over C,S: (a) RPC truyền thống — đợi KẾT QUẢ
    C->>S: Request
    activate C
    S->>S: Call local procedure
    S-->>C: Reply + results
    deactivate C
    end
    rect rgba(39, 174, 96, 0.15)
    Note over C,S: (b) Async RPC — chỉ đợi CHẤP NHẬN
    C->>S: Request
    activate C
    S-->>C: Accept request
    deactivate C
    Note left of C: Client làm việc khác
    S->>S: Call local procedure
    end
```

| | RPC truyền thống | Asynchronous RPC |
|---|---|---|
| Client đợi tới | Có **kết quả** | Server **chấp nhận** request |
| Tương ứng kiểu | (f) Response-based | (e) Delivery-based |
| Dùng khi | Cần kết quả ngay | Không cần kết quả (vd: gửi lệnh "bắt đầu backup") |

---

## 6. Ưu – nhược của RPC

| ✅ Ưu | ❌ Nhược |
|---|---|
| Trông như gọi hàm local, dễ code | **Transient**: server chết → lời gọi thất bại |
| Có kết quả ngay (sync) | **Synchronous**: client bị block, tăng latency |
| Ngữ nghĩa rõ ràng | **Coupling** chặt: client phải biết server, interface |

```chart
type: radar
labels: [Dễ code, Có kết quả ngay, Chịu lỗi khi server tắt, Loose coupling, Scale nhiều consumer]
series:
  - title: RPC / REST
    data: [5, 5, 1, 2, 1]
width: 55%
beginAtZero: true
```

---

## 7. ✍️ Câu hỏi trắc nghiệm trong slide (slide 14)

> [!question]- Q1. An RPC is initiated by the… (a) server (b) client (c) both (d) none
> **(b) client** — client là bên gọi hàm từ xa; server chỉ phục vụ.

> [!question]- Q2. RPC works between two processes. These processes must be… (a) same computer (b) different computers on a network (c) both (d) none
> **(c) both** — RPC chỉ yêu cầu 2 **process** khác nhau; chúng có thể cùng máy (giao tiếp qua loopback/IPC) hoặc khác máy qua mạng.

## 🔗 Liên kết kiến thức
- RPC = kiểu (f) Response-based transient sync → [[w7/02-types-of-communications/06-transient-synchronous-communications|Transient Sync]]
- REST giữa microservices cũng là "RPC qua HTTP" và các vấn đề khi scale → [[w7/07-kafka/01-why-kafka|Why Kafka]]
- Gọi đồng bộ qua API Gateway & Service Discovery → [[w6/00-index|W6]]
- Call stack bị block khi gọi đồng bộ → [[w2/07-eda-event-driven-architecture|W2 – EDA]]
