---
tags: [knowledge]
aliases: [Api Gateway Vs Service Discovery]
---
# Api Gateway Vs Service Discovery

> [!abstract] Tóm tắt
> Ghi chú về **Api Gateway Vs Service Discovery**; nội dung này tổng hợp kiến thức và hướng dẫn liên quan.

**Điều hướng:** [[knowledge/w6/00-index|Mục lục thư mục]]

---

## 1. Sự khác biệt về vai trò cốt lõi

| **Tiêu chí so sánh**    | **API Gateway (Cánh cửa giao tiếp)**                                                                           | **Service Discovery (Danh bạ nội bộ)**                                                                                  |
| ----------------------- | -------------------------------------------------------------------------------------------------------------- | ----------------------------------------------------------------------------------------------------------------------- |
| **Bản chất**            | Là điểm truy cập (entry point) đầu tiên và duy nhất của toàn bộ hệ thống backend.                              | Là cơ chế/cơ sở dữ liệu nội bộ giúp các dịch vụ tự động tìm thấy vị trí (URL/IP) của nhau.                              |
| **Đối tượng giao tiếp** | Làm việc trực tiếp với các Client bên ngoài (Mobile, Web app).                                                 | Làm việc hoàn toàn ở hậu trường với các Microservices nội bộ.                                                           |
| **Chức năng chính**     | Tiếp nhận yêu cầu, xác thực (authorization), giới hạn tốc độ (rate limiting), và định tuyến (routing) yêu cầu. | Chứa "Service Registry" liên tục cập nhật tên và địa chỉ IP động của các dịch vụ mỗi khi chúng khởi động hoặc thay đổi. |
| **Hình ảnh ví dụ**      | Quầy tiếp tân ở sảnh chính tiếp đón khách từ ngoài vào.                                                        | Hệ thống danh bạ nội bộ giúp tra cứu số máy lẻ của từng phòng ban.                                                      |

## 2. Cách hai thành phần phối hợp hoạt động

| **Trình tự** | **Tác nhân**          | **Chi tiết hành động**                                                                                                                                                                             |
| ------------ | --------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Bước 1**   | **Client**            | Khách hàng thao tác trên ứng dụng, gửi một yêu cầu (gọi API) đến **API Gateway**.                                                                                                                  |
| **Bước 2**   | **API Gateway**       | Tiếp nhận yêu cầu và phân tích thấy cần phải gọi "Dịch vụ A". Tuy nhiên, máy chủ ảo thường xuyên khởi động lại nên URL của Dịch vụ A bị thay đổi liên tục, Gateway không biết địa chỉ IP hiện tại. |
| **Bước 3**   | **API Gateway**       | Kết nối và gửi truy vấn đến **Service Discovery** (đóng vai trò như một Service Consumer): "Địa chỉ hiện tại của Dịch vụ A là gì?".                                                                |
| **Bước 4**   | **Service Discovery** | Tra cứu tên "Dịch vụ A" trong cơ sở dữ liệu Service Registry và trả về URL/IP động chính xác, đang hoạt động của dịch vụ đó.                                                                       |
| **Bước 5**   | **API Gateway**       | Sử dụng URL vừa nhận được để chính thức chuyển tiếp (route) yêu cầu của khách hàng đến đúng vị trí của "Dịch vụ A" để xử lý.                                                                       |
```mermaid
sequenceDiagram
    autonumber
    actor Client as Khách hàng
    participant Gateway as API Gateway
    participant Discovery as Service Discovery
    participant ServiceA as Dịch vụ A

    Client->>Gateway: Gửi yêu cầu (gọi API)
    Note over Gateway: Phân tích yêu cầu cần gọi "Dịch vụ A".<br/>Không rõ IP do máy chủ thay đổi liên tục.
    Gateway->>Discovery: Truy vấn: "Địa chỉ hiện tại của Dịch vụ A là gì?"
    Note over Discovery: Tra cứu tên "Dịch vụ A" trong<br/>cơ sở dữ liệu Service Registry
    Discovery-->>Gateway: Trả về URL/IP động chính xác, đang hoạt động
    Gateway->>ServiceA: Chuyển tiếp (route) yêu cầu đến URL vừa nhận
```


## 🔗 Liên kết kiến thức
- [[knowledge/w6/00-index|Mục lục thư mục]]

## ?? Li?n k?t ki?n th?c
- [[knowledge/w6/00-index|M?c l?c th? m?c]]
