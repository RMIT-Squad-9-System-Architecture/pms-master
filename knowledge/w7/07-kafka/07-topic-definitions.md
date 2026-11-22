---
tags: [knowledge]
aliases: [Topic Definitions]
---
# Topic Definitions

> [!abstract] Tóm tắt
> Ghi chú về **Topic Definitions**; nội dung này tổng hợp kiến thức và hướng dẫn liên quan.

**Điều hướng:** [[knowledge/w7/07-kafka/00-index|Mục lục thư mục]]

---

Trong bối cảnh kiến trúc phần mềm và các hệ thống phân tán (đặc biệt là các hệ thống nhắn tin như Message Broker, Apache Kafka hay mô hình Publish-Subscribe), **Topic** là một **kênh, danh mục hoặc chủ đề ảo** dùng để phân loại và tổ chức các luồng thông điệp (messages).

Bạn có thể hình dung **Topic** giống như một **"tần số phát thanh"** hoặc **"mục báo"** cụ thể:

___
### 1. Bản chất và Cơ chế hoạt động của Topic

- **Nơi trung chuyển:** Thay vì gửi trực tiếp từ ứng dụng A sang ứng dụng B, người gửi (Producer) sẽ đẩy (publish) thông điệp vào một **Topic** cụ thể.
    
- **Phân loại thông điệp:** Mỗi Topic đại diện cho một chủ đề riêng biệt. Ví dụ trong một hệ thống thương mại điện tử, bạn có thể có các topic như: `orders-created`, `payments-success`, hoặc `shipping-updates`.
    
- **Cơ chế Pub-Sub (Publish-Subscribe):**
    
    - Các ứng dụng muốn nhận tin sẽ đăng ký (**Subscribe**) vào một hoặc nhiều Topic mà chúng quan tâm.
        
    - Khi có một thông điệp mới được đẩy vào Topic, hệ thống trung gian (Broker) sẽ tự động phân phối thông điệp đó đến **tất cả** các bên đang subscribe topic đó.
____
### 2. Phân biệt "Topic" (Pub-Sub) và "Queue" (Point-to-Point)
Trong hệ thống thông điệp, người ta thường so sánh Topic với Queue để thấy sự khác biệt về cách phân phối:

|**Đặc điểm**|**Queue (Hàng đợi - Điểm nối điểm)**|**Topic (Chủ đề - Phát sóng/Pub-Sub)**|
|---|---|---|
|**Mô hình**|Point-to-Point (Một đổi một)|Publish-Subscribe (Một đổi nhiều / Broadcast)|
|**Số lượng nhận**|Một message trong Queue **chỉ được xử lý bởi duy nhất một** Consumer.|Một message trong Topic có thể được gửi tới **nhiều** Consumer cùng lúc (nếu tất cả cùng đăng ký topic đó).|
|**Ứng dụng thực tế**|Chia việc xử lý tác vụ nặng (ví dụ: chia đơn hàng cho nhiều worker xử lý lần lượt).|Phát thông báo sự kiện, cập nhật giá cổ phiếu, hệ thống chat, hoặc phân phối dữ liệu cho nhiều dịch vụ độc lập cùng nghe.|

### 3. Ví dụ thực tế từ chính tài liệu bài giảng

Nếu bạn nhìn lại ví dụ về thị trường chứng khoán trong tài liệu kiến trúc giao tiếp (phần Publish-Subscribe), một Producer phát ra thông điệp giao dịch cổ phiếu (với các thuộc tính như Exchange, Type, Security, Price):

- Các ứng dụng Subscriber sẽ đặt ra các điều kiện lọc (ví dụ: _Security == "BHP"_ hoặc _Price > 12.50_).
    
- **Topic** chính là cái "kênh" chứa dòng dữ liệu sự kiện giao dịch đó để bất kỳ dịch vụ nào đăng ký điều kiện phù hợp đều có thể nhận được bản sao của thông điệp để xử lý.

## 🔗 Liên kết kiến thức
- [[knowledge/w7/07-kafka/00-index|Mục lục thư mục]]

## ?? Li?n k?t ki?n th?c
- [[knowledge/w7/07-kafka/00-index|M?c l?c th? m?c]]
