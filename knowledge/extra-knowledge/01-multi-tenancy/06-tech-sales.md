---
tags: [multi-tenancy, tech-sales]
aliases: [Tech Sales - Multi-tenancy]
---
# 🤝 Tech Sales — Multi-tenancy

> [!abstract] TL;DR
> Tech Sales kết nối đặc tính kỹ thuật multi-tenancy với nhu cầu, rủi ro và chi phí của khách hàng. Cần giải thích cơ chế bằng ngôn ngữ dễ hiểu nhưng chỉ cam kết những điều có bằng chứng và phù hợp với hợp đồng/SLA.

**Điều hướng:** [[extra-knowledge/01-multi-tenancy/00-index|🏠 Multi-tenancy]] · ← [[extra-knowledge/01-multi-tenancy/05-project-manager|Project Manager]]

## 1. Giải đáp lo ngại về bảo mật

Khi khách hàng hỏi “Công ty khác có thể nhìn thấy dữ liệu của chúng tôi không?”, giải thích theo các lớp kiểm soát:

- Cách ứng dụng xác định tenant và kiểm tra người dùng có quyền truy cập tenant đó.
- Cơ chế cô lập dữ liệu: tenant ID + kiểm soát truy vấn, schema riêng, database riêng hoặc kết hợp.
- Mã hóa khi truyền và khi lưu trữ, quản lý khóa, phân quyền quản trị và audit log theo đúng khả năng hiện có.
- Quy trình kiểm thử, giám sát, xử lý sự cố và bằng chứng tuân thủ được phép chia sẻ.

RLS, schema riêng hoặc database riêng là các biện pháp có trade-off khác nhau; không nên gọi bất kỳ mô hình nào là “an toàn tuyệt đối”. Phân biệt rõ biện pháp kỹ thuật, quy trình vận hành và chứng nhận/kiểm toán thực tế.

## 2. Trình bày lợi ích TCO

Giải thích tổng chi phí sở hữu (TCO) theo vòng đời, không chỉ phí hạ tầng:

- Khách hàng không phải tự vận hành máy chủ, database và pipeline cập nhật nền tảng.
- Bản vá bảo mật và tính năng được nhà cung cấp triển khai theo chính sách cập nhật đã công bố.
- Giảm nhu cầu duy trì đội ngũ chuyên trách cho nâng cấp và vận hành.
- Nêu minh bạch phí thuê bao, giới hạn sử dụng, chi phí tích hợp/di chuyển và mức dịch vụ.

Lợi ích phụ thuộc vào nhu cầu và hợp đồng; tránh hứa cập nhật tức thì hoặc “không phát sinh chi phí” nếu thực tế có điều kiện, downtime bảo trì hay phí bổ sung.

## 3. Ánh xạ giải pháp theo nhu cầu

Đánh giá yêu cầu data residency, quyền truy cập, lưu giữ/xóa dữ liệu, audit, phục hồi và quy định ngành. Từ đó thảo luận các lựa chọn như schema riêng, database-per-tenant hoặc private cloud.

Kiến trúc riêng có thể hỗ trợ một số yêu cầu cô lập hoặc vị trí dữ liệu nhưng **không tự động bảo đảm tuân thủ pháp luật**. Cần xác nhận yêu cầu với bộ phận pháp chế/bảo mật và đối chiếu với kiểm soát, chứng cứ, hợp đồng thực tế trước khi đề xuất.

## 4. Chứng minh khả năng mở rộng

Thay vì chỉ khẳng định hệ thống “scale”, chuẩn bị bằng chứng phù hợp:

- Kết quả benchmark gắn với workload và giới hạn đã nêu.
- SLO, số liệu tải, phương án tăng năng lực và cách xử lý tenant tăng trưởng nhanh.
- Giới hạn/quota, quy trình theo dõi noisy neighbor và cách nâng tier hoặc chuyển tenant sang hạ tầng phù hợp.
- Kế hoạch dữ liệu, migration và vận hành khi tenant tăng từ quy mô nhỏ lên lớn.

Không bảo đảm một con số người dùng nếu thiếu workload, mô hình dữ liệu và giả định tải; nêu điều kiện của đánh giá để khách hàng hiểu đúng phạm vi.

## 🔗 Liên kết kiến thức
- [[extra-knowledge/01-multi-tenancy/03-system-architect|System Architect — lựa chọn kiến trúc]]
- [[extra-knowledge/01-multi-tenancy/05-project-manager|Project Manager — tiering, SLA và rollout]]
- [[extra-knowledge/01-multi-tenancy/02-types of multi-tenancy|Các mô hình multi-tenancy]]
