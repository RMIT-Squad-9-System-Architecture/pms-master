---
tags: [w7, communication, transient]
aliases: [Transient synchronous]
---
# 📞 Transient Synchronous — (e) & (f)

> [!abstract] TL;DR
> Cả A và B đều **phải đang chạy**, và A **phải đợi**. Khác nhau ở **đợi tới đâu**: (e) đợi B **nhận** request; (f) đợi B **xử lý xong** và trả kết quả = **RPC**.

**Điều hướng:** [[w7/00-index|🏠 W7]] · [[w7/02-types-of-communications/00-index|📂 Types of Communication]] · ← [[w7/02-types-of-communications/05-transient-asynchronous-communications|Transient Async]] · Next → [[w7/02-types-of-communications/07-comparison-6-types|So sánh 6 kiểu]]

![[Pasted image 20261102150545.png]]

Hai hình ảnh trong sơ đồ này (e và f) tiếp tục minh họa chi tiết cho các biến thể thuộc nhóm **Transient Synchronous Communication (Giao tiếp đồng bộ tạm thời)**. Trong cả hai trường hợp, cả bên gửi (A) và bên nhận (B) bắt buộc phải cùng đang hoạt động (`Running`), và bên gửi (A) sẽ phải đứng chờ (block) theo các mức độ khác nhau.

### e) Delivery-based transient synchronous communication (Đồng bộ tạm thời dựa trên việc chuyển giao)
- **Ý nghĩa:** Tiến trình A gửi yêu cầu đi và **đứng chờ cho đến khi thông điệp được chuyển giao và chấp nhận** bởi tiến trình B.
- **Diễn giải biểu đồ:**
    - Tiến trình A gửi yêu cầu (`Send request and wait until accepted`).
    - Tiến trình B đang bận làm việc khác (`Running, but doing something else`), sau đó nhận được yêu cầu (`Request is received`).
    - Ngay khi B gửi tín hiệu xác nhận chấp nhận (`Accepted`) yêu cầu đó, tiến trình A sẽ được giải phóng khỏi trạng thái chờ để tiếp tục công việc của mình, trong khi B sẽ tiến hành xử lý yêu cầu (`Process request`) sau đó.
___
### f) Response-based transient synchronous communication (Đồng bộ tạm thời dựa trên phản hồi)
- **Ý nghĩa:** Đây chính là mô hình **RPC (Remote Procedure Call)** kinh điển và phổ biến nhất trong hệ thống phân tán.
- **Diễn giải biểu đồ:**
    - Tiến trình A gửi yêu cầu đi và **chờ cho đến khi nhận được toàn bộ kết quả phản hồi** (`Send request and wait for reply`).
    - Tiến trình B nhận yêu cầu, tiến hành thực thi và hoàn tất toàn bộ logic nghiệp vụ (`Process request`).
    - Chỉ khi B xử lý xong xuôi và trả về kết quả cuối cùng (`Accepted`), tiến trình A mới kết thúc việc chờ đợi và tiếp tục chạy tiếp dòng code của mình.

## 📊 Timeline trực quan

### (e) Delivery-based — đợi tới khi B "nhận đơn"
```mermaid
sequenceDiagram
    participant A
    participant B
    Note over B: B đang làm việc khác
    A->>B: request
    activate A
    B-->>A: Accepted (đã nhận)
    deactivate A
    Note left of A: A chạy tiếp
    B->>B: Process request
```

### (f) Response-based — đợi tới khi có KẾT QUẢ (= RPC)
```mermaid
sequenceDiagram
    participant A
    participant B
    A->>B: request
    activate A
    Note left of A: A ĐỢI suốt quá trình
    B->>B: Process request
    B-->>A: Reply (kết quả)
    deactivate A
```

> [!example] Đời thường
> - (e) Gọi tổng đài đặt bánh: họ nói "**đã ghi nhận**" là bạn cúp máy.
> - (f) Hỏi giá vàng: bạn **giữ máy** tới khi họ tra xong và đọc giá.

## 🔗 Liên kết kiến thức
- (f) chính là RPC/REST → [[w7/03-rpc|RPC]] · [[w7/07-kafka/01-why-kafka|REST at scale]]
