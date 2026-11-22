---
tags: [week1, c4-model, c4-level-4]
up: "[[c4-01-overview]]"
aliases: [C4 06 L4 Code And Supplementary]
---
# Level 4 — Code & các sơ đồ bổ trợ

> [!abstract] Tóm tắt
> **L4** mở một component ra thành **class/interface** (thường là UML class diagram, nên để IDE sinh). Ngoài 4 level còn có **System Landscape**, **Dynamic** và **Deployment** diagram.

**Điều hướng:** [[knowledge/w1/03-c4-model/00-index|Mục lục thư mục]]

## 1. Level 4 — Code

| Thuộc tính | Giá trị |
|---|---|
| **Scope** | Một component |
| **Elements** | Class, interface, function, bảng DB… |
| **Audience** | Developers |
| **Nên vẽ?** | ⚠️ Hiếm khi — chỉ cho phần logic phức tạp/quan trọng |

Ví dụ: mở component `Order Service` của FoodNow.

```mermaid
classDiagram
    class OrderService {
        <<interface>>
        +placeOrder(cart) Order
        +cancel(orderId)
    }
    class OrderServiceImpl {
        -OrderRepository repo
        -PaymentAdapter payment
        +placeOrder(cart) Order
        +cancel(orderId)
    }
    class Order {
        +Long id
        +List~Item~ items
        +total() BigDecimal
    }
    OrderService <|.. OrderServiceImpl
    OrderServiceImpl --> Order : tạo
```

## 2. Sơ đồ bổ trợ

| Sơ đồ | Trả lời câu hỏi | Ví dụ |
|---|---|---|
| **System Landscape** | Công ty có những hệ thống nào, liên quan ra sao? | Mọi hệ thống của một ngân hàng |
| **Dynamic** | Một luồng nghiệp vụ đi qua các phần tử **theo thứ tự** nào? | Luồng "đặt món" |
| **Deployment** | Container chạy trên **máy/cloud nào**? | API trên AWS ECS, DB trên RDS |

### Dynamic diagram — luồng đặt món FoodNow

```mermaid
sequenceDiagram
    actor KH as Khách hàng
    participant SPA as Web App (React)
    participant API as API (Spring Boot)
    participant DB as Database
    participant VNP as VNPay
    KH->>SPA: 1. Bấm "Đặt món"
    SPA->>API: 2. POST /orders [JSON/HTTPS]
    API->>DB: 3. Lưu đơn (PENDING)
    API->>VNP: 4. Tạo giao dịch
    VNP-->>API: 5. URL thanh toán
    API-->>SPA: 6. Trả URL
    SPA-->>KH: 7. Chuyển sang trang VNPay
```

### Deployment diagram — FoodNow trên AWS

```mermaid
flowchart TB
    subgraph AWS["☁️ AWS ap-southeast-1"]
        subgraph CF["CloudFront + S3 (static hosting)"]
            spa["Web App [React]"]
        end
        subgraph ECS["ECS Fargate cluster"]
            api1["API [Spring Boot] ×2"]
        end
        subgraph RDS["Amazon RDS"]
            db[("PostgreSQL")]
        end
        s3[("S3 bucket: ảnh món")]
    end
    phone["📱 Điện thoại khách"] --> spa
    spa --> api1 --> db
    api1 --> s3
```

> [!tip] Phân biệt
> **Container diagram** = *cái gì* chạy. **Deployment diagram** = chạy *ở đâu*.

---
⬅️ [[c4-05-L3-component]] · ➡️ [[c4-07-design-process-and-practice]]


## 🔗 Liên kết kiến thức
- [[knowledge/w1/03-c4-model/00-index|Mục lục thư mục]]