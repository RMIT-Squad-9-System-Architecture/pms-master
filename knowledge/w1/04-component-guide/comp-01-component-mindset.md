---
tags: [week1, component-guide]
up: "[[w1/04-component-guide/00-index|Component Guide — Mục lục]]"
aliases: [Comp 01 Component Mindset]
---
# 01 · Tư duy Component

> [!abstract] Tóm tắt
> Một component tốt **làm một việc**, **có cửa vào rõ ràng (interface)**, và **giấu chi tiết bên trong**. Component diagram trả lời: *"Nếu tôi phải sửa tính năng X, tôi động vào khối nào, và nó ảnh hưởng tới khối nào?"*

**Điều hướng:** [[knowledge/w1/04-component-guide/00-index|Mục lục thư mục]]

## 1. Component nằm ở đâu trong C4?

```mermaid
flowchart LR
    subgraph SYS["Software System"]
        subgraph CT["Container (1 process đang chạy)"]
            c1["Component A"]
            c2["Component B"]
            c3["Component C"]
        end
        db[("Container: DB")]
    end
    c1 --> c2 --> c3
    c3 --> db
    classDef comp fill:#85bbf0,color:#000
    class c1,c2,c3 comp
```

| So sánh | Container | Component | Class |
|---|---|---|---|
| Deploy riêng được? | ✅ | ❌ | ❌ |
| Chạy process riêng? | ✅ | ❌ (chung process) | ❌ |
| Có interface rõ ràng? | API/giao thức mạng | **Interface trong code** | Có thể |
| Số lượng điển hình | 2–10 / hệ thống | **5–15 / container** | Hàng trăm |
| Gọi nhau bằng | HTTP, SQL, message… | **Gọi hàm / method** | Gọi method |

> [!important] Hệ quả quan trọng
> Mũi tên **giữa 2 component cùng container** = gọi hàm trong cùng process → thường **không cần** ghi giao thức.
> Mũi tên **từ component ra container khác** = qua mạng → **phải** ghi giao thức (`[JSON/HTTPS]`, `[SQL]`).

## 2. Ẩn dụ: nhà hàng

Container `Backend` giống **một nhà hàng**; component là **các bộ phận**:

| Bộ phận nhà hàng | Component tương ứng | Interface (cửa vào) |
|---|---|---|
| Lễ tân nhận khách | `Sign In Controller` | `POST /login` |
| Bồi bàn nhận order | `Order Controller` | `POST /orders` |
| Bếp trưởng | `Order Service` | `placeOrder(cart)` |
| Kho nguyên liệu | `Order Repository` | `save(order)` |
| Thu ngân (gọi ngân hàng) | `Payment Adapter` | `charge(amount)` |
| Bảo vệ kiểm tra vé | `Security Component` | `validateToken(jwt)` |

Bồi bàn **không** tự vào kho lấy đồ — họ đi qua bếp. Đó là **quy tắc phụ thuộc**, và component diagram thể hiện chính điều này.

## 3. Component tốt vs xấu

| Tiêu chí | ✅ Tốt | ❌ Xấu |
|---|---|---|
| **Trách nhiệm** | Mô tả trong 1 câu, không có chữ "và" | "Xử lý user **và** đơn hàng **và** email" |
| **Tên** | Danh từ theo nghiệp vụ: `Statement Component` | `Utils`, `Helper`, `Manager`, `Common` |
| **Interface** | Ít method, rõ ý: `sendEmail(to, body)` | Lộ hết chi tiết bên trong |
| **Cohesion** (gắn kết) | Code bên trong cùng phục vụ 1 mục đích | Gom đại cho đủ |
| **Coupling** (phụ thuộc) | Ít mũi tên ra/vào | Nối với gần như mọi component khác |
| **Chu trình** | Không có A → B → A | Phụ thuộc vòng tròn |

```chart
type: bar
labels: [Trách nhiệm rõ, Tên nghiệp vụ, Interface gọn, Cohesion cao, Coupling thấp]
series:
  - title: Component tốt
    data: [5, 5, 4, 5, 4]
  - title: "Component 'Utils'"
    data: [1, 1, 2, 1, 1]
beginAtZero: true
width: 80%
```

## 4. Khi nào nên / không nên vẽ?

```mermaid
flowchart TD
    A{"Container có ≥ 5 khối<br/>chức năng đáng kể?"} -- Không --> N["❌ Không cần — L2 là đủ"]
    A -- Có --> B{"Có người mới vào team<br/>hoặc cần phân việc?"}
    B -- Có --> Y["✅ Nên vẽ"]
    B -- Không --> C{"Đang thiết kế / review<br/>kiến trúc container này?"}
    C -- Có --> Y
    C -- Không --> M["⚠️ Tuỳ chọn — cân nhắc<br/>tự sinh từ code"]
    style Y fill:#c8e6c9,color:#000
    style N fill:#ffcdd2,color:#000
    style M fill:#fff9c4,color:#000
```

> [!tip] Trong bài tập / assignment của môn
> Giảng viên thường yêu cầu L3 cho **container quan trọng nhất** (thường là backend API). **Không** cần vẽ L3 cho database.

---
⬅️ [[w1/04-component-guide/00-index|Component Guide — Mục lục]] · ➡️ [[comp-02-seven-step-process]]


## 🔗 Liên kết kiến thức
- [[knowledge/w1/04-component-guide/00-index|Mục lục thư mục]]