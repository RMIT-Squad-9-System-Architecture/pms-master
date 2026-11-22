---
tags: [knowledge]
aliases: [C4 08 Line Types]
---
# C4 08 Line Types

> [!abstract] Tóm tắt
> Ghi chú về **C4 08 Line Types**; nội dung này tổng hợp kiến thức và hướng dẫn liên quan.

**Điều hướng:** [[knowledge/w1/03-c4-model/00-index|Mục lục thư mục]]

---

Trong thực tế triển khai C4 Model, việc dùng nét liền (solid line) và nét đứt (dashed line) thường được các đội ngũ quy ước để phân biệt rõ giữa **giao tiếp đồng bộ (synchronous calls)** và **giao tiếp bất đồng bộ (asynchronous messaging)**.

Dù bản gốc C4 Model của Simon Brown không ép buộc cứng nhắc quy tắc này, đây là convention phổ biến nhất mà các kỹ sư phần mềm áp dụng ở mức Container trở xuống để làm rõ luồng tương tác:

| **Loại Đường Nét**                                                                | **Khi Nào Dùng**                                                                                                                                                                                                                      | **Ví Dụ**                                                                                                                                                                                   | **Ý Nghĩa Kiến Trúc**                                                                                                                                                               |
| --------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Nét liền (Solid Line)**<br>_(Dành cho Giao tiếp Đồng bộ)_                       | Khi thành phần A gọi thành phần B và bắt buộc phải chờ B xử lý xong, trả về kết quả thì A mới có thể đi tiếp.                                                                                                                         | Mobile App gọi một REST API (HTTPS/JSON) lên Backend để lấy thông tin giỏ hàng, hoặc Backend thực hiện truy vấn SQL trực tiếp (reads/writes) xuống Database.                                | Thể hiện sự phụ thuộc chặt chẽ về mặt thời gian. Nếu thành phần B sập, thành phần A cũng sẽ bị treo hoặc báo lỗi ngay lập tức.                                                      |
| **Nét đứt (Dashed Line)**<br>_(Dành cho Giao tiếp Bất đồng bộ & Phụ thuộc chung)_ | Khi thành phần A gửi dữ liệu hoặc tín hiệu đi nhưng không cần chờ phản hồi ngay lập tức, hoặc khi hai thành phần chia sẻ dữ liệu qua một trung gian. (Lưu ý: Nét đứt cũng là nét vẽ mặc định trong C4-PlantUML cho mọi liên kết Rel). | Hệ thống đơn hàng bắn một event "Order Placed" vào Message Queue (Kafka/RabbitMQ) để hệ thống kho tự động trừ dần, hoặc gửi tín hiệu kích hoạt tính năng gửi email xác nhận cho khách hàng. | Thể hiện sự lỏng lẻo (loose coupling) và khả năng chịu lỗi (fault tolerance). Nếu hệ thống gửi email bị sập, người dùng vẫn đặt hàng thành công và email có thể được gửi bù sau đó. |

## 🔗 Liên kết kiến thức
- [[knowledge/w1/03-c4-model/00-index|Mục lục thư mục]]

## ?? Li?n k?t ki?n th?c
- [[knowledge/w1/03-c4-model/00-index|M?c l?c th? m?c]]
