---
tags: [week1, software-architecture]
up: "[[w1/00-index|Week 1 — Mục lục]]"
aliases: [Arch 01 Software Architecture Basics]
---
# Nhập môn Kiến trúc Phần mềm

> [!abstract] Tóm tắt
> Kiến trúc phần mềm = **những quyết định thiết kế cấp cao, khó thay đổi**, mô tả hệ thống gồm **thành phần nào** và **chúng giao tiếp ra sao**, sao cho thoả mãn **yêu cầu phi chức năng**.

**Điều hướng:** [[knowledge/w1/02-software-architecture/00-index|Mục lục thư mục]]

## 1. Kiến trúc phần mềm là gì?

- Mô tả **cấu trúc** (các thành phần) và **hành vi** (các quy trình) của hệ thống.
- Tập trung vào **giao tiếp (communication)**: có những thành phần nào, nối với nhau ra sao. **Không** tập trung vào thuật toán hay cấu trúc dữ liệu chi tiết.
- Giải quyết những phần **rất khó thay đổi** sau khi đã xây xong.

> [!quote] Hai câu nên nhớ
> - *"Mọi kiến trúc đều là thiết kế, nhưng không phải thiết kế nào cũng là kiến trúc."*
> - **Eoin Woods:** kiến trúc là tập hợp các quyết định thiết kế mà **nếu sai, dự án có thể bị huỷ**.

```mermaid
flowchart LR
    D["Thiết kế (Design)<br/>tên biến, thuật toán, class..."]
    A["Kiến trúc (Architecture)<br/>chọn monolith/microservice,<br/>SQL/NoSQL, cách giao tiếp..."]
    A -- "là một phần của" --> D
    style A fill:#1168bd,color:#fff
    style D fill:#e3f2fd,color:#000
```

## 2. Ba khía cạnh & định nghĩa Perry–Wolf

| Khía cạnh | Câu hỏi |
|---|---|
| **Structure** (Cấu trúc) | Hệ thống gồm những phần nào? |
| **Communication** (Giao tiếp) | Các phần nói chuyện với nhau thế nào? |
| **Non-functional requirements** | Hệ thống phải *tốt* đến mức nào (nhanh, an toàn, dễ bảo trì…)? |

> [!note] Định nghĩa Perry & Wolf
> **Kiến trúc phần mềm = Elements (Thành phần) + Forms (Hình thức) + Rationale/Constraints (Lý do/Ràng buộc)**
> - *Elements*: các khối xây dựng (xử lý, dữ liệu, kết nối).
> - *Forms*: cách sắp xếp, quan hệ giữa chúng.
> - *Rationale*: **tại sao** chọn như vậy.

## 3. Các góc nhìn kiến trúc Web

| Góc nhìn | Thể hiện gì | Hình |
|---|---|---|
| **Logic** | Liên kết giữa các trang web | ![[Pasted image 20261024124453.png\|300]] |
| **Vật lý** | Phần cứng, cloud, thiết bị người dùng | ![[Pasted image 20261024124507.png\|300]] |
| **Động** | Tương tác Client Widgets ↔ Web Services ↔ Business Logic | ![[Pasted image 20261024124534.png\|300]] |

> [!tip] Liên hệ C4
> Mỗi góc nhìn chỉ trả lời một câu hỏi — đó chính là tinh thần của C4: **mỗi sơ đồ một mức zoom**. Xem [[c4-01-overview]].

## 4. Yêu cầu phi chức năng (NFR)

```mermaid
%%{init: {"theme": "base", "themeVariables": {"git0": "#2C3E50", "gitBranchLabel0": "#ffffff", "cScale0": "#1F618D", "cScaleLabel0": "#ffffff", "cScale1": "#1E8449", "cScaleLabel1": "#ffffff", "cScale2": "#935116", "cScaleLabel2": "#ffffff", "cScale3": "#922B21", "cScaleLabel3": "#ffffff", "cScale4": "#6C3483", "cScaleLabel4": "#ffffff", "cScale5": "#117A65", "cScaleLabel5": "#ffffff", "cScale6": "#A04000", "cScaleLabel6": "#ffffff", "cScale7": "#1A5276", "cScaleLabel7": "#ffffff", "cScale8": "#7D6608", "cScaleLabel8": "#ffffff", "cScale9": "#4A235A", "cScaleLabel9": "#ffffff", "cScale10": "#0E6655", "cScaleLabel10": "#ffffff", "cScale11": "#2C3E50", "cScaleLabel11": "#ffffff"}}}%%
mindmap
  root((NFR))
    Technical constraints
      CPU
      Bộ nhớ
      Dung lượng ổ đĩa
    Business constraints
      Chỉ người dùng của một số cơ quan
      Người dùng có clearance
    Quality attributes
      Performance / Scalability
      Security
      Maintainability
      Reliability
      Deployability
```

| Loại | Ý nghĩa | Ví dụ |
|---|---|---|
| **Technical constraints** | Giới hạn kỹ thuật | Server chỉ có 2GB RAM |
| **Business constraints** | Giới hạn nghiệp vụ | Chỉ nhân viên ngân hàng được truy cập |
| **Quality attributes** | Mức chất lượng mong muốn | Trang tải < 2 giây; uptime 99.9% |

## 5. Vì sao làm phần mềm khó?

Phần mềm là ngành non trẻ, kỳ vọng người dùng cao, và không chạy độc lập.

| Loại khó khăn | Ý nghĩa |
|---|---|
| **Incidental** (ngẫu nhiên) | Có thể vượt qua bằng công cụ, quy trình tốt hơn |
| **Essential** (cốt lõi) | Bản chất của phần mềm, không thể loại bỏ |

> [!warning] 4 khó khăn cốt lõi (Essential)
> 1. **Complexity** — độ phức tạp tăng **phi tuyến** theo kích thước.
> 2. **Conformity** — luôn phải chiều theo môi trường xung quanh.
> 3. **Changeability** — ảo tưởng rằng phần mềm "sửa dễ".
> 4. **Intangibility** — vô hình, không bị định luật vật lý ràng buộc → khó hình dung (vì vậy cần **sơ đồ** như C4).

## 6. Kiểm soát độ phức tạp & quy trình thiết kế

**Cách kiểm soát:** ngôn ngữ bậc cao (OOP), IDE (Eclipse, Visual Studio), **tái sử dụng component**, chiến lược phát triển (Incremental, Evolutionary, Spiral), và **thiết kế từ đầu**.

**Quy trình thiết kế 4 giai đoạn:**

```mermaid
flowchart LR
    subgraph G1 ["1. Feasibility"]
        A["Xác định các<br/>ý tưởng khả thi"]
    end
    subgraph G2 ["2. Preliminary"]
        B["Chọn & phát triển<br/>ý tưởng tốt nhất"]
    end
    subgraph G3 ["3. Detailed"]
        C["Mô tả kỹ thuật<br/>chi tiết"]
    end
    subgraph G4 ["4. Planning"]
        D["Điều chỉnh theo yêu cầu,<br/>phân bổ nhân sự & ngân sách"]
    end
    G1 --> G2 --> G3 --> G4
    style G1 fill:#e3f2fd,stroke:#1565c0,color:#0d47a1
    style G2 fill:#e8f5e9,stroke:#2e7d32,color:#1b5e20
    style G3 fill:#fff3e0,stroke:#ef6c00,color:#1a1a1a
    style G4 fill:#f3e5f5,stroke:#6a1b9a,color:#4a148c
```

## 7. Nguyên lý thiết kế cơ bản

| Nguyên lý | Ý nghĩa | Liên hệ C4 |
|---|---|---|
| **Abstraction** | Top-down (chung → chi tiết) hoặc Bottom-up (chi tiết → khái quát). Biến ý tưởng thành mô hình cụ thể gọi là **Reification** | C4 L1 → L4 chính là top-down |
| **Level of disclosure** | Tinh chỉnh từng bước (step-wise refinement), giải bài toán con rồi ghép lại | Mỗi level "tiết lộ" thêm một lớp chi tiết |
| **Separation of Concerns** | Chia bài toán thành phần độc lập (components & connectors) | Mỗi **component** một trách nhiệm |

> [!caution] Hai vấn đề của Separation of Concerns
> - **Scattering** (phân tán): một tính năng nằm rải rác nhiều nơi — VD: *logging*.
> - **Tangling** (rối): một tính năng đan xen với quá nhiều phần — VD: *hiệu năng*.

---
⬅️ [[course-01-introduction]] · ➡️ [[c4-01-overview]]


## 🔗 Liên kết kiến thức
- [[knowledge/w1/02-software-architecture/00-index|Mục lục thư mục]]