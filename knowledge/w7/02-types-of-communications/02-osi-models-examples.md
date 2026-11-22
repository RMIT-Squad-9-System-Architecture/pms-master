---
tags: [w7, communication, osi]
aliases: [OSI Example]
---
# ☕ Ví dụ OSI — Đặt cà phê qua app

> [!abstract] TL;DR
> Một cú bấm "Đặt hàng" đi qua tầng 7 (HTTP) → 4 (TCP) → 3-2-1 (IP, Wi-Fi) rồi ngược lại. App phải **đứng chờ** server trả lời → đây là **Transient Synchronous**.

**Điều hướng:** [[w7/00-index|🏠 W7]] · [[w7/02-types-of-communications/00-index|📂 Types of Communication]] · ← [[w7/02-types-of-communications/01-osi-models|OSI]] · Next → [[w7/02-types-of-communications/03-synchronization-points|Synchronization points]]

### Ví dụ thực tế: Luồng đặt món ăn trên ứng dụng di động (Mobile App)

Hãy tưởng tượng bạn đang dùng ứng dụng di động trên điện thoại để đặt một ly cà phê. Khi bạn bấm nút **"Thanh toán & Đặt hàng"**, yêu cầu của bạn sẽ đi qua các lớp của mô hình mạng và sử dụng kiểu giao tiếp **Transient Synchronous (Đồng bộ tạm thời)**:

1. **Tầng 7 (Application - Ứng dụng):** Ứng dụng di động của bạn khởi tạo một bản tin HTTP chứa thông tin đơn hàng (món gì, số lượng, địa chỉ).
    
2. **Tầng 4 (Transport - Giao vận):** Bản tin được chia nhỏ thành các gói tin và sử dụng giao thức **TCP** để đảm bảo không bị thất lạc. Tại đây, ứng dụng của bạn gửi yêu cầu và **bắt buộc phải chờ đợi** máy chủ phản hồi (kiểu đồng bộ). Cả điện thoại và máy chủ đều phải đang hoạt động (online) cùng lúc (kiểu tạm thời).
    
3. **Tầng 3 & 2 & 1 (Network, Data Link, Physical):** Các gói tin được gắn địa chỉ IP, đóng gói thành khung dữ liệu (frame) và chuyển đổi thành sóng Wi-Fi hoặc tín hiệu điện truyền qua cáp quang đến máy chủ của cửa hàng.

___
```mermaid
sequenceDiagram
    autonumber
    participant App as Tầng 7: Ứng dụng (Client App)
    participant Trans as Tầng 4: Giao vận (TCP/IP)
    participant Net as Tầng 1-3: Mạng & Vật lý (Internet)
    participant Server as Máy chủ Cửa hàng (Server)

    Note over App,Server: Kiểu giao tiếp: Transient Synchronous (Đồng bộ tạm thời)
    App->>Trans: 1. Tạo request đặt món ăn
    Trans->>Net: 2. Đóng gói, kiểm soát luồng gói tin (Tầng 4)
    Net->>Server: 3. Định tuyến và truyền tín hiệu qua cáp/sóng (Tầng 1-3)
    Note over Server: Máy chủ đang xử lý đơn hàng...
    Server-->>Net: 4. Trả về kết quả xử lý (Response)
    Net-->>Trans: 5. Chuyển gói tin phản hồi về tầng giao vận
    Trans-->>App: 6. Ứng dụng hiển thị thông báo "Đặt hàng thành công!"
```

## 🔗 Liên kết kiến thức
- Kiểu giao tiếp này là (f) Response-based transient sync → [[w7/02-types-of-communications/06-transient-synchronous-communications|Transient Sync]]
