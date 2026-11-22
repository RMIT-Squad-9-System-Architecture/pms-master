---
tags: [w9, cloud, rest, redis, cheat-sheet]
aliases: [W9 Overview, Cloud REST Redis Cheat Sheet]
---
# ☁️ Week 9 — Overview (Cheat sheet cả tuần)

> [!abstract] TL;DR
> - **Virtualization** cho phép một máy vật lý giả lập nhiều "máy", và đây là **nền móng** của cloud.
> - **Cloud computing** = thuê tài nguyên (máy chủ, lưu trữ, sức tính toán) **theo nhu cầu**, tự phục vụ, co giãn nhanh, trả tiền theo mức dùng. Có 3 mô hình dịch vụ: **IaaS → PaaS → SaaS** (càng lên cao càng ít tự quản lý).
> - **REST** = phong cách kiến trúc trên HTTP: **client/server, stateless, cache, layered, uniform interface**. Nhược điểm: **over-fetching / under-fetching**, nên có **GraphQL**.
> - **Redis** = key-value store **trong RAM**, single-thread, rất nhanh, thường dùng làm **cache**.

**Điều hướng:** [[w9/00-index|🏠 W9 Index]] · Next → [[w9/02-virtualization|Virtualization]]

---

## 1. Virtualization (In-class p.3–9)

| Khái niệm | Một câu |
|---|---|
| **Interface** | "Ranh giới" mà phần trên gọi xuống phần dưới (lệnh máy, system call, API) |
| **Virtualization** | Giả lập interface của hệ thống A **trên** hệ thống B, để chương trình tưởng mình đang chạy trên A |
| **Process VM** | Ảo hóa ở mức **runtime** cho **một tiến trình** (vd JVM) |
| **VMM / Hypervisor** | Ảo hóa **cả phần cứng**, chạy được **nhiều hệ điều hành** (vd VMware, KVM) |

> Chi tiết → [[w9/02-virtualization|Virtualization]]

## 2. Cloud Computing (In-class p.10–20)

```mermaid
flowchart LR
    G["⚡ Grid Computing<br/>gộp máy nhiều nơi<br/>làm 1 việc chung"] --> C["☁️ Cloud Computing"]
    U["💡 Utility Computing<br/>tính tiền như điện, nước"] --> C
    C --> I["IaaS<br/>thuê máy ảo<br/>(EC2)"]
    C --> P["PaaS<br/>thuê môi trường chạy<br/>(App Engine)"]
    C --> S["SaaS<br/>thuê phần mềm<br/>(Google Docs)"]
    style C fill:#117A65,stroke:#0B5345,color:#ffffff
    style I fill:#d6eaf8,stroke:#2980b9,color:#1a1a1a
    style P fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
    style S fill:#fdebd0,stroke:#e67e22,color:#1a1a1a
```

| 5 đặc tính bắt buộc | Nghĩa |
|---|---|
| On-demand self-service | Tự bấm tạo tài nguyên, không cần gọi ai |
| Broad network access | Dùng qua mạng bằng chuẩn chung (HTTP, API) |
| Resource pooling | Tài nguyên dùng chung cho nhiều khách (multi-tenant) |
| Rapid elasticity | Thêm/bớt tài nguyên rất nhanh |
| Measured service | Đo đếm mức dùng và tính tiền |

**Lợi ích:** Agility, Scalability, Cost, Reliability, Security · **Đánh đổi:** Vendor lock-in, Limited control, khả năng bị gián đoạn, tuân thủ bảo mật dữ liệu, quản lý chi phí.

> Chi tiết → [[w9/03-cloud-computing/00-index|Cloud Computing]]

## 3. REST Architecture (In-class p.21–26)

| Ràng buộc | Ý chính |
|---|---|
| Client/Server | Hai bên **phát triển độc lập**, client chỉ cần biết **URI** |
| Stateless | Server **không giữ session**, mỗi request tự đủ thông tin nên **dễ scale** |
| Cache | Response có thể được cache |
| Layered system | API ở server A, data ở server B, auth ở server C |
| Representation oriented | Cùng resource, trả về JSON hoặc XML tùy client |
| Uniform interface | URI + GET/POST/PUT/DELETE + **HATEOAS** (response có link tới bước tiếp theo) |

**Đánh đổi:** cấu trúc dữ liệu cố định · **over-fetching** (lấy thừa) · **under-fetching** (phải gọi nhiều lần). GraphQL giải quyết các vấn đề này.

> Chi tiết → [[w9/04-rest-architecture|REST Architecture]]

## 4. Caching & Redis (In-class p.27–29 + Redis deck)

```mermaid
flowchart LR
    APP["⚙️ Service"] -->|"1. hỏi cache"| R[("⚡ Redis<br/>RAM")]
    R -->|"HIT: trả ngay"| APP
    APP -->|"2. MISS: hỏi DB"| DB[("🐢 Database<br/>đĩa")]
    DB --> APP
    APP -->|"3. ghi lại vào cache"| R
    style R fill:#922B21,stroke:#641E16,color:#ffffff
    style DB fill:#d6eaf8,stroke:#2980b9,color:#1a1a1a
```

| Chủ đề | Ý chính |
|---|---|
| Cache | Lớp lưu trữ tốc độ cao, giữ **một phần** dữ liệu, **tạm thời** (transient), nhanh hơn query DB |
| Data model | Key → String / Hash / List / Set / Sorted Set |
| Kiến trúc | Database trong RAM, **single-thread event loop** (không cần lock) |
| Persistence | **RDB** (snapshot định kỳ) · **AOF** (ghi log mỗi lần write) |
| Replication | Cây master → slave, ghi lan **xuống** dưới, **bất đồng bộ** |
| CAP | Tùy cấu hình: chọn C&A, C&P hoặc A&P |

> Chi tiết → [[w9/05-caching-and-redis/00-index|Caching & Redis]]

---

## 5. Tổng kết bằng mindmap

```mermaid
%%{init: {"theme": "base", "themeVariables": {"git0": "#2C3E50", "gitBranchLabel0": "#ffffff", "cScale0": "#1F618D", "cScaleLabel0": "#ffffff", "cScale1": "#1E8449", "cScaleLabel1": "#ffffff", "cScale2": "#935116", "cScaleLabel2": "#ffffff", "cScale3": "#922B21", "cScaleLabel3": "#ffffff", "cScale4": "#6C3483", "cScaleLabel4": "#ffffff", "cScale5": "#117A65", "cScaleLabel5": "#ffffff", "cScale6": "#A04000", "cScaleLabel6": "#ffffff", "cScale7": "#1A5276", "cScaleLabel7": "#ffffff", "cScale8": "#7D6608", "cScaleLabel8": "#ffffff", "cScale9": "#4A235A", "cScaleLabel9": "#ffffff", "cScale10": "#0E6655", "cScaleLabel10": "#ffffff", "cScale11": "#2C3E50", "cScaleLabel11": "#ffffff"}}}%%
mindmap
  root((W9))
    Virtualization
      4 mức interface
      Process VM
      VMM Hypervisor
    Cloud
      Grid và Utility
      5 đặc tính
      IaaS PaaS SaaS
      Vendor lock-in
    REST
      Stateless
      Uniform interface
      HATEOAS
      Over và Under fetching
    Redis
      In-memory
      5 kiểu dữ liệu
      RDB và AOF
      Replication tree
      CAP
```

> [!warning] Câu hỏi thi hay gặp
> - "Vì sao REST **stateless** lại dễ scale?" → vì request nào cũng tự đủ thông tin, nên **bất kỳ instance nào** cũng xử lý được và load balancer có thể chia tải tự do.
> - "SaaS/PaaS/IaaS: ai quản lý cái gì?" → xem bảng trách nhiệm ở [[w9/03-cloud-computing/03-cloud-architecture-and-service-models|Service Models]].
> - "Redis có mất dữ liệu khi tắt máy không?" → có thể, tùy cấu hình **RDB/AOF** và lịch `fsync`.

## 🔗 Liên kết kiến thức
- Docker là ảo hóa ở mức hệ điều hành → [[w11/03-docker/00-index|W11 – Docker]]
- REST là Transient Sync → [[w7/02-types-of-communications/00-index|W7 – Types of Communication]]
