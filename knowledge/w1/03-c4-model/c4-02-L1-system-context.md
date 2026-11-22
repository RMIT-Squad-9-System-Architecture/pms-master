---
tags: [week1, c4-model, c4-level-1]
up: "[[c4-01-overview]]"
aliases: [C4 02 L1 System Context]
---
# Level 1 — System Context Diagram

> [!abstract] Tóm tắt
> Vẽ **hệ thống của bạn = 1 hộp ở giữa**, xung quanh là **người dùng** và **hệ thống bên ngoài**. Không ghi công nghệ. Ai cũng đọc hiểu được.

**Điều hướng:** [[knowledge/w1/03-c4-model/00-index|Mục lục thư mục]]

## 1. Thông số sơ đồ

| Thuộc tính | Giá trị |
|---|---|
| **Scope** | Một software system |
| **Primary element** | Hệ thống đang xét |
| **Supporting elements** | People + External software systems nối trực tiếp |
| **Audience** | Cả technical & non-technical |
| **Nên vẽ?** | ✅ Luôn luôn |

## 2. Ví dụ chính thức: Internet Banking

![[Pasted image 20261024131110.png]]

*Chú giải ký hiệu:*
![[Pasted image 20261024131403.png]]

## 3. Vẽ đường ranh giới: In scope vs Out of scope

| | Ý nghĩa | Ví dụ |
|---|---|---|
| **In scope** | Team bạn code, sửa, chịu trách nhiệm khi sập | `Internet Banking System` |
| **Out of scope** | Chỉ gọi API / tích hợp. Không nắm code, không deploy — nhưng **vẫn vẽ** vì hệ thống phụ thuộc vào chúng | AWS SES, VNPay, Core Banking (phòng ban khác quản lý) |

> [!question] Vì sao phải vẽ thứ không thuộc về mình?
> Vì nó thể hiện **sự phụ thuộc**: nếu Core Banking sập, Internet Banking cũng không chạy được. Người đọc cần biết điều đó.

## 4. Ví dụ tự vẽ: FoodNow

> [!example] Đề bài
> **FoodNow**: khách đặt món, nhà hàng nhận đơn, thanh toán qua **VNPay**, email qua **AWS SES**, tính quãng đường bằng **Google Maps**.

```mermaid
flowchart TB
    cus["👤 Khách hàng<br/>[Person]<br/>Đặt món, theo dõi đơn"]
    res["👤 Nhà hàng<br/>[Person]<br/>Nhận & xử lý đơn"]
    fn["📦 FoodNow<br/>[Software System]<br/>Cho phép đặt món và giao đồ ăn"]
    pay["VNPay<br/>[External System]<br/>Cổng thanh toán"]
    mail["AWS SES<br/>[External System]<br/>Gửi email"]
    map["Google Maps<br/>[External System]<br/>Tính quãng đường"]
    cus -- "Đặt món, thanh toán" --> fn
    res -- "Xác nhận đơn" --> fn
    fn -- "Tạo giao dịch" --> pay
    fn -- "Gửi email xác nhận" --> mail
    mail -. "Email tới" .-> cus
    fn -- "Lấy khoảng cách" --> map
    classDef person fill:#08427b,color:#fff
    classDef system fill:#1168bd,color:#fff
    classDef ext fill:#999,color:#1a1a1a
    class cus,res person
    class fn system
    class pay,mail,map ext
```

> [!check] Checklist L1
> - [ ] Hệ thống của mình là **1 hộp duy nhất**
> - [ ] Mọi loại người dùng đã có mặt
> - [ ] Mọi hệ thống ngoài mà mình gọi/được gọi đã có mặt
> - [ ] Mũi tên có **động từ**, **không** có công nghệ
> - [ ] Có tiêu đề + chú giải

___
**Lưu ý về dependacy:** *Chiều mũi tên trong mô hình C4 thể hiện sự **phụ thuộc (Dependency)** hoặc **chiều khởi tạo lời gọi (Initiates action)**, CHỨ KHÔNG PHẢI chiều luồng dữ liệu (Data flow). Đây là điểm dễ gây nhầm lẫn nhất khi mới bắt đầu vẽ C4.*

Quy tắc cốt lõi: Mũi tên luôn đi từ **Người dùng/Hệ thống khởi tạo yêu cầu** $\rightarrow$ **Hệ thống xử lý/cung cấp dữ liệu**.

---
⬅️ [[c4-01-overview]] · ➡️ [[c4-03-microservice-ownership]]


## 🔗 Liên kết kiến thức
- [[knowledge/w1/03-c4-model/00-index|Mục lục thư mục]]