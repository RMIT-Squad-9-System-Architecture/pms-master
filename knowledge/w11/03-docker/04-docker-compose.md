---
tags: [w11, docker, docker-compose]
aliases: [Docker Compose, docker-compose.yml]
---
# 🎼 Docker Compose — chạy nhiều container bằng một file

> [!abstract] TL;DR
> - Có 20 Dockerfile thì không ai muốn `docker run` tay từng cái. Cần một **cấu hình trung tâm** cho mọi container.
> - **Docker Compose** dùng file `docker-compose.yml` để: định nghĩa container và **phụ thuộc**, cấu hình **biến môi trường**, tạo **network** nối các container trên **cùng một máy**, và **bật/tắt** tất cả hoặc một phần.
> - Lệnh cần nhớ: `docker-compose up --build -d`.

**Điều hướng:** [[w11/03-docker/00-index|📂 Docker]] · ← [[w11/03-docker/03-localhost-pitfalls|Localhost Pitfalls]] · Next → [[w11/04-kubernetes|Kubernetes]]

---

## 1. Vì sao cần Compose? (p.32)

> *If we have 20 dockerfiles, we surely do not want to manually run each of them. We need a **central definition** or configuration of all docker containers. We want to **start/stop all or some** docker containers. **Docker Compose to the rescue!***

| Không có Compose | Có Compose |
|---|---|
| 20 lệnh `docker run` dài, mỗi lệnh đủ `-p -e --name --network` | 1 file YAML |
| Phải nhớ thứ tự: DB trước, BE sau | `depends_on` khai báo thứ tự |
| Tự tạo network, tự nối container | Compose tự tạo network chung |
| Chia sẻ cho team bằng… tin nhắn? | Commit `docker-compose.yml` vào Git |

> [!example] Ví dụ: **nhạc trưởng** 🎼
> Mỗi container là một nhạc công. Không có nhạc trưởng thì bạn phải đi nhắc từng người "anh vào đi". `docker-compose.yml` là **tổng phổ**, còn `docker-compose up` là **cú vung đũa**: cả dàn nhạc vào đúng thứ tự.

---

## 2. Khả năng của Compose (p.33)

```mermaid
flowchart TB
    subgraph NET["🌐 Docker Network (do Compose tạo) — 1 máy"]
        FE["🧱 frontend"] --> BE["🧱 backend"]
        BE --> DB[("🧱 database")]
        BE --> RD[("🧱 redis")]
    end
    YML["📄 docker-compose.yml"] -.->|"định nghĩa + env + network"| NET
    style NET fill:#d6eaf8,stroke:#2980b9,color:#1a1a1a
    style YML fill:#935116,stroke:#7E5109,color:#ffffff
    style FE fill:#1F618D,stroke:#154360,color:#ffffff
    style BE fill:#1E8449,stroke:#145A32,color:#ffffff
    style DB fill:#117A65,stroke:#0B5345,color:#ffffff
    style RD fill:#922B21,stroke:#641E16,color:#ffffff
```

| Khả năng | Trong YAML | Ghi chú |
|---|---|---|
| Định nghĩa container + **phụ thuộc** | `services:`, `depends_on:` | BE phụ thuộc DB |
| Cấu hình **biến môi trường** từng container | `environment:` | Thay `-e` của `docker run` |
| **Network** nối các container trên cùng máy | Tự động / `networks:` | Container gọi nhau bằng **tên service** |
| Deploy/Stop **tất cả hoặc một phần** | `up`, `down`, `up backend` | |

---

## 3. Các bước dùng Compose (p.34)

```mermaid
flowchart LR
    S1["1️⃣ Dockerfile<br/>trong mỗi folder app"] --> S2["2️⃣ docker-compose.yml<br/>khai báo phụ thuộc + config"]
    S2 --> S3["3️⃣ Chạy lệnh<br/>ở folder chứa yml"]
    S3 --> S4["4️⃣ App được build,<br/>containerize và start"]
    style S2 fill:#935116,stroke:#7E5109,color:#ffffff
    style S4 fill:#1E8449,stroke:#145A32,color:#ffffff
```

| Lệnh | Làm gì |
|---|---|
| `docker-compose build` | Chỉ **build image** cho từng service |
| `docker-compose up --build` | Build image **và** tạo, chạy container (log hiện ra terminal) |
| `docker-compose up --build -d` | Như trên nhưng **chạy nền**, không hiện output |
| `docker-compose down` *(ngoài slide)* | Dừng và xóa container, network |
| `docker-compose logs -f backend` *(ngoài slide)* | Xem log một service |

> [!info] `docker-compose` hay `docker compose`?
> Slide dùng `docker-compose` (bản v1, có gạch nối). Docker bản mới tích hợp sẵn thành `docker compose` (v2, có dấu cách). Cú pháp tương đương. *(ngoài slide)*

---

## 4. File mẫu FE + BE + DB + Redis *(ngoài slide, minh họa theo p.33)*

```yaml
services:
  frontend:
    build: ./frontend            # dùng Dockerfile trong ./frontend
    ports:
      - "3000:80"                # browser vào localhost:3000
    depends_on:
      - backend

  backend:
    build: ./backend
    ports:
      - "8080:8080"              # để browser (FE) gọi được localhost:8080
    environment:
      SPRING_DATASOURCE_URL: jdbc:mysql://database:3306/shop   # TÊN SERVICE, không phải localhost
      SPRING_DATASOURCE_PASSWORD: password123
      SPRING_DATA_REDIS_HOST: redis
    depends_on:
      - database
      - redis
    restart: unless-stopped

  database:
    image: mysql:8
    environment:
      MYSQL_ROOT_PASSWORD: password123
      MYSQL_DATABASE: shop
    volumes:
      - db_data:/var/lib/mysql   # dữ liệu không mất khi xóa container

  redis:
    image: redis:alpine

volumes:
  db_data:
```

> [!warning] 3 bẫy hay gặp
> 1. **`localhost` trong `environment` của BE**: phải dùng tên service (`database`, `redis`). Xem [[w11/03-docker/03-localhost-pitfalls|Localhost Pitfalls]].
> 2. **`depends_on` chỉ đợi container *start*, không đợi DB *sẵn sàng***. MySQL có thể mất vài giây để init, nên BE có thể crash ở lần đầu. Cách xử lý: `restart: unless-stopped` hoặc `healthcheck` + `condition: service_healthy`. *(ngoài slide)*
> 3. **Không khai báo `volumes` cho DB** thì `docker-compose down` xong là **mất sạch dữ liệu**.

### 4.1 Ví dụ thật trong khóa học — Kafka (W7 Tutorial)

File `learning-materials/w7/Tutorial/docker-compose.yml` chạy **một** service `kafka` (image `confluentinc/cp-kafka`, chế độ KRaft), map cổng `9092`/`9093`, khai báo env như `KAFKA_LOG_RETENTION_HOURS: 168` (7 ngày), và dùng volume `kafka_data` để giữ log. Xem phân tích ở [[w7/07-kafka/00-index|W7 – Kafka]].

---

## 5. Giới hạn của Compose → cần Kubernetes

```mermaid
flowchart LR
    DC["🎼 Docker Compose<br/>1 máy"] -->|"20 máy?<br/>tự scale? tự chuyển máy khi sập?"| K["☸️ Kubernetes"]
    style DC fill:#935116,stroke:#7E5109,color:#ffffff
    style K fill:#6C3483,stroke:#4A235A,color:#ffffff
```

Compose **chỉ quản lý một máy**. Nếu máy đó chết thì cả hệ thống chết, và không có cơ chế tự scale theo tải. → [[w11/04-kubernetes|Kubernetes]]

## 🔗 Liên kết kiến thức
- Lệnh `docker run` mà Compose thay thế → [[w11/03-docker/02-image-container-dockerfile|Image, Container, Dockerfile]]
- Redis làm cache (service `redis` trong file mẫu) → [[w9/00-index|W9 – Redis]]
- Kafka bằng Compose → [[w7/07-kafka/00-index|W7 – Kafka]]
