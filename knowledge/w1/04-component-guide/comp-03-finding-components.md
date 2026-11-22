---
tags: [week1, component-guide]
up: "[[w1/04-component-guide/00-index|Component Guide — Mục lục]]"
aliases: [Comp 03 Finding Components]
---
# 03 · Tìm Component: từ code và từ yêu cầu

> [!abstract] Tóm tắt
> - **Đã có code** → đọc cấu trúc thư mục / annotation, bỏ class model & util, **gộp interface + implementation**.
> - **Chưa có code** (đang design) → đi từ **use case**: mỗi nhóm use case → 1 cửa vào + 1 service; mỗi hệ thống ngoài → 1 adapter.

**Điều hướng:** [[knowledge/w1/04-component-guide/00-index|Mục lục thư mục]]

## Cách A — Đã có code (reverse-engineering)

### Quy tắc chung (từ ví dụ Spring PetClinic)

```mermaid
flowchart LR
    A["Tất cả class"] --> B{"Là model/DTO/<br/>entity/util?"}
    B -- Có --> X["🗑️ Bỏ"]
    B -- Không --> C{"Là Controller /<br/>entry point?"}
    C -- Có --> D["1 controller =<br/>1 component"]
    C -- Không --> E["Gộp interface +<br/>implementation =<br/>1 component"]
```

### Theo từng phong cách kiến trúc

| Phong cách | Cấu trúc code thường gặp | Component là |
|---|---|---|
| **Layered** (MVC) | `controller/`, `service/`, `repository/` | Mỗi controller; mỗi cặp `XService`+`XServiceImpl`; mỗi `XRepository` |
| **Feature-based** (package by feature) | `order/`, `menu/`, `auth/` | Thường **mỗi feature folder = 1–3 component** (API + logic + data) |
| **Hexagonal** (ports & adapters) | `domain/`, `application/`, `adapters/in`, `adapters/out` | Mỗi **adapter** (in/out) và mỗi **use case/application service** |
| **NestJS** | `@Module`, `@Controller`, `@Injectable` | Mỗi `@Module` nghiệp vụ, hoặc tách Controller/Service nếu module lớn |
| **Express (Node)** | `routes/`, `middlewares/`, `services/` | Mỗi router nhóm; middleware auth; mỗi service |
| **React SPA** | `pages/`, `components/`, `hooks/`, `api/` | Mỗi **page/feature**, nhóm **custom hooks** dùng chung, **API client** |

> [!example] Layered → Component
> ```
> src/
> ├─ controller/OrderController.java      → [Order Controller]
> ├─ service/OrderService.java            ┐
> ├─ service/impl/OrderServiceImpl.java   ┘→ [Order Service]
> ├─ repository/OrderRepository.java      → [Order Repository]
> ├─ model/Order.java                     → (bỏ — domain model)
> └─ util/DateUtils.java                  → (bỏ — tiện ích)
> ```

> [!warning] Đừng ánh xạ máy móc folder = component
> Một folder `common/` chứa 30 class lộn xộn **không** phải component. Một component có thể trải trên nhiều package. Hỏi: *"Nhóm này có một trách nhiệm & một interface không?"*

## Cách B — Chưa có code (đang design)

### Bước 1: Liệt kê use case của container

| Use case FoodNow (API) | Nhóm nghiệp vụ |
|---|---|
| Đăng ký, đăng nhập, đổi mật khẩu | **Auth** |
| Xem menu, tìm món | **Menu** |
| Thêm vào giỏ, đặt món, huỷ đơn | **Order** |
| Thanh toán, nhận callback | **Payment** |
| Gửi email xác nhận | **Notification** |

### Bước 2: Ma trận ra component

| Nhóm | Cửa vào | Lõi | Cửa ra |
|---|---|---|---|
| Auth | `Sign In Controller` | `Security Component` | `User Repository` |
| Menu | `Menu Controller` | `Menu Service` | `Menu Repository`, `Image Storage Adapter` |
| Order | `Order Controller` | `Order Service` | `Order Repository` |
| Payment | `Payment Callback Controller` | *(dùng `Order Service`)* | `Payment Adapter` |
| Notification | — | — | `Email Component` |

> [!tip] Gộp hay tách?
> - **Gộp** khi component quá nhỏ (1 method) hoặc luôn đổi cùng nhau.
> - **Tách** khi một component có > 1 lý do để thay đổi, hoặc có team/người khác nhau phụ trách.
> - Mục tiêu: **5–15 component** mỗi sơ đồ. Nhiều hơn → gộp lại theo nhóm nghiệp vụ; hoặc tách thành nhiều sơ đồ L3.

```chartsview
type: Bar
data:
  - group: "Auth"
    components: 3
  - group: "Menu"
    components: 4
  - group: "Order"
    components: 3
  - group: "Payment"
    components: 2
  - group: "Notification"
    components: 1
options:
  xField: "components"
  yField: "group"
  seriesField: "group"
  legend: false
  label:
    position: "right"
```
*Số component theo nhóm nghiệp vụ — tổng 13, nằm trong ngưỡng 5–15.*

---
⬅️ [[comp-02-seven-step-process]] · ➡️ [[comp-04-notation-and-templates]]


## 🔗 Liên kết kiến thức
- [[knowledge/w1/04-component-guide/00-index|Mục lục thư mục]]