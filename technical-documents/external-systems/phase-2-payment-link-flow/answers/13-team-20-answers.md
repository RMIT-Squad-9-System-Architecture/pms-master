---
tags: [technical-documents, external-systems, pms, pps]
aliases: [Tin gửi PP Squad 10 về phần của Squad 4]
status: draft
created: 2026-12-12
updated: 2026-12-13
---
# Gửi PP Squad 10: cập nhật về phần của Squad 4 và một điểm cần Team 20 xác nhận

> [!abstract] Tóm tắt
> Squad 4 vẫn không xây module nào của PMS, nhưng đã đề xuất phần thanh toán link cho phòng của họ. Squad 4 nhờ Team 20 xác nhận cách xử lý khi lệnh rút phòng đến trước lệnh đăng đầu tiên. Mong nhận phản hồi **trước ngày 14/12/2026**.

**Điều hướng:** ⬆ [[technical-documents/external-systems/phase-2-payment-link-flow/answers/00-index|Trả lời của Phase 2]]

Chào Team 20,

Ở PR #12 Team 20 hỏi Squad 4 có xây module PMS dùng chung nào không, và bên mình trả lời là chưa. Có hai cập nhật. **Contract chưa sửa**, và đây vẫn là đề xuất cho tới khi Squad 10 và Squad 4 xác nhận.

## 1. Cập nhật chung

- Squad 4 **vẫn không xây module PMS nào** (PM14 không đổi): chỉ làm phía Provider Portal của họ.
- Phòng Squad 4 thanh toán bằng link Stripe do PP Squad 4 tạo, thay cho `PARTNER_COLLECTED`. Team 17 và Squad 4 đã thống nhất, Squad 4 đã gửi đề xuất chi tiết cho phần thanh toán.
- Booking giữa Squad 9 và Squad 10 vẫn dùng `PARTNER_COLLECTED`, không đổi. Booking Relay là của Team 17; PP Squad 10 không nhận lệnh đặt phòng của phòng Squad 4.

## 2. Việc Squad 4 nhờ Team 20 xác nhận

Module Listing Publication của Team 20 nhận lệnh đăng và rút phòng. PP Squad 4 gửi hai loại lệnh này qua hai topic khác nhau, nên cùng một `roomId` có thể đến PMS theo thứ tự đảo ngược. Ví dụ: PMS nhận lệnh rút v2 trước, rồi lệnh đăng v1 đến muộn.

Squad 4 đề xuất:

- PMS lưu mốc `WITHDRAWN` ở v2 ngay cả khi chưa có listing. Với phòng chưa có chủ, mốc được lưu theo `squadCode` đã xác thực và `roomId`, để một squad không giữ chỗ ID của squad khác.
- Lệnh đăng v1 đến muộn nhận `STALE_LISTING_VERSION`. Gửi lại cùng lệnh rút v2 cho cùng kết quả. Lần đăng hợp lệ tiếp theo ở v3 vẫn được chấp nhận.
- Với phòng đã có chủ, kiểm tra chủ sở hữu trước khi so version. Lệnh từ squad khác không được đổi listing hoặc mốc version.

Khi nhận `ROOM_NOT_FOUND`, PP Squad 4 vẫn chặn quote và booking mới, ghi nhận lệnh rút chưa được xác nhận và không tự gửi lại.

## 3. Hai điểm Team 17 đã quyết, chỉ để Team 20 biết

- **`guests` ở báo giá:** Team 17 nhận đề xuất của Squad 4 thêm `guests.adults` và `guests.children` vào yêu cầu báo giá. Field bắt buộc với phòng `OWNER_COLLECTED` và tùy chọn với phòng khác, nên PP Squad 10 không cần xử lý.
- **`BOOKING_NOT_CREATED`:** Squad 4 đề xuất thêm mã lỗi này cho trường hợp PP đã từ chối tạo rồi khách hủy. Team 17 **không nhận** đề xuất: cơ chế `keyClosed` và `CREATE_RESOLVED` đã có ở contract đủ dùng, nên danh sách mã lỗi và PP Squad 10 không đổi.

## 4. Câu trả lời của Team 20

1. PMS có lưu mốc v2 và từ chối lệnh đăng v1 đến muộn trong trường hợp ở mục 2 không? (theo contract phần 3, mục 6)
ok. mong pms leader có thể cung cấp một bản yêu cầu final .md cho pms publisshing ssystem càng sớm càng tốt
để team có thể implement không bị thiếu yêu cầu.

2. Khi chưa có `pmsListingId`, PMS có thể cấp một ID ổn định cho bản ghi đã rút, trả `OK` với `state = WITHDRAWN` và `listingVersion = 2`, rồi dùng lại ID đó khi đăng v3 không? Nếu vẫn trả `ROOM_NOT_FOUND`, mốc v2 có được giữ sau khi hết thời gian lưu kết quả retry không?
ok. mong pms leader có thể cung cấp một bản yêu cầu final .md cho pms publishing system càng sớm càng tốt
để team có thể implement không bị thiếu yêu cầu.


3. Team 20 có phản đối gì với hai điểm ở mục 3 (nhận `guests` tùy chọn ở báo giá, không thêm `BOOKING_NOT_CREATED`) không?
thêm loại guest team 20 cảm thấy hơi phức tạp hoá với project này (và ko rõ có dc bonus gì trong rubric ko, theo như team 20 xem qua). đồng ý không thêm BOOKING_NOT_CREATED

4. Team 20 còn thấy việc chia cân không? Nếu thấy chưa cân thì nói để bên mình điều chỉnh.
Team 20 mong muốn chia việc. Team chỉ có 4ng, và một member đang học song bằng nên hiện tại gần như chỉ có 3 ng làm.

5. Team 20 có phản đối gì với việc phòng Squad 4 dùng luồng thanh toán riêng ở mục 1 không?
luồng thanh toán riêng này theo team 20 hiểu không ảnh hưởng gì đến team 20, nên team 20 không có vấn đề gì. nếu luồng thanh toán riêng này có ảnh hưởng, mong pms leader có thể giải thích thêm, và team 20 sẽ phản hồi sau.

Cảm ơn Team 17,
Team 20

## 🔗 Liên kết kiến thức
- [[technical-documents/external-systems/phase-2-payment-link-flow/questions/06-squad-4-questions|Tin gửi Squad 4 về luồng link]]
- [[technical-documents/external-systems/phase-2-payment-link-flow/answers/07-squad-4-answers|Squad 4 trả lời tin 05 và 06]]
- [[technical-documents/external-systems/phase-2-payment-link-flow/questions/08-team-18-questions|Tin gửi Team 18]]
- [[technical-documents/external-systems/phase-2-payment-link-flow/questions/09-team-19-questions|Tin gửi CP Squad 10]]


