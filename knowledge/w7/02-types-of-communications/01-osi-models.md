---
tags: [w7, communication, osi]
aliases: [OSI Model, Mô hình OSI]
---
# 🧅 Mô hình OSI — 7 tầng giao tiếp

> [!abstract] TL;DR
> OSI chia việc "gửi dữ liệu qua mạng" thành **7 tầng**, mỗi tầng chỉ lo 1 việc và chỉ nói chuyện với tầng kề nó. Gửi = **bọc thêm vỏ** (header) từ tầng 7 xuống 1; nhận = **bóc vỏ** từ tầng 1 lên 7. Với môn này, chỉ cần nhớ: **RPC, MOM, Kafka đều nằm ở tầng ứng dụng (trên TCP/UDP)**.

**Điều hướng:** [[w7/00-index|🏠 W7]] · [[w7/02-types-of-communications/00-index|📂 Types of Communication]] · Next → [[w7/02-types-of-communications/02-osi-models-examples|Ví dụ OSI]]

### 1. Bản chất của mô hình OSI là gì?
Mô hình OSI là một khung tiêu chuẩn gồm **7 tầng (layers)** được quốc tế công nhận để chuẩn hóa cách các hệ thống phần mềm và thiết bị phần cứng giao tiếp với nhau qua mạng.

Thay vì coi việc truyền dữ liệu là một khối phức tạp, mô hình này chia nhỏ quy trình thành các tầng độc lập. 
Khi gửi dữ liệu, thông tin sẽ đi từ tầng trên cùng (Tầng 7) xuống tầng dưới cùng (Tầng 1), truyền qua mạng, rồi lại đi ngược từ Tầng 1 lên Tầng 7 ở phía máy nhận. Mỗi tầng chỉ giao tiếp và chịu trách nhiệm cung cấp dịch vụ cho tầng liền kề với nó.

![[Pasted image 20261102144042.png]]

**LƯU Ý:** Bản chất mô hình OSI chỉ là một **mô hình tham chiếu (reference model)** mang tính lý thuyết và học thuật, giúp chúng ta dễ dàng phân rã, chuẩn hóa và hình dung cách các tiến trình mạng giao tiếp với nhau.

> [!tip] Mẹo nhớ 7 tầng (từ dưới lên): **P**lease **D**o **N**ot **T**hrow **S**ausage **P**izza **A**way
> Physical · Data link · Network · Transport · Session · Presentation · Application

```mermaid
flowchart TB
    L7["7 · Application — HTTP, gRPC, Kafka protocol"]
    L6["6 · Presentation — TLS, JSON, nén"]
    L5["5 · Session — phiên kết nối"]
    L4["4 · Transport — TCP / UDP"]
    L3["3 · Network — IP, router"]
    L2["2 · Data link — Ethernet, MAC"]
    L1["1 · Physical — cáp, sóng"]
    L7 --> L6 --> L5 --> L4 --> L3 --> L2 --> L1
    style L7 fill:#1E8449,stroke:#145A32,color:#ffffff
    style L6 fill:#1E8449,stroke:#145A32,color:#ffffff
    style L5 fill:#1E8449,stroke:#145A32,color:#ffffff
    style L4 fill:#1F618D,stroke:#154360,color:#ffffff
    style L3 fill:#5D6D7E,stroke:#34495E,color:#ffffff
    style L2 fill:#5D6D7E,stroke:#34495E,color:#ffffff
    style L1 fill:#5D6D7E,stroke:#34495E,color:#ffffff
```
> 🟢 Xanh lá = nơi **middleware** (RPC, MOM, Kafka) hoạt động · 🔵 Xanh dương = TCP/UDP (transient) · ⚫ Xám = phần cứng mạng

### 2. Chi tiết 7 tầng của mô hình OSI
Dưới đây là bảng phân tích chi tiết 7 tầng của mô hình OSI theo thứ tự từ trên xuống dưới (từ ứng dụng đến phần cứng vật lý):

|**Tầng (Layer)**|**Tên tiếng Anh**|**Chức năng cốt lõi**|**Ví dụ Giao thức / Thành phần**|
|---|---|---|---|
|**7**|**Application** (Ứng dụng)|Cung cấp giao diện trực tiếp giữa ứng dụng của người dùng và mạng lưới. Đây là nơi các chương trình phần mềm truy cập dịch vụ mạng.|HTTP, HTTPS, FTP, SMTP, DNS|
|**6**|**Presentation** (Trình diễn)|Đảm bảo dữ liệu từ tầng ứng dụng có thể đọc được bằng cách dịch thuật, mã hóa (encryption) và nén dữ liệu (compression).|SSL/TLS, JPEG, ASCII, Encrypted formats|
|**5**|**Session** (Phiên)|Thiết lập, duy trì, đồng bộ hóa và kết thúc các phiên làm việc (session) giữa các ứng dụng ở hai đầu máy.|NetBIOS, RPC sessions|
|**4**|**Transport** (Giao vận)|Quản lý việc truyền tải dữ liệu đầu cuối (end-to-end), đảm bảo dữ liệu đến đầy đủ, đúng thứ tự và không bị lỗi (kiểm soát luồng và gói tin).|TCP, UDP|
|**3**|**Network** (Mạng)|Định tuyến (routing) và chuyển tiếp các gói tin dữ liệu xuyên qua các mạng khác nhau để tìm đường đi tối ưu từ nguồn đến đích.|IP (IPv4, IPv6), ICMP, Routers|
|**2**|**Data link** (Liên kết dữ liệu)|Đóng gói dữ liệu thành các _frame_, kiểm soát lỗi và điều khiển truy cập đường truyền ở cấp độ mạng cục bộ (LAN).|Ethernet, MAC address, Switches|
|**1**|**Physical** (Vật lý)|Chuyển đổi dữ liệu thành các tín hiệu điện, ánh sáng hoặc sóng vô tuyến để truyền tải dòng bit thô qua các phương tiện truyền dẫn vật lý.|Cáp mạng (Copper, Fiber), Hubs, Repeat|
### 3. Nguyên lý hoạt động tổng quan

- **Đóng gói dữ liệu (Encapsulation - Ở chiều gửi):** Khi bạn gửi một tin nhắn, dữ liệu đi từ Tầng 7 xuống Tầng 1. Ở mỗi tầng đi qua, hệ thống sẽ gắn thêm một lớp "header" (thông tin điều khiển dành riêng cho tầng đó) vào gói dữ liệu.
    
- **Truyền dẫn qua mạng:** Dữ liệu dưới dạng các bit tín hiệu vật lý chạy qua đường cáp hoặc sóng để sang máy nhận.
    
- **Giải đóng gói (De-encapsulation - Ở chiều nhận):** Khi dữ liệu đi từ Tầng 1 lên Tầng 7 ở máy nhận, từng tầng sẽ đọc phần header tương ứng của nó, bóc lớp vỏ đó ra và chuyển phần còn lại lên tầng cao hơn cho đến khi hiển thị nguyên vẹn ở ứng dụng đích.

### 🎁 Đóng gói = bọc quà nhiều lớp

```mermaid
flowchart LR
    D["📄 Data"] --> S["TCP hdr + Data<br/>(segment)"] --> P["IP hdr + TCP hdr + Data<br/>(packet)"] --> F["Eth hdr + IP + TCP + Data + trailer<br/>(frame)"] --> B["0101… bits"]
    style D fill:#d5f5e3,stroke:#27ae60,color:#1a1a1a
    style B fill:#2C3E50,stroke:#1A252F,color:#ffffff
```

___
```mermaid
graph TD
    subgraph "Máy Gửi (Sender)"
        A7["Tầng 7: Application"] --> A6["Tầng 6: Presentation"]
        A6 --> A5["Tầng 5: Session"]
        A5 --> A4["Tầng 4: Transport"]
        A4 --> A3["Tầng 3: Network"]
        A3 --> A2["Tầng 2: Data Link"]
        A2 --> A1["Tầng 1: Physical"]
    end
    
    A1 ==>|"Truyền qua Cáp / Sóng (Network)"| B1

    subgraph "Máy Nhận (Receiver)"
        B1["Tầng 1: Physical"] --> B2["Tầng 2: Data Link"]
        B2 --> B3["Tầng 3: Network"]
        B3 --> B4["Tầng 4: Transport"]
        B4 --> B5["Tầng 5: Session"]
        B5 --> B6["Tầng 6: Presentation"]
        B6 --> B7["Tầng 7: Application"]
    end
```


```mermaid
sequenceDiagram
    autonumber
    participant S7 as Máy Gửi (Tầng 7: App)
    participant R7 as Máy Nhận (Tầng 7: App)
    participant S4 as Máy Gửi (Tầng 4: Transport)
    participant R4 as Máy Nhận (Tầng 4: Transport)
    participant S1 as Máy Gửi (Tầng 1: Physical)
    participant R1 as Máy Nhận (Tầng 1: Physical)

    Note over S7,R7: Application Protocol (Giao thức ứng dụng)
    S7->>R7: Trao đổi dữ liệu ứng dụng (HTTP, FTP, SMTP...)

    Note over S4,R4: Transport Protocol (Giao thức giao vận)
    S4->>R4: Đảm bảo truyền tải gói tin (TCP / UDP)

    Note over S1,R1: Physical Protocol (Giao thức vật lý)
    S1->>R1: Truyền dòng bit tín hiệu qua đường cáp/sóng
```

## 🔗 Liên kết kiến thức
- Vì sao cần abstraction **cao hơn** transport layer → [[w7/03-rpc|RPC]] · [[w7/04-message-oriented-communication/00-index|MOM]]
- Layered style (mỗi tầng chỉ gọi tầng kề) → [[w2/01-n-tier-architecture|W2 – N-tier]]
