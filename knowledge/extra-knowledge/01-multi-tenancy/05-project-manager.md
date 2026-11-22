---
tags: [multi-tenancy, project-management]
aliases: [Project Manager - Multi-tenancy]
---
# 📋 Project Manager — Multi-tenancy

> [!abstract] TL;DR
> PM biến khả năng multi-tenant thành quy trình và cam kết dịch vụ có thể vận hành: tạo tenant, phân cấp gói dịch vụ, khôi phục dữ liệu và rollout tính năng. Mỗi cam kết cần gắn với năng lực kỹ thuật, người chịu trách nhiệm và cách đo lường.

**Điều hướng:** [[extra-knowledge/01-multi-tenancy/00-index|🏠 Multi-tenancy]] · ← [[extra-knowledge/01-multi-tenancy/04-developer|Developer]] · Next → [[extra-knowledge/01-multi-tenancy/06-tech-sales|Tech Sales]]

## 1. Tự động hóa onboarding và provisioning

Khi khách hàng đăng ký, quy trình có thể tự động:

1. Tạo tenant và trạng thái provisioning có thể theo dõi.
2. Cấp phát schema/database hoặc không gian dữ liệu theo tier.
3. Tạo admin đầu tiên, cấu hình mặc định và quyền truy cập.
4. Gửi thông báo hoàn tất hoặc trạng thái xử lý nếu provisioning chạy nền.

Quy trình nên idempotent để retry không tạo trùng tài nguyên, có audit log, xử lý lỗi từng bước và có cách tiếp tục hoặc dọn dẹp khi cấp phát dở dang. Mục tiêu vài giây là yêu cầu trải nghiệm; nếu kiến trúc không thể bảo đảm, cần phản hồi trạng thái rõ thay vì báo thành công giả.

## 2. Phân cấp dịch vụ (Tiering)

Xây dựng các gói dịch vụ dựa trên giới hạn và cam kết đo được:

| Ví dụ tier | Cách dùng tài nguyên | Cam kết cần làm rõ |
|---|---|---|
| Standard | Hạ tầng dùng chung, quota và rate limit phù hợp | Giới hạn sử dụng, giờ hỗ trợ, mục tiêu dịch vụ |
| Enterprise | Có thể dành database, queue hoặc băng thông ưu tiên | Mức cô lập cụ thể, SLA, vùng lưu trữ và hỗ trợ |

Không nên hứa "tài nguyên riêng" hoặc một SLA nếu chưa xác định rõ thành phần nào được tách riêng và cách vận hành/đo lường cam kết đó.

## 3. Backup, restore và Disaster Recovery

Đặt ra trước các yêu cầu:

- RPO/RTO cho toàn nền tảng và, nếu cần, cho từng tenant.
- Cách xác định bản backup đúng tenant, thời điểm và phạm vi dữ liệu.
- Quy trình khôi phục an toàn vào môi trường tạm, xác minh dữ liệu, rồi phục hồi có chọn lọc.
- Quyền phê duyệt, audit log, thông báo khách hàng và kiểm tra định kỳ quy trình restore.

Restore riêng tenant thường phức tạp hơn khi dữ liệu nằm chung bảng/schema. Không nên giả định có thể rollback toàn database mà không ảnh hưởng tenant khác.

## 4. Quản lý vòng đời tính năng

- Dùng feature flag nhắm tới nhóm tenant hoặc cohort cụ thể; thử nghiệm Beta trước khi rollout rộng.
- Định nghĩa tiêu chí tăng dần tỷ lệ rollout, chỉ số theo dõi và điều kiện dừng.
- Có kill switch, owner và cách quay về trạng thái ổn định.
- Kiểm tra tác động tới migration, dữ liệu và tenant đang ở phiên bản/cấu hình khác nhau.

Rollout theo tenant giúp giảm blast radius, nhưng không thay thế kiểm thử và kế hoạch rollback.

## 🔗 Liên kết kiến thức
- [[extra-knowledge/01-multi-tenancy/03-system-architect|System Architect — tài nguyên và isolation]]
- [[extra-knowledge/01-multi-tenancy/04-developer|Developer — migration và kiểm thử]]
- [[extra-knowledge/01-multi-tenancy/06-tech-sales|Tech Sales — tiering và cam kết khách hàng]]
