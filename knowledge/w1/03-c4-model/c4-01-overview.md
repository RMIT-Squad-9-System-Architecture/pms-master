---
tags: [week1, c4-model]
up: "[[w1/00-index|Week 1 — Mục lục]]"
aliases: [C4 tổng quan]
---
# C4 Model — Tổng quan

> [!abstract] Tóm tắt trong 1 câu
> **C4 = Google Maps cho phần mềm.** Cùng một hệ thống, ta "zoom" dần: **Context → Container → Component → Code**. Mỗi mức zoom trả lời **một câu hỏi** và phục vụ **một nhóm người đọc**.

**Điều hướng:** [[knowledge/w1/03-c4-model/00-index|Mục lục thư mục]]

## 1. Phép ẩn dụ bản đồ

| Google Maps | Level | Câu hỏi sơ đồ trả lời | Ai đọc? | Ghi chú |
|---|---|---|---|---|
| 🌏 Quốc gia | **L1 – System Context** | Hệ thống **là gì**, **ai dùng**, nói chuyện với **hệ thống nào**? | Mọi người | [[c4-02-L1-system-context]] |
| 🏙️ Thành phố | **L2 – Container** | Bên trong có **app / database nào**, **công nghệ gì**? | Dev, DevOps, Architect | [[c4-04-L2-container]] |
| 🏘️ Khu phố | **L3 – Component** | Trong **một app** chia thành **khối chức năng nào**? | Dev, Architect | [[c4-05-L3-component]] |
| 🏠 Ngôi nhà | **L4 – Code** | Khối chức năng được viết bằng **class/hàm nào**? | Dev | [[c4-06-L4-code-and-supplementary]] |

> [!tip] Quy tắc vàng
> **Mỗi sơ đồ chỉ ở MỘT mức zoom.** Đừng vẽ database (L2) cạnh class `OrderService` (L4) trên cùng một hình.

```mermaid
flowchart LR
    L1["🌏 L1<br/>System Context"] -- "zoom vào<br/>1 system" --> L2["🏙️ L2<br/>Container"]
    L2 -- "zoom vào<br/>1 container" --> L3["🏘️ L3<br/>Component"]
    L3 -- "zoom vào<br/>1 component" --> L4["🏠 L4<br/>Code"]
    style L1 fill:#08427b,color:#fff
    style L2 fill:#1168bd,color:#fff
    style L3 fill:#438dd5,color:#1a1a1a
    style L4 fill:#85bbf0,color:#000
```

## 2. Năm "viên gạch" của C4

Toàn bộ C4 chỉ dùng **5 loại phần tử**, lồng nhau như búp bê Nga:

```mermaid
flowchart LR
    P["👤 Person"] -. "sử dụng" .-> S["📦 Software System"]
    S -- "chứa nhiều" --> C["🧱 Container"]
    C -- "chứa nhiều" --> K["⚙️ Component"]
    K -- "được viết bằng" --> D["📄 Code"]
    classDef person fill:#08427b,color:#fff
    classDef system fill:#1168bd,color:#fff
    classDef container fill:#438dd5,color:#1a1a1a
    classDef component fill:#85bbf0,color:#000
    classDef code fill:#ddd,color:#000
    class P person
    class S system
    class C container
    class K component
    class D code
```

| Phần tử | Nói kiểu đời thường | Phép thử nhanh | Ví dụ |
|---|---|---|---|
| **Person** | Người thật dùng hệ thống | Là con người / vai trò? | Khách hàng, Admin |
| **Software System** | Thứ mang lại giá trị, **do 1 team sở hữu** | Team nào chịu trách nhiệm khi nó sập? | Internet Banking, VNPay |
| **Container** | Thứ **phải chạy** hoặc **chứa dữ liệu** | Start/stop/deploy riêng được không? | React SPA, Spring API, MySQL, S3 |
| **Component** | Nhóm code sau **1 interface rõ ràng**, chạy **chung process** với container | Là 1 "module chức năng" trong app? | `OrderController`, `SecurityComponent` |
| **Code** | Class, interface, function | — | `Order.java` |

> [!warning] Container ≠ Docker
> "Container" trong C4 = **ranh giới runtime**: một app hoặc một kho dữ liệu, chạy ở đâu cũng được.

## 3. Cây quyết định: System, Container hay Component?

```mermaid
flowchart TD
    A{"Là con người<br/>/ vai trò?"} -- Có --> P["👤 Person"]
    A -- Không --> B{"Team MÌNH code,<br/>deploy, chịu trách nhiệm<br/>khi nó sập?"}
    B -- Không --> E["📦 External Software System"]
    B -- Có --> C{"Chạy như 1 process riêng<br/>hoặc là kho dữ liệu riêng?"}
    C -- Có --> CT["🧱 Container"]
    C -- "Không, chạy chung process" --> D{"Nhóm chức năng sau<br/>1 interface rõ ràng?"}
    D -- Có --> CP["⚙️ Component"]
    D -- "Không (class lẻ, JAR, folder)" --> X["📄 Code — thường không vẽ"]
    classDef ans fill:#d4edda,color:#000,stroke:#28a745
    class P,E,CT,CP,X ans
```

## 4. So sánh 4 level

```chart
type: radar
labels: [Mức chi tiết, Mức kỹ thuật, Tần suất cập nhật, Non-tech hiểu được, Nên vẽ cho mọi dự án]
series:
  - title: L1 Context
    data: [1, 1, 1, 5, 5]
  - title: L2 Container
    data: [2, 4, 2, 3, 5]
  - title: L3 Component
    data: [4, 5, 4, 1, 2]
  - title: L4 Code
    data: [5, 5, 5, 1, 1]
beginAtZero: true
width: 80%
```

> [!note] Đọc biểu đồ
> **L1 + L2 nên luôn có** (rẻ, ít thay đổi, ai cũng hiểu). **L3, L4 tuỳ chọn** — chỉ vẽ khi thật sự giúp ích.

## 5. Hiểu lầm phổ biến

| ❌ Hiểu sai | ✅ Hiểu đúng |
|---|---|
| Container = Docker container | Container = app đang chạy **hoặc** data store |
| File JAR / DLL là container | JAR là file tĩnh; container phải **đang chạy** |
| JAR / package / folder là component | Component là **nhóm chức năng logic** |
| 3 app trên 1 server = 1 container | **3 container** — phần cứng là việc của Deployment diagram |
| Cloud service luôn là External | **S3, RDS bạn quản lý dữ liệu** = Container; **SES chỉ gọi API** = External |

## 6. Cheat sheet

| | L1 Context | L2 Container | L3 Component | L4 Code |
|---|---|---|---|---|
| **Scope** | 1 software system | 1 software system | 1 container | 1 component |
| **Phần tử chính** | Hệ thống của mình | Container bên trong | Component bên trong | Class, interface |
| **Phần tử phụ** | Person, External System | Person, External System | Container/System/Person nối trực tiếp | — |
| **Ghi công nghệ?** | ❌ | ✅ | ✅ | ✅ |
| **Người đọc** | Mọi người | Dev, DevOps, Architect | Dev, Architect | Dev |
| **Nên vẽ?** | ✅ Luôn | ✅ Luôn | ⚠️ Khi có giá trị | ⚠️ Hiếm, để tool sinh |

---
⬅️ [[arch-01-software-architecture-basics]] · ➡️ [[c4-02-L1-system-context]]

____




## 🔗 Liên kết kiến thức
- [[knowledge/w1/03-c4-model/00-index|Mục lục thư mục]]