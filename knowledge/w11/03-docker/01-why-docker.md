---
tags: [w11, docker, container, deployment]
aliases: [Why Docker, Docker là gì, Motivation of Docker]
---
# 🤔 Why Docker — Docker là gì và vì sao cần?

> [!abstract] TL;DR
> - **Docker** là công cụ open-source để **build, đóng gói và chạy** ứng dụng dưới dạng **container**.
> - **Container** là đơn vị chạy **nhẹ**, chứa *vừa đủ* hạ tầng (OS lib, thư viện…) để chạy app, **tách biệt** với host OS.
> - Docker có hai động lực chính: **Compatibility** (chạy giống nhau trên mọi máy) và **Deployment** (không cài tay từng thứ lên server).

**Điều hướng:** [[w11/03-docker/00-index|📂 Docker]] · ← [[w11/02-communication-recap|Communication Recap]] · Next → [[w11/03-docker/02-image-container-dockerfile|Image, Container, Dockerfile]]

---

## 1. Docker là gì? (p.14)

> *Open-source tool to **build, package, and run** your application as a **container**.*
> *A container is a **lightweight** and executable unit providing the **minimum infrastructure** (OS, libraries, etc.) to package and run your application, **separated from the host OS**.*

```mermaid
flowchart TB
    subgraph HOST["🖥️ Host OS (Windows / macOS / Linux)"]
        subgraph DE["🐳 Docker Engine"]
            C1["🧱 Container: Spring Boot<br/>+ JDK 21 + lib"]
            C2["🧱 Container: MySQL 8<br/>+ config"]
            C3["🧱 Container: React (nginx)"]
        end
    end
    style HOST fill:#f4f6f7,stroke:#34495e,color:#1a1a1a
    style DE fill:#d6eaf8,stroke:#2980b9,color:#1a1a1a
    style C1 fill:#1F618D,stroke:#154360,color:#ffffff
    style C2 fill:#117A65,stroke:#0B5345,color:#ffffff
    style C3 fill:#935116,stroke:#7E5109,color:#ffffff
```

> [!example] Ví dụ đời thường: **container hàng hóa** 🚢
> Trước khi có container tiêu chuẩn, mỗi loại hàng (thùng gỗ, bao tải, thùng dầu) cần cách bốc xếp riêng. Có container thì cảng, tàu, xe tải chỉ cần biết **một kích thước chuẩn**, bên trong chứa gì không quan trọng.
> Docker cũng vậy: server chỉ cần **cài Docker** là chạy được mọi container, dù bên trong là Java, Node, Python hay MySQL.

---

## 2. Động lực 1 — Compatibility (p.15–17)

### 2.1 Vấn đề: "Máy tôi chạy được mà!" 😤

Nhóm 4 người (John, Hung, Linh, Lisa) cùng kéo code từ GitHub về. Mỗi người dùng một OS khác nhau, version JDK/Node khác nhau, thiếu biến môi trường… Kết quả là **Incompatibility!** (p.15).

```mermaid
flowchart LR
    GH["📁 GitHub<br/>source code"] --> J["John — Windows<br/>JDK 17 ❌"]
    GH --> H["Hung — macOS<br/>JDK 21 ✅"]
    GH --> L["Linh — Ubuntu<br/>thiếu MySQL ❌"]
    GH --> LS["Lisa — Windows<br/>sai env var ❌"]
    style J fill:#fdedec,stroke:#e74c3c,color:#1a1a1a
    style L fill:#fdedec,stroke:#e74c3c,color:#1a1a1a
    style LS fill:#fdedec,stroke:#e74c3c,color:#1a1a1a
    style H fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
```

### 2.2 Giải pháp: chia sẻ **Dockerfile / Docker Image** (p.16–17)

- p.16: đẩy **Dockerfile** lên GitHub. Ai cũng build ra **cùng một image**, nên container chạy giống nhau trên mọi OS.
- p.17: chia sẻ luôn **Docker Image** (đã build sẵn). Mỗi người chỉ cần `run`, không cần build lại.

```mermaid
flowchart LR
    DF["📝 Dockerfile"] -->|"docker build"| IMG["📦 Docker Image<br/>(môi trường đóng băng)"]
    IMG -->|"run"| J["John ✅"]
    IMG -->|"run"| H["Hung ✅"]
    IMG -->|"run"| L["Linh ✅"]
    IMG -->|"run"| LS["Lisa ✅"]
    style IMG fill:#1F618D,stroke:#154360,color:#ffffff
    style J fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
    style H fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
    style L fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
    style LS fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
```

> [!tip] Vì sao "đóng băng môi trường" lại chữa được bệnh?
> Image chứa **cả app lẫn môi trường chạy** (JDK đúng version, thư viện, biến môi trường mặc định). Máy người dùng chỉ còn đóng vai trò "chạy Docker", nên khác biệt giữa các máy không còn ảnh hưởng.

---

## 3. Động lực 2 — Deployment (p.18–20)

### 3.1 Cách cũ: cài tay lên server (p.18–19)

Muốn đưa FE + BE + DB lên một server (Linux), ta phải làm **tuần tự bằng tay**:

1. Install Frontend dependencies
2. Install Backend dependencies
3. Install FE application
4. Install BE application
5. Install Database engine

Slide nhận xét: **Tedious, Time-consuming** (mệt và tốn thời gian). Ngoài ra, môi trường dev (Windows) khác server (Linux) nên dễ lỗi.

### 3.2 Cách mới: Push → Pull → Run (p.20)

```mermaid
flowchart LR
    subgraph DEV["💻 Development Env"]
        FE["Dockerized Frontend<br/>app + dependencies"]
        BE["Dockerized Backend<br/>app + dependencies"]
    end
    REPO[("🗄️ Docker Repository<br/>(Docker Hub…)")]
    subgraph SRV["🖥️ Server Env"]
        RUN["Configure and Run<br/>your ecosystem"]
        DB[("Database")]
    end
    FE -->|"push"| REPO
    BE -->|"push"| REPO
    REPO -->|"pull"| RUN
    RUN --- DB
    style DEV fill:#d6eaf8,stroke:#2980b9,color:#1a1a1a
    style SRV fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
    style REPO fill:#935116,stroke:#7E5109,color:#ffffff
```

| | Cài tay (p.18–19) | Docker (p.20) |
|---|---|---|
| Server cần cài gì | JDK, Node, DB engine, lib… | Chỉ **Docker** |
| Số bước | 5+ bước, dễ quên | `pull` → `run` |
| Dev ≠ Prod | Hay lệch version | Cùng image nên giống hệt |
| Rollback | Cài lại bản cũ | Chạy lại image tag cũ |

---

## 4. Container vs Virtual Machine *(ngoài slide W11, nối với W9)*

W9 đã học **Virtual Machine Monitor**: mỗi VM có **OS riêng** chạy trên hypervisor. Container nhẹ hơn vì **dùng chung kernel** của host OS, mỗi container chỉ mang phần thư viện tối thiểu.

```mermaid
flowchart TB
    subgraph VM["🖥️ Virtual Machines"]
        direction TB
        VA["App A"] --- GA["Guest OS A"]
        VB["App B"] --- GB["Guest OS B"]
        GA --- HV["Hypervisor (VMM)"]
        GB --- HV
        HV --- HW1["Hardware"]
    end
    subgraph CT["🐳 Containers"]
        direction TB
        CA["App A + libs"] --- DE["Docker Engine"]
        CB["App B + libs"] --- DE
        DE --- HOS["Host OS kernel (dùng chung)"]
        HOS --- HW2["Hardware"]
    end
    style VM fill:#fdedec,stroke:#e74c3c,color:#1a1a1a
    style CT fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
    style GA fill:#922B21,stroke:#641E16,color:#ffffff
    style GB fill:#922B21,stroke:#641E16,color:#ffffff
    style DE fill:#1E8449,stroke:#145A32,color:#ffffff
```

| Tiêu chí | Virtual Machine | Container |
|---|---|---|
| Có OS riêng? | ✅ Guest OS đầy đủ | ❌ Dùng chung kernel host |
| Kích thước | GB | MB (Alpine ~5MB) |
| Khởi động | Phút | Giây |
| Cô lập | Mạnh hơn | Yếu hơn (chung kernel) |
| Ví dụ | VirtualBox, VMware, AWS EC2 | Docker, Podman |

> [!warning] Hiểu nhầm hay gặp
> "Container là VM thu nhỏ". **Sai.** Container **không có kernel riêng**, nó là *process được cô lập* (namespace, cgroup) trên host. Vì vậy container Linux chạy trên Windows/macOS thực chất cần một VM Linux nhỏ ở dưới (Docker Desktop dùng WSL2 hoặc HyperKit). *(ngoài slide)*

## 🔗 Liên kết kiến thức
- Ảo hóa, VMM, process VM → [[w9/02-virtualization|W9 – Virtualization]]
- IaaS (thuê VM) và PaaS (thuê môi trường) → [[w9/00-index|W9 – Cloud]]
- Tiếp theo: cách build image → [[w11/03-docker/02-image-container-dockerfile|Image, Container, Dockerfile]]
