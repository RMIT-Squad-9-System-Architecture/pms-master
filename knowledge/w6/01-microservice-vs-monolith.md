---
tags: [knowledge]
aliases: [Microservice Vs Monolith]
---
# Microservice Vs Monolith

> [!abstract] Tóm tắt
> Ghi chú về **Microservice Vs Monolith**; nội dung này tổng hợp kiến thức và hướng dẫn liên quan.

**Điều hướng:** [[knowledge/w6/00-index|Mục lục thư mục]]

---

| **Khía cạnh**              | **Phân tích chi tiết**                                                                                                                                                                                                                                                                                                                                                                                                                                           | **Hệ quả & Đánh giá**                                                                                                                                                                                                                                                                        |
| -------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Bản chất kiến trúc**     | • **Monolith:** Toàn bộ logic nghiệp vụ, lớp truy cập dữ liệu và cơ sở dữ liệu được gộp chung trong một ứng dụng/quy trình duy nhất.<br><br>• **Microservices:** Là một tập hợp các dịch vụ có thể triển khai độc lập, được tổ chức xoay quanh các năng lực nghiệp vụ (business capability). Mỗi dịch vụ có thể sở hữu cơ sở dữ liệu và công nghệ (tech stack) riêng biệt.                                                                                       | • Cấu trúc Monolith dùng chung (share) nhiều tài nguyên nhưng có biến thể "Modular Monolith" giúp phân tách rõ ranh giới các module.<br><br>• Microservices cho phép quản lý dữ liệu và công nghệ phi tập trung (ví dụ: một dịch vụ dùng MERN stack, dịch vụ khác dùng MySQL & Spring Boot). |
| **Ưu điểm**                | • **Mở rộng linh hoạt (Scalability):** Có thể nhân bản (replicate) độc lập các dịch vụ bị quá tải thay vì nhân bản toàn bộ ứng dụng như Monolith.<br><br>• **Phân vùng & Tài nguyên:** Dễ dàng phân chia dịch vụ theo khu vực địa lý hoặc cấp phát thêm RAM/CPU cho các dịch vụ nặng.<br><br>• **Phát triển độc lập:** Ranh giới rõ ràng giúp các nhóm làm việc chéo (cross-functional teams) có thể phát triển, triển khai và mở rộng dịch vụ một cách độc lập. | • Tối ưu hóa việc sử dụng tài nguyên hệ thống và cân bằng tải hiệu quả hơn.<br><br>• Tận dụng được các công nghệ tối ưu nhất cho từng bài toán cụ thể (Language Agnostic).                                                                                                                   |
| **Nhược điểm (Tradeoffs)** | • **Sự phức tạp của hệ thống phân tán:** Mạng không đáng tin cậy, luôn có độ trễ (latency) và băng thông giới hạn.<br><br>• **Độ tin cậy & Nhất quán:** Rất khó xử lý tính nhất quán dữ liệu (data consistency) giữa nhiều cơ sở dữ liệu khác nhau.<br><br>• **Vấn đề nhân sự:** Đòi hỏi đội ngũ kỹ sư có chuyên môn cao và khó hoán đổi nhân sự giữa các dịch vụ dùng công nghệ khác nhau.                                                                      | • Bắt buộc phải thiết kế chiến lược chịu lỗi (Design for Failure) và dự phòng (Redundancy).<br><br>• Tránh dùng giao dịch phân tán (distributed transactions) phức tạp; thay vào đó nên chia nhỏ thành các tác vụ đồng bộ ngắn và bất đồng bộ dài (eventual consistency).                    |

###### Lưu ý về Language Agnostic
Mỗi Service có thể có một techstack riêng nhằm mục đích giải các bài toán cụ thể.
![[Pasted image 20261102115812.png]]

## 🔗 Liên kết kiến thức
- [[knowledge/w6/00-index|Mục lục thư mục]]

## ?? Li?n k?t ki?n th?c
- [[knowledge/w6/00-index|M?c l?c th? m?c]]
