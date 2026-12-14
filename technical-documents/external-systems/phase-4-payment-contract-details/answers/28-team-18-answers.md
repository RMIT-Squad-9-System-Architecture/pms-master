---
tags: [technical-documents, external-systems, pms, pps]
aliases: [Team 18 trả lời tin 24 của Team 17]
status: draft
created: 2026-12-13
updated: 2026-12-14
---
# Gửi Team 17: Team 18 trả lời tin 24 về phần thanh toán

> [!abstract] Tóm tắt
> Team 18 nhận tin 24, kể cả năm chỗ đổi chữ ở điểm 4, 5, 6, 7 và 10, và trả lời bốn việc Team 17 nhờ ở mục 6. Team 18 đồng ý đóng PR #13 khi phần thanh toán merge, dù Team 20 và Squad 4 có gửi `keyClosed` hay không, vì CP không còn giữ tiền phòng của squad khác. Team 18 nhận cách xét hủy theo `requestedAt` và việc dùng `FUNDS_UPDATED` cho hoàn tiền, kèm đề xuất cho tin báo từ chối hủy, lệnh hủy khi lệnh tạo chưa có kết quả, số tiền hoàn trong tin kết quả và thứ tự các tin hoàn tiền.

**Điều hướng:** ⬆ [[technical-documents/external-systems/phase-4-payment-contract-details/answers/00-index|Trả lời của Phase 4]]

Chào Team 17,

Cảm ơn tin 24. Team 18 nhận tin 24, kể cả năm chỗ đổi chữ ở điểm 4, 5, 6, 7 và 10. Cảm ơn Team 17 đã nhận ba điểm của K95: dẫn phần 2 mục 7 cho đơn mà chủ phòng im lặng, chỉ để tin có `reason = UNUSED_PAYMENT_RECOVERED` kết thúc lệnh tạo, và trường `replacesOrderId`. Dưới đây là trả lời bốn việc ở mục 6, ý kiến của Team 18 về PR #13 và `keyClosed`, các đề xuất cho luật hủy và tin hoàn tiền, vài chỗ chữ, và lịch.

## 1. Bốn việc ở mục 6

1. **Hạn 27/12.** Team 18 nhận 27/12 cho link Stripe của Squad 10 chạy với CP, và ghi là hạn đề nghị cho tới khi Team 20 nhận. Nhờ Team 17 chuyển lại câu trả lời của Team 20 cho câu 2 ở tin 26.
2. **K95.** Team 18 đã cập nhật K95 trong Decisions Log theo tin 24 và thư này (CP PR #287).
3. **Ba câu về CP Squad 9.**
   - CP xử lý được `FUNDS_UPDATED` cho hoàn tiền, gồm giá trị `OWNER_REFUND` và `bookingId` null, với ba điều kiện ở mục 4.
   - CP ghi được `requestedAt` lúc nhận yêu cầu hủy của khách. Cách ghi ở mục 3.
   - Địa chỉ quay về: Team 18 đề xuất một bảng chung trong contract thay cho danh sách gửi riêng Squad 4 (mục 5, điểm 3).
4. **Đóng băng 15/12.** Team 18 không dùng luật đóng băng để chặn phần thanh toán. Phần thanh toán sửa và xóa thẳng chữ đang có của contract, không cần ra bản v1.1. Team 18 review PR #14 trước 15/12.

## 2. PR #13 và `keyClosed`

Team 18 đồng ý đóng PR #13 (K93) khi phần thanh toán của contract merge, **dù Team 20 và Squad 4 có gửi `keyClosed` hay không**.

K93 sinh ra vì CP thu tiền phòng của squad khác: thiếu lối ra thì tiền của khách bị CP giữ mãi. Với `OWNER_COLLECTED`, CP không giữ tiền phòng của squad khác nữa. Đơn đã trả luôn kết thúc: chủ phòng tạo booking, hoặc chủ phòng tự hoàn và tin có `reason = UNUSED_PAYMENT_RECOVERED` kết thúc lệnh tạo (luật b). Khi chủ phòng không gửi `keyClosed`, chỉ còn một ca không kết thúc: khách chưa trả, và lời từ chối của chủ phòng tới sau lần gửi lại. Tin 26 cũng ghi ca này: "còn đơn chưa trả thì treo ở `OUTCOME_UNKNOWN` vì Relay chỉ đối soát tiếp". Ca này không có tiền nào đã chuyển, và khách đã bỏ đi. Team 18 nhận đây là giới hạn đã biết.

Ví dụ: Linh mở link của một phòng Squad 10 rồi bỏ đi, không trả. Job của CP gửi lệnh tạo sau khi báo giá hết hạn. Squad 10 hỏi Stripe mất 5 giây rồi từ chối "chưa trả" mà không có `keyClosed`. Relay đã gửi lại sau 4 giây, nên đây là lời từ chối trần, và đơn ở `OUTCOME_UNKNOWN`. Không ai mất tiền, và CP Squad 9 không hiện đơn chưa trả cho khách.

`keyClosed` giữ trong contract và là tùy chọn với chủ phòng. Chủ phòng nào gửi cờ thì ca trên kết thúc ngay. Việc Team 17 nhờ Team 20 và Squad 4 gửi cờ ở tin 26 và tin 27 là việc giữa Team 17 và hai bên; Team 18 không phụ thuộc vào kết quả.

Theo đó, Team 18 không cần lệnh hủy `cancelledBy` `PMS` ở điểm 5 của tin 24, và các góp ý còn mở trên PR #13, kể cả góp ý về phát lại của `khoile4058565`, đóng cùng PR. Cảm ơn các team đã review PR #13.

## 3. Luật hủy theo `requestedAt`

Team 18 nhận cách của Squad 4 mà Team 17 đã chọn: với phòng của squad khác, CP luôn gửi yêu cầu hủy kèm `requestedAt`, chủ phòng quyết theo luật hủy trong báo giá của mình, và từ chối thì trả `CANCELLATION_NOT_ALLOWED`, là kết quả cuối. CP Squad 9 không tự xét luật hủy với phòng của squad khác nữa.

**Cách CP ghi `requestedAt`.** Backend CP ghi `requestedAt` lúc nhận yêu cầu hủy của khách. Đơn ở trạng thái đang chờ hủy, và CP tự gửi lại với **cùng `requestedAt`** cho tới khi có kết quả cuối, kể cả khi phải gửi một yêu cầu hủy mới sau bốn lần gửi không thành. Khách không phải bấm lại, nên cũng không dùng được giờ cũ cho một lần hủy khác.

Ví dụ: luật hủy cho hủy trước 14:00. Linh bấm hủy lúc 13:59:00, nhưng PMS ngừng tới 14:02, nên bốn lần gửi đều không tới Squad 10. Lúc 14:03 CP gửi lại với `requestedAt` 13:59:00, và Squad 10 cho hủy. Nếu CP ghi giờ mới 14:03, Linh mất quyền hủy chỉ vì PMS ngừng.

Team 18 đề xuất thêm hai điểm.

1. **Tin báo từ chối hủy.** Contract ghi kết quả cuối của một lệnh hủy đang đối soát đến bằng `BOOKING_CANCELLED`, nhưng chưa có tin nào cho một lệnh hủy bị từ chối. Đề xuất một loại outcome mới trên `pms.booking.outcome`, tên đề xuất `CANCELLATION_REFUSED`, kèm mã từ chối. Relay gửi **đúng một** tin này cho mọi lời từ chối cuối của lệnh hủy (`CANCELLATION_NOT_ALLOWED`, `BOOKING_ENDED`, `INVALID_REQUEST`), kể cả khi đã trả lời kịp, như `CREATE_RESOLVED` cho lệnh tạo và `BOOKING_CANCELLED` cho lệnh hủy được nhận.
   - Ví dụ: Linh bấm hủy, và Squad 10 trả lời "không cho hủy" ngay. Đúng lúc đó Relay khởi động lại, nên câu trả lời tới CP sau khi CP đã thôi chờ lần gửi thứ tư. CP bỏ câu trả lời đó theo luật 8.3. Nếu chỉ gửi tin báo sau `OUTCOME_UNKNOWN`, đơn của Linh "đang chờ hủy" mãi.
   - Phần 2 mục 13 đã bỏ cách "Send `CREATE_RESOLVED` only after `OUTCOME_UNKNOWN`" vì đúng lý do này.
   - Khi nhận lời từ chối hủy, CP chỉ bỏ trạng thái đang chờ hủy và giữ trạng thái booking mới nhất đã nhận. Đơn đã hủy thì vẫn là đã hủy, và lời từ chối không đổi phần tiền.
2. **Hủy khi lệnh tạo còn chưa có kết quả cuối.** Lệnh hủy mà Relay đọc khi lệnh tạo của đơn đó còn chưa có kết quả cuối thì chủ phòng nhận hủy và hoàn đủ, không xét luật hủy. Relay đánh dấu điều này trong lệnh hủy chuyển cho chủ phòng (tên trường do Team 17 đặt), vì Relay biết lệnh tạo còn mở hay không.
   - Ví dụ: Linh trả 360 USD. Squad 10 tạo booking rồi ngừng, nên CP hiện "chưa rõ kết quả" và Linh không nhận được xác nhận nào. Sau 30 phút, trang đơn mời Linh "hủy để được hoàn tiền" (K84), và Linh bấm hủy. Squad 10 chạy lại, xét theo luật của mình (sát ngày nhận phòng) và hoàn 0 USD. Linh mất 360 USD cho một booking cô chưa từng được báo là có.
   - "Chưa rõ kết quả" là do chủ phòng hoặc PMS trả lời chậm. Khách không tự tạo ra được tình trạng này.

## 4. Tin hoàn tiền (`FUNDS_UPDATED`)

Team 18 nhận cách ở mục 5 của tin 24: Relay chuyển cập nhật hoàn tiền cho CP bằng `FUNDS_UPDATED` trên `pms.booking.outcome`, với `funds.movement` `OWNER_REFUND`, và `bookingId`, `pmsBookingId` có thể null. CP Squad 9 xử lý theo `orderId`. Ba điều kiện:

1. **Số tiền hoàn ngay trong tin kết quả.** Với phòng của squad khác, `BOOKING_CANCELLED`, booking trong câu trả lời hủy, và `CREATE_RESOLVED` với `FAILED` mang `funds` với `movement` `OWNER_REFUND`, `amount` là số tiền chủ phòng sẽ hoàn và `status` `PENDING`; hoặc `movement` `NONE` khi không hoàn gì. Sau đó `FUNDS_UPDATED` chỉ đổi `status`. Chủ phòng ghi số tiền này trong câu trả lời hủy và lời từ chối lệnh tạo ở phần 3. CP-API-04 cũng làm như vậy: tin hủy mang khoản tiền mà việc hủy khởi động.
   - Ví dụ: luật hủy của Squad 4 không hoàn khi hủy trong 7 ngày trước khi nhận phòng. Linh hủy 3 ngày trước. CP nhận `BOOKING_CANCELLED` với `funds` `NONE`, và không có `FUNDS_UPDATED` nào. CP không phân biệt được "không hoàn" với "chưa bắt đầu hoàn", nên hiện "chờ hoàn tiền" mãi. Nếu luật cho hoàn 50%, CP cũng chỉ biết con số 180 USD khi chủ phòng bắt đầu hoàn.
2. **Thứ tự các tin hoàn tiền.** Relay chuyển nguyên số `version` của chủ phòng (bộ đếm Team 17 đã nhận từ Squad 4 ở mục 3.4 của tin 27) trong `FUNDS_UPDATED`, và CP chỉ giữ tin có `version` lớn nhất của mỗi đơn. `occurredAt` của tin hoàn tiền là giờ chủ phòng đổi trạng thái, không bao giờ là giờ Relay đọc.
   - Ví dụ: lúc 10:20:00 Squad 4 bắt đầu hoàn và gửi `REFUND_PENDING` với `version` 1. Cũng trong giây đó Stripe báo đã hoàn, và Squad 4 gửi `REFUNDED` với `version` 2. Giờ sự kiện của Stripe tính theo giây, nên hai tin trùng `occurredAt`. Không có `version`, CP có thể giữ nhầm "đang hoàn".
3. **Lý do hoàn lỗi là mã.** Với `OWNER_REFUND`, `funds.failureReason` là một mã trong danh sách cố định của contract, không phải chữ tự do của cổng, để không lọt dữ liệu khách. CP dùng mã này để báo khách.

**Hoàn tiền lỗi quá 24 giờ.** Team 18 rút việc "liên hệ khách qua email và báo Team 17" ở điểm 6 của tin 20, thay vì chuyển sang quy trình yêu cầu trong issue của `pms-master`. Ba lý do:
- Theo điểm 9, chủ phòng xóa email của khách ngay khi từ chối lệnh tạo.
- Team 17 không giữ tiền của chủ phòng, nên nhận báo cũng không làm được gì.
- Quy trình ở phần 2 mục 10 dành cho bên đặt phòng xin phát lại outcome.

Thay vào đó: chủ phòng tự thử lại khoản hoàn lỗi, outcome hoàn lỗi mang mã (điều kiện 3), và CP báo khách khi nhận outcome hoàn lỗi, vì CP có email của khách. Khoản hoàn lỗi hẳn, ví dụ khi thẻ của khách đã đóng và tiền quay về số dư của chủ phòng, Team 18 ghi là giới hạn đã biết của sandbox; email của CP báo khách rằng khoản tiền đang nằm ở chủ phòng. Nhờ Team 17 bỏ việc "quá 24 giờ vẫn lỗi thì PP liên hệ khách và báo Team 17" ở tin 24 điểm 6, tin 26 mục 1 và tin 27 mục 5 trước khi gửi.

## 5. Các điểm khác của tin 24

1. **Điểm 7, khi chủ phòng không hỏi được cổng thanh toán.** Tin 24 viết chủ phòng xác minh với cổng lúc nhận lệnh tạo, nhưng chưa nói khi cổng không trả lời thì làm gì. Mọi lần gửi lại giữ `deadlineAt` gốc, và lần gửi lại kế tiếp tới khoảng 1 phút sau, khi "the resend cannot create a booking" (phần 2 mục 4.3), nên chủ phòng không chờ lần gửi lại để xác minh được. Đề xuất thêm câu:

   > Không hỏi được cổng thì chủ phòng tự thử lại tới `deadlineAt` cộng 5 giây. Quá hạn đó mà vẫn chưa xác minh được thì chủ phòng không tạo booking và không từ chối "chưa trả"; luật tự hoàn lo phần tiền.

   Ví dụ: Linh trả 360 USD lúc 10:10:00. Lần gửi được chuyển có `sentAt` 10:10:05, nên `deadlineAt` là 10:10:35. API của cổng lỗi 20 giây: chủ phòng thử lại và tạo booking lúc 10:10:28. Nếu cổng lỗi 60 giây thì chủ phòng không tạo booking, và 5 phút sau khi báo giá hết hạn thì tự hoàn. Nếu chủ phòng từ chối "chưa trả", CP sẽ báo Linh là chưa trả trong khi Linh đã trả.
2. **Mục 2, dòng hạn của Squad 10.** "mốc G3 (29/12) của Team 18" nên là "mốc G3 (29/12) của kế hoạch milestone squad". G3 nằm trong kế hoạch milestone chung: "G3 | 29/12 | Hệ thống chạy trên cloud, PMS trên cloud".
3. **Địa chỉ quay về.** Tin 24 nhờ mỗi CP gửi Squad 4 danh sách địa chỉ gốc của `successUrl` và `cancelUrl`. Buổi kiểm ngày 27/12 chạy với Squad 10, và Team 20 mới chỉ được báo rằng dev nhận mọi cổng `localhost`. Team 18 đề xuất ghi vào contract một bảng theo từng squad CP và từng môi trường (dev, demo), giống bảng tên miền thanh toán ở điểm 10, để mọi chủ phòng cùng dùng. Dev là mọi cổng `localhost`. Team 18 điền dòng `SQUAD-9` của môi trường demo trước 22/12, thay vì 29/12 như mục 4 của tin 24, để buổi kiểm ngày 27/12 chạy được trên domain demo.
4. **Nghĩa vụ "chỉ một thao tác thắng giữa thay đơn và gửi lệnh tạo cho đơn cũ"** (tin 27, mục 3.3). CP Squad 9 nhận nghĩa vụ này: CP không gửi lệnh tạo cho đơn đã bị thay (K95). Team 18 cũng nhận đưa kịch bản hai tab của Team 19 vào bộ test chung của hai CP.
5. **Mã lỗi mới.** CP Squad 9 xử lý `INVALID_REQUEST`, `QUOTE_SUPERSEDED`, và `QUOTE_MISMATCH` ở bước báo giá. CP không cần `CAPTURED_HELD`.
6. **Câu hỏi về PayPal.** Tin 27 mục 4 ghi PP Squad 9 sẽ định nghĩa `paid_at` trước khi áp luật tự hoàn 5 phút. Nhờ Team 17 áp cùng định nghĩa đó khi xét `QUOTE_EXPIRED` lúc tạo booking. Ví dụ: Linh duyệt lúc 10:29:50, báo giá hết hạn lúc 10:30:00, và chủ phòng capture lúc 10:30:41. Linh không nên bị từ chối "báo giá hết hạn" dù đã thao tác đúng hạn. Team 18 không đề xuất cách làm, vì ca này chủ yếu ảnh hưởng khách của Team 19.
7. **Người được xin tra và phát lại.** Hàng `SQUAD-9` ở phần 2 mục 10 vẫn ghi "Not named yet. Team 18 adds this row". Team 18 thêm hàng này bằng một PR trong `pms-master`.

## 6. Rating (tin 25, mục 3)

Với bốn điểm rating còn mở giữa hai CP (CP nào tính dòng nào của cặp `(providerId, partnerSquadCode)`, khi nào hỏi lại CP nguồn, bản cũ được hiện bao lâu, và làm gì khi chỉ một nguồn trả lời), Team 18 soạn đề xuất trước buổi họp squad 16/12 và chốt với Team 19 ở buổi họp đó. Team 18 báo lại Team 17 kết quả sau buổi họp.

## 7. Lịch

| Việc | Team 18 |
|---|---|
| PR #14 bỏ `PARTNER_COLLECTED` và `DUE` | Team 18 review trước 15/12 |
| PR #13 (K93) | Team 18 đóng khi phần thanh toán merge (mục 2) |
| Rating giữa hai CP | Chốt với Team 19 ở buổi họp squad 16/12 |
| Bản soạn của Squad 4 | Team 18 nhận ngày 18/12 mà Team 17 đề nghị ở tin 27 |
| Merge phần thanh toán của contract | Trước 22/12 (mục tiêu). Phần thanh toán sửa và xóa thẳng chữ của contract |
| Domain demo và bảng địa chỉ quay về | Team 18 điền trước 22/12 |
| Link Stripe của Squad 10 chạy với CP | 27/12, hạn đề nghị cho tới khi Team 20 nhận |

Cảm ơn Team 17,
Team 18

## 🔗 Liên kết kiến thức
- [[technical-documents/external-systems/phase-4-payment-contract-details/questions/24-team-18-questions|Tin 24 của Team 17 gửi Team 18]]
- [[technical-documents/external-systems/phase-4-payment-contract-details/questions/25-team-19-questions|Tin 25 gửi Team 19]]
- [[technical-documents/external-systems/phase-4-payment-contract-details/questions/26-team-20-questions|Tin 26 gửi Team 20]]
- [[technical-documents/external-systems/phase-4-payment-contract-details/questions/27-squad-4-questions|Tin 27 gửi Squad 4]]
- [[technical-documents/external-systems/phase-3-owner-collected-decision/answers/20-team-18-answers|Team 18 trả lời tin 16 (tin 20)]]
- [[technical-documents/pms-contract/02-booking-operations|PMS contract phần 2: booking]]
- [[technical-documents/external-systems/phase-4-payment-contract-details/answers/00-index|Trả lời của Phase 4]]
