---
tags: [moc, w11, docker]
aliases: [Docker Index, W11 Docker]
---
# 📂 Docker — Mục lục

> [!abstract] Folder này có gì?
> Toàn bộ phần **Docker** của slide W11 (p.14–34): vì sao cần Docker, **Image / Container / Dockerfile** cùng các lệnh cơ bản, **bẫy `localhost`** khi chạy BE/FE trong container, và **Docker Compose** để chạy nhiều container cùng lúc.

**Điều hướng:** ⬆ [[w11/00-index|🗂️ Week 11]]

## 📚 Danh sách

| # | Note | Nội dung | Slide |
|---|---|---|---|
| 01 | [[w11/03-docker/01-why-docker\|🤔 Why Docker]] | Docker là gì; động lực **Compatibility** & **Deployment**; container vs VM | p.14–20 |
| 02 | [[w11/03-docker/02-image-container-dockerfile\|📦 Image, Container, Dockerfile]] | 3 bước Dockerize, Dockerfile từng dòng, `build / pull / run / exec`, port mapping, restart policy, tips | p.21–27 |
| 03 | [[w11/03-docker/03-localhost-pitfalls\|⚠️ Localhost Pitfalls]] | `localhost` trong container BE ≠ host; FE chạy trên browser nên localhost = host | p.28–31 |
| 04 | [[w11/03-docker/04-docker-compose\|🎼 Docker Compose]] | Vì sao cần, khả năng, Docker network, các bước, file mẫu | p.32–34 |

## 🧭 Bản đồ

```mermaid
flowchart LR
    W["01 · Vấn đề<br/>'máy tôi chạy được'"] --> I["02 · Dockerfile → Image → Container"]
    I --> L["03 · ⚠️ localhost<br/>là ai?"]
    L --> C["04 · Compose<br/>nhiều container"]
    C --> K["☸️ Kubernetes<br/>(nhiều máy)"]
    style W fill:#922B21,stroke:#641E16,color:#ffffff
    style I fill:#1F618D,stroke:#154360,color:#ffffff
    style L fill:#fdedec,stroke:#e74c3c,color:#1a1a1a
    style C fill:#935116,stroke:#7E5109,color:#ffffff
    style K fill:#6C3483,stroke:#4A235A,color:#ffffff
```

## 📖 Từ điển nhanh

| Thuật ngữ | Một câu |
|---|---|
| **Container** | Đơn vị chạy nhẹ, chứa *vừa đủ* hạ tầng (OS lib, thư viện) để chạy app, **tách biệt** với host OS |
| **Image** | Template (khuôn) để tạo container |
| **Dockerfile** | File text mô tả cách build image |
| **Docker Repository / Registry** | Kho chứa image (vd Docker Hub): `push` lên, `pull` về |
| **Port mapping** | `-p HOST:CONTAINER`, mở cổng container ra máy host |
| **Docker network** | Mạng ảo để các container gọi nhau bằng **tên service** |
| **Docker Compose** | Định nghĩa và chạy nhiều container bằng một file `docker-compose.yml` |

## 🔗 Liên kết
- Tiếp theo → [[w11/04-kubernetes|☸️ Kubernetes]]
- Nền tảng ảo hóa → [[w9/02-virtualization|W9 – Virtualization]]
- Ví dụ Compose thực tế (Kafka) → `learning-materials/w7/Tutorial/docker-compose.yml`
