---
tags: [w7, communication, message-broker, pub-sub]
aliases: [Message Broker, Publish Subscribe, Pub/Sub, IBM WebSphere MQ]
---
# 🏤 Message Brokers & Publish/Subscribe

> [!abstract] TL;DR
> **Broker** là "bưu điện thông minh" đứng giữa: ban đầu nó chỉ **đổi định dạng message** (từ format người gửi sang format người nhận). Mở rộng ra, broker **ghép nối ứng dụng dựa trên NỘI DUNG message**: app **publish**, app khác **subscribe** theo điều kiện → **Pub/Sub**. Message được giao theo **nội dung**, không theo **địa chỉ**.

**Điều hướng:** [[w7/00-index|🏠 W7]] · [[w7/04-message-oriented-communication/00-index|📂 Message-Oriented]] · ← [[w7/04-message-oriented-communication/01-mom-and-message-queuing|MOM & Queue]] · Next → [[w7/04-message-oriented-communication/03-actor-model|Actor Model]]

> 📄 Slide nguồn: PreClass trang 20–25.

---

## 1. Message Broker — người phiên dịch (slide 20–21)

```mermaid
flowchart LR
    SC["📤 Source client<br/>format XML"] --> QIN[["Queuing layer<br/>(input queues)"]]
    subgraph MB["🏤 Message broker"]
        QIN --> BP["⚙️ Broker program"]
        BP <--> RULES[("📚 DB conversion rules")]
        BP --> QOUT[["Queuing layer<br/>(output queues)"]]
    end
    QOUT --> DC["📥 Destination client<br/>format JSON"]
    style MB fill:#fdebd0,stroke:#e67e22,color:#1a1a1a
    style BP fill:#935116,stroke:#6E2C00,color:#ffffff
```

| Vai trò | Giải thích |
|---|---|
| **Chính** | Biến message từ **format của sender** thành **format của receiver** |
| **Mở rộng** | Ghép nối app dựa trên **message**: app **publish**, app **subscribe** |

> [!tip] Liên hệ Design Pattern
> Broker vừa là [[w5/02-structural-patterns/01-adapter|Adapter]] (đổi format) vừa là [[w5/03-behavioral-patterns/04-mediator|Mediator]] (các app không nói chuyện trực tiếp, chỉ qua trung gian).

---

## 2. Ví dụ MOM: IBM WebSphere MQ (slide 22)

```mermaid
flowchart LR
    subgraph SCL["Sending client"]
        P1["Program"] --> MQI["MQ Interface"] --> ST1["Stub"]
    end
    subgraph QM1["Queue manager A"]
        SS1["Server stub"] --> SQ[["Send queue"]]
        RT1[("Routing table")]
        SQ --> MCA1["MCA"]
    end
    subgraph QM2["Queue manager B"]
        MCA2["MCA"] --> RQ[["Client's receive queue"]]
        RQ --> SS2["Server stub"]
    end
    subgraph RCL["Receiving client"]
        ST2["Stub"] --> P2["Program"]
    end
    ST1 -- "RPC (synchronous)<br/>local network" --> SS1
    MCA1 -- "Message passing (asynchronous)<br/>🌐 internetwork" --> MCA2
    SS2 -- "local network" --> ST2
    style QM1 fill:#eaf2f8,stroke:#3498db,color:#1a1a1a
    style QM2 fill:#eaf2f8,stroke:#3498db,color:#1a1a1a
```

| Thuật ngữ | Nghĩa |
|---|---|
| **Queue manager** | Server quản lý các queue |
| **MCA – Message Channel Agent** | Kiểm tra message, **đóng gói** (wrap) và gửi tới đầu nhận tương ứng |
| **Routing table** | Queue manager đích → đi qua send queue nào |

> [!important] Điểm thú vị
> Client ↔ queue manager **gần nó** dùng **RPC đồng bộ** (mạng LAN, nhanh, tin cậy). Queue manager ↔ queue manager **xa** dùng **message passing bất đồng bộ** (qua internet, có thể chậm/đứt). → Kết hợp cả hai kiểu trong một hệ thống.

### Message Transfer — routing table & alias (slide 23)

Mỗi queue manager (QMA, QMB, QMC, QMD) có:
- **Routing table**: "muốn tới QMC thì đẩy vào send queue SQ1".
- **Alias table**: tên ngắn `LA1` → queue manager thật (vd `LA1 → QMC`), để app không phải biết tên thật.

```mermaid
flowchart LR
    QMA(("QMA")) -- "SQ1" --> QMB(("QMB"))
    QMA -- "SQ2" --> QMD(("QMD"))
    QMB -- "SQ1" --> QMC(("QMC"))
    QMD -- "SQ1" --> QMC
    style QMA fill:#1F618D,stroke:#154360,color:#ffffff
    style QMC fill:#1E8449,stroke:#145A32,color:#ffffff
```
> Message từ QMA tới QMC có thể **đi qua nhiều hop** (QMB) — đây là **overlay network** của các queue manager.

---

## 3. Publish / Subscribe (slide 24–25)

### 3.1 Nguyên lý
- **Producer** *publish* message; **Consumer** *subscribe* điều kiện.
- Message được giao dựa trên **NỘI DUNG** (content-based), **không** phải địa chỉ.
- Phổ biến trong hệ thống **động** (pervasive computing, IoT).

### 3.2 Ví dụ thị trường chứng khoán

Producer publish message:

| Exchange | Type | Security | Price | Volume |
|---|---|---|---|---|
| `"au.asx"` | `"Trade"` | `"BHP"` | `11.80` | `100000` |

```mermaid
flowchart LR
    P["📈 Producer<br/>BHP · 11.80 · 100000"] --> B{{"🏤 Broker<br/>so khớp điều kiện"}}
    B -->|"✅ khớp"| S1["Security == 'BHP'"]
    B -.->|"❌ không khớp"| S2["Exchange == 'nasdaq'"]
    B -.->|"❌ không khớp"| S3["Security == 'BHP' AND Price > 12.50"]
    B -->|"✅ khớp"| S4["Price × Volume > 1 000 000"]
    style B fill:#935116,stroke:#6E2C00,color:#ffffff
    style S1 fill:#1E8449,stroke:#145A32,color:#ffffff
    style S4 fill:#1E8449,stroke:#145A32,color:#ffffff
    style S2 fill:#922B21,stroke:#641E16,color:#ffffff
    style S3 fill:#922B21,stroke:#641E16,color:#ffffff
```

| Subscriber | Điều kiện | Tính | Kết quả |
|---|---|---|---|
| 1 | `Security == "BHP"` | BHP = BHP | ✅ |
| 2 | `Exchange == "nasdaq"` | au.asx ≠ nasdaq | ❌ |
| 3 | `Security == "BHP" and Price > 12.50` | 11.80 > 12.50 sai | ❌ |
| 4 | `Price * Volume > 1000000` | 11.80 × 100 000 = **1 180 000** | ✅ |

> [!tip] Tự kiểm tra
> Nếu giá đổi thành **13.00**, subscriber nào nhận? → **1, 3, 4** (13 × 100 000 = 1 300 000).

### 3.3 Address-based vs Content-based

| | Queue (point-to-point) | Pub/Sub (content-based) |
|---|---|---|
| Gửi tới | **Địa chỉ/tên queue** cụ thể | **Không gửi cho ai cả** — publish nội dung |
| Số người nhận | 1 | 0, 1 hoặc nhiều |
| Sender biết receiver? | Biết queue của receiver | ❌ Không biết |
| Coupling | Thấp | **Rất thấp** |

## 🔗 Liên kết kiến thức
- Pub/Sub ở mức code: [[w5/03-behavioral-patterns/06-observer|Observer]] (subject biết observer) vs Pub/Sub (broker ở giữa)
- Pub/Sub trong phân loại kiến trúc → [[w3/01-architectural-styles/01-overview#5.1. Publish-Subscribe (Xuất bản - Đăng ký)|W3 – Publish-Subscribe]]
- Pub/Sub với Kafka topic → [[w7/07-kafka/05-pub-sub-with-kafka|Pub/Sub with Kafka]]
