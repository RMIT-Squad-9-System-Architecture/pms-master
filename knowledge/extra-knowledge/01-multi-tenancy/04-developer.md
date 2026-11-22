---
tags: [multi-tenancy, developer]
aliases: [Developer - Multi-tenancy]
---
# 💻 Developer — Multi-tenancy

> [!abstract] TL;DR
> Developer biến ranh giới tenant thành các bảo đảm thực thi: context được truyền đúng vòng đời, mọi truy cập dữ liệu đều bị giới hạn theo tenant, và thay đổi schema không làm gián đoạn khách hàng. Kiểm thử phải chủ động tìm đường truy cập chéo tenant, không chỉ xác nhận luồng hợp lệ.

**Điều hướng:** [[extra-knowledge/01-multi-tenancy/00-index|🏠 Multi-tenancy]] · ← [[extra-knowledge/01-multi-tenancy/03-system-architect|System Architect]] · Next → [[extra-knowledge/01-multi-tenancy/05-project-manager|Project Manager]]

## 1. Truyền tenant context

Tenant ID thường được resolve ở middleware/filter sau xác thực, rồi gắn vào context của request hoặc tác vụ. Không nên lấy một giá trị từ request rồi tin cậy xuyên suốt mà bỏ qua bước kiểm tra quyền.

| Nền tảng | Cách làm thường gặp | Điều cần chú ý |
|---|---|---|
| Java / Spring | Request-scoped context hoặc `ThreadLocal` có helper quản lý | Xóa context trong `finally`; thread pool tái sử dụng thread, nên giá trị sót có thể rò sang request khác |
| Tác vụ bất đồng bộ | Truyền context tường minh hoặc dùng cơ chế propagation của framework | Context không tự động đi theo mọi executor, callback hoặc message |
| Next.js | Middleware xác thực/resolve tenant rồi dùng request-scoped context phù hợp | Tránh biến toàn cục dùng chung giữa requests; kiểm tra cả server actions và background jobs |

`ThreadLocal` tiện cho luồng đồng bộ nhưng không tự an toàn với reactive/asynchronous execution. Chọn cơ chế theo mô hình concurrency của ứng dụng và kiểm thử việc dọn context khi request lỗi.

## 2. Cô lập truy cập dữ liệu

### Ở tầng ứng dụng / ORM

- Áp dụng tenant scope nhất quán cho truy vấn đọc, ghi, cập nhật, xóa, tìm kiếm và xuất dữ liệu.
- ORM filter như Hibernate `@Filter` có thể hỗ trợ tự động thêm điều kiện, nhưng cần xác nhận filter luôn bật ở đúng session và không bị bypass ở native query hoặc batch job.
- Không dựa riêng vào việc frontend ẩn dữ liệu; backend phải kiểm tra tenant ở mọi thao tác.

### Ở tầng database

- PostgreSQL Row-Level Security (RLS) có thể áp dụng chính sách theo tenant ngay tại database.
- Thiết lập tenant context trong transaction và dùng role phù hợp; kiểm tra cẩn thận quyền owner/bypass-RLS và connection reuse.
- Xem RLS là lớp bảo vệ bổ sung, không thay thế xác thực/ủy quyền ứng dụng và kiểm thử chính sách.

## 3. Migration và schema evolution

Với separate schema hoặc database-per-tenant, migration cần được quản lý nhất quán cho nhiều đích:

1. Theo dõi phiên bản schema của từng tenant để biết trạng thái cập nhật.
2. Dùng Flyway hoặc Liquibase theo quy trình có thể lặp lại và ghi nhận lỗi theo tenant.
3. Chạy theo batch/giới hạn concurrency, có timeout, retry có kiểm soát và khả năng tiếp tục sau lỗi; tránh tạo đợt tải lớn lên database.
4. Thiết kế thay đổi tương thích ngược theo hướng expand–migrate–contract khi cần triển khai rolling.
5. Đánh giá lock, thời lượng transaction, dung lượng và phương án rollback trước khi rollout.

Không nên giả định một script chạy đồng loạt trên hàng trăm schema sẽ hoàn tất an toàn hoặc không gây downtime; thứ tự, giới hạn tải và khả năng tương thích ứng dụng cần được thiết kế rõ.

## 4. Kiểm thử ranh giới tenant

Integration test cần chứng minh tenant A không thể đọc hoặc thay đổi dữ liệu tenant B. Bao gồm:

- CRUD bằng ID trực tiếp, danh sách, tìm kiếm, phân trang, export và bulk operations.
- Truy cập bằng tenant không thuộc membership của người dùng, hoặc tenant ID bị sửa trong request.
- Native SQL, background jobs, message consumers, cache key và object storage — các đường đi thường không dùng chung middleware HTTP.
- Chính sách RLS/ORM filter và tình huống context bị thiếu, lỗi hoặc được tái sử dụng.

Một test hữu ích tạo dữ liệu cho ít nhất hai tenant rồi xác nhận mọi thao tác của tenant A không thể làm lộ hoặc thay đổi dữ liệu của tenant B.

## 🔗 Liên kết kiến thức
- [[extra-knowledge/01-multi-tenancy/03-system-architect|System Architect — tenant resolution và lựa chọn cô lập]]
- [[extra-knowledge/01-multi-tenancy/05-project-manager|Project Manager — provisioning và khôi phục]]
- [[extra-knowledge/01-multi-tenancy/02-types of multi-tenancy|Các mô hình phân vùng dữ liệu]]
