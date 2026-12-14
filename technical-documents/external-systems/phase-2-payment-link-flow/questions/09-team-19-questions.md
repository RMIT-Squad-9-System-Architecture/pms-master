---
tags: [technical-documents, external-systems, pms, pps]
aliases: [Tin gửi CP Squad 10 về luồng thanh toán link]
status: sent
created: 2026-12-12
updated: 2026-12-13
---
# Gửi CP Squad 10: phòng Squad 4 thanh toán bằng link, và đề xuất về rating

> [!abstract] Tóm tắt
> Phòng của Squad 4 sẽ thanh toán bằng link Stripe do PP Squad 4 tạo. Booking giữa Squad 9 và Squad 10 không đổi. Rating đổi từ push sang trả lời theo yêu cầu cho mọi squad, theo SRS. Tin này hỏi CP Squad 10 có bán phòng Squad 4 không (không bắt buộc), và hỏi Team 19 về rating và luật hoàn tiền. Mong nhận phản hồi **trước ngày 14/12/2026**.

**Điều hướng:** ⬆ [[technical-documents/external-systems/phase-2-payment-link-flow/questions/00-index|Câu hỏi của Phase 2]]

Chào CP Squad 10 (Vinhle1710 và Team 19),

Squad 4 đề xuất tham gia PMS chỉ với Provider Portal (PR #12) và đã trả lời bằng đề xuất chi tiết. **Contract chưa sửa**, và mọi điểm dưới đây vẫn là đề xuất cho tới khi Squad 10 xác nhận.

## 1. Thanh toán cho phòng Squad 4

Team 17 và Squad 4 đã thống nhất dùng link Stripe thay cho `PARTNER_COLLECTED`:

1. CP xin báo giá, gửi kèm `returnUrl` để khách quay về.
2. PP Squad 4 trả giá kèm `paymentUrl` (link Stripe).
3. Khách trả trên link rồi quay về CP.
4. CP gửi lệnh tạo booking với `payment.mode = OWNER_COLLECTED` và `paymentSessionId`.
5. PP Squad 4 tự kiểm với Stripe là đã trả rồi mới giữ phòng.
6. Từ chối hoặc hủy thì Squad 4 hoàn tiền.

**Không ảnh hưởng tới Squad 10 nếu CP không bán phòng Squad 4.** Booking giữa Squad 9 và Squad 10 vẫn dùng `PARTNER_COLLECTED`, nên câu chữ hoàn tiền mà Squad 10 đã đồng ý ở PR #12 không đổi. Tiền của phòng Squad 4 không đi qua PayPal hay Stripe của Squad 10.

## 2. Nếu CP Squad 10 bán phòng Squad 4

| Bước | Việc của CP |
|---|---|
| Xin báo giá | Gửi thêm `orderId` (mã đơn của CP, đã có trong contract), `returnUrl` và `guests.adults`, `guests.children` (`children` là 0 nếu không có trẻ em) |
| Nhận báo giá | Hiện `paymentUrl` cho khách, rồi nhận khách quay về `returnUrl` |
| Tạo booking | Gửi `paymentSessionId`, `payment.mode = OWNER_COLLECTED`, và `adults`, `children` đúng bằng số ở báo giá |
| Hết phòng sau khi đã trả | PP tự hoàn tiền và trả `refunded: true`; CP không hoàn lần hai, chỉ báo cho khách. Contract hiện dùng mã `NOT_ENOUGH_ROOMS` cho trường hợp này |
| Khách trả sau khi quote hết hạn | Link Stripe sống tối thiểu 30 phút và PP không hủy link khi quote hết hạn. Khách trả muộn thì PP từ chối `QUOTE_EXPIRED` và hoàn đủ tiền |
| Hủy booking | PP áp dụng luật hủy của Squad 4 và hoàn tiền |

Tên field là đề xuất của Squad 4, chưa vào contract. Squad 4 dùng một số tên mã lỗi khác contract hiện tại (`INSUFFICIENT_INVENTORY`, `VALIDATION_FAILED`, `TEMPORARILY_UNAVAILABLE`). Team 17 sẽ thống nhất tên với Squad 4; CP chỉ cần biết các tình huống ở bảng trên, không phụ thuộc tên mã.

## 3. Rating: chuyển sang trả lời theo yêu cầu cho mọi squad (chạm tới Rating Sharing, Team 19)

Contract phần 3, mục 11 hiện cho Rating Sharing đẩy `pms.rating.snapshot` mỗi khi giá trị đổi, và Provider Portal giữ bản mới nhất. SRS nói khác: PP gửi Kafka request on-demand tới CP và nhận response trên một kênh Kafka khác, không yêu cầu push khi rating đổi (PP-RATING-U01, PP-RATING-U02; CP SRS mục 2.6). Squad 4 đề xuất đúng theo hướng đó.

Team 17 **nhận hướng này cho mọi squad** (Squad 9, Squad 10 và Squad 4), bỏ `pms.rating.snapshot`. Chi tiết theo đề xuất của Squad 4:

- Provider Portal hỏi PMS khi lễ tân mở trang rating (`pms.rating.request` và `pms.rating.response`), hiển thị đúng những gì nhận được và không lưu gì.
- Rating Sharing đã giữ bản mới nhất nên chỉ cần trả lời từ đó. Các field của `PartnerRatingSummaries` giữ nguyên.
- Chưa có bản tóm tắt thì không có item (không hiện số 0). Không trả lời được thì PMS trả lỗi trong `status`, không bao giờ trả 0.
- Provider Portal đợi 5 giây, gửi lại tối đa 2 lần cùng `correlationId`.

Contract chưa sửa. Team 17 chỉ sửa mục 11 sau khi Team 19 và Team 18 xác nhận.

## 4. Đã quyết phía Team 17

Nếu CP Squad 10 phản đối điểm nào, nói trước ngày 14/12.

1. **Thông tin khách:** giữ nguyên bốn trường (tên, email, điện thoại, mã nước) gửi qua SASL/SCRAM trên TLS, không mã hóa thêm từng trường. Booking Relay giữ bản tạm để gửi lại và xóa khi có kết quả cuối (contract phần 2, mục 10).
2. **Mã đơn lúc xin báo giá:** dùng lại `orderId` của contract, không thêm mã `bookingRequestKey` như Squad 4 đề xuất.
3. **`guests` ở báo giá:** thêm `guests.adults` và `guests.children` vào yêu cầu báo giá. Bắt buộc với phòng `OWNER_COLLECTED`, tùy chọn với các phòng khác, nên phòng Squad 10 không đổi.
4. **`BOOKING_NOT_CREATED`:** Team 17 không thêm mã lỗi mới. Trường hợp PP đã từ chối tạo rồi khách hủy, Team 17 cho rằng cơ chế đã có ở PR #11 (`keyClosed` và `CREATE_RESOLVED` với `FAILED` cùng `failureCode`) đủ để Relay dừng gửi lại lệnh hủy và giữ lý do thất bại.
5. **Định dạng `quoteId`, `bookingId`:** giữ UUID như contract. Team 17 đề nghị Squad 4 dùng UUID; nếu Squad 4 không đổi được thì Team 17 sẽ báo lại trước khi nới.
6. **Ai viết phần contract thanh toán:** Squad 4 soạn phần `OWNER_COLLECTED` cho contract phần 2 (mục 3 và mục 8), Team 17 review. Chỉ làm sau khi Squad 9 và Squad 10 đồng ý hướng này.

## 5. Câu cần CP Squad 10 trả lời

1. CP Squad 10 có định bán phòng Squad 4 không? Nếu có thì làm nhánh link; nếu không thì phòng Squad 4 chỉ bán được qua CP Squad 9. Không có lựa chọn nào bị ép.
2. Nếu có, domain `returnUrl` của CP Squad 10 là gì (cả môi trường demo)? Squad 4 chỉ nhận host đã đăng ký.
3. Nếu có, CP tạo được `orderId` trước bước xin báo giá không? Nếu `orderId` chỉ có sau checkout thì nói cụ thể lúc nào CP có mã đơn.
4. Nếu có, CP có số khách (`adults`, `children`) ngay ở bước xin báo giá không? Nếu chưa thì CP lấy ở bước nào của checkout?
5. **Team 19, rating:** Rating Sharing có trả lời theo yêu cầu từ bản đang giữ như mục 3 không? Việc đổi từ push sang trả lời theo yêu cầu có vướng gì ở phía Team 19 (phần đã làm, hoặc phần chưa làm)?
6. **Team 19, hoàn tiền với `OWNER_COLLECTED`:** luật "bên yêu cầu hoàn tiền một lần cho mỗi đơn" mà Team 19 đã đồng ý ở PR #11 sẽ không áp cho phòng Squad 4 vì PP hoàn tiền. Team 19 đồng ý chưa?
7. Nhờ xem lại bản sửa ở commit `d1b35fe` của PR #12, vì PR vẫn đang chờ review lại.

Cảm ơn các bạn,
Team 17

## 🔗 Liên kết kiến thức
- [[technical-documents/external-systems/phase-2-payment-link-flow/questions/06-squad-4-questions|Tin gửi Squad 4 về luồng link]]
- [[technical-documents/external-systems/phase-2-payment-link-flow/answers/07-squad-4-answers|Squad 4 trả lời tin 05 và 06]]
- [[technical-documents/external-systems/phase-2-payment-link-flow/questions/08-team-18-questions|Tin gửi Team 18]]
- [[technical-documents/external-systems/phase-2-payment-link-flow/questions/10-team-20-questions|Tin gửi PP Squad 10]]
