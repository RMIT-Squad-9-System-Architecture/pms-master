---
tags: [knowledge]
aliases: [Discovery Methods And Steps]
---
# Discovery Methods And Steps

> [!abstract] Tóm tắt
> Ghi chú về **Discovery Methods And Steps**; nội dung này tổng hợp kiến thức và hướng dẫn liên quan.

**Điều hướng:** [[knowledge/w6/03-service-discovery-pattern/00-index|Mục lục thư mục]]

---

| **Bước**   | **Giai đoạn**                             | **Tác nhân**                                  | **Chi tiết hoạt động**                                                                                                                                                                                                       |
| ---------- | ----------------------------------------- | --------------------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Bước 1** | **Tự động đăng ký (Registration)**        | Service Provider (Dịch vụ cung cấp)           | Ngay khi khởi động, dịch vụ sẽ gửi thông tin vị trí của nó (URL/IP động) kèm theo một "tên định danh" cố định (vd: `KAFKA_INFO_SERVICE`) cho cơ sở dữ liệu Service Registry lưu trữ.                                         |
| **Bước 2** | **Hỏi đường (Request Location)**          | Service Consumer (Bên tiêu thụ / API Gateway) | Khi cần gọi dịch vụ, Consumer sẽ không dùng URL cứng mà gửi yêu cầu đến Service Discovery Server để hỏi vị trí của dịch vụ thông qua tên định danh.                                                                          |
| **Bước 3** | **Tra cứu (Lookup)**                      | Service Discovery Server                      | Máy chủ này tiến hành tìm kiếm tên định danh (Provider name) trong cơ sở dữ liệu Service Registry và trả về địa chỉ URL/IP chính xác đang hoạt động.                                                                         |
| **Bước 4** | **Gọi dịch vụ (Invocation)**              | Service Consumer & Service Provider           | Có được địa chỉ URL thực tế trong tay, Consumer mới chính thức dùng nó để gửi yêu cầu trực tiếp đến Service Provider.                                                                                                        |
| **Hệ quả** | **Xử lý URL động (Dynamic URL Handling)** | Toàn hệ thống                                 | Nếu máy chủ sập và đổi URL mới, Provider chỉ cần lặp lại Bước 1 để cập nhật URL mới vào Registry. Consumer vẫn tra cứu bằng tên cũ và nhận được URL mới, tránh được lỗi 404 Not Found mà không cần sửa bất kỳ dòng code nào. |
```mermaid
sequenceDiagram
    autonumber
    participant Provider as Service Provider<br/>(vd: Kafka Info Service)
    participant Registry as Service Discovery<br/>(Service Registry)
    participant Consumer as Service Consumer<br/>(vd: API Gateway)

    Note over Provider, Registry: BƯỚC 1: TỰ ĐỘNG ĐĂNG KÝ (REGISTRATION)
    Provider->>Registry: Đăng ký Tên: "KAFKA_INFO_SERVICE"<br/>URL hiện tại: "https://HostUrl1"
    
    Note over Consumer, Registry: BƯỚC 2 & 3: HỎI ĐƯỜNG & TRA CỨU (LOOKUP)
    Consumer->>Registry: Hỏi: "Địa chỉ của KAFKA_INFO_SERVICE là gì?"
    Registry-->>Consumer: Trả về URL: "https://HostUrl1"
    
    Note over Consumer, Provider: BƯỚC 4: GỌI DỊCH VỤ (INVOCATION)
    Consumer->>Provider: Gửi yêu cầu API đến "https://HostUrl1"

    rect rgb(255, 228, 225)
        Note over Provider: SỰ CỐ: Máy chủ ảo bị sập và khởi động lại.<br/>Dịch vụ bị đổi sang URL mới là "https://HostUrl03"
    end

    Note over Provider, Registry: XỬ LÝ URL ĐỘNG (DYNAMIC URL HANDLING)
    Provider->>Registry: Cập nhật Tên: "KAFKA_INFO_SERVICE"<br/>URL mới: "https://HostUrl03"
    
    Consumer->>Registry: Hỏi: "Địa chỉ của KAFKA_INFO_SERVICE là gì?"
    Registry-->>Consumer: Trả về URL mới: "https://HostUrl03"
    Consumer->>Provider: Gửi yêu cầu API đến "https://HostUrl03" (Thành công, không bị lỗi 404)
```


## 🔗 Liên kết kiến thức
- [[knowledge/w6/03-service-discovery-pattern/00-index|Mục lục thư mục]]

## ?? Li?n k?t ki?n th?c
- [[knowledge/w6/03-service-discovery-pattern/00-index|M?c l?c th? m?c]]
