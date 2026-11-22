---
tags: [w11, docker, kubernetes, cheat-sheet]
aliases: [W11 Overview, Docker Kubernetes Cheat Sheet]
---
# 📋 Week 11 — Overview (Cheat sheet cả tuần)

> [!abstract] TL;DR
> - **Communication:** ôn lại W7 gồm OSI, 6 kiểu (a→f) và RPC (stub, async RPC).
> - **Docker** đóng gói app cùng môi trường thành **image**, image chạy thành **container**, chạy giống nhau trên mọi máy.
> - **Docker Compose** chạy nhiều container bằng **một file YAML** trên **một máy**.
> - **Kubernetes** điều phối container trên **nhiều máy**: load balancing, service discovery, tự restart, scale ngang.

**Điều hướng:** [[w11/00-index|🏠 W11 Index]] · Next → [[w11/02-communication-recap|Communication Recap]]

---

## 1. Ba tầng "đóng gói & vận hành"

```mermaid
flowchart TB
    subgraph L1["Tầng 1 — Docker (1 container)"]
        D1["Dockerfile → Image → Container"]
    end
    subgraph L2["Tầng 2 — Docker Compose (N container, 1 máy)"]
        D2["docker-compose.yml<br/>FE + BE + DB + Redis<br/>chung 1 Docker network"]
    end
    subgraph L3["Tầng 3 — Kubernetes (N container, M máy)"]
        D3["Control Plane điều khiển các Node<br/>LB · Discovery · Auto-restart · Scale"]
    end
    L1 --> L2 --> L3
    style L1 fill:#d6eaf8,stroke:#2980b9,color:#1a1a1a
    style L2 fill:#fdebd0,stroke:#e67e22,color:#1a1a1a
    style L3 fill:#f4ecf7,stroke:#8e44ad,color:#1a1a1a
```

| Tầng | Vấn đề giải quyết | Công cụ | Slide |
|---|---|---|---|
| 1 | "Máy tôi chạy được, máy bạn thì không" | **Docker** | p.14–31 |
| 2 | "20 Dockerfile, không muốn chạy tay từng cái" | **Docker Compose** | p.32–34 |
| 3 | "20 máy, mỗi máy nhiều container" | **Kubernetes** | p.35–38 |

## 2. Communication (ôn tập) — p.2–13

| Ý | Tóm tắt | Chi tiết |
|---|---|---|
| Vì sao học | Kiến trúc là chuyện các process giao tiếp, dựa trên trao đổi message | [[w7/01-overview\|W7 Overview]] |
| OSI | 7 tầng giao thức | [[w7/02-types-of-communications/01-osi-models\|OSI]] |
| 6 kiểu a→f | Persistent/Transient × Async/Sync (receipt, delivery, response-based) | [[w7/02-types-of-communications/00-index\|Types]] |
| RPC | Gọi hàm từ xa qua client stub / server stub; có biến thể Async RPC | [[w7/03-rpc\|RPC]] |

## 3. Docker — từ khóa phải nhớ

| Khái niệm | Một câu | Lệnh |
|---|---|---|
| **Dockerfile** | Công thức để đóng gói app | `FROM`, `ENV`, `ARG`, `COPY`, `ENTRYPOINT` |
| **Image** | Template (khuôn) gồm app + môi trường chạy | `docker build . -t name`, `docker pull mysql:latest` |
| **Container** | Instance đang chạy của image (bánh) | `docker run --name ... -p 3306:3306 -d mysql` |
| **exec** | Chạy lệnh *bên trong* container | `docker exec -it mysql-container mysql -u root -p` |
| **restart** | Chính sách tự khởi động lại | `--restart no / always / on-failure / unless-stopped` |
| **Compose** | Định nghĩa nhiều container trong 1 file | `docker-compose up --build -d` |

> [!danger] Bẫy `localhost` (p.28–31)
> - **Backend trong container:** `localhost` là **chính container đó**, không phải máy host. Gọi DB bằng `localhost:3306` sẽ fail.
> - **Frontend (React) trong container:** code chạy trên **trình duyệt của người dùng**, nên `localhost` vẫn là **máy host**.
> Chi tiết → [[w11/03-docker/03-localhost-pitfalls|Localhost Pitfalls]]

## 4. Kubernetes — 5 khả năng (p.36)

```mermaid
%%{init: {"theme": "base", "themeVariables": {"git0": "#2C3E50", "gitBranchLabel0": "#ffffff", "cScale0": "#1F618D", "cScaleLabel0": "#ffffff", "cScale1": "#1E8449", "cScaleLabel1": "#ffffff", "cScale2": "#935116", "cScaleLabel2": "#ffffff", "cScale3": "#922B21", "cScaleLabel3": "#ffffff", "cScale4": "#6C3483", "cScaleLabel4": "#ffffff", "cScale5": "#117A65", "cScaleLabel5": "#ffffff", "cScale6": "#A04000", "cScaleLabel6": "#ffffff", "cScale7": "#1A5276", "cScaleLabel7": "#ffffff", "cScale8": "#7D6608", "cScaleLabel8": "#ffffff", "cScale9": "#4A235A", "cScaleLabel9": "#ffffff", "cScale10": "#0E6655", "cScaleLabel10": "#ffffff", "cScale11": "#2C3E50", "cScaleLabel11": "#ffffff"}}}%%
mindmap
  root((Kubernetes))
    Load Balancing
      Nhiều pod cho 1 service
    Service Discovery
      Gọi nhau bằng tên service
    Resilience
      Tự restart container lỗi
    Horizontal Scaling
      Scale theo lệnh hoặc CPU RAM
    Resource Config
      Giới hạn RAM CPU cho pod
```

Cluster = **Control Plane** + nhiều **Node**. Các node tham gia cluster bằng `kubeadm join`. Chi tiết → [[w11/04-kubernetes|Kubernetes]]

## 5. Câu hỏi ôn nhanh

> [!question]- Image và Container khác nhau thế nào?
> Image là **template bất biến** (khuôn), container là **instance đang chạy** của image (bánh). Một image MySQL có thể tạo nhiều container chạy ở cổng 3306, 3307…

> [!question]- Docker Compose và Kubernetes khác nhau thế nào?
> Compose chạy nhiều container trên **một máy**, không tự scale và không tự cân bằng tải giữa nhiều máy. K8s quản lý container trên **nhiều máy** và có sẵn LB, discovery, auto-restart, scale.

> [!question]- Trong `-p 3307:3306`, số nào là cổng của máy host?
> Số **bên trái** (3307) là cổng host, số **bên phải** (3306) là cổng bên trong container.

## 🔗 Liên kết kiến thức
- [[w11/03-docker/00-index|📂 Docker]] · [[w11/04-kubernetes|☸️ Kubernetes]]
- Container khác VM thế nào → [[w9/02-virtualization|W9 – Virtualization]]
- Docker Compose đã dùng để chạy Kafka → `learning-materials/w7/Tutorial/docker-compose.yml`, [[w7/07-kafka/00-index|W7 – Kafka]]
