---
tags: [technical-documents, external-systems, pms, pps]
aliases: [Tin gửi Squad 4 trả lời tin 12]
status: sent
created: 2026-12-13
updated: 2026-12-13
---
# Gửi Squad 4: Team 17 trả lời tin 12

> [!abstract] Tóm tắt
> Team 17 trả lời tin 12 của Squad 4. Team 17 không dùng `VALIDATION_FAILED` cho số khách lệch báo giá mà mở rộng `QUOTE_MISMATCH`. Hai thay đổi lớn: `OWNER_COLLECTED` nay áp dụng cho cả ba squad nên phần Squad 4 soạn phải viết chung, và PP đóng phiên link khi quote hết hạn. Team 17 nhờ Squad 4 xác nhận bảy điểm. Đã gửi ngày 2026-12-13.

**Điều hướng:** ⬆ [[technical-documents/external-systems/phase-3-owner-collected-decision/questions/00-index|Câu hỏi của Phase 3]]

Chào Squad 4,

Cảm ơn tin 12. **Contract và PR #12 chưa sửa**; mọi điểm dưới đây vẫn là đề xuất cho tới khi ba squad xác nhận.

## 1. Trả lời ba việc Squad 4 nhờ ở tin 12

1. **Mã lỗi số khách lệch báo giá.** Contract hiện **không có** `VALIDATION_FAILED`, nên Team 17 không thể "trả nguyên dạng". Team 17 đề nghị mở rộng định nghĩa `QUOTE_MISMATCH` thành "phòng, squad, ngày, số lượng hoặc số khách khác báo giá". PP giữ `VALIDATION_FAILED` nội bộ và adapter đổi thành `QUOTE_MISMATCH` như hai mã còn lại. Không thêm mã mới.
2. **Định nghĩa thời điểm trả tiền** (`paid_at` là trường `created` của `payment_intent.succeeded`, xác minh bằng webhook ký hoặc tra Stripe): Team 17 đồng ý.
3. **Phạm vi soạn:** xem mục 2.1, vì phạm vi nay rộng hơn.

## 2. Hai thay đổi so với tin 11

1. **`OWNER_COLLECTED` nay áp dụng cho cả ba squad.** Team 17, Team 18 và Team 19 cùng hướng; Team 20 (PP Squad 10) được hỏi cùng lúc. Hệ quả cho phần Squad 4 soạn:
   - Viết **chung** cho PP chủ phòng của mọi squad, không riêng phòng Squad 4.
   - Phạm vi vẫn là ba message: `pms.reservation.quote.response`, `pms.reservation.create.request`, `pms.reservation.create.response`.
   - Báo giá mang `payment.mode`. Hiện luôn là `OWNER_COLLECTED`; giữ trường để mở rộng.
   - `guests.adults` và `guests.children` bắt buộc ở báo giá cho mọi phòng qua PMS, và lệnh tạo khớp từng số.
   - Team 17 sẽ báo khi Team 20 trả lời. Squad 4 có thể chuẩn bị bản nháp, nhưng chưa chốt trước khi Team 20 xác nhận.
2. **PP đóng phiên link khi quote hết hạn.** Ở tin 11 Team 17 rút gợi ý này theo cách của Squad 4. Nay Team 17 lấy lại, vì Team 18 và Team 19 cùng chỉ ra khách có thể trả trên tab Stripe cũ sau khi Relay đã lưu lời từ chối cuối, nên khoản đó không còn lệnh tạo nào dùng được. Quy tắc cho người trả muộn của Squad 4 **vẫn giữ** để bắt các khoản trả rơi vào khe hở lúc đóng: `paid_at` sau `expiresAt` thì `QUOTE_EXPIRED`, hoàn đủ, `refunded = true`.

## 3. Việc nhờ Squad 4 đưa vào bản nháp

1. **Đóng phiên khi quote hết hạn.** Squad 4 làm được không (đặt hạn phiên hoặc chủ động đóng phiên)? Phiên phải hết hiệu lực đúng lúc `expiresAt` của quote. Nếu không làm được thì nói lý do để Team 17 báo lại Team 18 và Team 19.
2. **`successUrl` và `cancelUrl` thay cho một `returnUrl`.** CP chỉ gửi lệnh tạo khi khách về qua `successUrl`.
3. **`paymentSessionId`.** Team 19 đề nghị giá trị đi qua PMS là mã tham chiếu riêng gắn với đơn, không phải mã session gốc của Stripe. CP lấy từ câu trả lời báo giá, không từ query. PP kiểm session đúng `orderId`, đúng quote, đúng số tiền và loại tiền, mỗi `orderId` một phiên.
4. **Đối tượng hoàn tiền** (số tiền, loại tiền, trạng thái đang hoàn, đã hoàn, hoàn lỗi) trong câu trả lời hủy, từ chối và outcome, vì luật hủy có thể chỉ hoàn một phần.
5. **Luật hủy trong báo giá**, để CP hiện cho khách trước khi trả.
6. **Lệnh tạo đến sau khi PP đã hoàn tiền** (khách trả, không quay về, CP gửi lệnh tạo khi quote hết hạn trong vòng một phút, trùng với luật hoàn sau một phút): Squad 4 chọn mã lỗi và quy tắc, kèm `refunded = true`.
7. **Danh sách URL đã đăng ký.** `successUrl` và `cancelUrl` chỉ nhận từ danh sách HTTPS theo môi trường mà từng CP đăng ký với Squad 4, theo đề nghị của Team 19.

Team 17 hiểu các ca Relay tự kết thúc `FAILED` mà lệnh tạo **chưa tới PP** (`ROOM_NOT_FOUND`, `CANCELLED` trước khi chuyển lệnh, `DEADLINE_EXPIRED` khi Relay chưa chuyển) được bao bởi luật hoàn sau một phút. Với ca lệnh tạo **đã tới PP** nhưng booking xuất hiện muộn, Relay gửi lệnh hủy và PP hoàn theo luật hủy. Squad 4 xác nhận.

## 4. Các điểm khác

- **Rating.** Team 18 và Team 19 đã xác nhận request và response cho cả ba squad. Team 17 sẽ sửa mục 11 của part 3 (`pms.rating.request`, `pms.rating.response`, chờ 5 giây, gửi lại tối đa hai lần cùng `correlationId`). Squad 4 không cần soạn phần này.
- **UUID.** Ghi nhận Squad 4 phát `quoteId` và `bookingId` dạng UUID, và dùng `providerId` để chọn shard.
- **Hủy sau từ chối dứt điểm.** Ghi nhận Squad 4 trả `BOOKING_NOT_FOUND` kèm `details.keyClosed = true`.
- **Lệnh rút trước lệnh đăng.** Team 20 đã đồng ý đề xuất của Squad 4. Team 17 sẽ ghi vào contract và gửi Team 20 bản yêu cầu cuối cho Listing Publication.
- **Địa chỉ Machine 5 và lịch cấu hình broker khoảng 26/12.** Team 17 trả lời sau.

Nhờ Squad 4 trả lời mục 3 và cho biết ngày có thể giao bản nháp phần thanh toán, trước ngày 15/12/2026, vì proposal đóng băng vào ngày đó.

Cảm ơn Squad 4,
Team 17

## 🔗 Liên kết kiến thức
- [[technical-documents/external-systems/phase-2-payment-link-flow/questions/11-squad-4-questions|Tin 11 gửi Squad 4]]
- [[technical-documents/external-systems/phase-2-payment-link-flow/answers/12-squad-4-answers|Squad 4 trả lời tin 11]]
- [[technical-documents/external-systems/phase-3-owner-collected-decision/questions/16-team-18-questions|Tin gửi Team 18]]
- [[technical-documents/external-systems/phase-3-owner-collected-decision/questions/17-team-19-questions|Tin gửi Team 19]]
- [[technical-documents/external-systems/phase-3-owner-collected-decision/questions/18-team-20-questions|Tin gửi Team 20]]
