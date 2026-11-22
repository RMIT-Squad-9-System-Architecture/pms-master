---
tags: [week1, c4-model, c4-level-3]
up: "[[c4-01-overview]]"
aliases: [C4 05 L3 Component]
---
# Level 3 — Component Diagram

> [!abstract] Tóm tắt
> **Mở hộp một container ra**: bên trong được chia thành những **khối chức năng** (component) nào, mỗi khối làm gì, và chúng phụ thuộc nhau ra sao.
> 👉 Hướng dẫn vẽ chi tiết từng bước: [[w1/04-component-guide/00-index|Bộ hướng dẫn vẽ Component Diagram]]

**Điều hướng:** [[knowledge/w1/03-c4-model/00-index|Mục lục thư mục]]

## 1. Component là gì?

> [!note] Định nghĩa
> Component = **một nhóm chức năng liên quan**, đóng gói sau **một interface rõ ràng**.
> - **Không** deploy riêng được — container chứa nó mới là đơn vị deploy.
> - Mọi component trong một container chạy **chung một process**.
> - Đóng gói thành JAR/DLL thế nào **không** ảnh hưởng định nghĩa component.

### Component được tạo từ gì (theo ngôn ngữ)

| Mô hình | Component = |
|---|---|
| **OOP** (Java, C#, C++) | Tập class + interface |
| **Thủ tục** (C) | Tập file `.c` trong một thư mục |
| **JavaScript** | Một module gồm object & function |
| **Hàm** (F#, Haskell) | Module nhóm hàm và kiểu dữ liệu |

## 2. Thông số sơ đồ

| Thuộc tính | Giá trị |
|---|---|
| **Scope** | **Một** container |
| **Primary elements** | Các component trong container đó |
| **Supporting elements** | Container khác (cùng hệ thống), People, External systems **nối trực tiếp** với component |
| **Audience** | Software architects & developers |
| **Nên vẽ?** | ⚠️ Chỉ khi thấy có giá trị; nên **tự động sinh** cho tài liệu dài hạn |

## 3. Ví dụ chính thức: Internet Banking — Backend

![[Pasted image 20261024141852.png]]

![A diagram key](https://c4model.com/images/examples/Components-key.png)

> [!tip] Đọc sơ đồ này thế nào?
> Phân tích từng hộp, từng mũi tên có trong [[comp-05-walkthrough-internet-banking]].

## 4. Tìm component từ code (ví dụ Spring PetClinic)

> [!warning] Vấn đề
> Sơ đồ UML class của cả dự án có **quá nhiều chi tiết** → không dùng để bàn kiến trúc được.

```mermaid
flowchart LR
    A["UML class diagram<br/>(hàng trăm class)"] --> B["① Bỏ class model/<br/>domain, util"]
    B --> C["② Mỗi MVC Controller<br/>→ 1 component"]
    C --> D["③ Interface + impl<br/>(Service, Repository)<br/>→ gộp 1 component"]
    D --> E["Component diagram<br/>(5–15 hộp)"]
    style A fill:#ffcdd2,color:#000
    style E fill:#c8e6c9,color:#000
```

- Áp dụng được cho mọi phong cách kiến trúc (layered, hexagonal…).
- Dự án lớn → dùng công cụ **reverse-engineering** thay vì vẽ tay.

## 5. JAR, DLL, package, namespace, folder có phải component?

> [!question] Thường là **KHÔNG**
> C4 thể hiện **đơn vị chạy** (container) và **cách chia chức năng** (component), không phải cách tổ chức file. Đôi khi khớp 1-1 (1 JAR = 1 component trong hexagonal), nhưng một component thường trải trên nhiều JAR, nhất là khi dùng thư viện/framework bên thứ ba.

---
⬅️ [[c4-04-L2-container]] · ➡️ [[c4-06-L4-code-and-supplementary]]


## 🔗 Liên kết kiến thức
- [[knowledge/w1/03-c4-model/00-index|Mục lục thư mục]]