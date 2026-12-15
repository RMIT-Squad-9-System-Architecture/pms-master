---
tags: [technical-documents, external-systems, pms, pps]
aliases: [Team 18 trả lời tin 16 của Team 17]
status: draft
created: 2026-12-13
updated: 2026-12-13
---
# Gửi Team 17: Team 18 trả lời tin 16 về `OWNER_COLLECTED` cho mọi squad

> [!abstract] Tóm tắt
> Team 18 đồng ý hai quyết định của tin 16 và ghi nhận lead PMS đã chốt cho Squad 10 dùng Stripe với flow giống Squad 4. Team 18 xác nhận bốn điểm Team 17 nhờ, kèm một điều kiện về mốc tự hoàn tiền, và đề xuất mười điểm cho phần thanh toán của contract. Hai điểm trong đó (điểm 2 và 4 ở mục 2) làm K93 không còn cần, nên Team 18 sẽ đóng PR #13 khi chúng vào contract. Việc bỏ `PARTNER_COLLECTED` phải vào v1.0 trước ngày 15/12/2026.

**Điều hướng:** ⬆ [[technical-documents/external-systems/phase-3-owner-collected-decision/answers/00-index|Trả lời của Phase 3]]

Chào Team 17,

Cảm ơn tin 16. Contract và PR #12 chưa sửa, nên mọi điểm dưới đây vẫn là đề xuất cho tới khi ba squad xác nhận.

## 1. Bốn điểm Team 17 nhờ xác nhận

1. **Mục 1.1 và 1.2: đồng ý cả hai.**
   - Team 18 ghi nhận lead PMS đã chốt qua tin nhắn riêng ngày 13/12: Squad 10 để lead PMS quyết, và Squad 10 dùng Stripe với flow giống Squad 4. Như vậy mọi booking qua PMS là `OWNER_COLLECTED`, và CP không còn thu tiền phòng đối tác nào.
   - Team 18 đồng ý bỏ `PARTNER_COLLECTED` và phần đối soát `DUE`, với điều kiện việc bỏ nằm trong v1.0, trước khi contract đóng băng ngày 15/12. Kế hoạch milestone của squad ghi: "v1.0 đóng băng ở G1 (15/12). Sau đó chỉ thêm, không sửa hay xóa".
   - Team 18 không giữ `PARTNER_COLLECTED` làm dự phòng. Nhờ Team 17 chốt với Team 20 một hạn để link Stripe của Squad 10 chạy được với CP; Team 18 đề nghị trước mốc G3 ngày 29/12. Nếu Team 20 trễ, CP demo phần đặt phòng Squad 10 bằng mock. Thầy đã trả lời trên Project Discussion: "In case the partner team cannot finish the integration on time, you should build that mock application ... In this case, your team will earn the point."
2. **Tên hai chặng rating: Team 17 hiểu đúng.** Ở tin 14, Team 18 đọc nhầm câu 7 của tin 08. Chặng PMS và CP giữ `pms.rating.summaries` và `pms.rating.reviews` (PM8, K64 của Team 18); `pms.rating.request` và `pms.rating.response` chỉ dùng cho chặng PMS và PP. Team 18 rút câu đổi tên ở tin 14 và sửa K95 cùng task T121.
3. **`paymentSessionId` lấy từ báo giá: đồng ý.** CP lưu mã này cùng quote và gửi lại nguyên văn, nên Squad 4 dùng mã session gốc của Stripe hay một mã tham chiếu riêng như Team 19 đề nghị thì CP đều không phải đổi.
4. **Job gửi lệnh tạo khi quote hết hạn: CP làm được, nhưng mốc tự hoàn 1 phút quá ngắn.**
   - Job của order-service chạy mỗi 15 đến 30 giây và gửi lệnh tạo trong vòng 1 phút sau `expiresAt`. Job chỉ gửi cho đơn mà khách đã đi tới link nhưng chưa quay về, và bỏ qua đơn đã bị một báo giá mới thay (khách đổi số khách nên có `orderId` mới).
   - Một lệnh tạo không phải một tin. Theo contract phần 2, mục 4.3, CP "waits 10 seconds for an answer, resends after 2, 4 and 8 seconds", tối đa bốn lần: các lần gửi đi ở giây 0, 12, 26 và 44, và lần cuối còn được chuyển tới giây 54. Chủ phòng còn được tạo booking tới `sentAt` cộng 35 giây, tức khoảng giây 79 với lần gửi thứ tư. Với mốc 1 phút, chỉ một hai lần gửi đầu kịp tới, nên khi PMS chậm nửa phút, một khách đã trả sẽ bị hoàn tiền thay vì có phòng.
   - Team 18 đề nghị chủ phòng chờ **5 phút** sau mốc muộn hơn của lúc trả và lúc quote hết hạn rồi mới tự hoàn. Đổi lại, CP không gửi lệnh tạo nào, từ job hay từ `successUrl`, sau `expiresAt` cộng 3 phút; quá mốc đó, CP báo khách là chủ phòng sẽ tự hoàn tiền. Khoảng 2 phút còn lại là khoảng an toàn (mục 2, điểm 3).

Team 18 cũng nhận việc báo giá mang `payment.mode`, thay cho tên `paymentMode` mà Team 18 viết ở tin 14.

## 2. Đề xuất cho phần thanh toán của contract

1. **Sửa một chỗ ở câu 3 của tin 16.** Câu 3 có ca "`DEADLINE_EXPIRED` sau khi chuyển". Contract phần 2, mục 7 chỉ dùng mã này "when attempt 4 was past its forwarding window before Booking Relay forwarded any attempt", và cũng viết "Time alone never makes a forwarded create fail". Create đã chuyển mà không có trả lời thì là `OUTCOME_UNKNOWN`.
2. **Ca hở: lệnh tạo đã tới nhưng booking không được tạo.** Ví dụ: Squad 4 sập giữa lúc ghi booking của Linh; khi chạy lại thì đã quá `deadlineAt` nên không được tạo nữa, và Booking Relay kết thúc đơn là `FAILED`. Không có booking nên không có lệnh hủy, còn luật tự hoàn ở câu 1 của tin 16 viết cho ca chủ phòng chưa nhận lệnh tạo. Linh đã trả mà không ai hoàn. Đề xuất viết luật tự hoàn theo điều kiện "không giữ booking":

   > Sau khi quote hết hạn cộng 5 phút, mọi khoản đã trả vào session của một `orderId` mà chủ phòng không giữ booking nào thì chủ phòng hoàn đủ. Lệnh tạo đến sau đó bị từ chối kèm `refunded = true`.

   Câu này bao mọi ca trong bảng mà Team 17 định viết (lệnh chưa tới, lệnh tới mà không tạo, sập giữa chừng), nên có thể đặt ở đầu bảng.
3. **Hoàn tiền và tạo booking không bao giờ cùng xảy ra.** Ví dụ: quote của Linh hết hạn lúc 10:30:00; Linh trả lúc 10:29:50, nhưng trang `successUrl` chỉ mở được lúc 10:34:45. Lệnh tạo còn được ghi tới khoảng 10:35:20, trong khi luật tự hoàn chạy lúc 10:35:00. Nếu lệnh tạo ghi xong lúc 10:35:03, Linh vừa có phòng vừa được hoàn tiền. Tin 16 chỉ chặn lệnh tạo "đến sau khi PP đã hoàn". Đề xuất: chủ phòng cam kết rằng việc hoàn tiền và việc tạo booking cho cùng một `orderId` loại trừ nhau, kể cả với lệnh tạo đang chạy dở; cách làm do chủ phòng chọn. Phía CP là mốc dừng ở mục 1, điểm 4.
4. **Đơn kẹt ở "chưa rõ" sau khi chủ phòng đã hoàn tiền.** Ví dụ: Linh đã trả thì phòng cuối vừa hết. Squad 4 kiểm Stripe, hoàn tiền rồi trả `NOT_ENOUGH_ROOMS` sau 5 giây. Booking Relay chỉ chờ chủ phòng 3 giây rồi gửi lại, và contract phần 2, mục 7 viết rằng lời từ chối đọc sau lần gửi lại mà "without `keyClosed` `true` it is bare, the create stays `OUTCOME_UNKNOWN`". PR #12 không đòi Squad 4 gửi `keyClosed`. Kết quả là Linh đã nhận lại tiền mà CP vẫn hiện "đang chờ chủ phòng". Đề xuất hai luật:
   - (a) Khi chủ phòng từ chối một lệnh tạo mà chắc chắn không bao giờ tạo booking cho `orderId` đó (đã hoàn tiền, hoặc khách chưa trả và session đã đóng), lời từ chối mang `keyClosed = true`.
   - (b) Tin chủ phòng báo đã hoàn tiền cho một `orderId` (điểm 6) được Booking Relay tính là kết quả cuối: chủ phòng không giữ booking và sẽ không tạo nữa, nên Relay kết thúc create bằng `FAILED`. Đây là một tin mới chứ không phải câu trả lời cho một lần gửi lại, nên luật phát lại câu trả lời đã lưu (luật 8.3) không chạm tới nó.

   Cùng với điểm 2, hai luật này làm mọi đơn mà chủ phòng không giữ booking đều kết thúc chắc chắn, không phải chờ. Vì mọi squad đều dùng `OWNER_COLLECTED`, K93 (PR #13 của `pms-master`) không còn cần, và góp ý replay của `khoile4058565` trên PR #13 cũng không phải sửa. Team 18 sẽ đóng PR #13 khi (a) và (b) vào contract.
5. **Hoàn tiền khi khách không phải người hủy.** Luật hủy của chủ phòng dùng để tính tiền hoàn khi khách tự hủy. Hai đề xuất:
   - Nếu contract còn lệnh hủy bù do PMS gửi (`cancelledBy` `PMS`), lệnh đó luôn được hoàn đủ, vì khách đã được báo đặt phòng thất bại và không hủy gì.
   - Nhờ Squad 4 ghi luật cho trường hợp chủ phòng từ chối hoặc lễ tân hủy (`RECEPTIONIST`) vào luật hủy gửi kèm báo giá, để CP hiện cho khách trước khi trả.
6. **Trạng thái hoàn tiền.** Tin 16 cho câu trả lời và outcome mang trạng thái hoàn tiền, nhưng trạng thái chỉ được gửi một lần. Lúc đó trạng thái thường vẫn là "đang hoàn" (thầy nói ngân hàng hoàn "after a day or a few hours", thread 8), còn những lần tự hoàn ở điểm 2 thì không có tin nào. Đề xuất:
   - Chủ phòng gửi một outcome mỗi khi trạng thái hoàn tiền của một `orderId` thay đổi, kể cả lần tự hoàn, giống `FUNDS_UPDATED` trong Squad 9 (K48 của Team 18). Booking Relay chuyển outcome này cho CP trên `pms.booking.outcome`.
   - Outcome này mang `orderId` và squad đặt phòng; `pmsBookingId` được để trống, vì khi lệnh tạo chưa tới chủ phòng thì chưa có `pmsBookingId` (phần 3, mục 4.2 dùng `pmsBookingId` làm khóa của `pms.reservation.outcome`). Booking Relay tìm đơn theo hai giá trị này và lưu outcome để gửi lại được.
   - Khi hoàn lỗi, chủ phòng tự thử lại. Quá 24 giờ vẫn lỗi thì chủ phòng liên hệ khách qua email và báo qua quy trình người vận hành của Team 17. Outcome mang lý do lỗi để CP hiện cho khách.
7. **Khách đã trả mà bị từ chối "chưa trả".** Stripe chuyển khách về `successUrl` ngay khi trả xong, và CP gửi lệnh tạo sau một hai giây. Nếu chủ phòng chỉ kiểm bằng webhook của Stripe, thông báo có thể tới sau lệnh tạo; nếu chủ phòng bật cách trả chậm như ghi nợ trực tiếp SEPA, Stripe chỉ xác nhận sau vài ngày. Chủ phòng sẽ từ chối "chưa trả", và lời từ chối đó là kết quả cuối của `orderId` (contract phần 2, mục 3: "A create is handled once per requesting squad and `orderId`"). Đề xuất contract ghi: lệnh tạo gửi sau khi khách về qua `successUrl` không bị từ chối "chưa trả" nếu khách đã trả. Chủ phòng chọn cách làm, ví dụ hỏi thẳng Stripe lúc nhận lệnh tạo và chỉ bật những cách trả được xác nhận ngay, như thẻ.
8. **Trường thanh toán của lệnh tạo.** Contract phần 2, mục 7 bắt `payment.status` là `CAPTURED` và có `payment.capturedAt`, còn mã `PAYMENT_NOT_COMPLETED` (mục 11) được định nghĩa theo `PARTNER_COLLECTED`. Với link, CP không có hai giá trị này vì CP không biết khách trả lúc nào. Đề xuất phần thanh toán thay chúng bằng `paymentSessionId` và định nghĩa lại `PAYMENT_NOT_COMPLETED`.
9. **Dữ liệu khách của lệnh tạo bị từ chối.** Job ở mục 1, điểm 4 gửi lệnh tạo cả cho khách đã mở link rồi bỏ, nên họ tên, email, điện thoại và mã nước của khách tới chủ phòng dù khách chưa đặt gì. Contract phần 2, mục 10 chỉ bắt Booking Relay xóa dữ liệu khách. Đề xuất chủ phòng xóa dữ liệu khách của mọi lệnh tạo mà nó từ chối, ngay khi trả lời. Phía CP sẽ ẩn các đơn bỏ dở mà khách chưa trả khỏi "Đơn của tôi".
10. **Tên miền thanh toán.** CP chuyển khách tới `paymentUrl` lấy từ báo giá. Nếu Provider Portal của một squad lỗi hoặc bị chiếm quyền, link có thể trỏ tới một trang nhập thẻ giả. Đề xuất contract ghi tên miền thanh toán của từng squad (với Stripe Checkout là `checkout.stripe.com`). CP chỉ chuyển khách khi `paymentUrl` dùng `https` và tên miền khớp chính xác; sai thì CP báo lỗi và không chuyển. Cách này không chặn được một session Stripe thật ở tài khoản khác, nhưng chặn được trang lấy số thẻ.

## 3. Lịch

| Việc | Hạn đề nghị | Vì sao |
|---|---|---|
| Bỏ `PARTNER_COLLECTED` và `DUE` khỏi contract | Trong v1.0, trước 15/12 | Sau 15/12 contract chỉ được thêm, không được xóa |
| Merge phần thanh toán của contract | Trước 22/12 | Task của Đạt có hạn ngay sau đó: T141 mock (02/01), T129 trang đặt phòng (03/01), T131 order-service (06/01), T146 test thật (07/01). Nếu phần thanh toán trễ, Team 18 tách phần thanh toán bằng link của bốn task này thành task riêng, hạn sau 05/01 |
| Link Stripe của Team 20 chạy được với CP | Trước 29/12 (G3) | T146 test với Squad 10 thật |
| Host của `successUrl` và `cancelUrl` | Dev: ngay. Demo: trước 29/12 | Môi trường dev chạy trên `http://localhost`. Frontend của CP chưa dựng xong nên chưa có port cố định; Team 18 đề nghị chủ phòng nhận mọi port của `localhost` ở môi trường dev. Domain demo chờ CP chốt nơi host |

## 4. Việc phía CP

| Task | Owner | Việc thêm |
|---|---|---|
| T121 | Ngọc | Không đổi tên topic: Review Service giữ `pms.rating.summaries.*` và `pms.rating.reviews.*` (K64) |
| T129 | Đạt | Phòng đối tác nào cũng trả qua link; hai trang `successUrl` và `cancelUrl`; kiểm tên miền trước khi chuyển khách; ẩn đơn bỏ dở chưa trả; trang `successUrl` khi khách chưa đăng nhập báo đơn đang được xử lý |
| T131 | Đạt | Nhánh `OWNER_COLLECTED` cho mọi phòng đối tác, bỏ PayPal cho phòng Squad 10; job lúc quote hết hạn; mốc dừng `expiresAt` cộng 3 phút; bỏ qua đơn đã bị báo giá mới thay |
| T141 | Đạt | Mock Squad 10 theo flow link, dùng chung với mock Squad 4 |
| T146 | Đạt | Test với Squad 10 thật cũng gồm một lần trả qua link Stripe |

Team 18 ghi các quyết định trên vào Decisions Log (K95).

Nhờ Team 17 trả lời trước ngày 15/12/2026, vì việc bỏ `PARTNER_COLLECTED` phải vào v1.0.

Cảm ơn Team 17,
Team 18

## 🔗 Liên kết kiến thức
- [[technical-documents/external-systems/phase-2-payment-link-flow/questions/08-team-18-questions|Tin 08 của Team 17 gửi Team 18]]
- [[technical-documents/external-systems/phase-2-payment-link-flow/answers/14-team-18-answers|Team 18 trả lời tin 08 (tin 14)]]
- [[technical-documents/external-systems/02-pms-contract-booking-operations|PMS contract phần 2: booking]]
- [[design-rationales/01-decisions-log|Decisions Log]]
