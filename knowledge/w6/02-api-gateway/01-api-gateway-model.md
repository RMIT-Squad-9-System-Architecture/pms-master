---
tags: [knowledge]
aliases: [Api Gateway Model]
---
# Api Gateway Model

> [!abstract] Tóm tắt
> Ghi chú về **Api Gateway Model**; nội dung này tổng hợp kiến thức và hướng dẫn liên quan.

**Điều hướng:** [[knowledge/w6/02-api-gateway/00-index|Mục lục thư mục]]

---

| **Khía cạnh**                      | **Phân tích chi tiết**                                                                                                                                                                                                                                                                                                         |
| ---------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| **Vấn đề khi không dùng**          | Nếu client gọi trực tiếp đến từng Microservice, client phải biết chính xác địa chỉ API của mọi dịch vụ. Khi API thay đổi, phải cập nhật toàn bộ client; đồng thời không có cơ chế lọc bảo mật hay cân bằng tải tập trung.                                                                                                      |
| **Định nghĩa & Chức năng**         | API Gateway là điểm truy cập **(entry point) đầu tiên của backend**. Nó đảm nhận các chức năng: <br>1. Định tuyến (Routing).<br>2. Xác thực (Authorization).<br>3. Giới hạn tốc độ (Rate limiting)<br>4. Cân bằng tải, bộ nhớ đệm (caching)<br>5. Ngắt mạch (circuit breaker) để chặn các yêu cầu gửi đến dịch vụ đang bị lỗi. |
| **Mẫu Backend For Frontend (BFF)** | API Gateway có thể đóng vai trò BFF giúp đơn giản hóa giao tiếp: nó gọi nhiều microservices cùng lúc, gộp (aggregate) các phản hồi lại, tối ưu hóa dữ liệu cho phù hợp với nhu cầu của client rồi mới trả kết quả về.                                                                                                          |
| **Thách thức**                     | Nếu không triển khai đúng cách, API Gateway:<br>1. Có thể trở thành điểm nghẽn cổ chai (bottleneck).<br>2. Điểm chết duy nhất (Single Point of Failure)<br>3. Làm tăng độ trễ (latency), cũng như phát sinh thêm chi phí và nỗ lực bảo trì.                                                                                    |
___
#### 1-Mô hình Direct Client-To-Microservice communication
![[Pasted image 20261102120024.png]]


##### 2-Mô hình Microservices with API Gateway
![[Pasted image 20261102120114.png]]

##### 3-Load Balancing (Load Balance giữa các instances/regions của cùng một services)
![[Pasted image 20261102120343.png|700]]

##### 4-Mutltiple API Gateways/BFF
![[Pasted image 20261102120515.png|700]]

## 🔗 Liên kết kiến thức
- [[knowledge/w6/02-api-gateway/00-index|Mục lục thư mục]]

## ?? Li?n k?t ki?n th?c
- [[knowledge/w6/02-api-gateway/00-index|M?c l?c th? m?c]]
