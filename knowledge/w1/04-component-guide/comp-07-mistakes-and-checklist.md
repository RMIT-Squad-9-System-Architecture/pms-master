---
tags: [week1, component-guide, checklist]
up: "[[w1/04-component-guide/00-index|Component Guide — Mục lục]]"
aliases: [Comp 07 Mistakes And Checklist]
---
# 07 · Lỗi thường gặp & Checklist review

> [!abstract] Tóm tắt
> 10 lỗi hay gặp nhất khi vẽ component diagram, cách nhận biết và cách sửa — kèm checklist để tự kiểm tra trước khi nộp.

**Điều hướng:** [[knowledge/w1/04-component-guide/00-index|Mục lục thư mục]]

## 1. Mười lỗi phổ biến

| # | Lỗi | Dấu hiệu | Cách sửa |
|---|---|---|---|
| 1 | **Sai scope** | Có component của 2 container trong cùng khung | Mỗi sơ đồ L3 = 1 container |
| 2 | **Vẽ class thay vì component** | 30+ hộp, có `UserDTO`, `DateUtils` | Bỏ model/DTO/util, gộp interface + impl |
| 3 | **Component "thùng rác"** | Tên `Utils`, `Common`, `Helper`, `Manager` | Chia theo trách nhiệm nghiệp vụ |
| 4 | **Nhầm React component với C4 component** | Mỗi nút bấm là một hộp | Gộp theo tính năng/trang |
| 5 | **Mũi tên không nhãn** | Chỉ có đường nối | Thêm động từ; ra ngoài container thêm giao thức |
| 6 | **Mũi tên hai chiều** | `A ↔ B` | Vẽ 2 mũi tên một chiều hoặc chỉ giữ chiều gọi |
| 7 | **Thiếu hàng xóm** | Repository không nối tới DB nào | Bước 3: copy mọi thứ nối trực tiếp từ L2 |
| 8 | **Không khớp L2** | L2 có SPA → API, L3 không có mũi tên nào từ SPA | Mọi mũi tên L2 vào/ra container phải xuất hiện ở L3 |
| 9 | **Gọi thẳng DB từ controller** | `Controller → Database` | Đi qua Repository (trừ khi đó là quyết định có chủ đích) |
| 10 | **Thiếu tiêu đề / legend** | Không biết màu nghĩa là gì | Thêm `Component diagram – <System> – <Container>` + legend |

## 2. Trước & sau

> [!failure] ❌ Trước
> ```mermaid
> flowchart LR
>     a["UserController"] --- b["UserServiceImpl"]
>     b --- c["UserService"]
>     b --- d["UserDTO"]
>     b --- e["Utils"]
>     a --- f[("MySQL")]
> ```
> Sai: class lẻ (`UserServiceImpl` + `UserService` tách rời), có DTO/Utils, không nhãn, không hướng, controller gọi thẳng DB, không công nghệ.

> [!success] ✅ Sau
> ```mermaid
> flowchart LR
>     subgraph API["API [Container: Spring Boot]"]
>         a["User Controller<br/>[Spring MVC]<br/>API quản lý user"]
>         b["User Service<br/>[Spring Bean]<br/>Nghiệp vụ user"]
>         r["User Repository<br/>[Spring Data JPA]"]
>     end
>     f[("Database<br/>[Container: MySQL]")]
>     a -- "Quản lý user bằng" --> b
>     b -- "Lưu/đọc user bằng" --> r
>     r -- "Đọc/ghi [JDBC]" --> f
>     classDef comp fill:#85bbf0,color:#000
>     class a,b,r comp
> ```

## 3. Checklist trước khi nộp

> [!check] Scope & phần tử
> - [ ] Tiêu đề dạng *Component diagram – [System] – [Container]*
> - [ ] Chỉ **1 container** được mở ra
> - [ ] 5–15 component
> - [ ] Không có class model / DTO / util
> - [ ] Mọi hàng xóm nối trực tiếp đều có mặt, nằm **ngoài** khung

> [!check] Mỗi hộp
> - [ ] Tên là danh từ nghiệp vụ
> - [ ] Có `[Component: công nghệ]`
> - [ ] Có mô tả 1 câu

> [!check] Mỗi mũi tên
> - [ ] Một chiều
> - [ ] Có nhãn động từ, đọc thành câu được
> - [ ] Ra khỏi container → có `[giao thức]`

> [!check] Nhất quán
> - [ ] Khớp với Container diagram (L2)
> - [ ] Có legend
> - [ ] Không có phụ thuộc vòng (A → B → A)

---
⬅️ [[comp-06-example-react-lazy-loading]] · ➡️ [[comp-08-exercises]]


## 🔗 Liên kết kiến thức
- [[knowledge/w1/04-component-guide/00-index|Mục lục thư mục]]