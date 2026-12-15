---
tags: [technical-documents, external-systems, pms, customer-portal]
aliases: [Tin gửi Team 19 trả lời tin 15]
status: sent
created: 2026-12-13
updated: 2026-12-13
---
# Gửi Team 19: Team 17 trả lời tin về thanh toán phòng qua PMS

> [!abstract] Tóm tắt
> Team 17 nhận đề xuất của Team 19 dùng `OWNER_COLLECTED` cho mọi booking qua PMS (Team 18 đã đồng ý, Team 20 và Squad 4 được hỏi cùng lúc), trả lời hai câu hỏi cuối của Team 19 và các điểm cần chốt trước khi mở checkout. Team 17 nhờ Team 19 xác nhận ba điểm. Đã gửi ngày 2026-12-13.

**Điều hướng:** ⬆ [[technical-documents/external-systems/phase-3-owner-collected-decision/questions/00-index|Câu hỏi của Phase 3]]

Chào Team 19,

Cảm ơn tin 15. **Contract và PR #12 chưa sửa**; mọi điểm dưới đây vẫn là đề xuất cho tới khi cả ba squad xác nhận.

## 1. Hai câu hỏi cuối của Team 19

1. **`OWNER_COLLECTED` cho mọi booking qua PMS:** Team 17 nhận. Team 18 đã đồng ý. Team 20 (PP Squad 10) và Squad 4 được hỏi cùng lúc, vì PP chủ phòng của cả ba squad phải thu và hoàn tiền. Khi cả ba squad xác nhận, Team 17 đề xuất bỏ `PARTNER_COLLECTED` và phần đối soát `DUE` khỏi contract, giữ trường `payment.mode`.
2. **Ai cập nhật:** Team 17 sửa PM13, PM17, các phần còn lại của part 2 và part 3 cùng ví dụ message. Squad 4 soạn phần thanh toán của ba message `pms.reservation.quote.response`, `pms.reservation.create.request`, `pms.reservation.create.response`, và Team 17 review. Team 17 nhờ Team 19 và Team 20 review cả hai phần trước khi chốt. Team 17 đồng ý tách quyết định cho Squad 4 tham gia (PM14) khỏi phần thanh toán: PM14 duyệt được trước, phần thanh toán duyệt sau khi contract sửa xong.

## 2. Các điểm cần chốt trước khi mở checkout

- **Khi nào khách nhận link.** Team 17 giữ link đi cùng báo giá, theo thỏa thuận với Squad 4. CP chỉ chuyển khách sang link sau khi khách thấy bên bán, số tiền, loại tiền, hạn báo giá và luật hủy, rồi bấm chấp nhận. Phiên chỉ dùng được cho đúng `orderId`, đúng quote, đúng số tiền, mỗi `orderId` một phiên.
- **Khách đã trả rồi đóng tab.** Hai đường cùng chạy: CP gửi lệnh tạo kèm `paymentSessionId` khi quote hết hạn (vòng một phút), và PP hoàn tiền sau một phút nếu không có lệnh. Lệnh tạo đến sau khi PP đã hoàn thì bị từ chối kèm `refunded = true`. Ca hai việc trùng nhau sẽ có test. Team 17 sẽ rà contract xem việc CP tra kết quả theo `orderId` khi chưa có `bookingId` đã đủ chưa, rồi trả lời riêng.
- **Quote hết hạn sát lúc trả.** Nhận hướng của Team 19: PP đóng phiên còn mở khi quote hết hạn. Khoản trả rơi vào khe hở thì so `paid_at` (giờ Stripe ghi nhận) với `expiresAt`: muộn thì `QUOTE_EXPIRED`, hoàn đủ, `refunded = true`. Squad 4 chưa xác nhận làm được.
- **Giữ phòng và hoàn tiền.** Squad 4 báo giá mà chưa giữ phòng, nên hết phòng sau khi trả thì `NOT_ENOUGH_ROOMS` kèm `details.refunded = true`. Team 17 đề nghị Squad 4 thêm đối tượng hoàn tiền (số tiền, loại tiền, trạng thái đang hoàn, đã hoàn, hoàn lỗi) vào các câu trả lời hủy, từ chối và outcome, và thêm luật hủy vào báo giá.
- **`paymentSessionId`.** Nhận ý của Team 19: giá trị qua PMS là mã tham chiếu riêng gắn với đơn, không phải mã session gốc, và dữ liệu thẻ hoặc token bí mật không đi qua PMS. Squad 4 quyết ý nghĩa trường này khi soạn.
- **`orderId` giữa hai CP.** Team 18 cấp `orderId` mới cho mỗi quote mới. Team 19 đề nghị giữ cùng mã qua quote, refresh và checkout của cùng một ý định đặt. Contract chỉ cần `orderId` duy nhất theo squad và dùng lại từ quote sang create, nên hai CP tự thống nhất cách cấp.
- **Số khách lệch báo giá.** Team 17 không thêm mã mới và không dùng `VALIDATION_FAILED` của Squad 4 (contract không có mã này). Team 17 mở rộng định nghĩa `QUOTE_MISMATCH` thêm số khách.
- **Settlement.** Relay ghi `payment.mode` vào bản ghi định tuyến; `OWNER_COLLECTED` không bao giờ thành `DUE`, nên requester không bị tính thêm.
- **Đơn đang chạy khi đổi chế độ.** Đơn đi tới cùng với chế độ ghi lúc báo giá (`payment.mode` trong bản ghi định tuyến). Contract ghi ngày hiệu lực của chế độ mới, và đơn bắt đầu trước ngày đó không đổi bên thu tiền.
- **Trách nhiệm.** Nhận hướng của Team 19: chủ phòng chịu trách nhiệm thu tiền, hoàn tiền và tra soát; dòng tiền không đi qua PMS. CP hiện tên bên bán, số tiền, hạn hủy và số tiền được hoàn (toàn bộ hoặc một phần) ở checkout.
- **`returnUrl`.** Nhận đề nghị của Team 19: server chọn URL từ danh sách đã đăng ký theo môi trường. Team 18 và Team 19 gửi danh sách URL HTTPS trước buổi test chung để Squad 4 đăng ký.
- **Kiểm thử.** Nhận danh sách của Team 19 làm khung test liên squad: một booking thành công, khách đóng tab, quote hết hạn, hai khách tranh phòng cuối, gửi lặp, mất phản hồi, hủy đúng một lần hoàn tiền. Mỗi PP chủ phòng cần tài khoản sandbox hỗ trợ cả thanh toán và hoàn tiền.

## 3. Rating

Team 17 nhận hướng request và response cho cả ba squad, và sẽ sửa PMS-API-16 theo đó vì Team 18 và Team 19 đã xác nhận. Team 17 viết lại mục 11 của part 3 với các điểm sau.

- **Hai chặng, hai tên.** Chặng PP và PMS dùng `pms.rating.request` và `pms.rating.response`; chặng PMS và CP giữ `pms.rating.summaries` và `pms.rating.reviews` (PM8).
- **Thời gian chờ.** PP chờ 5 giây và gửi lại tối đa hai lần cùng `correlationId`, tổng khoảng 15 giây. Đây là đề xuất của Squad 4.
- **Quyền.** PP có quyền ghi `pms.rating.request` và đọc `pms.rating.response`.
- **Nội dung trả lời.** Chưa có bản tóm tắt của một squad thì bỏ item đó. CP nguồn đã đếm 0 review thì `overallAverage = null`, `reviewCount = 0`. Lỗi thì `status = ERROR`, `payload = null`.

Nhờ Team 19, là chủ module Rating Sharing, ghi rõ CP nào là nguồn chính thức của từng bản tóm tắt và ai cập nhật khi nguồn đổi (việc bạn đã nêu ở tin 15).

Các điểm review chéo giữa hai CP (PM15, phân trang, quyền xem) thuộc Team 18 và Team 19, Team 17 không chen vào. PR #13 (tra lại booking chưa rõ kết quả): Team 17 trả lời riêng trên PR.

## 4. Nhờ Team 19 xác nhận

1. Cách tách PM14 và phần thanh toán ở mục 1.2.
2. Bốn điểm rating ở mục 3, và ai là chủ của bản tóm tắt.
3. Cách chốt `orderId` giữa hai CP ở mục 2.

Nhờ Team 19 trả lời trước ngày 15/12/2026, vì proposal đóng băng vào ngày đó.

Cảm ơn Team 19,
Team 17

## 🔗 Liên kết kiến thức
- [[technical-documents/external-systems/phase-2-payment-link-flow/questions/09-team-19-questions|Tin 09 gửi CP Squad 10]]
- [[technical-documents/external-systems/phase-2-payment-link-flow/answers/15-team-19-answers|Team 19 trả lời tin 09]]
- [[technical-documents/external-systems/phase-3-owner-collected-decision/questions/16-team-18-questions|Tin gửi Team 18]]
- [[technical-documents/external-systems/phase-3-owner-collected-decision/questions/18-team-20-questions|Tin gửi Team 20]]
- [[technical-documents/external-systems/phase-3-owner-collected-decision/questions/19-squad-4-questions|Tin gửi Squad 4]]
