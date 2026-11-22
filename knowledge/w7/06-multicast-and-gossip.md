---
tags: [w7, communication, multicast, gossip, p2p]
aliases: [Multicast, Gossip protocol, Epidemic protocol, Overlay network, Anti-entropy]
---
# 🦠 Multicast & Gossip-based Data Dissemination

> [!abstract] TL;DR
> Khi cần gửi dữ liệu cho **rất nhiều node** trong mạng **peer-to-peer**:
> 1. **Application-level multicast**: các node tự xếp thành **overlay network** (cây hoặc lưới) đè lên Internet để chuyển tiếp dữ liệu.
> 2. **Gossip / Epidemic**: **không có ai điều phối**, mỗi node chỉ "kể chuyện" cho vài node ngẫu nhiên → thông tin lan **như dịch bệnh**.

**Điều hướng:** [[w7/00-index|🏠 W7]] · ← [[w7/05-stream-oriented-communication|Stream]] · Next → [[w7/07-kafka/00-index|Kafka]]

> 📄 Slide nguồn: PreClass trang 33–36.

---

## 1. Application-level multicast (slide 33)

- Các node (ứng dụng) tự tổ chức thành **overlay network** — mạng "ảo" nằm **trên** Internet.
- Overlay chịu trách nhiệm **phát tán** thông tin.
- Routing ở tầng network (IP) **độc lập** với overlay → đường đi **có thể không tối ưu**.
- Hai cách tổ chức overlay:

```mermaid
flowchart TB
    subgraph TREE["🌳 Tree overlay"]
        R(("Root")) --> T1(("A")) & T2(("B"))
        T1 --> T3(("C")) & T4(("D"))
        T2 --> T5(("E"))
    end
    subgraph MESH["🕸️ Mesh overlay"]
        M1(("A")) --- M2(("B"))
        M2 --- M3(("C"))
        M3 --- M4(("D"))
        M4 --- M1
        M1 --- M3
    end
    style TREE fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
    style MESH fill:#eaf2f8,stroke:#3498db,color:#1a1a1a
```

| | Tree | Mesh |
|---|---|---|
| Đường đi | Duy nhất giữa 2 node | Nhiều đường |
| Một node chết | Cả nhánh con mất dữ liệu | Có đường khác thay thế |
| Đơn giản | ✅ | ❌ phức tạp hơn |

---

## 2. Overlay vs đường đi thật (slide 34)

Overlay nối **A–B–D–C** (đường đậm). Nhưng **một bước** trên overlay có thể đi qua **nhiều router thật**, với chi phí rất khác nhau:

```mermaid
flowchart LR
    A(("A")) ---|"1"| Ra["Ra"]
    B(("B")) ---|"1"| Rb["Rb"]
    C(("C")) ---|"1"| Rc["Rc"]
    D(("D")) ---|"1"| Rd["Rd"]
    Ra ---|"7"| Rb
    Ra ---|"50"| Rc
    Rb ---|"40"| Rd
    Rc ---|"5"| Rd
    style A fill:#1F618D,stroke:#154360,color:#ffffff
    style B fill:#1F618D,stroke:#154360,color:#ffffff
    style C fill:#1F618D,stroke:#154360,color:#ffffff
    style D fill:#1F618D,stroke:#154360,color:#ffffff
```

> [!example] Tính thử
> Overlay link **B → D** thật ra đi `B → Rb → Rd → D` = 1 + **40** + 1 = **42**. Trong khi A và B rất gần nhau (1 + 7 + 1 = 9).
> → Overlay "nhìn thì gần" nhưng tầng mạng có thể rất xa. Đó là ý "*communication may not be optimal*".

---

## 3. Gossip-based (Epidemic) dissemination (slide 35)

| Thuật ngữ (ẩn dụ dịch bệnh) | Nghĩa |
|---|---|
| **Infected** (nhiễm) | Node **có** dữ liệu mới và **muốn lan truyền** |
| **Susceptible** (dễ nhiễm) | Node **chưa thấy** dữ liệu này |
| *(thêm, ngoài slide)* **Removed** | Node có dữ liệu nhưng không lan truyền nữa |

- **Không có thành phần trung tâm** điều phối.
- Mỗi node chỉ dùng **thông tin cục bộ** (biết vài hàng xóm).

```mermaid
flowchart LR
    subgraph R0["Vòng 0"]
        a0(("🦠"))
    end
    subgraph R1["Vòng 1"]
        a1(("🦠")) --> b1(("🦠"))
    end
    subgraph R2["Vòng 2"]
        a2(("🦠")) --> c2(("🦠"))
        b2(("🦠")) --> d2(("🦠"))
    end
    R0 --> R1 --> R2
    style a0 fill:#922B21,stroke:#641E16,color:#ffffff
    style a1 fill:#922B21,stroke:#641E16,color:#ffffff
    style b1 fill:#922B21,stroke:#641E16,color:#ffffff
    style a2 fill:#922B21,stroke:#641E16,color:#ffffff
    style b2 fill:#922B21,stroke:#641E16,color:#ffffff
    style c2 fill:#922B21,stroke:#641E16,color:#ffffff
    style d2 fill:#922B21,stroke:#641E16,color:#ffffff
```

### Lan truyền nhanh cỡ nào?

```chart
type: line
labels: [0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10]
series:
  - title: Số node đã nhiễm (mô hình lý tưởng, mỗi vòng nhân đôi, tối đa 1000)
    data: [1, 2, 4, 8, 16, 32, 64, 128, 256, 512, 1000]
width: 75%
beginAtZero: true
```
> Mô hình lý tưởng: số node có tin **nhân đôi mỗi vòng**, nên ~**log₂(N)** vòng là phủ cả mạng (1000 node ≈ 10 vòng). Thực tế chậm hơn ở cuối vì node hay chọn trúng node đã có tin.

---

## 4. Anti-entropy propagation model (slide 36)

Node **P** chọn ngẫu nhiên node **Q**, rồi trao đổi cập nhật theo 1 trong 3 cách:

```mermaid
sequenceDiagram
    participant P
    participant Q
    rect rgba(41, 128, 185, 0.15)
    Note over P,Q: ① PUSH — P chỉ đẩy update của mình
    P->>Q: updates của P
    end
    rect rgba(39, 174, 96, 0.15)
    Note over P,Q: ② PULL — P chỉ kéo update mới từ Q
    P->>Q: "có gì mới không?"
    Q-->>P: updates của Q
    end
    rect rgba(142, 68, 173, 0.15)
    Note over P,Q: ③ PUSH-PULL — trao đổi hai chiều
    P->>Q: updates của P
    Q-->>P: updates của Q
    end
```

| Cách | Mạnh khi | Yếu khi |
|---|---|---|
| **Push** | **Ít** node có tin (đầu đợt lan) | Cuối đợt: đẩy trúng node đã có tin, phí công |
| **Pull** | **Nhiều** node có tin (cuối đợt) — node chưa có tin chủ động hỏi | Đầu đợt: hỏi mãi không ai có |
| **Push-pull** | Nhanh nhất, kết hợp cả hai | Tốn băng thông hơn |

> [!note] Gossiping protocol
> Là một biến thể của anti-entropy: node vừa nhận tin "nóng" sẽ **kể lại** cho node khác; khi kể trúng node đã biết, nó **giảm hứng thú** (có xác suất ngừng lan truyền).

> [!example] Ứng dụng thực tế
> Cassandra, Amazon DynamoDB dùng gossip để các node biết trạng thái của nhau; Consul/Serf dùng gossip cho membership & failure detection.

## 🔗 Liên kết kiến thức
- Phong cách Peer-to-peer & DHT → [[w3/01-architectural-styles/01-overview#6. Kiến trúc Mạng ngang hàng (Peer-to-Peer Style - P2P)|W3 – P2P]]
- Overlay network của các queue manager → [[w7/04-message-oriented-communication/02-message-brokers-and-pub-sub|Brokers]]
- Service Discovery cũng có thể dùng gossip để cập nhật danh sách node → [[w6/03-service-discovery-pattern/00-index|W6 – Service Discovery]]
