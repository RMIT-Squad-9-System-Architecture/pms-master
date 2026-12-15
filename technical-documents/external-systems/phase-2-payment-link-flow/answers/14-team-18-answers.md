---
tags: [technical-documents, external-systems, pms, pps]
aliases: [Team 18 trả lời Team 17 về luồng thanh toán link]
status: draft
created: 2026-12-13
updated: 2026-12-13
---
# Gửi Team 17: Team 18 trả lời về phòng Squad 4 thanh toán bằng link

> [!abstract] Tóm tắt
> Team 18 nhận làm nhánh thanh toán bằng link Stripe cho phòng Squad 4 và trả lời đủ bảy câu của tin 08. Team 18 không phản đối điểm nào trong bảy điểm Team 17 đã quyết. Có tám câu cần Team 17 trả lời, gồm ba ca khách đã trả mà tiền có thể nằm lại ở Squad 4. Mong nhận phản hồi **trước buổi họp squad ngày 16/12/2026**.

**Điều hướng:** ⬆ [[technical-documents/external-systems/phase-2-payment-link-flow/answers/00-index|Trả lời của Phase 2]]

Chào Team 17,

Đây là câu trả lời của Team 18 cho tin 08 về phòng Squad 4 thanh toán bằng link. Contract và PR #12 chưa sửa, nên mọi điểm dưới đây vẫn là đề xuất cho tới khi ba squad xác nhận.

## 1. Trả lời bảy câu của Team 17

1. **Có.** Team 18 làm nhánh link ở checkout cho phòng Squad 4. CP chọn nhánh theo từng phòng, không viết cứng theo Squad 4: Team 18 đề nghị báo giá trả kèm `paymentMode` (`OWNER_COLLECTED` hoặc `PARTNER_COLLECTED`), để khi một squad đổi chế độ thanh toán thì CP không phải sửa.
2. **Chưa có domain.** Nơi host môi trường demo của CP chưa chốt. Môi trường dev chạy trên `localhost`. Team 18 sẽ báo domain demo và port dev ngay khi chốt nơi host.
3. **Có.** Với phòng `OWNER_COLLECTED`, order-service sinh `orderId` (UUID) ngay khi gửi yêu cầu báo giá, lưu cùng quote và dùng lại đúng mã đó cho lệnh tạo booking. Một quote có một `orderId`; khách xin báo giá mới thì có `orderId` mới. Luồng PayPal của các phòng khác giữ nguyên.
4. **Hiện chưa, CP sẽ đổi.** Hiện khách nhập người lớn, trẻ em và số phòng ở trang checkout, sau bước báo giá (T47). CP sẽ chuyển các ô này lên trước bước báo giá cho mọi phòng. Chỉ yêu cầu báo giá của phòng `OWNER_COLLECTED` gửi `guests.adults` và `guests.children`. Khách đổi số khách sau khi đã có giá của phòng Squad 4 thì CP xin báo giá mới, nên số khách ở lệnh tạo booking luôn bằng số ở báo giá.
5. **Đồng ý.** Với phòng Squad 4, PP Squad 4 hoàn tiền và áp luật hủy của Squad 4; CP không hoàn. Điều này khớp K63 của Team 18: "Luật huỷ theo squad đã thu tiền". Team 18 xin thêm hai điều để CP hiển thị đúng cho khách:
   - Contract ghi luật hủy của Squad 4 (hủy được tới lúc nào, hoàn bao nhiêu), để CP hiện cho khách trước khi khách trả.
   - Câu trả lời hủy, câu trả lời từ chối và outcome mang `refunded` kèm số tiền hoàn, vì luật của Squad 4 có thể chỉ hoàn một phần.
6. **Có.** Lam review cả phần thanh toán, Dat review phần liên quan tới order-service.
7. **Có, và Review Service vốn đã làm vậy.** Từ K57, Review Service của CP chỉ trả lời theo yêu cầu: "review-service answers the PMS over Kafka in the same way it answers PP" (T34 mục 5). Khi nhận bản gửi lại cùng `correlationId`, nó gửi lại câu trả lời đã lưu. CP chưa bao giờ đẩy `pms.rating.snapshot`; topic đó do module Rating Sharing của PMS đẩy sang Provider Portal (contract phần 3, mục 11). Team 18 nhận tên `pms.rating.request` và `pms.rating.response` cùng các field của `PartnerRatingSummaries` cho cả ba squad, thay cho tên `pms.rating.summaries.*` ghi trong K64, và giữ `pms.rating.reviews.*` cho review của một provider. Việc đổi không vướng gì phía Team 18, vì code Review Service chưa viết (T117, T121). Hai câu hỏi về rating nằm ở mục 3.

## 2. Về các điểm Team 17 đã quyết

Team 18 không phản đối điểm nào.

1. **Thông tin khách:** khớp CP. CP gửi đúng bốn trường `fullName`, `email`, `phone`, `countryCode` (T02). Thầy cũng trả lời rằng bên nhận có thể "accept" dữ liệu khách gửi kèm request (thread 19, 11/12).
2. **`orderId` lúc xin báo giá:** đồng ý. Cách CP sinh mã ở câu 3 mục 1.
3. **`guests` ở báo giá:** đồng ý. Cách CP lấy số khách ở câu 4 mục 1.
4. **Không thêm `BOOKING_NOT_CREATED`:** đồng ý. CP đã kết thúc đơn khi nhận `CREATE_RESOLVED` với `FAILED` và giữ `failureCode` làm lý do thất bại (T02 mục 8.1), nên không cần mã mới.
5. **UUID cho `quoteId`, `bookingId`:** Team 18 ủng hộ. CP lưu `quote_id` và `booking_id` dạng UUID (T02 mục 2.1 và 2.2), nên một định dạng khác sẽ buộc CP đổi data model.
6. **Squad 4 soạn phần contract thanh toán:** đồng ý; Team 18 review như câu 6 mục 1.
7. **Rating theo yêu cầu:** đồng ý; xem câu 7 mục 1.

## 3. Câu Team 18 cần Team 17 trả lời

1. **Khách đã trả trên link nhưng không quay về CP.** Theo luồng ở mục 1 của tin 08, CP chỉ gửi lệnh tạo booking khi khách quay về `returnUrl`. Nếu khách trả xong rồi đóng tab hoặc rớt mạng trước khi trang CP mở ra, CP không gửi gì, và Squad 4 giữ tiền mà không có booking. CP không hỏi được Stripe của Squad 4, và contract không có lệnh tra trạng thái (K82). Team 17 và Squad 4 xử lý ca này thế nào? Đề xuất của Team 18: một job của order-service gửi lệnh tạo booking kèm `paymentSessionId` khi link đã hết hạn mà khách chưa quay về. Khách đã trả trước khi quote hết hạn thì vẫn có booking; khách chưa trả thì PP từ chối và CP đóng đơn. Để làm được, báo giá cần trả kèm `paymentSessionId` và giờ hết hạn của link.
2. **Khách quay về khi chưa trả, rồi trả trên tab cũ.** Tin 08 chỉ có một `returnUrl`, nên khách bấm quay lại trên trang Stripe cũng về đúng trang đó. CP gửi lệnh tạo booking, PP từ chối vì chưa trả, và Booking Relay lưu lời từ chối đó làm kết quả cuối của `orderId` (contract phần 2, mục 3: "A create is handled once per requesting squad and `orderId`"). Link vẫn còn sống, nên khách có thể quay lại tab cũ và trả. Khoản tiền đó không còn lệnh tạo booking nào dùng được, và không có gì kích hoạt việc hoàn tiền. Đề xuất của Team 18:
   - Tách `successUrl` và `cancelUrl`; CP chỉ gửi lệnh tạo booking khi khách về qua `successUrl`.
   - Squad 4 cho session hết hạn trước khi trả lời từ chối cho một `orderId`, và tự hoàn mọi khoản trả vào session của một `orderId` đã đóng.
   - `expiresAt` của quote `OWNER_COLLECTED` bằng giờ hết hạn của session.
3. **Booking Relay tự kết thúc lệnh tạo booking.** Có những ca Booking Relay kết thúc create với `FAILED` mà PP chủ phòng không nhận được lời cuối nào: `DEADLINE_EXPIRED`; `ROOM_NOT_FOUND` khi subscription hết giữa lúc khách trả và lúc tạo booking (contract phần 2, mục 3); `CANCELLED` khi khách hủy trước khi Booking Relay chuyển create đi (mục 8); và `NOT_CREATED_TIME_LIMIT` nếu PR #13 được nhận. Contract hiện viết "The requester refunds" cho các ca này. Với phòng Squad 4 thì CP không giữ tiền, còn Squad 4 không biết đơn đã thất bại. Ai báo cho Squad 4 để hoàn tiền?
4. **`paymentSessionId`.** CP lấy mã này từ báo giá hay từ query của `returnUrl`? Ngoài việc session đã trả, Squad 4 có kiểm session thuộc đúng `orderId`, đúng quote và đúng số tiền không, và mỗi `orderId` có đúng một session không?
5. **Trạng thái hoàn tiền.** Thầy nhắc rằng ngân hàng có thể hoàn tiền "after a day or a few hours" (thread 8). Squad 4 báo CP thế nào khi một lần hoàn tiền đang chạy, đã xong hoặc bị lỗi, để CP hiện đúng cho khách?
6. **Rating.**
   - Part 1 lấy `rating` của phòng đối tác từ bản tóm tắt mà Rating Sharing giữ (contract phần 1, mục 3), và thầy yêu cầu "the ratings and reviews must be displayed to the customers of another platform as well" (thread 18). Bỏ `pms.rating.snapshot` có làm mất `rating` ở part 1 không, và bên nào điền nó?
   - Yêu cầu `pms.rating.request` tới Review Service của CP có đi qua PMS, bằng SASL user của PMS chỉ có quyền trên `pms.*` (K62), không? Nếu đi qua PMS thì ACL trên broker phía CP không phải đổi.
7. **Settlement.** Booking Relay đổi settlement sang `DUE` vào ngày nhận phòng (contract phần 2, mục 10), nghĩa là squad đã thu tiền còn nợ provider của squad chủ phòng. Với booking phòng Squad 4 thì Squad 4 đã giữ tiền. Booking Relay có ghi chế độ thanh toán vào routing record để các booking này không thành `DUE` cho Squad 9 không?
8. **Squad 10.** Tin 08 viết booking giữa Squad 9 và Squad 10 vẫn dùng `PARTNER_COLLECTED`, nhưng Team 18 chưa thấy Squad 10 xác nhận. Team 18 giữ bản sửa cho góp ý replay trên PR #13 của `pms-master` (K93) tới khi Squad 10 trả lời, vì nếu Squad 10 cũng chuyển sang `OWNER_COLLECTED` thì CP không còn giữ tiền khi kết quả tạo booking chưa rõ. Nhờ Team 17 báo khi Squad 10 trả lời.

## 4. Việc phía CP

| Task | Owner | Việc thêm |
|---|---|---|
| T126 | Dat | API báo giá nhận người lớn, trẻ em và số phòng trước bước báo giá, cho mọi phòng |
| T129 | Dat | Checkout hỏi số khách trước bước báo giá; với phòng Squad 4, chuyển khách sang link và có trang quay về |
| T131 | Dat | Nhánh `OWNER_COLLECTED`: lấy chế độ thanh toán từ báo giá, sinh `orderId` lúc báo giá, gửi `paymentSessionId`, không tự hoàn tiền |
| T141 | Dat | Mock Squad 4 trong `mock-pp` |
| T146 | Dat | Test với Squad 4 thật |
| T121 | Ngoc | Review Service trả lời `pms.rating.request` và `pms.rating.response` |

T126 làm ngay vì đổi luồng của mọi phòng. Phần riêng của phòng Squad 4 (T129, T131, T141, T146) và các trạng thái đơn `OWNER_COLLECTED` trong order-service làm sau khi phần contract thanh toán chốt. Team 18 ghi các quyết định trên vào Decisions Log (K95).

Cảm ơn Team 17,
Team 18

## 🔗 Liên kết kiến thức
- [[technical-documents/external-systems/phase-2-payment-link-flow/questions/08-team-18-questions|Tin 08 của Team 17 gửi Team 18]]
- [[technical-documents/external-systems/02-pms-contract-booking-operations|PMS contract phần 2: booking]]
- [[technical-documents/sdd/09-order-service-data-model|Order Service Data Model (T02)]]
- [[technical-documents/wireframes/01-checkout-booking-wireframes|Checkout and Booking Wireframes (T47)]]
- [[technical-documents/sdd/01-review-service-data-model|Review Service Data Model (T34)]]
- [[design-rationales/01-decisions-log|Decisions Log]]
