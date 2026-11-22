---
tags: [week1, component-guide, notation]
up: "[[w1/04-component-guide/00-index|Component Guide — Mục lục]]"
aliases: [Comp 04 Notation And Templates]
---
# 04 · Ký hiệu & Template

> [!abstract] Tóm tắt
> Mỗi **hộp** có 3 dòng: **Tên · [Loại: Công nghệ] · Mô tả**. Mỗi **mũi tên** có: **động từ + [giao thức nếu qua mạng]**. Mỗi sơ đồ có **tiêu đề + legend**. Bên dưới có template copy-paste cho **Mermaid (Obsidian)**, **C4-PlantUML** và **Structurizr DSL**.

**Điều hướng:** [[knowledge/w1/04-component-guide/00-index|Mục lục thư mục]]

## 1. Giải phẫu một hộp component

```mermaid
flowchart LR
    box["<b>Order Service</b><br/>[Component: Spring Bean]<br/><br/>Tạo đơn, tính tổng tiền,<br/>quản lý trạng thái đơn"]
    n1["① Tên — danh từ nghiệp vụ"] -.-> box
    n2["② Loại + công nghệ"] -.-> box
    n3["③ Trách nhiệm — 1 câu"] -.-> box
    style box fill:#85bbf0,color:#000,stroke:#5d82a8,stroke-width:2px
    classDef note fill:#fff9c4,color:#000,stroke:#f9a825
    class n1,n2,n3 note
```

| Phần | Quy tắc | ✅ | ❌ |
|---|---|---|---|
| Tên | Danh từ, theo nghiệp vụ | `Statement Component` | `StmtSvcImpl2` |
| Loại: công nghệ | Framework / stereotype cụ thể | `[Component: Spring MVC]` | `[Java]` |
| Mô tả | 1 câu, nói **làm gì** | *"Gửi email cho người dùng"* | *"Class xử lý"* |

## 2. Mũi tên

| Quy tắc | ✅ | ❌ |
|---|---|---|
| **Một chiều**, hướng = chiều **phụ thuộc / gọi** | `Controller → Service` | Mũi tên 2 đầu |
| Nhãn là **động từ** thể hiện ý định | *"Validates credentials using"* | *"uses"*, không nhãn |
| Qua mạng → **ghi giao thức** | *"Reads from and writes to [MySQL protocol]"* | Bỏ trống |
| Trong cùng process → **không bắt buộc** giao thức | *"Requests statements from"* | `[method call]` (thừa) |

> [!tip] Mẹo đặt nhãn
> Đọc to thành câu: **[Hộp nguồn] + [nhãn] + [Hộp đích]** phải ra câu có nghĩa.
> *"Sign In API **validates credentials using** Security Component"* ✅

## 3. Màu & hình dạng chuẩn C4

| Phần tử | Màu nền | Hình |
|---|---|---|
| Person | `#08427b` xanh đậm | Hình người / hộp bo góc |
| Software System (của mình) | `#1168bd` | Hộp |
| Container | `#438dd5` | Hộp; DB = **hình trụ**; SPA = **cửa sổ trình duyệt** |
| Component | `#85bbf0` xanh nhạt | Hộp (có thể thêm biểu tượng UML component) |
| External | `#999999` xám | Hộp |

> [!warning] Màu không bắt buộc, **legend thì bắt buộc**
> C4 không ép màu. Nhưng nếu dùng màu/hình gì thì phải có **chú giải** để người đọc hiểu.

## 4. Template Mermaid (dùng ngay trong Obsidian)

````markdown
```mermaid
flowchart TB
    %% ===== Hàng xóm gọi vào =====
    caller["Tên Container<br/>[Container: Công nghệ]"]

    %% ===== Container đang xét =====
    subgraph CT["Tên Container [Container: Công nghệ]"]
        direction TB
        in1["Controller A<br/>[Component: ...]<br/>Mô tả"]
        core1["Service A<br/>[Component: ...]<br/>Mô tả"]
        out1["Repository A<br/>[Component: ...]<br/>Mô tả"]
    end

    %% ===== Hàng xóm bị gọi =====
    db[("Database<br/>[Container: ...]")]
    ext["Hệ thống ngoài<br/>[Software System]"]

    caller -- "Động từ<br/>[JSON/HTTPS]" --> in1
    in1 -- "Động từ" --> core1
    core1 -- "Động từ" --> out1
    out1 -- "Đọc/ghi<br/>[SQL]" --> db

    classDef cont fill:#438dd5,color:#1a1a1a
    classDef comp fill:#85bbf0,color:#000
    classDef ext fill:#999,color:#1a1a1a
    class caller,db cont
    class in1,core1,out1 comp
    class ext ext
```
````

## 5. Template C4-PlantUML (chuẩn C4, có legend tự động)

Dán vào [plantuml.com](https://www.plantuml.com/plantuml) hoặc extension PlantUML của VS Code.

```plantuml
@startuml
!include https://raw.githubusercontent.com/plantuml-stdlib/C4-PlantUML/master/C4_Component.puml
title Component diagram – FoodNow – API Application

Container(spa, "Web App", "React", "Giao diện đặt món")
ContainerDb(db, "Database", "PostgreSQL", "Món, đơn, user")
System_Ext(vnp, "VNPay", "Cổng thanh toán")

Container_Boundary(api, "API Application") {
  Component(oc, "Order Controller", "Spring REST", "API đặt & xem đơn")
  Component(os, "Order Service", "Spring Bean", "Tạo đơn, tính tiền")
  Component(repo, "Order Repository", "Spring Data JPA", "Truy cập dữ liệu đơn")
  Component(pay, "Payment Adapter", "Spring Bean", "Bọc API VNPay")
}

Rel(spa, oc, "Đặt món", "JSON/HTTPS")
Rel(oc, os, "Tạo đơn bằng")
Rel(os, repo, "Lưu đơn bằng")
Rel(os, pay, "Thanh toán qua")
Rel(repo, db, "Đọc/ghi", "SQL/JDBC")
Rel(pay, vnp, "Tạo giao dịch", "HTTPS")

SHOW_LEGEND()
@enduml
```

## 6. Template Structurizr DSL (model 1 lần, sinh mọi level)

Chạy bằng [Structurizr Playground](https://structurizr.com/dsl). Ưu điểm: **L1, L2, L3 sinh từ cùng 1 model** → luôn nhất quán.

```text
workspace "FoodNow" {
  model {
    customer = person "Khách hàng"
    vnpay = softwareSystem "VNPay" "Cổng thanh toán" "External"
    foodnow = softwareSystem "FoodNow" {
      spa = container "Web App" "Giao diện đặt món" "React" "Browser"
      db  = container "Database" "Món, đơn, user" "PostgreSQL" "Database"
      api = container "API Application" "Xử lý nghiệp vụ" "Spring Boot" {
        oc   = component "Order Controller" "API đặt & xem đơn" "Spring REST"
        os   = component "Order Service" "Tạo đơn, tính tiền" "Spring Bean"
        repo = component "Order Repository" "Truy cập dữ liệu đơn" "Spring Data JPA"
        pay  = component "Payment Adapter" "Bọc API VNPay" "Spring Bean"
      }
    }
    customer -> spa "Dùng"
    spa  -> oc   "Đặt món" "JSON/HTTPS"
    oc   -> os   "Tạo đơn bằng"
    os   -> repo "Lưu đơn bằng"
    os   -> pay  "Thanh toán qua"
    repo -> db   "Đọc/ghi" "SQL/JDBC"
    pay  -> vnpay "Tạo giao dịch" "HTTPS"
  }
  views {
    systemContext foodnow { include * autolayout lr }
    container foodnow     { include * autolayout lr }
    component api         { include * autolayout tb }
    styles {
      element "Database" { shape Cylinder }
      element "Browser"  { shape WebBrowser }
      element "External" { background #999999 color #ffffff }
    }
    theme default
  }
}
```

## 7. Nên dùng công cụ nào?

| Công cụ | Ưu | Nhược | Khi nào dùng |
|---|---|---|---|
| **Mermaid** (Obsidian) | Ngay trong ghi chú, nhanh | Không có ký hiệu C4 chuẩn, khó dàn trang | Học, nháp |
| **draw.io / diagrams.net** (có thư viện C4) | Kéo thả, đẹp, tuỳ biến | Phải tự giữ nhất quán giữa các level | Nộp bài, slide |
| **C4-PlantUML** | Ký hiệu chuẩn, legend tự động, lưu bằng text | Dàn trang tự động đôi khi xấu | Tài liệu trong repo |
| **Structurizr DSL** | 1 model → mọi view, luôn nhất quán | Phải học cú pháp | Dự án nhóm dài hạn |

---
⬅️ [[comp-03-finding-components]] · ➡️ [[comp-05-walkthrough-internet-banking]]


## 🔗 Liên kết kiến thức
- [[knowledge/w1/04-component-guide/00-index|Mục lục thư mục]]