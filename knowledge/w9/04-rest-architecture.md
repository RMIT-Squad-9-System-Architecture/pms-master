---
tags: [w9, rest, api, http]
aliases: [REST, REST Architecture, RESTful API, HATEOAS, Over-fetching, Under-fetching]
---
# 🌐 REST-based Architecture

> [!abstract] TL;DR
> - **REST** (Representational State Transfer) là **một phong cách kiến trúc** để thiết kế ứng dụng **ít phụ thuộc nhau (loosely coupled)** trên **HTTP**. Đây là mô hình **client/server + stateless + cache**.
> - Các ràng buộc chính: **Client/Server**, **Stateless**, **Cache**, **Layered system**, **Representation oriented**, **Uniform interface** (gồm cả **HATEOAS**).
> - 4 thao tác chính: **GET** (đọc), **POST** (thêm), **PUT** (thay thế), **DELETE** (xóa). URI thường có **version** (`/api/v2.0/...`).
> - Đánh đổi: **cấu trúc cố định**, **over-fetching** (lấy thừa), **under-fetching** (phải gọi nhiều lần). **GraphQL** sinh ra để giải quyết các vấn đề này.

**Điều hướng:** [[w9/00-index|🏠 W9 Index]] · ← [[w9/03-cloud-computing/03-cloud-architecture-and-service-models|Cloud Service Models]] · Next → [[w9/05-caching-and-redis/00-index|Caching & Redis]]

> 📄 Slide nguồn: In-class trang 21–26 (Pre-class trang 17–21).

---

## 1. REST là gì? (slide 22)

> *An architecture style for designing **loosely coupled** applications **over HTTP**.*
> *Allows you to use a **layered system** architecture: deploy the APIs on server A, store data on server B and authenticate requests in Server C.*
> *A **stateless + cache** client/server model.*

> [!question] REST là giao thức à?
> **Không.** REST là **phong cách kiến trúc** (một bộ ràng buộc). HTTP là **giao thức** mà REST thường dùng. Một API "dùng HTTP + JSON" chưa chắc đã RESTful nếu nó vi phạm các ràng buộc (vd lưu session trên server).

Theo bảng phân loại ở W7, gọi REST là **Transient Synchronous**: client gửi request rồi **đứng chờ** response, server phải **đang online**. → [[w7/02-types-of-communications/00-index|W7 – Types of Communication]]

---

## 2. Các ràng buộc (constraints) của REST

```mermaid
flowchart TB
    R(("🌐 REST"))
    R --> CS["1️⃣ Client / Server<br/>tiến hóa độc lập"]
    R --> SL["2️⃣ Stateless<br/>không giữ session"]
    R --> CA["3️⃣ Cache<br/>response có thể cache"]
    R --> LS["4️⃣ Layered system<br/>A: API · B: data · C: auth"]
    R --> RO["5️⃣ Representation<br/>JSON / XML"]
    R --> UI["6️⃣ Uniform interface<br/>URI + GET/POST/PUT/DELETE + HATEOAS"]
    style R fill:#935116,stroke:#7E5109,color:#ffffff
    style SL fill:#1E8449,stroke:#145A32,color:#ffffff
    style UI fill:#1F618D,stroke:#154360,color:#ffffff
```

### 2.1 Client/Server (slide 21)

- Ứng dụng client và server **PHẢI tiến hóa độc lập** (*MUST evolve separately*).
- Client **chỉ cần biết URI** của resource.

> [!example] Ví dụ
> Đội React sửa giao diện mỗi tuần, đội Spring Boot đổi database từ MySQL sang MongoDB. Hai việc này **không ảnh hưởng nhau**, miễn là URI và định dạng JSON giữ nguyên.

### 2.2 Stateless (slide 21) ⭐ quan trọng nhất

- Server **không giữ session state**.
- Server coi **mỗi request là mới**: không session, không lịch sử.
- Ứng dụng stateless **dễ scale hơn**.

```mermaid
sequenceDiagram
    participant C as 📱 Client
    participant LB as ⚖️ Load Balancer
    participant S1 as Server 1
    participant S2 as Server 2
    C->>LB: GET /orders (Authorization: Bearer token)
    LB->>S1: chuyển tới Server 1
    S1-->>C: 200 OK
    C->>LB: GET /orders/15 (Authorization: Bearer token)
    LB->>S2: chuyển tới Server 2
    Note over S2: Không cần biết request trước.<br/>Token trong request đã đủ để xác thực.
    S2-->>C: 200 OK
```

> [!tip] Vì sao stateless thì dễ scale?
> Request nào cũng **mang đủ thông tin** (token, tham số), nên **server nào cũng xử lý được**. Muốn chịu tải gấp đôi thì thêm server, load balancer chia đều, không cần "sticky session". Đây chính là điều kiện để tận dụng **rapid elasticity** của cloud.

> [!danger] Bẫy: lưu session trong RAM của server
> Nếu Server 1 lưu "giỏ hàng" của user trong RAM, request tiếp theo rơi vào Server 2 sẽ **không thấy giỏ hàng**. Server 1 sập thì **mất luôn**. Cách đúng: client gửi token (vd JWT), còn trạng thái lưu ở **database hoặc Redis dùng chung** → [[w9/05-caching-and-redis/00-index|Redis]].

### 2.3 Cache

REST là mô hình *stateless + cache*: response nên ghi rõ **có được cache hay không** (vd header `Cache-Control`). GET lặp lại có thể lấy từ cache, không cần chạm tới server → xem [[w9/05-caching-and-redis/01-caching|Caching]].

### 2.4 Layered system (slide 22)

Client không cần biết phía sau có bao nhiêu tầng. Ví dụ trong slide: **API ở server A**, **dữ liệu ở server B**, **xác thực ở server C**. Ở môn này, tầng giữa thường là **API Gateway** → [[w6/02-api-gateway/00-index|W6 – API Gateway]].

### 2.5 Representation oriented (slide 23)

- Client tương tác với service qua **representation** (bản thể hiện) của resource.
- Nền tảng khác nhau cần **định dạng khác nhau**: JSON, XML.

```
GET /api/v1/rooms/15
Accept: application/json         ← client xin JSON
---
GET /api/v1/rooms/15
Accept: application/xml          ← client khác xin XML, cùng một resource
```

### 2.6 Uniform interface (slide 23–24)

- **PHẢI thống nhất** interface của các resource được expose cho API consumer.
- Tuân theo **đúng nghĩa** của GET, POST, PUT, DELETE.

Pre-class (slide 20) liệt kê 4 phần của Uniform Interface:

| Thành phần | Nghĩa | Ví dụ |
|---|---|---|
| **Resource** | Mỗi resource có **định danh duy nhất**: một URL | `/api/v1/rooms/15` |
| **Representation** | Giá trị/response của resource **tại một thời điểm** | `{"id":15,"status":"AVAILABLE"}` |
| **Self-descriptive messages** | Message tự nói cách xử lý nó | `Content-Type: application/json` |
| **HATEOAS** | *Hypermedia As The Engine Of Application State* | xem bên dưới |

#### HATEOAS (slide 24)

- Client nhận một **response ban đầu**.
- Response **chứa hyperlink**.
- Link cho phép client **đi sang trạng thái tiếp theo** của ứng dụng.

```json
{
  "id": 15,
  "customer": "Zapy",
  "status": "BOOKING",
  "_links": {
    "self":    { "href": "/api/v1/bookings/15" },
    "confirm": { "href": "/api/v1/bookings/15/confirm", "method": "POST" },
    "cancel":  { "href": "/api/v1/bookings/15", "method": "DELETE" }
  }
}
```

> [!example] Ví dụ đời thường: trang web
> Bạn mở trang chủ, trên đó có link "Đặt phòng". Bấm vào thì trang mới có link "Xác nhận" và "Hủy". Bạn **không cần nhớ trước** mọi URL, mà **đi theo link** server đưa. HATEOAS áp dụng đúng ý đó cho API.

---

## 3. Các thao tác REST (slide 25)

| Method | Trên collection `/resources/` | Ý nghĩa | Ví dụ |
|---|---|---|---|
| **GET** | list resources | **Đọc**, không đổi dữ liệu | `GET /api/v1/rooms` |
| **POST** | **append** to resources | **Thêm** mới | `POST /api/v1/rooms` + body |
| **PUT** | **replace** resources | **Thay thế** toàn bộ | `PUT /api/v1/rooms/15` + body đầy đủ |
| **DELETE** | delete resources | **Xóa** | `DELETE /api/v1/rooms/15` |

- *"Operation can change functionality"*: **cùng một URI**, method khác thì ý nghĩa khác.
- **URI thường có version**: `/api/v2.0/list/`, `/api/v3.0/list/`. Nhờ vậy client cũ vẫn dùng v2 trong khi client mới chuyển sang v3.
- **REST endpoint dễ test trực tiếp** (curl, Postman, trình duyệt).

> [!warning] Lỗi thiết kế hay gặp *(ngoài slide)*
> - Dùng động từ trong URI: `POST /createRoom`, `GET /deleteRoom?id=15` ❌ → nên là `POST /rooms`, `DELETE /rooms/15` ✅. **Method là động từ, URI là danh từ.**
> - Dùng GET để thay đổi dữ liệu ❌. GET phải **an toàn** (không đổi dữ liệu), nếu không thì cache hoặc crawler có thể vô tình xóa dữ liệu.
> - Nhầm PUT với POST: **PUT** gọi 2 lần cho cùng kết quả (idempotent); **POST** gọi 2 lần thì có thể tạo ra 2 bản ghi.

---

## 4. Đánh đổi của REST (slide 26)

| Vấn đề | Slide nói | Ví dụ |
|---|---|---|
| **Fixed-structured data** | Định nghĩa request/response **cứng nhắc** | Muốn thêm một field thì phải sửa API, có khi phải ra version mới |
| **Over-fetching** | **Một lần lấy tất cả**, kèm nhiều dữ liệu thừa | Màn hình chỉ cần `name`, nhưng `GET /users/1` trả về 30 field |
| **Under-fetching** | Phải gọi **nhiều REST call** để lấy dữ liệu từ nhiều nguồn | Trang profile phải gọi `/users/1`, `/users/1/posts`, `/users/1/followers` |

> *"**GraphQL** provides a solution to these concerns."*

```mermaid
flowchart LR
    subgraph RESTG["🌐 REST: nhiều endpoint"]
        direction TB
        C1["📱 Client"] --> E1["GET /users/1<br/>(30 field, thừa)"]
        C1 --> E2["GET /users/1/posts"]
        C1 --> E3["GET /users/1/followers"]
    end
    subgraph GQL["◈ GraphQL: một endpoint"]
        direction TB
        C2["📱 Client"] --> Q["POST /graphql<br/>{ user(id:1){ name posts{title} } }"]
    end
    style RESTG fill:#fdedec,stroke:#e74c3c,color:#1a1a1a
    style GQL fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
```

> [!tip] GraphQL không "thay thế" REST *(ngoài slide)*
> GraphQL cho client **tự chọn field** trong một lần gọi, nên hết over/under-fetching. Đổi lại, **cache HTTP khó hơn** (mọi thứ là `POST /graphql`) và server phức tạp hơn. REST vẫn là lựa chọn mặc định cho API đơn giản và public API.

```chart
type: radar
labels: [Đơn giản, Dễ cache HTTP, Linh hoạt dữ liệu, Ít request, Dễ test trực tiếp]
series:
  - title: REST
    data: [5, 5, 2, 2, 5]
  - title: GraphQL
    data: [3, 2, 5, 5, 3]
width: 60%
beginAtZero: true
```

> Thang 1–5, minh họa định tính *(ngoài slide)*.

## 🔗 Liên kết kiến thức
- REST = Transient Sync; khi cần async thì dùng Kafka → [[w7/00-index|W7 – Communication]]
- Layered system trong microservices → [[w6/02-api-gateway/00-index|W6 – API Gateway]]
- Khi REST call tới service bị lỗi → [[w8/00-index|W8 – Circuit Breaker]]
- Tăng tốc GET bằng cache → [[w9/05-caching-and-redis/01-caching|Caching]]
