---
tags: [w9, cloud, grid-computing, utility-computing]
aliases: [Cloud Precursors, Grid Computing, Utility Computing]
---
# ⚡ Cloud Precursors — Grid Computing & Utility Computing

> [!abstract] TL;DR
> Cloud không tự nhiên xuất hiện. Nó thừa hưởng từ hai ý tưởng:
> - **Grid computing**: **gộp tài nguyên** của nhiều tổ chức, nhiều địa điểm để cùng làm **một việc lớn** (tạo "siêu máy tính"). Cloud lấy ý tưởng **gom tài nguyên thành một pool**.
> - **Utility computing**: **tính tiền như điện nước**, dùng bao nhiêu trả bấy nhiêu, cấp phát theo nhu cầu. Cloud lấy ý tưởng **mô hình kinh doanh pay-as-you-go**.

**Điều hướng:** [[w9/03-cloud-computing/00-index|📂 Cloud Computing]] · Next → [[w9/03-cloud-computing/02-cloud-definition-and-characteristics|Definition & Characteristics]]

> 📄 Slide nguồn: In-class trang 10–12 (Pre-class trang 9–10).

---

## 1. Grid Computing (slide 10)

> *Combining computing resources from **multiple administrative domains** at **different geographical locations** to achieve a **common goal**. Usually used to create "super computers" working on specific **parallel computation tasks**.*

Giải thích từng ý:

| Cụm từ | Nghĩa |
|---|---|
| Multiple administrative domains | Máy thuộc **nhiều tổ chức khác nhau** (trường A, viện B, công ty C), mỗi bên tự quản lý máy của mình |
| Different geographical locations | Máy nằm ở **nhiều nơi** trên thế giới |
| Common goal | Tất cả cùng làm **một bài toán chung** |
| Parallel computation | Bài toán được **chia nhỏ** cho các máy chạy song song |

```mermaid
flowchart TB
    T["🧮 Bài toán lớn<br/>(mô phỏng khí hậu)"] --> S{"✂️ Chia nhỏ"}
    S --> D1["🏫 Đại học A<br/>(Úc)"]
    S --> D2["🔬 Viện B<br/>(Đức)"]
    S --> D3["🏢 Công ty C<br/>(Mỹ)"]
    D1 --> R["📊 Gộp kết quả"]
    D2 --> R
    D3 --> R
    style T fill:#1F618D,stroke:#154360,color:#ffffff
    style R fill:#1E8449,stroke:#145A32,color:#ffffff
```

### Kiến trúc phân tầng của grid (hình trong slide)

Slide có hình "*A layered architecture for grid computing systems*". Theo sách Distributed Systems (Tanenbaum & van Steen) *(ngoài slide, bổ sung để đọc hiểu hình)*, các tầng gồm:

| Tầng | Vai trò |
|---|---|
| **Applications** | Ứng dụng dùng grid |
| **Collective layer** | Phối hợp **nhiều** tài nguyên (tìm kiếm, lập lịch, nhân bản dữ liệu) |
| **Connectivity layer** + **Resource layer** | Giao tiếp an toàn; quản lý **một** tài nguyên đơn lẻ |
| **Fabric layer** | Tài nguyên vật lý tại từng site (CPU, ổ đĩa) |

> [!example] Ví dụ thực tế *(ngoài slide)*
> **SETI@home** / **Folding@home**: hàng triệu máy tính cá nhân trên thế giới cho mượn CPU lúc rảnh để cùng phân tích tín hiệu vũ trụ hoặc mô phỏng protein. Hay **CERN Worldwide LHC Computing Grid** để xử lý dữ liệu máy gia tốc hạt.

---

## 2. Utility Computing (slide 11–12)

> *Combines computation, storage, and services **metered like utilities**. Makes computing resources and infrastructure management available to the customer **as needed**.*

| Ý trong slide | Giải thích |
|---|---|
| Metered like utilities | **Đo đếm và tính tiền** như điện, nước, gas |
| Available as needed | Cần thì cấp, không cần thì trả lại |
| Emphasizes the **business model** | Trọng tâm là **cách bán**, không phải công nghệ |
| Envisions some forms of **virtualization** | Dùng ảo hóa để chia tài nguyên linh hoạt, tăng độ sẵn có |
| Another type of "**on-demand computing**" | Một dạng tính toán theo nhu cầu |

Slide in-class trang 12 có thêm minh họa **"Budget Threshold"**: người dùng đặt **ngưỡng ngân sách**, hệ thống cấp tài nguyên theo nhu cầu nhưng **không vượt** mức chi đã định.

> [!example] Ví dụ đời thường: hóa đơn tiền điện
> Bạn không mua cả nhà máy điện. Bạn cắm phích vào ổ, dùng bao nhiêu thì đồng hồ đo bấy nhiêu, cuối tháng trả tiền. Utility computing áp dụng đúng ý đó cho CPU, RAM, ổ đĩa.

---

## 3. Từ hai tiền thân đến Cloud

```mermaid
flowchart LR
    G["⚡ Grid<br/>Ý tưởng: GOM tài nguyên<br/>thành một pool chung"] --> C["☁️ Cloud Computing"]
    U["💡 Utility<br/>Ý tưởng: TÍNH TIỀN<br/>theo mức dùng"] --> C
    V["🖥️ Virtualization<br/>Công cụ: chia tài nguyên<br/>linh hoạt"] --> C
    style C fill:#117A65,stroke:#0B5345,color:#ffffff
    style G fill:#d6eaf8,stroke:#2980b9,color:#1a1a1a
    style U fill:#fdebd0,stroke:#e67e22,color:#1a1a1a
    style V fill:#f4ecf7,stroke:#8e44ad,color:#1a1a1a
```

| Tiêu chí | Grid | Utility | Cloud |
|---|---|---|---|
| Trọng tâm | Công nghệ chia việc song song | Mô hình kinh doanh | **Kiến trúc** để thiết kế, triển khai, vận hành dịch vụ |
| Ai sở hữu tài nguyên | Nhiều tổ chức | Nhà cung cấp | Nhà cung cấp |
| Dùng cho | Bài toán khoa học lớn | Thuê tài nguyên | Mọi loại ứng dụng |

> [!warning] Đừng nhầm Grid với Cloud
> Grid thường phục vụ **một bài toán lớn** bằng cách gộp nhiều máy. Cloud thì ngược lại: **một pool lớn** phục vụ **rất nhiều khách hàng nhỏ** cùng lúc (multi-tenant).

## 🔗 Liên kết kiến thức
- Định nghĩa đầy đủ của cloud → [[w9/03-cloud-computing/02-cloud-definition-and-characteristics|Definition & Characteristics]]
- Ảo hóa là công cụ nền → [[w9/02-virtualization|Virtualization]]
