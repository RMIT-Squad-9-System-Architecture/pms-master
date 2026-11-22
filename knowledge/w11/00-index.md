---
tags: [moc, w11, docker, kubernetes, communication]
aliases: [W11 Index, Week 11 - Communication Docker Kubernetes]
---
# 🗂️ Week 11 — Communication, Docker Deployment & Kubernetes (Mục lục)

> [!abstract] Tuần này học gì?
> W11 trả lời câu hỏi: **"Code chạy được trên máy mình rồi, giờ đưa lên server và vận hành nhiều service thế nào?"**
> - Phần đầu **ôn lại Communication**: OSI, 6 kiểu sync/async, RPC. Nội dung trùng với W7.
> - **Docker** đóng gói app cùng môi trường để *chạy ở đâu cũng giống nhau*.
> - **Docker Compose** chạy nhiều container trên **một máy**.
> - **Kubernetes (K8s)** điều phối container trên **nhiều máy**: cân bằng tải, tự restart, scale.

**Điều hướng:** ⬆ [[00-index|🏠 Vault Home]] · ← [[w9/00-index|W9]]

> 📄 Slide nguồn: `learning-materials/w11/11.1 Communication - Docker - Kubernetes.pdf` (38 trang).

---

## 📚 Danh sách (đọc theo thứ tự)

| # | Note | Trả lời câu hỏi | Slide |
|---|---|---|---|
| 01 | [[w11/01-overview\|📋 Overview — cheat sheet]] | Toàn bộ tuần tóm trong 1 trang | cả bài |
| 02 | [[w11/02-communication-recap\|📡 Communication Recap]] | Ôn OSI, 6 kiểu giao tiếp, RPC + 2 câu trắc nghiệm | p.2–13 |
| 03 | [[w11/03-docker/00-index\|📂 Docker]] | Vì sao cần Docker? Image/Container/Dockerfile, bẫy `localhost`, Docker Compose | p.14–34 |
| 04 | [[w11/04-kubernetes\|☸️ Kubernetes]] | Nhiều máy, mỗi máy nhiều container thì quản lý thế nào? | p.35–38 |

## 🧭 Bản đồ kiến thức — "từ code tới cluster"

```mermaid
flowchart LR
    CODE["💻 Source code<br/>Spring Boot / React"] -->|"Dockerfile<br/>docker build"| IMG["📦 Docker Image<br/>(khuôn)"]
    IMG -->|"docker run"| CON["🧱 Container<br/>(bánh)"]
    CON -->|"nhiều container<br/>1 máy"| DC["🎼 Docker Compose"]
    DC -->|"nhiều máy<br/>nhiều container"| K8S["☸️ Kubernetes<br/>Cluster"]
    style CODE fill:#d6eaf8,stroke:#2980b9,color:#1a1a1a
    style IMG fill:#1F618D,stroke:#154360,color:#ffffff
    style CON fill:#117A65,stroke:#0B5345,color:#ffffff
    style DC fill:#935116,stroke:#7E5109,color:#ffffff
    style K8S fill:#6C3483,stroke:#4A235A,color:#ffffff
```

## 🧗 Lộ trình học đề xuất

```mermaid
flowchart TB
    A["02 · Ôn Communication<br/>(nếu đã học W7 → đọc lướt)"] --> B["03.01 · Vì sao Docker?<br/>compatibility + deployment"]
    B --> C["03.02 · Image / Container<br/>Dockerfile + lệnh"]
    C --> D["03.03 · ⚠️ Bẫy localhost"]
    D --> E["03.04 · Docker Compose"]
    E --> F["04 · Kubernetes"]
    style A fill:#fdebd0,stroke:#e67e22,color:#1a1a1a
    style D fill:#fdedec,stroke:#e74c3c,color:#1a1a1a
    style F fill:#1E8449,stroke:#145A32,color:#ffffff
```

> [!tip] Nhớ cả tuần bằng 3 hình ảnh
> - 📦 **Docker Image** = **khuôn bánh**. **Container** = **cái bánh** đúc từ khuôn, một khuôn đúc được nhiều bánh.
> - 🎼 **Docker Compose** = **bản nhạc tổng phổ**: một file chỉ huy cả dàn nhạc (FE, BE, DB, Redis) trên **một sân khấu** (một máy).
> - ☸️ **Kubernetes** = **ban tổ chức lưu diễn**: điều phối nhiều sân khấu (nhiều máy), ai ốm thì gọi người thay, khán giả đông thì thêm ca diễn.

## 🔗 Liên kết chéo
- Toàn bộ lý thuyết Communication → [[w7/00-index|W7 – Communication & Kafka]]
- Virtual Machine, Cloud (IaaS/PaaS/SaaS) → [[w9/00-index|W9 – Cloud & REST]]
- Service Discovery / Load Balancing (K8s làm sẵn) → [[w6/00-index|W6 – API Gateway & Service Discovery]]
- Resilience, Circuit Breaker → [[w8/00-index|W8 – Microservice Design Patterns]]
