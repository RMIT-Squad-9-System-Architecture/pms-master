---
tags: [architecture-style, n-tier, layered, w2]
aliases: [N-tier, Layered Architecture, Kiến trúc nhiều tầng]
---
# 🏢 N-tier Architecture

> [!abstract] TL;DR
> Chia ứng dụng thành các **layer (logic)** và **tier (vật lý)**. Layer trên gọi layer dưới, **không bao giờ gọi ngược lên**. Đơn giản, quen thuộc, nhưng dễ thành "monolith" khó deploy độc lập.

**Điều hướng:** [[w2/00-index|🏠 W2 Index]] · Next → [[w2/02-modular-monolith-architecture|Modular Monolith]]

---

## 1. Định nghĩa N-tier Architecture

**N-tier Architecture** (Kiến trúc nhiều tầng) là một mô hình thiết kế phần mềm chia ứng dụng thành các **lớp logic (layers)** và các **tầng vật lý (tiers)** riêng biệt.

| **Thành phần** | **Bản chất** | **Vai trò chính** | **Quy tắc tương tác** |
|---|---|---|---|
| **Layers (Lớp)** | Phân chia logic trong code | Quản lý sự phụ thuộc và tách biệt trách nhiệm | Lớp phía trên có thể gọi lớp phía dưới; lớp dưới **không được** gọi ngược lên trên. |
| **Tiers (Tầng)** | Phân tách phần cứng / môi trường | Chạy trên các máy chủ hoặc máy ảo riêng biệt để tăng khả năng mở rộng | Có thể giao tiếp trực tiếp hoặc thông qua hàng đợi tin nhắn (messaging queue). |

```mermaid
flowchart LR
    subgraph T1["🖥️ Tier 1 — Web Server"]
        L1["Presentation Layer"]
    end
    subgraph T2["⚙️ Tier 2 — App Server"]
        L2["Business Layer"]
        L3["Data Access Layer"]
    end
    subgraph T3["🗄️ Tier 3 — DB Server"]
        DB[(Database)]
    end
    User((User)) --> L1 --> L2 --> L3 --> DB

    style T1 fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
    style T2 fill:#eaf2f8,stroke:#3498db,color:#1a1a1a
    style T3 fill:#fef9e7,stroke:#f1c40f,color:#1a1a1a
```

> [!note] Layer ≠ Tier
> - **Layer** = ranh giới *trong code* (package/module) → cùng một deployable.
> - **Tier** = ranh giới *vật lý* (máy/container khác nhau) → nhiều deployable.
> - Ví dụ trên: 4 layer nhưng chỉ 3 tier (Business + Data Access chạy chung một app server).

---

## 2. Mô hình giao tiếp và tổ chức các lớp (Layer)

| **Tiêu chí** | **Phân loại** | **Đặc điểm chi tiết** |
|---|---|---|
| **Mô hình giao tiếp giữa các tầng** | **Strict model (Nghiêm ngặt)** | Request bắt buộc phải đi qua các tầng liền kề lần lượt, **không được nhảy cóc**. Độ trễ cao hơn nhưng bảo mật và quản lý tốt hơn. |
| | **Relaxed model (Linh hoạt)** | Request **được phép nhảy cóc** qua một số tầng nếu cần. Giảm độ trễ nhưng làm các tầng phụ thuộc chặt chẽ vào nhau hơn. |
| **Cấu trúc tổ chức lớp** | **Closed layer (Lớp đóng)** | Một lớp chỉ được gọi duy nhất lớp nằm ngay sát bên dưới nó. Giảm thiểu sự phụ thuộc nhưng có thể phát sinh thêm traffic mạng. |
| | **Open layer (Lớp mở)** | Một lớp có thể gọi bất kỳ lớp nào nằm bên dưới nó. |

### Ví dụ
Một webapp với backend có các layer: `app (main)` → `routes` → `controller` → `service` → `repository (Query DB)`.

```mermaid
flowchart TB
    subgraph S["Closed + Strict"]
        direction TB
        a1[app] --> r1[routes] --> c1[controller] --> s1[service] --> p1[repository] --> d1[(DB)]
    end
    subgraph R["Open + Relaxed"]
        direction TB
        a2[app] --> r2[routes] --> c2[controller] --> s2[service] --> p2[repository] --> d2[(DB)]
        c2 -. "nhảy cóc<br/>(CRUD đơn giản)" .-> p2
    end
    style S fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
    style R fill:#fdedec,stroke:#e74c3c,color:#1a1a1a
```

| Mô hình | Mô tả |
|---|---|
| **Closed layer + Strict model** | - Luồng chạy từ trên xuống **bắt buộc đi qua từng lớp liền kề, không được nhảy cóc**: `app → routes → controller → service → repository → db`.<br>- **Ưu điểm:** Code ngăn nắp, dễ quản lý, phân định trách nhiệm rõ ràng.<br>- **Nhược điểm:** Một câu CRUD đơn giản cũng phải đi qua 4 lớp → sinh nhiều code trung gian (boilerplate). |
| **Open layer + Relaxed model** | - Cho phép **nhảy cóc** qua các lớp trung gian nếu thấy không cần thiết.<br>- Ví dụ: Controller gọi thẳng Repository mà không cần hàm trung gian ở Service (nếu không có nghiệp vụ phức tạp).<br>- **Ưu điểm:** Giảm code rườm rà, giảm độ trễ.<br>- **Nhược điểm:** Các lớp bị **coupling** nhiều hơn, code phình to sẽ khó bảo trì, luồng dữ liệu dễ rối. |

---

## 3. Đánh giá ưu điểm, nhược điểm

| **Tiêu chí** | **Nội dung chi tiết** |
|---|---|
| **Ưu điểm** | • **Dễ chuyển đổi:** Phù hợp để đưa ứng dụng truyền thống lên Cloud (như Azure) với chi phí sửa đổi thấp.<br>• **Quen thuộc:** Dễ tiếp cận với đa số lập trình viên.<br>• **Chi phí thấp:** Không đòi hỏi đập đi xây lại.<br>• **Đa nền tảng:** Hỗ trợ tốt cả Windows và Linux. |
| **Nhược điểm** | • **Thiết kế nguyên khối:** Khó triển khai độc lập từng tính năng nhỏ.<br>• **Độ trễ mạng:** Các tier trên máy chủ khác nhau làm tăng độ trễ.<br>• **Độ phức tạp:** Kiểm thử, theo dõi luồng dữ liệu, bảo mật mạng phức tạp khi hệ thống lớn. |

```chart
type: radar
labels: [Dễ học, Chi phí thấp, Deploy độc lập, Scalability, Hiệu năng mạng]
series:
  - title: N-tier
    data: [5, 5, 1, 3, 2]
width: 50%
beginAtZero: true
```

---

## 4. Use case and best practice

| **Hạng mục** | **Khuyến nghị áp dụng** |
|---|---|
| **Trường hợp nên dùng** | • Ứng dụng có yêu cầu kiến trúc vẫn đang thay đổi.<br>• Cần chuyển ứng dụng on-premises lên Cloud nhanh.<br>• Ứng dụng chạy kết hợp on-premises và cloud. |
| **Best Practices triển khai** | • **Autoscaling** để tự co giãn tài nguyên theo tải.<br>• **Asynchronous messaging** (queue) để tách rời các tier.<br>• **Caching** cho dữ liệu ít thay đổi.<br>• Đặt **WAF** trước Internet, mỗi tier một **subnet** riêng làm ranh giới bảo mật. |

```mermaid
flowchart LR
    Internet((Internet)) --> WAF["🛡️ WAF"]
    subgraph VNet["Virtual Network"]
        subgraph SN1["Subnet: Web tier"]
            W1[Web VM]
            W2[Web VM]
        end
        subgraph SN2["Subnet: Business tier"]
            B1[App VM]
            B2[App VM]
        end
        Q[["Message Queue"]]
        C[("Cache")]
        subgraph SN3["Subnet: Data tier"]
            DB[(SQL DB)]
        end
    end
    WAF --> W1 & W2
    W1 & W2 --> Q --> B1 & B2
    B1 & B2 --> C
    B1 & B2 --> DB
```

---

## 🔗 Liên kết kiến thức
- Phiên bản Spring Boot cụ thể (Controller/Service/Repository) và vấn đề "spaghetti" khi mọi class đều `public` → [[w2/06-backend-architecture-style|Backend Architecture Styles]]
- Layered là một nhánh của nhóm **Hierarchical** trong phân loại kiến trúc → [[w3/01-architectural-styles/01-overview#4.1. Layered Style (Kiến trúc phân tầng)|W3 – Layered Style]]
- Áp dụng layered cho frontend React → [[w3/02-modularizing-react-applications|W3 – Modularizing React]]
- Tiến hóa tiếp theo → [[w2/02-modular-monolith-architecture|Modular Monolith]] → [[w2/03-microservice-architecture/01-overview|Microservices]]
- Góc nhìn Development View (layers) & Physical View (tiers) → [[w2/05-4plus1-view-model|4+1 View Model]]
