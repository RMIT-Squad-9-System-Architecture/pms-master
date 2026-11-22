---
tags: [w11, docker, dockerfile, image, container]
aliases: [Docker Image, Docker Container, Dockerfile, Docker Commands]
---
# 📦 Image, Container, Dockerfile & các lệnh Docker

> [!abstract] TL;DR
> Dockerize gồm **3 bước**: (1) viết **Dockerfile**, (2) **build** thành **Image**, (3) **run** image thành **Container**.
> - **Image** là *khuôn*, **Container** là *bánh*: một image tạo được nhiều container.
> - Các lệnh cần nhớ: `docker build`, `docker pull`, `docker run -p -e -d --name --restart`, `docker exec -it`.

**Điều hướng:** [[w11/03-docker/00-index|📂 Docker]] · ← [[w11/03-docker/01-why-docker|Why Docker]] · Next → [[w11/03-docker/03-localhost-pitfalls|Localhost Pitfalls]]

---

## 1. Ba bước Dockerize (p.21)

```mermaid
flowchart LR
    S1["1️⃣ Viết Dockerfile<br/>(công thức)"] -->|"docker build"| S2["2️⃣ Docker Image<br/>(khuôn)"]
    S2 -->|"docker run"| S3["3️⃣ Docker Container<br/>(bánh đang chạy)"]
    style S1 fill:#d6eaf8,stroke:#2980b9,color:#1a1a1a
    style S2 fill:#1F618D,stroke:#154360,color:#ffffff
    style S3 fill:#117A65,stroke:#0B5345,color:#ffffff
```

---

## 2. Image vs Container — khuôn và bánh (p.26)

> *A Docker Image is a **template** containing an app and running environment. Docker Image is used to create Docker Container, **like a mold is used to create cookies**.*

```mermaid
flowchart TB
    IMG["🍪 Khuôn = MySQL Docker Image"]
    IMG -->|"docker run -p 3306:3306"| C1["MySQL Container #1<br/>localhost:3306"]
    IMG -->|"docker run -p 3307:3306"| C2["MySQL Container #2<br/>localhost:3307"]
    style IMG fill:#935116,stroke:#7E5109,color:#ffffff
    style C1 fill:#fdebd0,stroke:#e67e22,color:#1a1a1a
    style C2 fill:#fdebd0,stroke:#e67e22,color:#1a1a1a
```

| | Image | Container |
|---|---|---|
| Bản chất | Template **chỉ đọc** | Instance **đang chạy** (hoặc đã dừng) |
| Ví von | Khuôn bánh / class | Cái bánh / object |
| Số lượng | 1 | Nhiều container từ 1 image |
| Lưu ở | Registry, local image cache | Trên Docker Engine của máy chạy |

> [!tip] Ví von OOP
> Image giống **class**, container giống **object** (`new`). Hai container cùng image có **dữ liệu riêng**: container #1 và #2 ở trên là **hai database độc lập**.

---

## 3. Bước 1 — Viết Dockerfile & build Image (p.22)

Tạo file `Dockerfile` trong thư mục backend/frontend:

```dockerfile
FROM alpine/java:21.0.2-jdk        # Dùng Alpine để giảm kích thước image
ENV DB_HOST=jdbc:h2:mem:testdb      # Biến môi trường: URL database
ARG JAR_FILE=target/*.jar           # Tham số lúc build: file JAR cần copy
COPY ${JAR_FILE} app.jar            # Copy file JAR vào image
ENTRYPOINT ["java","-jar","/app.jar"]  # Lệnh chạy khi container khởi động
```

| Dòng | Ý nghĩa | Lưu ý |
|---|---|---|
| `FROM` | Image **nền** mà image mới được xây lên trên | Alpine Linux rất nhẹ, giúp image nhỏ |
| `ENV` | Biến môi trường **có hiệu lực khi container chạy** | Spring Boot đọc được qua `${DB_HOST}` |
| `ARG` | Biến **chỉ tồn tại lúc build** | Khác `ENV`: container chạy rồi thì không còn *(ngoài slide)* |
| `COPY` | Copy file từ máy build vào image | Phải `mvn package` trước để có `target/*.jar` |
| `ENTRYPOINT` | Lệnh chạy khi container start | Dạng mảng JSON (exec form) |

Build image (mở terminal ở thư mục chứa Dockerfile):

```bash
docker build . -t my-backend
```

- `.` là **build context**, tức thư mục hiện tại (nơi chứa Dockerfile và các file cần `COPY`).
- `-t` là **tag**, tên đặt cho image.

> [!warning] Bẫy: quên build JAR trước
> `COPY target/*.jar` chỉ copy file **đã có sẵn**. Nếu chưa chạy `mvn clean package -DskipTests=true`, build sẽ lỗi vì không tìm thấy file.

---

## 4. Bước 2 — Pull image & tạo Container (p.23)

```bash
docker pull IMAGE[:TAG]
docker pull mysql:latest

docker run [OPTIONS] IMAGE[:TAG] [COMMAND] [ARG...]
docker run --name mysql-container -e MYSQL_ROOT_PASSWORD=password123 -p 3306:3306 -d mysql:latest
```

| Option | Ý nghĩa | Ví dụ trên |
|---|---|---|
| `--name` | Đặt tên container (dùng cho `exec`, `stop`…) | `mysql-container` |
| `-e` | Truyền **biến môi trường** | Mật khẩu root của MySQL |
| `-p HOST:CONTAINER` | **Port mapping**: mở cổng container ra host | `3306:3306` |
| `-d` | **Detached**: chạy nền, trả lại terminal | |
| `IMAGE:TAG` | Image và version | `mysql:latest` |

### 4.1 Port mapping — đọc thế nào?

```mermaid
flowchart LR
    APP["💻 App trên host<br/>(IntelliJ, DBeaver)"] -->|"localhost:3307"| HP["Cổng HOST 3307"]
    HP -->|"-p 3307:3306"| CP["Cổng CONTAINER 3306"]
    CP --> M["🐬 MySQL bên trong"]
    style HP fill:#1F618D,stroke:#154360,color:#ffffff
    style CP fill:#117A65,stroke:#0B5345,color:#ffffff
```

> [!important] Quy tắc: **trái = host, phải = container**
> - MySQL **bên trong** container luôn nghe cổng **3306** (mặc định).
> - Muốn chạy 2 MySQL cùng lúc thì đổi **cổng host**: `-p 3306:3306` và `-p 3307:3306`. Không đổi cổng bên phải.
> - Lỗi `port is already allocated` nghĩa là cổng **host** đã bị chiếm (có thể do MySQL cài sẵn trên máy).

---

## 5. Bước 3 — Chạy lệnh bên trong container (p.24)

```bash
docker exec -it [CONTAINER_NAME] [COMMAND]
docker exec -it mysql-container mysql -u root -p
```

- `exec` chạy một lệnh **bên trong** container đang chạy.
- `-it` = `-i` (interactive, giữ stdin) + `-t` (cấp terminal ảo). Cần flag này để **gõ lệnh và xem output** như đang ngồi trong container.
- Ví dụ trên mở MySQL shell bên trong container, rồi gõ `SHOW DATABASES;` như bình thường.

---

## 6. Tự khởi động lại — `--restart` (p.25)

```bash
docker run ... --restart [RESTART-OPTION] ...
```

| Option | Khi nào restart | Dùng khi |
|---|---|---|
| `no` *(mặc định)* | Không bao giờ | Chạy thử, debug |
| `always` | **Luôn** restart khi container dừng, bất kể exit code | Service quan trọng (DB) |
| `on-failure` | Chỉ khi exit code **≠ 0** (crash) | App có thể tự thoát bình thường |
| `unless-stopped` | Như `always`, **trừ khi** bạn tự `docker stop` | Production trên 1 máy, phổ biến nhất |

```mermaid
stateDiagram-v2
    [*] --> Running
    Running --> Crashed: exit code khác 0
    Running --> Exited: exit code 0
    Running --> StoppedManually: docker stop
    Crashed --> Running: always / on-failure / unless-stopped
    Exited --> Running: always / unless-stopped
    StoppedManually --> Running: chỉ always (khi Docker daemon restart)
```

> [!tip] Liên hệ Kubernetes
> `--restart` là dạng **resilience** đơn giản trên một máy. K8s nâng cấp ý tưởng này lên: tự restart **và** chuyển pod sang node khác khi cả máy chết. → [[w11/04-kubernetes|Kubernetes]]

---

## 7. Tips từ slide (p.27)

| Tip | Ý nghĩa |
|---|---|
| DB engine (MySQL, MongoDB) **đều có image chính thức** | Không cần cài DB lên máy, chỉ `docker run mysql` |
| **ngrok** có image do cộng đồng làm | Public app local ra internet để demo |
| **nginx** có image | Host FE build tĩnh / làm reverse proxy cục bộ |
| **Alpine** (OS nhẹ) | Image nhỏ hơn nên **build và deploy nhanh hơn** |

> [!example] So sánh kích thước *(ngoài slide, ước lượng)*
> `ubuntu` khoảng 70MB · `alpine` khoảng 5MB. Image Java dựa trên Alpine thường nhỏ hơn bản Debian vài trăm MB, nên pull trên server nhanh hơn.

## 🔗 Liên kết kiến thức
- Bẫy khi container gọi DB qua `localhost` → [[w11/03-docker/03-localhost-pitfalls|Localhost Pitfalls]]
- Chạy nhiều container cùng lúc → [[w11/03-docker/04-docker-compose|Docker Compose]]
- Tutorial W8 cũng build bằng `mvn clean package -DskipTests=true` → [[w8/00-index|W8]]
