---
tags: [w9, cloud, characteristics]
aliases: [Cloud Definition, Essential Characteristics, Cloud Benefits, Cloud Tradeoffs, Vendor Lock-in]
---
# 📜 Cloud Computing — Định nghĩa, 5 đặc tính, Lợi ích & Đánh đổi

> [!abstract] TL;DR
> - **Cloud** = tài nguyên máy tính (lưu trữ, sức tính toán) **sẵn có theo nhu cầu**, người dùng **không phải tự quản lý trực tiếp**.
> - **5 đặc tính bắt buộc**: On-demand self-service · Broad network access · Resource pooling · Rapid elasticity · Measured service.
> - **Lợi ích**: Agility, Scalability, Cost, Reliability, Security. **Đánh đổi**: Vendor lock-in, Limited control, có thể bị gián đoạn, tuân thủ bảo mật dữ liệu, quản lý chi phí.

**Điều hướng:** [[w9/03-cloud-computing/00-index|📂 Cloud Computing]] · ← [[w9/03-cloud-computing/01-cloud-precursors|Precursors]] · Next → [[w9/03-cloud-computing/03-cloud-architecture-and-service-models|Architecture & Service Models]]

> 📄 Slide nguồn: In-class trang 13–17 (Pre-class trang 11–13).

---

## 1. Định nghĩa (slide 13)

Slide đưa ra **hai định nghĩa nhanh**:

> 1. *The **on-demand availability** of computer system resources, data storage and computing power, **without direct active management by the user**.*
> 2. *Paradigm for enabling **network access** to a **scalable and elastic pool** of shareable physical or virtual resources with **on-demand self-service** provisioning and administration.*

và một câu phân biệt quan trọng:

> *Cloud **emphasizes more on the underlying architecture** in which the services are designed, built, deployed and run.*

Nghĩa là: Utility computing nhấn vào **cách bán**, còn Cloud nhấn vào **kiến trúc** để xây và chạy dịch vụ (vì vậy nó nằm trong môn System Architecture).

> [!example] Ví dụ đời thường: co-working space
> - **Tự xây tòa nhà** (on-premise): mua đất, xây, sửa điện nước, thuê bảo vệ. Muốn mở rộng thì phải xây thêm, mất cả năm.
> - **Thuê co-working** (cloud): đăng ký trên app là có bàn ngay, cần thêm 10 bàn thì bấm thêm, hết dự án thì trả lại; tòa nhà, điện nước do bên cho thuê lo.

---

## 2. Năm đặc tính bắt buộc (slide 14–15)

```mermaid
flowchart TB
    C(("☁️ Cloud"))
    C --> A["1️⃣ On-demand<br/>self-service"]
    C --> B["2️⃣ Broad<br/>network access"]
    C --> RP["3️⃣ Resource<br/>pooling"]
    C --> E["4️⃣ Rapid<br/>elasticity"]
    C --> M["5️⃣ Measured<br/>service"]
    style C fill:#117A65,stroke:#0B5345,color:#ffffff
    style A fill:#d6eaf8,stroke:#2980b9,color:#1a1a1a
    style B fill:#d6eaf8,stroke:#2980b9,color:#1a1a1a
    style RP fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
    style E fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
    style M fill:#fdebd0,stroke:#e67e22,color:#1a1a1a
```

| # | Đặc tính | Slide nói | Giải thích | Ví dụ |
|---|---|---|---|---|
| 1 | **On-demand self-service** | Consumers can provision computing capabilities **without human interaction** | Tự tạo tài nguyên, không cần email hay gọi điện cho nhà cung cấp | Bấm "Launch instance" trên AWS Console, 1 phút sau có máy |
| 2 | **Broad network access** | Capabilities are available over the network through **standard mechanisms** | Truy cập qua mạng bằng chuẩn chung, từ mọi thiết bị | Dùng qua trình duyệt, CLI, REST API, từ laptop hay điện thoại |
| 3 | **Resource pooling** | Resources are **pooled to serve multiple consumers**. **Location independence** [performance/security] | Một pool tài nguyên lớn chia cho nhiều khách (multi-tenant). Khách **không biết chính xác** máy mình nằm ở đâu | VM của bạn và VM của công ty khác có thể chạy chung một máy vật lý |
| 4 | **Rapid elasticity** | Resources can be **easily added and removed** | Co giãn nhanh theo tải | Black Friday tự tăng từ 2 lên 20 server, hết đợt thì về 2 |
| 5 | **Measured service** | **Metering** of storage, processing, bandwidth, etc. | Đo chính xác mức dùng để tính tiền và giám sát | Hóa đơn ghi: 720 giờ CPU, 50 GB lưu trữ, 1 TB băng thông |

> [!warning] "Location independence" không có nghĩa là không chọn được vị trí
> Ghi chú `[performance/security]` trong slide nhắc rằng vị trí vẫn quan trọng: bạn thường chọn được **region** (vd Singapore) để giảm độ trễ hoặc tuân thủ luật dữ liệu, chỉ là không biết **máy vật lý cụ thể** nào.

> [!tip] Mẹo nhớ 5 đặc tính *(ngoài slide)*
> "**Tự** bấm, qua **mạng**, dùng **chung**, **co giãn**, **đo đếm**."

---

## 3. Lợi ích (slide 16)

| Lợi ích | Ghi chú trong slide | Giải thích |
|---|---|---|
| **Agility** | quickly respond to changes | Thử ý tưởng mới nhanh; dựng môi trường trong vài phút thay vì vài tuần mua máy |
| **Scalability** | resources can be added, peak load | Chịu được tải đỉnh mà không phải mua sẵn máy cho lúc cao điểm |
| **Cost** | resources can be released; **multi-tenancy (amortization)** | Không dùng thì trả lại. Nhiều khách chia nhau chi phí hạ tầng (khấu hao chung) |
| **Reliability** | different sites, experts in control | Dữ liệu nhân bản ở nhiều data center; đội chuyên gia vận hành |
| **Security** | works both ways (Pre-class) | Nhà cung cấp có đội bảo mật giỏi, **nhưng** dữ liệu nằm trên máy người khác: con dao hai lưỡi |

---

## 4. Đánh đổi (slide 17)

| Đánh đổi | Nghĩa | Ví dụ |
|---|---|---|
| **Vendor lock-in** | **Phụ thuộc** vào nhà cung cấp; chuyển đi rất tốn kém | Dùng DynamoDB, Lambda, SQS của AWS thì chuyển sang Azure phải viết lại nhiều phần |
| **Limited control** | Không kiểm soát được phần cứng, mạng, lịch bảo trì | Không thể tự nâng cấp kernel trên dịch vụ PaaS |
| **Plausibility of unavailability** | Nhà cung cấp **cũng có thể sập** | Sự cố một region AWS làm nhiều website lớn ngừng hoạt động nhiều giờ *(ngoài slide)* |
| **Data protection & security compliance** | Phải tuân thủ luật về nơi lưu và cách bảo vệ dữ liệu | Dữ liệu y tế, ngân hàng có thể bị yêu cầu lưu trong nước |
| **Cost management** | Dễ dùng nên dễ **tiêu quá tay** | Quên tắt máy GPU sau khi test, cuối tháng nhận hóa đơn lớn |

> [!danger] Vendor lock-in là câu hỏi kiến trúc, không chỉ là chuyện tiền
> Khi vẽ kiến trúc, mỗi lần chọn một **dịch vụ độc quyền** (managed service riêng của một cloud) là đang đổi **tốc độ phát triển** lấy **sự phụ thuộc**. Cách giảm *(ngoài slide)*: dùng công nghệ mở chạy được ở mọi nơi (Docker, Kubernetes, PostgreSQL, Kafka), và đặt một lớp abstraction (vd [[w5/02-structural-patterns/01-adapter|Adapter]]) trước các dịch vụ đặc thù.

### Cân nhắc nhanh: On-premise vs Cloud *(ngoài slide, thang 1–5, minh họa định tính)*

```chart
type: radar
labels: [Tốc độ triển khai, Co giãn, Chi phí ban đầu thấp, Kiểm soát, Độc lập nhà cung cấp]
series:
  - title: On-premise
    data: [1, 2, 1, 5, 5]
  - title: Public Cloud
    data: [5, 5, 5, 2, 2]
width: 60%
beginAtZero: true
```

> Đọc chart: cloud thắng rõ ở **tốc độ, co giãn, chi phí đầu tư ban đầu**; on-premise thắng ở **kiểm soát** và **không bị khóa vào nhà cung cấp**. Đây đúng là phần "Benefits vs Tradeoff" của slide.

## 🔗 Liên kết kiến thức
- Cloud được tổ chức và bán dưới dạng gì → [[w9/03-cloud-computing/03-cloud-architecture-and-service-models|Architecture & Service Models]]
- Rapid elasticity cần ứng dụng **stateless** để scale ngang → [[w9/04-rest-architecture|REST – Stateless]]
- Tự động scale container → [[w11/00-index|W11 – Kubernetes]]
