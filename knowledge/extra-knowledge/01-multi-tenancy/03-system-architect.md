---
tags: [multi-tenancy, system-architect]
aliases: [System Architect - Multi-tenancy]
---
# 🏛️ System Architect — Multi-tenancy

> [!abstract] TL;DR
> Kiến trúc sư hệ thống xác định cách nhận diện tenant, chọn mức cô lập dữ liệu và quản lý tài nguyên khi nền tảng tăng trưởng. Mục tiêu là cân bằng bảo mật, chi phí, khả năng vận hành và mức dịch vụ mà không để tenant-specific logic tràn vào nghiệp vụ lõi.

**Điều hướng:** [[extra-knowledge/01-multi-tenancy/00-index|🏠 Multi-tenancy]] · ← [[extra-knowledge/01-multi-tenancy/02-types of multi-tenancy|Các mô hình]] · Next → [[extra-knowledge/01-multi-tenancy/04-developer|Developer]]

## 1. Định tuyến và nhận diện tenant

Tenant resolution là bước xác định request đang hoạt động trong phạm vi tenant nào. Một số nguồn nhận diện phổ biến:

| Cách nhận diện | Ví dụ | Lưu ý kiến trúc |
|---|---|---|
| Subdomain | `tenant-a.app.com` | Dễ nhận biết; cần quản lý DNS, domain tùy chỉnh và ánh xạ domain đã xác minh |
| HTTP header | `X-Tenant-ID` | Hữu ích cho API nội bộ; không được xem giá trị client gửi lên là bằng chứng phân quyền |
| Claim trong JWT | `tenant_id` | Phù hợp khi danh tính đã được xác thực; cần xác minh user được phép hoạt động trong tenant đó và xử lý token hết hạn/thu hồi |

Request nên được xác thực trước, sau đó tenant được ánh xạ và kiểm tra quyền truy cập trước khi tới nghiệp vụ. Nếu một người dùng thuộc nhiều tenant, hệ thống cần xác định tenant đang được chọn và kiểm tra membership tương ứng.

```mermaid
flowchart LR
    R["Incoming request"] --> I["Xác thực danh tính"]
    I --> TR["Resolve tenant"]
    TR --> A["Kiểm tra membership / quyền"]
    A --> C["Tạo tenant context"]
    C --> B["Business logic"]
```

## 2. Chiến lược lưu trữ và cô lập dữ liệu

Lựa chọn thường nằm giữa chia sẻ tài nguyên hiệu quả và tăng mức cô lập:

| Mô hình | Cô lập | Đánh đổi chính |
|---|---|---|
| Shared schema | Các tenant dùng chung bảng, phân biệt bằng `tenant_id` | Chi phí thấp, nhưng mọi đường truy cập phải bảo đảm lọc đúng tenant; backup/restore riêng khó hơn |
| Separate schema | Mỗi tenant có schema riêng trong cùng database | Cô lập và khôi phục thuận tiện hơn; số schema lớn làm migration và vận hành phức tạp |
| Database-per-tenant | Mỗi tenant có database riêng | Cô lập, data residency và restore linh hoạt; tốn tài nguyên, kết nối và công sức quản trị hơn |

### Connection pooling khi số tenant tăng

- Tránh mặc định tạo một connection pool không giới hạn cho mỗi tenant; số pool và connection có thể tăng vượt giới hạn database.
- Dùng pool có giới hạn, timeout và cơ chế thu hồi/lifecycle rõ ràng; cân nhắc pooler phía database khi phù hợp.
- Quản lý ánh xạ tenant → database tách biệt với business logic; theo dõi số connection, pool wait, timeout và tenant gây tải cao.
- Chọn kích thước pool theo giới hạn kết nối toàn hệ thống và tải thực tế, không chỉ theo số tenant.

## 3. Noisy neighbor và quản lý tài nguyên

Một tenant có tải đột biến hoặc tác vụ nặng có thể làm giảm chất lượng dịch vụ của tenant khác. Có thể kết hợp:

- Rate limit và giới hạn concurrency theo tenant ở API Gateway hoặc lớp dịch vụ.
- Resource quota cho tác vụ nền, dung lượng lưu trữ và tốc độ xử lý.
- Ưu tiên hoặc phân luồng tenant lớn sang queue/consumer riêng, ví dụ với Spring AMQP/RabbitMQ.
- Theo dõi độ trễ, queue depth, lỗi và mức tiêu thụ tài nguyên theo tenant.

Queue riêng giúp giảm cạnh tranh ở tầng xử lý nhưng không tự động cô lập tài nguyên broker; nếu yêu cầu cách ly cứng, cần đánh giá thêm quota, broker/vhost riêng và giới hạn hạ tầng.

## 4. Tương thích với kiến trúc tổng thể

- Trong DDD, tenant resolution và quyền truy cập thuộc lớp biên/application; domain model chỉ nhận những ngữ cảnh cần thiết cho quy tắc nghiệp vụ.
- Trong Modular Monolith, đặt tenant resolution ở middleware/filter hoặc application boundary dùng chung, không sao chép logic xác định tenant vào từng module.
- Xác định rõ tenant có phải là ranh giới của aggregate, dữ liệu, cấu hình hay triển khai; không mặc định tenant luôn tương đương một bounded context.
- Với C4, thể hiện tenant qua actor/ranh giới hệ thống và ghi chú cơ chế cô lập trong container/component phù hợp; C4 không có ký hiệu multi-tenancy chuyên biệt.

## 🔗 Liên kết kiến thức
- [[extra-knowledge/01-multi-tenancy/02-types of multi-tenancy|Các mô hình phân vùng dữ liệu]]
- [[extra-knowledge/01-multi-tenancy/04-developer|Developer — triển khai tenant context]]
- [[w1/03-c4-model/00-index|C4 Model]]
- [[w9/03-cloud-computing/03-cloud-architecture-and-service-models|Cloud architecture & SaaS]]
