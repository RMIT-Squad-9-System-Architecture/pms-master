---
tags: [technical-documents, external-systems, pms, pps]
aliases: [Tin gửi Team 20 về OWNER_COLLECTED cho cả ba squad]
status: draft
created: 2026-12-13
updated: 2026-12-13
---
# Gửi Team 20: thu tiền theo `OWNER_COLLECTED` có ảnh hưởng PP Squad 10

> [!abstract] Tóm tắt
> Team 17, Team 18 và Team 19 cùng hướng dùng `OWNER_COLLECTED` cho mọi booking qua PMS. Hướng này **có ảnh hưởng tới Team 20**, khác với luồng riêng của Squad 4 mà Team 20 đã trả lời ở tin 10. Team 17 nhờ Team 20 cho biết có làm được không. Team 17 cũng trả lời hai việc Team 20 hỏi. Đây là bản nháp, chưa gửi.

**Điều hướng:** ⬆ [[technical-documents/external-systems/phase-3-owner-collected-decision/answers/00-index|Trả lời của Phase 3]]

Chào Team 20,

Cảm ơn Team 20 đã trả lời tin 10. **Contract chưa sửa**, và mọi điểm dưới đây là đề xuất cho tới khi ba squad xác nhận.

## 1. Điều thay đổi so với tin 10

Ở tin 10, Team 20 hiểu luồng thanh toán riêng của Squad 4 không ảnh hưởng PP Squad 10. Điều đó đúng với luồng riêng của Squad 4. Nhưng Team 19 đề xuất dùng `OWNER_COLLECTED` cho **mọi** booking qua PMS và Team 18 đã đồng ý. Nếu ba squad chốt, thì với phòng của Squad 10 do khách của CP Squad 9 đặt (Squad 4 chưa có CP), PP Squad 10 là bên:

1. Tạo phiên thanh toán và trả link kèm báo giá, cùng `paymentSessionId`.
2. Xác minh với cổng thanh toán rằng khoản đã trả đủ (đúng `orderId`, số tiền, loại tiền) trước khi nhận lệnh tạo booking.
3. Hoàn tiền khi từ chối, hết phòng, hủy hoặc người trả muộn, và báo số tiền, loại tiền, trạng thái hoàn trong câu trả lời.
4. Đóng phiên khi báo giá hết hạn.

Phần dùng chung của PMS không đổi: Booking Relay vẫn của Team 17. Squad 4 soạn phần thanh toán của ba message `pms.reservation.quote.response`, `pms.reservation.create.request`, `pms.reservation.create.response`, và Team 17 review. Team 17 sẽ gửi Team 20 bản đó để review.

PP Squad 9 cũng là PP chủ phòng với khách của CP Squad 10, nên phần việc ở mục 1 áp dụng cho cả hai PP.

## 2. Việc nhờ Team 20 trả lời

1. Team 20 có làm được bốn việc ở mục 1 không? Cổng thanh toán sandbox nào Team 20 định dùng, và Team 20 có tài khoản chưa?
team 20 ok. việc này đã chốt trc m1, ý team 20 cần xác nhận là ở proposal của squad 4 có ảnh hưởng đến team 20 ko thôi.


2. Nếu chưa làm được, điều gì chặn? Với mỗi điểm chặn, Team 17 sẽ xem có cách giảm không, ví dụ cho PP chọn cổng thanh toán riêng, hoặc để contract chỉ quy định kết quả, không quy định cổng.
team 20 ok. việc này đã chốt trc m1, ý team 20 cần xác nhận là ở proposal của squad 4 có ảnh hưởng gì đến team 20 ko thôi.

3. Team 20 viết ở tin 10 là "thêm loại guest" hơi phức tạp. Với `OWNER_COLLECTED`, `guests.adults` và `guests.children` ở báo giá là bắt buộc và lệnh tạo phải khớp từng số. Team 19 cho biết CP Squad 10 vốn đã có hai số này lúc xin giá. Team 20 còn thấy phức tạp không?
đó là ý kiến của team 20. do ở respond trc, team phụ trách pms có nói "PP Squad 10 không cần xử lý.", thì team 20 đang hiểu là team 20 ko cần làm gì cả. nếu như team 19 đã đồng ý làm từ trước, thì team 20 sẽ làm theo. 

## 3. Việc Team 17 làm cho Team 20

- **Bản yêu cầu cuối cho Listing Publication.** Team 17 sẽ gửi bản `.md` này trước ngày 15/12. Bản đó ghi mốc rút `WITHDRAWN` ở v2, lệnh đăng v1 đến muộn bị `STALE_LISTING_VERSION`, cách dùng lại ID khi đăng v3, và việc kiểm chủ sở hữu trước khi so version (kể cả khi squad khác gửi lệnh rút), như Team 20 đã đồng ý ở tin 10 và Team 19 đã nêu ở PR #12.
- **Không thêm `BOOKING_NOT_CREATED`:** ghi nhận Team 20 đồng ý.

## 4. Câu cần Team 20 làm rõ

Ở câu 4 tin 10 Team 20 viết "mong muốn chia việc. Team chỉ có 4 người, và một member đang học song bằng nên hiện tại gần như chỉ có 3 người làm". Team 17 chưa rõ Team 20 muốn gì: Team 17 nhận thêm việc nào, hay bớt việc nào cho Team 20? Nhờ Team 20 nói cụ thể để Team 17 điều chỉnh. Câu này quan trọng nếu mục 1 làm tăng việc của Team 20.

Nhờ Team 20 trả lời mục 2 và mục 4 trước ngày 15/12/2026, vì proposal đóng băng vào ngày đó.
- chủ yếu, team 20 cần hỗ trợ trong hệ thống publishing của pms. những yêu cầu của pms leader liên quan đến provider portal của team 20 (như trả về những trường gì, v.v) thì team 20 vẫn có thể hoàn thành. 


Cảm ơn Team 17,
Team 20

## 🔗 Liên kết kiến thức
- [[technical-documents/external-systems/phase-2-payment-link-flow/questions/10-team-20-questions|Tin 10 gửi Team 20]]
- [[technical-documents/external-systems/phase-2-payment-link-flow/answers/13-team-20-answers|Team 20 trả lời tin 10]]
- [[technical-documents/external-systems/phase-2-payment-link-flow/answers/15-team-19-answers|Team 19 trả lời tin 09]]
- [[technical-documents/external-systems/phase-3-owner-collected-decision/questions/16-team-18-questions|Tin gửi Team 18]]
- [[technical-documents/external-systems/phase-3-owner-collected-decision/questions/17-team-19-questions|Tin gửi Team 19]]
- [[technical-documents/external-systems/phase-3-owner-collected-decision/questions/19-squad-4-questions|Tin gửi Squad 4]]
