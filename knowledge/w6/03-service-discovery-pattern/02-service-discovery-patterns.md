---
tags: [knowledge]
aliases: [Service Discovery Patterns]
---
# Service Discovery Patterns

> [!abstract] Tóm tắt
> Ghi chú về **Service Discovery Patterns**; nội dung này tổng hợp kiến thức và hướng dẫn liên quan.

**Điều hướng:** [[knowledge/w6/03-service-discovery-pattern/00-index|Mục lục thư mục]]

---


| **Bước / Khái niệm** | **Mô tả cơ chế hoạt động**                                                                                                                                                                           |
| -------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Vấn đề cốt lõi**   | Trong môi trường Microservices, các địa chỉ IP/URL của máy chủ thường xuyên thay đổi (dynamic host URL) mỗi lần khởi động lại máy ảo (reboot VM), khiến việc "code cứng" (hardcode) URL bị thất bại. |
| **Service Registry** | Là một cơ sở dữ liệu đóng vai trò trung tâm lưu trữ tên định danh và vị trí (URL/IP) thực tế của tất cả các phiên bản dịch vụ đang chạy.                                                             |
| **Bước 1: Đăng ký**  | Ngay khi một dịch vụ (Service Provider) khởi động, nó sẽ tự động đăng ký tên của nó (ví dụ: `KAFKA_INFO_SERVICE`) và URL động hiện tại của nó vào Service Registry.                                  |
| **Bước 2: Tìm kiếm** | Khi một dịch vụ khác (Service Consumer) muốn gọi Provider, nó sẽ hỏi Service Discovery Server bằng tên định danh. Máy chủ này sẽ tra cứu trong Service Registry để tìm ra URL thực tế của Provider.  |
| **Bước 3: Kết nối**  | Service Consumer sử dụng URL động vừa nhận được                                                                                                                                                      |
![[Pasted image 20261102120928.png]]

![[Pasted image 20261102120950.png]]


![[Pasted image 20261102121111.png]]

## 🔗 Liên kết kiến thức
- [[knowledge/w6/03-service-discovery-pattern/00-index|Mục lục thư mục]]

## ?? Li?n k?t ki?n th?c
- [[knowledge/w6/03-service-discovery-pattern/00-index|M?c l?c th? m?c]]
