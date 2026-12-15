---
tags: [technical-documents, external-systems, pms, cps]
aliases: [Tin gửi Team 19 trả lời tin 21]
status: draft
created: 2026-12-14
updated: 2026-12-14
---
# Gửi Team 19: Team 17 trả lời tin 21

> [!abstract] Tóm tắt
> Team 17 trả lời phản hồi của Team 19 (tin 21). Team 17 chọn cấp `orderId` mới cho mỗi báo giá, khác với đề xuất giữ mã của Team 19, nêu lý do và trả lời đề nghị thử kịch bản hai tab. Team 17 hỏi lại các điểm rating còn mở, và báo những việc mới mà CP Squad 10 phải làm: `keyClosed`, thời hạn gửi lệnh tạo, địa chỉ quay về, nhận `FUNDS_UPDATED` cho hoàn tiền, kiểm tên miền `paymentUrl`, và gửi `requestedAt` khi hủy. Tin cũng cho biết PR #13 sẽ đóng vì hai luật mới thay hạn một giờ K93. Đây là bản nháp, chưa gửi.

**Điều hướng:** ⬆ [[technical-documents/external-systems/phase-4-payment-contract-details/questions/00-index|Câu hỏi của Phase 4]]

Chào Team 19,

Cảm ơn Team 19 đã duyệt PM14 trước, đồng ý bốn điểm rating và rà soát cả hai phần từ phía CP. **Contract chưa sửa**; mọi điểm dưới đây là đề xuất cho tới khi ba squad xác nhận. Các tên và mã do Team 17 đặt (`replacesOrderId`, `CANCELLATION_NOT_ALLOWED`, `OWNER_REFUND`) và hai mã Squad 4 đề xuất mà Team 17 nhận (`INVALID_REQUEST`, `QUOTE_SUPERSEDED`) cũng là đề xuất, Team 19 có thể đổi tên.

## 1. PM14 và phần thanh toán

- Team 19 viết sẽ duyệt PM14 trước. Trên GitHub, PR #12 hiện vẫn ở trạng thái `CHANGES_REQUESTED`. Nhờ Team 19 ghi lời duyệt PM14 lên PR khi sẵn sàng.
- Phần thanh toán duyệt sau khi contract cập nhật, như Team 19 đề nghị. Lịch của Team 17: PR #14 bỏ `PARTNER_COLLECTED` và phần đối soát `DUE` khỏi v1.0 (https://github.com/RMIT-Squad-9-System-Architecture/pms-master/pull/14, đã mở 14/12/2026, cần review để merge trước 15/12; PR không viết luồng thanh toán mới); phần thanh toán của contract đi PR riêng, merge trước 22/12 (mục tiêu). Team 17 đã hỏi Team 18 xem phần thanh toán có được miễn đóng băng v1.0 ở 15/12 không. Squad 4 đã gửi bản nháp thanh toán viết chung cho ba squad; Team 17 đề nghị Squad 4 giao bản soạn cuối trước 18/12 rồi báo để Team 19 rà.
- Đơn đang xử lý giữ `payment.mode` lúc báo giá. Trường này giữ lại với một giá trị (`OWNER_COLLECTED`), nên không có đơn nào bị đổi giữa chừng.

## 2. `orderId` khi đổi báo giá

Team 17 chọn **`orderId` mới cho mỗi báo giá mới**, kèm một trường tùy chọn trong yêu cầu báo giá báo mã đơn bị thay (Team 17 đề xuất tên `replacesOrderId`). Đây là hướng K95 của Team 18, và Squad 4 cũng đã theo.

Team 19 đề xuất giữ mã nếu bảo đảm mỗi `orderId` có tối đa một phiên và link cũ không còn thu tiền. Team 17 chọn mã mới, vì điều kiện đó thành mặc định: mỗi `orderId` gắn với đúng một phiên và một mức giá, nên luật hoàn tiền và tạo booking loại trừ nhau theo `orderId` rõ ràng, và khoản trả muộn trên link cũ không lệch số tiền với báo giá mới. Giữ mã thì chủ phòng phải tự phân biệt link cũ và link mới trong cùng một đơn.

| Tình huống | Cách làm |
|---|---|
| Khách xin giá mới cho cùng lượt đặt chưa trả | CP cấp `orderId` mới, gửi kèm `replacesOrderId`. Chủ phòng đóng phiên của đơn cũ nếu cổng thanh toán cho phép; đóng không được thì không coi là lỗi |
| Khách đã trả, đang trả hoặc chưa rõ kết quả trên đơn cũ | CP giữ nguyên đơn cũ để tra soát, đúng như Team 19 nêu |
| Lệnh tạo cho đơn đã bị thay | CP không gửi. Nếu vẫn đến, chủ phòng từ chối (mã dự kiến `QUOTE_SUPERSEDED`) |
| Khoản trả nhầm vào link của đơn cũ | Chủ phòng hoàn đủ nếu không có lệnh tạo nào dùng được. Khoản này không ảnh hưởng đơn mới |

Khách vẫn phải chấp nhận lại báo giá mới.

**Kịch bản hai tab của Team 19.** Team 19 đề nghị Team 18 và Team 19 thử cả hai cách khi khách mở link ở một tab rồi xin giá mới ở tab khác. Vì Team 17 đã chọn mã mới, contract chỉ cần một cách; kịch bản hai tab vẫn nên nằm trong bộ test chung của hai CP, với kết quả mong đợi như bảng trên: khoản trả trên tab cũ được hoàn đủ, đơn mới không bị ảnh hưởng.

**Nghĩa vụ của CP.** CP bảo đảm chỉ một thao tác thắng giữa việc thay đơn và việc gửi lệnh tạo cho đơn cũ. Khi khách quay về từ link cũ, CP kiểm trạng thái đơn cũ và không gửi lệnh tạo nếu đơn đã bị thay. Khách có thể tạm thời bị thu cả hai khoản, và khoản của đơn cũ được hoàn theo bảng trên.

**Team 17 sẽ ghi `orderId` mới cho mỗi báo giá vào contract.** Nếu CP Squad 10 có lý do kỹ thuật cụ thể để giữ mã, nhờ Team 19 nêu trước 16/12 để Team 17 xem lại. Sau ngày đó contract ghi theo hướng mã mới, và phần thanh toán của contract vẫn qua PR để các squad rà như bình thường.

## 3. Rating theo yêu cầu

Team 17 ghi nhận Team 19 đồng ý cả bốn điểm.

Ở chặng PMS với CP, kế hoạch PMS ghi Rating Sharing hỏi Customer Portal, qua `pms.rating.summaries` và `pms.rating.reviews`, và phần này thuộc mục Ratings của Team 18. Team 19 viết Rating Sharing sẽ hỏi lại CP nguồn khi bản tóm tắt thiếu hoặc quá hạn. Nhờ Team 19 cho biết Rating Sharing hỏi CP nguồn bằng message nào trong hai topic đó, và có cần thêm khóa hoặc trường không. Team 19 và Team 18 soạn message của chặng PMS với CP trong phần Ratings. Team 17 chỉ ghi chặng PMS với PP (`pms.rating.request` và `pms.rating.response`) vào phần 3 mục 11.

Các điểm Team 19 nêu là còn mở, Team 17 cũng chưa chốt: CP nào tính dòng nào của cặp `(providerId, partnerSquadCode)` giữa hai CP; thời điểm hỏi lại CP; thời hạn hiển thị bản cũ; cách xử lý khi chỉ một nguồn trả lời được. Team 17 nhờ Team 18 và Team 19 thống nhất và báo lại.

## 4. Năm việc mới mà CP Squad 10 sẽ phải làm theo

Các luật này lấy từ góp ý của Team 18, Team 17 đã nhận. Chúng vào contract cùng phần thanh toán.

1. **`keyClosed`.** Khi chủ phòng từ chối dứt điểm một lệnh tạo, lời từ chối mang `keyClosed = true`. Tin chủ phòng báo đã hoàn **khoản chưa dùng** của một `orderId` (khoản mà chủ phòng không giữ booking nào, tin mang `reason = UNUSED_PAYMENT_RECOVERED`) tính là kết quả cuối, nên Relay kết thúc lệnh tạo bằng `FAILED`, `failureCode` `NOT_CREATED`. Tin hoàn một phần, hoặc hoàn vì hủy một booking đã tạo, không kết thúc lệnh tạo. Chủ phòng im lặng, hoặc trả "không tìm thấy" trần, vẫn là `OUTCOME_UNKNOWN`: CP không hoàn tiền và Relay tiếp tục đối soát theo phần 2 mục 7. Chủ phòng vẫn tự hoàn khoản chưa dùng sau 5 phút (việc 2). Hai luật này thay hạn một giờ K93 của PR #13: vì mọi squad dùng `OWNER_COLLECTED` và chủ phòng tự hoàn tiền, Team 18 đề nghị đóng PR #13 khi hai luật vào contract, và Team 17 đồng ý. PR #13 vì vậy không còn dùng. Điều Team 19 nêu ở đó vẫn được giữ trong cách mới: lời trả trần không làm CP hoàn tiền. Góp ý về phát lại lời trả đã lưu đi kèm cơ chế của K93, nên không còn áp dụng.
2. **Hạn gửi lệnh tạo.** Lần gửi đầu của lệnh tạo không đi sau `expiresAt` cộng 3 phút; các lần gửi lại của lần đó vẫn chạy. Chủ phòng tự hoàn khoản chưa dùng 5 phút sau mốc muộn hơn của lúc trả và `expiresAt`.
3. **Địa chỉ quay về.** Yêu cầu báo giá mang `successUrl` và `cancelUrl`. Ở dev, chủ phòng nhận mọi cổng `localhost`. Mỗi CP gửi Squad 4 danh sách địa chỉ gốc cho từng môi trường (test, production); Team 17 sẽ nhắc lại khi Squad 4 gửi bản soạn.
4. **Nhận `FUNDS_UPDATED` cho hoàn tiền.** Chủ phòng báo trạng thái hoàn tiền cho Relay trên một topic riêng khóa theo `orderId`; Relay chuyển cho CP đã đặt đơn trên `pms.booking.outcome` bằng loại `FUNDS_UPDATED` của CP-API-04 (hoàn tiền `PENDING` sang `SUCCEEDED` hoặc `FAILED` kèm `failureReason`). Contract phần 2 mục 9 hiện ghi `FUNDS_UPDATED` never sent; Team 17 sửa cho loại này: `pmsBookingId` và `bookingId` có thể null, `funds` mang trạng thái hoàn tiền, và có **một** giá trị `funds.movement` mới (đề xuất tên `OWNER_REFUND`) cho mọi khoản chủ phòng hoàn qua cổng. Team 17 chưa kiểm cách CP Squad 10 xử lý loại này, nên hỏi ở mục 5.
5. **Kiểm tên miền `paymentUrl`.** CP chỉ chuyển khách tới trang thanh toán nằm trong danh sách tên miền của squad chủ phòng và môi trường tương ứng, theo điểm 10 của Team 18 ở tin 20.

Một thay đổi nữa: Team 17 chọn để chủ phòng xét hủy theo luật hủy ghi trong báo giá của mình, thay vì CP tự xét trước khi gửi (phần 2, mục 8 hiện ghi CP tự áp luật, mục 3 ghi chủ phòng nhận mọi yêu cầu hủy). Yêu cầu hủy vì vậy mang `requestedAt` (UTC), do backend CP ghi lúc nhận yêu cầu hủy của khách, để chủ phòng xét hạn theo giờ của khách chứ không theo giờ gửi. CP Squad 10 phải ghi giá trị này, và vẫn gửi yêu cầu hủy rồi để chủ phòng quyết. Chủ phòng từ chối theo luật thì trả một mã mới (đề xuất `CANCELLATION_NOT_ALLOWED`), là kết quả cuối, Relay chuyển nguyên cho CP. Vì `requestedAt` do CP khai, Team 17 đề xuất Relay từ chối bằng `INVALID_REQUEST` giá trị muộn hơn lúc Relay nhận yêu cầu cộng dung sai lệch đồng hồ 5 giây (như phần 2 mục 4.3).

Hai mã lỗi mới cũng đến CP Squad 10: `INVALID_REQUEST` (đầu vào sai, không thử lại) và `QUOTE_SUPERSEDED` (lệnh tạo trên đơn đã bị thay). Hiện hai mã này chưa có ở phần 2 mục 11; Team 17 thêm chúng vào đó, và Relay chuyển chúng cho CP như các mã khác. Một yêu cầu báo giá khác dưới cùng `orderId` bị chủ phòng từ chối bằng `QUOTE_MISMATCH`. Mã này hiện chỉ dùng ở lúc tạo booking (PMS-API-07 và PMS-API-13); Team 17 đề xuất thêm PMS-API-06 và PMS-API-12 vào các thao tác của mã.

## 5. Việc nhờ Team 19 trả lời

1. CP Squad 10 làm theo `orderId` mới và `replacesOrderId` được không? Nếu không, lý do kỹ thuật cụ thể là gì (trước 16/12)?
2. Rating Sharing hỏi CP nguồn bằng message nào (mục 3)?
3. Năm việc ở mục 4 có chỗ nào CP Squad 10 không làm được không? Riêng việc 4: CP Squad 10 xử lý được `FUNDS_UPDATED` có `bookingId` null và giá trị `funds.movement` mới không?
4. Team 19 có đồng ý dùng hai luật ở mục 4, việc 1 (`keyClosed` và tin hoàn khoản chưa dùng là kết quả cuối) thay hạn một giờ K93, và để PR #13 đóng không?

Nhờ Team 19 trả lời trước buổi họp squad 16/12/2026.

Cảm ơn Team 19,
Team 17

## 🔗 Liên kết kiến thức
- [[technical-documents/external-systems/phase-3-owner-collected-decision/questions/17-team-19-questions|Tin 17 gửi Team 19]]
- [[technical-documents/external-systems/phase-3-owner-collected-decision/answers/21-team-19-answers|Team 19 trả lời tin 17]]
- [[technical-documents/external-systems/phase-3-owner-collected-decision/answers/20-team-18-answers|Team 18 trả lời tin 16]]
- [[technical-documents/external-systems/phase-4-payment-contract-details/questions/24-team-18-questions|Tin gửi Team 18 trả lời tin 20]]
- [[technical-documents/external-systems/phase-4-payment-contract-details/questions/26-team-20-questions|Tin gửi Team 20]]
- [[technical-documents/external-systems/phase-4-payment-contract-details/questions/27-squad-4-questions|Tin gửi Squad 4 trả lời tin 23]]
