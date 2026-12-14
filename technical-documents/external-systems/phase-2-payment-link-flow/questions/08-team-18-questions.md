---
tags: [technical-documents, external-systems, pms, pps]
aliases: [Tin gửi Team 18 về luồng thanh toán link]
status: sent
created: 2026-12-12
updated: 2026-12-13
---
# Gửi Team 18: phòng Squad 4 thanh toán bằng link

> [!abstract] Tóm tắt
> Squad 4 đã đồng ý luồng thanh toán bằng link Stripe cho phòng của họ và đề xuất tên field. Tin này nêu việc CP Squad 9 phải làm, các điểm Team 17 đã quyết (gồm rating chuyển sang trả lời theo yêu cầu) và có bảy câu cần Team 18 trả lời, gồm domain `returnUrl`. Mong nhận phản hồi **trước ngày 14/12/2026**.

**Điều hướng:** ⬆ [[technical-documents/external-systems/phase-2-payment-link-flow/questions/00-index|Câu hỏi của Phase 2]]

Chào Team 18,

Team 18 đã approve PR #12 theo `PARTNER_COLLECTED`. Với phòng của **Squad 4**, Team 17 và Squad 4 thống nhất dùng link thanh toán Stripe của PP Squad 4, và Squad 4 đã trả lời bằng đề xuất chi tiết. **Contract và PR #12 chưa sửa**; mọi điểm dưới đây vẫn là đề xuất cho tới khi Team 18 và Squad 10 xác nhận.

## 1. Luồng

1. CP xin báo giá, gửi kèm `returnUrl` để khách quay về.
2. PP Squad 4 trả giá kèm `paymentUrl` (link Stripe).
3. Khách trả trên link rồi quay về CP.
4. CP gửi lệnh tạo booking với `payment.mode = OWNER_COLLECTED` và `paymentSessionId`.
5. PP Squad 4 tự kiểm với Stripe là đã trả rồi mới giữ phòng.
6. Từ chối hoặc hủy thì Squad 4 hoàn tiền.

**Không đổi:** booking giữa Squad 9 và Squad 10 vẫn dùng `PARTNER_COLLECTED`. Phòng Squad 4 không dùng PayPal và escrow của CP.

## 2. CP Squad 9 phải làm gì (theo đề xuất của Squad 4)

| Bước | Việc của CP |
|---|---|
| Xin báo giá | Gửi thêm `orderId` (mã đơn của CP, đã có trong contract), `returnUrl` và `guests.adults`, `guests.children` (`children` là 0 nếu không có trẻ em) |
| Nhận báo giá | Hiện `paymentUrl` cho khách, rồi nhận khách quay về `returnUrl` |
| Tạo booking | Gửi `paymentSessionId`, `payment.mode = OWNER_COLLECTED`, và `adults`, `children` **đúng bằng** số ở báo giá. Lệch thì PP từ chối và CP phải xin báo giá mới (Squad 4 đặt mã `VALIDATION_FAILED`) |
| Hết phòng sau khi khách đã trả | PP tự hoàn tiền và trả `refunded: true`. CP **không hoàn lần hai**, chỉ báo cho khách. Contract hiện dùng mã `NOT_ENOUGH_ROOMS` cho trường hợp này |
| Khách trả sau khi quote hết hạn | Link Stripe sống tối thiểu 30 phút và PP không hủy link khi quote hết hạn. Khách trả muộn thì PP từ chối `QUOTE_EXPIRED` và hoàn đủ tiền; Team 17 chấp nhận cách này |
| PP không tạo được link | PP trả lỗi có thể thử lại (Squad 4 đề xuất `TEMPORARILY_UNAVAILABLE`; contract hiện có `BOOKING_UNAVAILABLE`); CP gửi lại cùng yêu cầu |
| Hủy booking | PP áp dụng luật hủy của Squad 4 và hoàn tiền. CP không áp luật hủy của mình cho phòng Squad 4 |

Tên field vẫn là đề xuất cho tới khi ba squad xác nhận. Squad 4 dùng một số tên mã lỗi khác contract hiện tại (`INSUFFICIENT_INVENTORY`, `VALIDATION_FAILED`, `TEMPORARILY_UNAVAILABLE`). Team 17 sẽ thống nhất tên với Squad 4; CP chỉ cần biết các tình huống ở bảng trên, không phụ thuộc tên mã.

## 3. Đã quyết phía Team 17

Nếu Team 18 phản đối điểm nào, nói trước ngày 14/12.

1. **Thông tin khách:** giữ nguyên bốn trường (tên, email, điện thoại, mã nước) gửi qua SASL/SCRAM trên TLS, không mã hóa thêm từng trường. Booking Relay giữ một bản tạm để gửi lại và xóa khi có kết quả cuối (contract phần 2, mục 10).
2. **Mã đơn lúc xin báo giá:** dùng lại `orderId` của contract, không thêm mã `bookingRequestKey` như Squad 4 đề xuất. Một mã đơn duy nhất đi suốt từ báo giá đến tạo booking.
3. **`guests` ở báo giá:** thêm `guests.adults` và `guests.children` vào yêu cầu báo giá. Bắt buộc với phòng `OWNER_COLLECTED`, tùy chọn với các phòng khác.
4. **`BOOKING_NOT_CREATED`:** Team 17 không thêm mã lỗi mới. Trường hợp PP đã từ chối tạo rồi khách hủy, Team 17 cho rằng cơ chế đã có (`keyClosed` và `CREATE_RESOLVED` với `FAILED` cùng `failureCode`) đủ để Relay dừng gửi lại lệnh hủy và giữ lý do thất bại. Team 17 sẽ đối chiếu với Squad 4.
5. **Định dạng `quoteId`, `bookingId`:** giữ UUID như contract. Team 17 đề nghị Squad 4 dùng UUID; nếu Squad 4 không đổi được thì Team 17 sẽ báo lại trước khi nới.
6. **Ai viết phần contract thanh toán:** Squad 4 soạn phần `OWNER_COLLECTED` cho contract phần 2 (mục 3 và mục 8), Team 17 review. Chỉ làm sau khi Team 18 và Squad 10 đồng ý hướng này.
7. **Rating: trả lời theo yêu cầu cho mọi squad.** SRS yêu cầu PP gửi Kafka request on-demand và nhận response trên kênh khác, không push khi rating đổi (PP-RATING-U01, U02; CP SRS mục 2.6). Contract phần 3, mục 11 hiện cho Rating Sharing đẩy `pms.rating.snapshot` khi giá trị đổi. Squad 4 đề xuất `pms.rating.request` và `pms.rating.response`, giữ nguyên các field của `PartnerRatingSummaries`; Team 17 nhận đề xuất này cho cả ba squad và bỏ `pms.rating.snapshot`. PP chỉ hiển thị những gì nhận được, không lưu; chưa có bản tóm tắt thì không có item, không trả lời được thì trả lỗi trong `status`, không bao giờ trả 0; PP chờ 5 giây và gửi lại tối đa 2 lần cùng `correlationId`. Team 17 sẽ sửa mục 11 sau khi Team 18 và Team 19 xác nhận.

## 4. Câu cần Team 18 trả lời

1. Team 18 có đồng ý làm nhánh link ở checkout cho phòng Squad 4 không? Nếu không, vướng cụ thể ở đâu?
2. Domain `returnUrl` của CP Squad 9 là gì (cả môi trường demo)? Squad 4 chỉ nhận host đã đăng ký.
3. CP có tạo được `orderId` trước bước xin báo giá không? Nếu `orderId` chỉ có sau checkout thì nói cụ thể lúc nào CP có mã đơn.
4. CP có số khách (`adults`, `children`) ngay ở bước xin báo giá không? Nếu chưa thì CP lấy ở bước nào của checkout?
5. **Hoàn tiền và hủy với `OWNER_COLLECTED`:** contract hiện nói bên yêu cầu hoàn tiền một lần cho mỗi đơn. Với phòng Squad 4, PP hoàn tiền và CP không hoàn. Team 18 đồng ý chưa?
6. Team 18 có thể review lại phần contract thanh toán sau khi Squad 4 soạn và Team 17 review không?
7. **Rating:** Review Service của Team 18 có trả lời `pms.rating.request` theo yêu cầu, từ bản tóm tắt hiện có, thay cho việc đẩy `pms.rating.snapshot` không? Việc đổi này có vướng gì ở phía Team 18 (phần đã làm, hoặc phần chưa làm)?

Cảm ơn Team 18,
Team 17

## 🔗 Liên kết kiến thức
- [[technical-documents/external-systems/phase-2-payment-link-flow/questions/06-squad-4-questions|Tin gửi Squad 4 về luồng link]]
- [[technical-documents/external-systems/phase-2-payment-link-flow/answers/07-squad-4-answers|Squad 4 trả lời tin 05 và 06]]
- [[technical-documents/external-systems/phase-2-payment-link-flow/questions/09-team-19-questions|Tin gửi CP Squad 10]]
- [[technical-documents/external-systems/phase-2-payment-link-flow/questions/10-team-20-questions|Tin gửi PP Squad 10]]
