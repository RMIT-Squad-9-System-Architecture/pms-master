---
tags: [w11, docker, localhost, networking, pitfall]
aliases: [Beware of localhost, Docker localhost, Localhost Pitfalls]
---
# ⚠️ Beware of `localhost`! — Bẫy kinh điển khi Dockerize

> [!abstract] TL;DR
> - **Backend trong container:** `localhost` là **chính container đó**, không phải máy host. BE gọi `localhost:3306` sẽ **không** thấy MySQL chạy ở container khác hay trên host.
> - **Frontend trong container:** code JS chạy trên **trình duyệt của người dùng**, nên `localhost` trong request của FE vẫn là **máy host** (máy đang mở browser).
> - Cách đúng: container gọi nhau bằng **tên service** trong cùng Docker network *(ngoài slide)*.

**Điều hướng:** [[w11/03-docker/00-index|📂 Docker]] · ← [[w11/03-docker/02-image-container-dockerfile|Image, Container, Dockerfile]] · Next → [[w11/03-docker/04-docker-compose|Docker Compose]]

---

## 1. Ý tưởng gốc: "localhost" là **tương đối**

`localhost` (127.0.0.1) nghĩa là **"máy mà đoạn code này đang chạy trên đó"**. Vì vậy câu hỏi cần đặt ra luôn là: **đoạn code này đang chạy ở đâu?**

> [!example] Ví dụ đời thường
> Bạn ở chung cư và nói "giao hàng tới **nhà tôi**". "Nhà tôi" của bạn ở căn 1203 khác với "nhà tôi" của hàng xóm ở căn 1205.
> Mỗi container là **một căn hộ riêng** có địa chỉ mạng riêng. `localhost` bên trong container là **căn hộ đó**, không phải cả tòa nhà (host).

---

## 2. Backend (p.28–29)

```mermaid
flowchart LR
    subgraph H1["🖥️ BE chạy NGOÀI Docker"]
        BE1["Spring Boot"] -->|"localhost:3306 ✅"| DB1[("MySQL<br/>trên host")]
    end
    subgraph H2["🖥️ BE chạy TRONG Docker"]
        subgraph C["🧱 Container BE"]
            BE2["Spring Boot"] -->|"localhost:3306 ❌<br/>= chính container BE"| X["(không có MySQL ở đây)"]
        end
        DB2[("MySQL<br/>container khác / host")]
    end
    style H1 fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
    style H2 fill:#f4f6f7,stroke:#34495e,color:#1a1a1a
    style C fill:#fdedec,stroke:#e74c3c,color:#1a1a1a
    style X fill:#922B21,stroke:#641E16,color:#ffffff
```

| Trường hợp | `localhost` là… | Kết quả |
|---|---|---|
| BE chạy ngoài Docker (IntelliJ) | **Host OS** | Gọi được MySQL trên host ✅ |
| BE chạy trong container | **Chính container BE** | Không có MySQL ở đó nên `Connection refused` ❌ |

> [!danger] Triệu chứng hay gặp
> Chạy trong IntelliJ thì OK, `docker run` lên thì Spring Boot crash với `Communications link failure` / `Connection refused`. Lý do là `spring.datasource.url=jdbc:mysql://localhost:3306/...` vẫn trỏ về `localhost`.

---

## 3. Frontend (p.30–31)

Đây là chỗ **ngược với trực giác**: dù FE (React) được *serve* từ container, đoạn JS gọi API lại **chạy trên browser** của người dùng, mà browser thì nằm trên **host**.

```mermaid
sequenceDiagram
    participant B as 🌐 Browser (trên Host)
    participant FE as 🧱 Container FE (nginx)
    participant BE as 🧱 Container BE (map -p 8080:8080)
    B->>FE: GET http://localhost:3000 (tải HTML + JS)
    FE-->>B: bundle.js
    Note over B: JS chạy TRONG browser<br/>localhost = Host OS
    B->>BE: fetch("http://localhost:8080/api") qua port mapping của host
    BE-->>B: JSON ✅
```

| Trường hợp | `localhost` trong browser là… |
|---|---|
| FE chạy ngoài Docker (`npm start`) | **Host OS** |
| FE chạy trong container | **Vẫn là Host OS** ✅ (vì browser nằm trên host) |

> [!important] Hệ quả
> - FE gọi `http://localhost:8080` được, **với điều kiện** container BE đã **map port** ra host (`-p 8080:8080`).
> - FE **không** gọi được BE bằng tên service `http://backend:8080`, vì browser không nằm trong Docker network nên không phân giải được tên đó. *(ngoài slide)*

---

## 4. Cách sửa *(ngoài slide)*

```mermaid
flowchart TB
    Q{"Code gọi chạy ở đâu?"}
    Q -->|"Trong container<br/>(BE gọi DB, BE gọi BE)"| A["Dùng TÊN SERVICE<br/>jdbc:mysql://mysql:3306/db<br/>(cùng Docker network / Compose)"]
    Q -->|"Trong container, gọi app chạy trên host"| B["host.docker.internal<br/>(Docker Desktop Win/Mac)"]
    Q -->|"Trong browser (FE)"| C["localhost:PORT đã map<br/>hoặc domain / reverse proxy nginx"]
    style A fill:#1E8449,stroke:#145A32,color:#ffffff
    style B fill:#935116,stroke:#7E5109,color:#ffffff
    style C fill:#1F618D,stroke:#154360,color:#ffffff
```

| Tình huống | Sai ❌ | Đúng ✅ |
|---|---|---|
| BE container → MySQL container (Compose) | `localhost:3306` | `mysql:3306` (tên service) |
| BE container → MySQL cài trên host | `localhost:3306` | `host.docker.internal:3306` |
| BE container → Kafka container | `localhost:9092` | `kafka:9092` (cần cấu hình `ADVERTISED_LISTENERS` cho đúng) |
| FE (browser) → BE container | `http://backend:8080` | `http://localhost:8080` (đã `-p 8080:8080`) |

> [!tip] Đưa cấu hình ra biến môi trường
> Đừng hard-code host trong code. Hãy dùng `ENV DB_HOST=...` (như Dockerfile p.22) hoặc `environment:` trong Compose, để cùng một image chạy được ở cả local lẫn Docker.

> [!note] Liên hệ W7 – Kafka
> File `learning-materials/w7/Tutorial/docker-compose.yml` đặt `KAFKA_ADVERTISED_LISTENERS: PLAINTEXT://localhost:9092`. Cấu hình này chỉ đúng khi Spring Boot chạy **trên host**. Nếu Dockerize luôn các service Spring thì phải quảng bá thêm listener `kafka:9092`, vì lý do giống hệt bẫy ở trên.

## 🔗 Liên kết kiến thức
- Docker network & tên service → [[w11/03-docker/04-docker-compose|Docker Compose]]
- K8s cũng cho gọi nhau bằng **tên service** → [[w11/04-kubernetes|Kubernetes]] · [[w6/03-service-discovery-pattern/00-index|W6 – Service Discovery]]
- Port mapping → [[w11/03-docker/02-image-container-dockerfile#4.1 Port mapping — đọc thế nào?|§4.1 Port mapping]]
