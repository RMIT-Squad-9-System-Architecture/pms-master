---
tags: [w11, kubernetes, k8s, orchestration]
aliases: [Kubernetes, K8s, K8s Cluster]
---
# ☸️ Kubernetes (K8s) — điều phối container trên nhiều máy

> [!abstract] TL;DR
> - **Docker Compose** chạy nhiều container trên **một máy**. **Kubernetes** quản lý container trên **nhiều máy** (20 VM, mỗi VM nhiều container).
> - K8s có 5 khả năng chính (p.36): **Load Balancing**, **Service Discovery**, **Resilience** (tự restart), **Horizontal Scaling**, **Custom Resource Config** (RAM/CPU cho pod).
> - **Cluster** = một **Control Plane** điều khiển nhiều **Node**. Các node tham gia cluster bằng `kubeadm join` (p.37–38).

**Điều hướng:** [[w11/00-index|🏠 W11 Index]] · ← [[w11/03-docker/04-docker-compose|Docker Compose]]

---

## 1. Vì sao cần K8s khi đã có Compose? (p.35)

> *If we have 20 dockerfiles → Docker Compose to the rescue. If we have 20 (virtual) machines, each has multiple docker files → **Kubernetes (K8s) can help**.*

```mermaid
flowchart TB
    subgraph ONE["🎼 Compose — 1 máy"]
        A1["FE"] --> A2["BE"] --> A3["DB"]
    end
    subgraph MANY["☸️ K8s — nhiều máy"]
        subgraph N1["Node 1"]
            B1["Frontend"] --- B2["Security Package"]
        end
        subgraph N2["Node 2"]
            B3["Microservice"] --- B4["Security Package"]
        end
        subgraph N3["Node 3"]
            B5["Database"] --- B6["Redis"] --- B7["Nginx"]
        end
    end
    ONE -->|"scale lên"| MANY
    style ONE fill:#fdebd0,stroke:#e67e22,color:#1a1a1a
    style MANY fill:#f4ecf7,stroke:#8e44ad,color:#1a1a1a
    style N1 fill:#d6eaf8,stroke:#2980b9,color:#1a1a1a
    style N2 fill:#d6eaf8,stroke:#2980b9,color:#1a1a1a
    style N3 fill:#d6eaf8,stroke:#2980b9,color:#1a1a1a
```

> [!example] Ví dụ: **ban tổ chức lưu diễn**
> Compose là nhạc trưởng của **một** sân khấu. K8s là **ban tổ chức** cho cả tour nhiều sân khấu: ca sĩ ốm thì gọi người thay (resilience), khán giả đông thì mở thêm suất (scaling), khán giả được chia đều vào các cửa (load balancing), và mọi người gọi nhau bằng **tên vai** thay vì số điện thoại (service discovery).

---

## 2. Năm khả năng của K8s (p.36) và liên hệ các tuần trước

| Khả năng | Slide nói gì | Hồi trước tự làm bằng… | Liên kết |
|---|---|---|---|
| ⚖️ **Load Balancing** | Tạo nhiều **pod** (container) và mặc định **chia tải** traffic cho các pod trong một service | API Gateway + Load Balancer (`lb://`) | [[w6/02-api-gateway/00-index\|W6 – API Gateway]] |
| 📒 **Service Discovery** | Mỗi service có **tên**; service này tìm service kia **bằng tên** thay vì IP/URL cố định | Eureka Service Registry | [[w6/03-service-discovery-pattern/00-index\|W6 – Service Discovery]] |
| 🩹 **Resilience** | **Tự restart** container lỗi | `--restart` (1 máy), Circuit Breaker (phía gọi) | [[w8/04-circuit-breaker/00-index\|W8 – Circuit Breaker]] |
| 📈 **Horizontal Scaling** | Scale **lên/xuống** bằng lệnh hoặc theo **mức dùng tài nguyên** | Tự chạy thêm instance bằng tay | [[w7/07-kafka/04-kafka-scaling\|W7 – Kafka Scaling]] |
| 🎛️ **Custom Resource Config** | Khai báo **RAM, CPU** cho từng pod | — | |

```mermaid
flowchart LR
    U["👤 Client"] --> SVC{{"☸️ K8s Service<br/>order-service<br/>(tên cố định)"}}
    SVC -->|"LB"| P1["Pod 1"]
    SVC -->|"LB"| P2["Pod 2"]
    SVC -->|"LB"| P3["Pod 3 ➕ scale"]
    P2 -. "💥 crash" .-> R["🔄 K8s tự tạo lại pod"]
    style SVC fill:#6C3483,stroke:#4A235A,color:#ffffff
    style P3 fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
    style R fill:#fdebd0,stroke:#e67e22,color:#1a1a1a
```

> [!important] Resilience của K8s ≠ Circuit Breaker
> - **K8s** chữa **phía bị lỗi**: pod chết thì tạo pod mới.
> - **Circuit Breaker** bảo vệ **phía đi gọi**: service đích đang lỗi thì ngừng gọi, trả fallback ngay để không bị kéo sập theo.
> Hai cơ chế **bổ sung** cho nhau. Trong lúc K8s đang khởi động lại pod (vài giây đến vài chục giây), Circuit Breaker giữ cho caller không bị treo.

> [!info] Pod là gì? *(ngoài slide)*
> **Pod** là đơn vị nhỏ nhất K8s quản lý, gồm một hoặc vài container chạy chung. Slide gọi gần đúng "pods (containers)". **Service** (của K8s) là một tên và IP ổn định đứng trước nhiều pod, làm nhiệm vụ chia tải và cho phép gọi bằng tên.

---

## 3. Cấu hình K8s Cluster (p.37–38)

> *Configure multiple machines to run as **Nodes**. The Nodes are controlled by a **Control Plane**. Together, they form a **K8s Cluster**.*

```mermaid
flowchart TB
    CP["🧠 Control Plane<br/>(kubeadm init)"]
    subgraph CL["☸️ K8s Cluster"]
        CP
        subgraph N1["🖥️ Node 1"]
            S1["ms1-service"]
            SP1["Security Package"]
        end
        subgraph N2["🖥️ Node 2"]
            S2["ms2-service"]
            SP2["Security Package"]
        end
    end
    N1 -->|"kubeadm join"| CP
    N2 -->|"kubeadm join"| CP
    CP -. "điều khiển, lên lịch pod" .-> N1
    CP -. "điều khiển, lên lịch pod" .-> N2
    style CP fill:#1F618D,stroke:#154360,color:#ffffff
    style CL fill:#f4ecf7,stroke:#8e44ad,color:#1a1a1a
    style N1 fill:#d6eaf8,stroke:#2980b9,color:#1a1a1a
    style N2 fill:#d6eaf8,stroke:#2980b9,color:#1a1a1a
```

| Thành phần | Vai trò | Ví von |
|---|---|---|
| **Control Plane** | "Bộ não": quyết định pod nào chạy ở node nào, theo dõi trạng thái, tự sửa | Ban tổ chức |
| **Node** | Máy (thật hoặc VM) **chạy** pod | Sân khấu |
| **kubeadm** | Công cụ dựng cluster: `kubeadm init` trên control plane, `kubeadm join` trên node | Thủ tục đăng ký sân khấu vào tour |
| **Security Package** (slide) | Mỗi node cài gói bảo mật/agent chung | Đội bảo vệ ở mỗi sân khấu |

> [!tip] Tư duy "desired state" *(ngoài slide)*
> Với K8s, bạn **khai báo trạng thái mong muốn** ("order-service có 3 pod, mỗi pod 512MB RAM") bằng file YAML. Control Plane **liên tục so sánh** với trạng thái thực tế và tự sửa: thiếu pod thì tạo thêm, thừa thì xóa bớt. Khác với Docker, nơi bạn **ra lệnh từng bước** (`run`, `stop`).

---

## 4. So sánh Docker vs Docker Compose vs Kubernetes

| Tiêu chí | Docker (`run`) | Docker Compose | Kubernetes |
|---|---|---|---|
| Phạm vi | 1 container | N container, **1 máy** | N container, **nhiều máy** |
| Cấu hình | Flag CLI | `docker-compose.yml` | Nhiều file YAML (Deployment, Service…) |
| Gọi nhau bằng tên | Phải tự tạo network | ✅ Tên service | ✅ Tên Service (DNS nội bộ) |
| Load balancing | ❌ | ❌ (không đáng kể) | ✅ Mặc định |
| Tự restart | `--restart` | `restart:` | ✅ Và dời sang node khác |
| Auto scale | ❌ | Tay (`--scale`) | ✅ Theo lệnh hoặc theo CPU/RAM |
| Giới hạn RAM/CPU | Flag | Có | ✅ Theo pod |
| Độ phức tạp | Thấp | Thấp | **Cao** |
| Dùng khi | Thử nghiệm | Dev local, đồ án nhỏ, demo | Production nhiều máy |

```chart
type: bar
labels: [Phạm vi nhiều máy, Load balancing, Tự phục hồi, Auto scale, Dễ học]
series:
  - title: Docker Compose
    data: [1, 1, 2, 1, 5]
  - title: Kubernetes
    data: [5, 5, 5, 5, 2]
width: 75%
beginAtZero: true
```
> Thang 1–5 (5 = mạnh nhất), đánh giá định tính để ghi nhớ *(ngoài slide)*.

> [!warning] Bẫy tư duy: "microservices thì phải có K8s"
> K8s rất mạnh nhưng **phức tạp**. W8 Summary nhắc: chỉ dùng microservices (và kéo theo hạ tầng như K8s) khi **thật sự cần extreme scalability**. Đồ án nhỏ dùng Docker Compose là đủ.

## 🔗 Liên kết kiến thức
- Bước trước: [[w11/03-docker/04-docker-compose|Docker Compose]] · [[w11/03-docker/00-index|📂 Docker]]
- Service Discovery & Load Balancing thủ công → [[w6/00-index|W6]]
- Resilience phía caller → [[w8/04-circuit-breaker/00-index|W8 – Circuit Breaker]]
- Cloud, IaaS (nơi đặt các node) → [[w9/00-index|W9 – Cloud]]
