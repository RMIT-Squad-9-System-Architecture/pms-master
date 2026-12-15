---
tags: [technical-documents, external-systems, pms, pps]
aliases: [Tin gửi Team 18 trả lời tin 20]
status: draft
created: 2026-12-13
updated: 2026-12-14
---
# Gửi Team 18: Team 17 trả lời tin 20

> [!abstract] Tóm tắt
> Team 17 nhận cả mười đề xuất cho phần thanh toán và các điểm ở mục 1 của Team 18, kèm vài chỗ đổi chữ (điểm 4, 5, 6, 7, 10 của mục 2). Team 17 nhận hai chỗ Team 18 sửa trong tin 16 (`DEADLINE_EXPIRED` và mốc 1 phút). Team 17 chọn `orderId` mới cho mỗi báo giá (hướng K95) và giữ việc đóng phiên khi hết hạn. Team 17 đã mở PR #14 bỏ `PARTNER_COLLECTED` và `DUE` khỏi v1.0 (cần review để merge trước 15/12), hỏi Team 18 về việc phần thanh toán còn lại có được miễn đóng băng 15/12 không, và đặt hạn 27/12 cho link của Squad 10 chạy với CP. Đây là bản nháp, chưa gửi.

**Điều hướng:** ⬆ [[technical-documents/external-systems/phase-4-payment-contract-details/questions/00-index|Câu hỏi của Phase 4]]

Chào Team 18,

Cảm ơn tin 20. Team 17 đã kiểm hai chỗ Team 18 sửa trong tin 16 với contract phần 2 và thấy Team 18 đúng. Contract và PR #12 chưa sửa, nên mọi điểm dưới đây là quyết định của Team 17 để đưa vào contract, và sẽ thành chính thức khi contract được merge. Các tên và mã do Team 17 đặt (`replacesOrderId`, `CANCELLATION_NOT_ALLOWED`, `OWNER_REFUND`) và hai mã Squad 4 đề xuất mà Team 17 nhận (`INVALID_REQUEST`, `QUOTE_SUPERSEDED`) đều là đề xuất, các team có thể đổi tên. Cách CP xử lý `FUNDS_UPDATED` khi `bookingId` null chưa được kiểm.

## 1. Hai chỗ Team 17 nhận sai

1. **`DEADLINE_EXPIRED` sau khi chuyển.** Contract phần 2, mục 7 chỉ dùng mã này khi chưa chuyển lệnh nào, và ghi "Time alone never makes a forwarded create fail". Create đã chuyển mà không có trả lời là `OUTCOME_UNKNOWN`. Câu ở tin 16 sai, Team 17 bỏ nó.
2. **Mốc tự hoàn 1 phút.** Lệnh tạo đi ở giây 0, 12, 26 và 44, và chủ phòng còn được tạo booking tới `sentAt` cộng 35 giây, tức khoảng giây 79. Lần gửi đầu của CP không đi sau `expiresAt` cộng 3 phút, và các lần gửi lại của lần đó còn chạy tới giây 79, nên lệnh tạo hợp lệ muộn nhất đến chủ phòng khoảng 4 phút 19 giây sau `expiresAt`. Mốc 1 phút quá ngắn. Team 17 nhận mốc 5 phút.

## 2. Mục 1 của tin 20

| Điểm | Quyết định của Team 17 |
|---|---|
| Bỏ `PARTNER_COLLECTED` và phần đối soát `DUE` | **Nhận.** Cả ba squad đã đồng ý `OWNER_COLLECTED`. Team 18 đặt điều kiện việc bỏ nằm trong v1.0 trước đóng băng, nên Team 17 **đã mở PR #14** (https://github.com/RMIT-Squad-9-System-Architecture/pms-master/pull/14, ngày 14/12/2026) bỏ hai thứ này khỏi v1.0 và nhờ các squad review để merge trước 15/12. PR chỉ bỏ hai thứ này cùng mọi câu nói Booking Relay giữ bản ghi đối soát. Các câu còn tả luồng bên yêu cầu thu và hoàn tiền được đánh dấu "phần thanh toán sẽ thay"; PR không viết luồng mới. Trường `payment.mode` giữ lại với một giá trị, để sau đóng băng vẫn thêm được giá trị khác |
| Đóng băng v1.0 ở 15/12 | Tin 20 viết v1.0 đóng băng ở 15/12 và sau đó chỉ thêm, không sửa hay xóa. Phần thanh toán còn lại không chỉ thêm: bỏ `CAPTURED` và `capturedAt`, định nghĩa lại `PAYMENT_NOT_COMPLETED` và `QUOTE_EXPIRED`, sửa luật hủy ở phần 2 mục 3 và mục 8, và sửa các dòng "`FUNDS_UPDATED` never sent" và "`pmsBookingId` Always present" ở phần 2 mục 9. Team 17 đề xuất PR #14 chỉ bỏ `PARTNER_COLLECTED` và `DUE`, còn phần thanh toán đi PR riêng, merge trước 22/12. **Nhờ Team 18 xác nhận phần thanh toán được miễn đóng băng**; nếu không, phần này thành bản v1.1 |
| Hạn để link Stripe của Squad 10 chạy với CP | **27/12/2026**, sớm hơn mốc G3 (29/12) của Team 18 hai ngày để còn chỗ thử lại. Team 17 báo Team 20 ngày này. Nếu Team 20 trễ, CP demo phần đặt phòng Squad 10 bằng mock như Team 18 đã nêu |
| Tên hai chặng rating | Nhận. Chặng PMS và CP giữ `pms.rating.summaries` và `pms.rating.reviews`; `pms.rating.request` và `pms.rating.response` chỉ dùng cho chặng PMS và PP |
| `paymentSessionId` lấy từ báo giá | Nhận |
| Job lúc quote hết hạn; chủ phòng tự hoàn sau 5 phút kể từ mốc muộn hơn của lúc trả và lúc quote hết hạn; CP không gửi lệnh tạo sau `expiresAt` cộng 3 phút | Nhận cả ba |
| Báo giá mang `payment.mode` | Nhận |
| Cách cấp `orderId` khi khách đổi báo giá | **Nhận hướng K95**: `orderId` mới cho mỗi báo giá mới, kèm một trường tùy chọn báo mã đơn bị thay (Team 17 đề xuất tên `replacesOrderId`) để chủ phòng đóng link cũ. Team 19 muốn giữ mã; Team 17 báo Team 19 chọn hướng mã mới, Squad 4 cũng đã theo hướng này |
| Đóng phiên khi báo giá hết hạn | **Giữ, ở hai tầng**: bắt buộc là khoản trả sau `expiresAt` bị `QUOTE_EXPIRED` và hoàn đủ; chủ phòng đóng link là cố gắng hết sức, đóng không được thì không coi là lỗi. Squad 4 đề xuất không đóng phiên, chỉ dựa vào luật đối soát; Team 17 giữ đóng phiên theo Team 18 và đang trả lời Squad 4 |

## 3. Mười điểm của mục 2

Team 17 nhận cả mười. Năm điểm (4, 5, 6, 7, 10) có đổi chữ.

| Điểm | Quyết định |
|---|---|
| 1. Sửa câu 3 của tin 16 | Nhận (mục 1 ở trên) |
| 2. Luật tự hoàn theo điều kiện "chủ phòng không giữ booking" | Nhận, đặt ở đầu bảng các ca Relay tự kết thúc `FAILED` |
| 3. Hoàn tiền và tạo booking cho cùng `orderId` loại trừ nhau | Nhận. Contract chỉ quy định kết quả; chủ phòng chọn cách làm |
| 4. `keyClosed = true` khi từ chối dứt điểm; tin hoàn tiền là kết quả cuối | Nhận, đổi chữ. Luật (b) chỉ có hiệu lực cùng luật ở điểm 3, và chỉ áp dụng cho tin chủ phòng báo hoàn **khoản chưa dùng** của một `orderId`, tức khoản mà chủ phòng không giữ booking nào (tin mang `reason = UNUSED_PAYMENT_RECOVERED`). Khi đó Relay kết thúc lệnh tạo bằng `FAILED` với `failureCode` `NOT_CREATED`, mã có sẵn ở phần 2 mục 9; Team 17 mở rộng điều kiện dùng mã này. Tin hoàn một phần, hoặc hoàn vì hủy một booking đã tạo, không kết thúc lệnh tạo. Hai luật này thay hạn một giờ K93, nên PR #13 không còn dùng; Team 18 đóng PR #13 khi hai luật vào contract. Team 17 báo Team 19 và Team 20 trong tin gửi riêng cho họ. Chủ phòng im lặng từ đầu, hoặc trả "không tìm thấy" trần, thì đơn vẫn là `OUTCOME_UNKNOWN` và Relay tiếp tục đối soát theo phần 2 mục 7 (gửi lại mỗi phút trong 30 phút, rồi khoảng 10 phút một lần) |
| 5. Hoàn tiền khi khách không phải người hủy | Nhận, **có điều kiện**. Team 18 viết có điều kiện "nếu contract còn lệnh hủy bù do PMS gửi"; Team 17 cũng ghi như vậy. Contract hiện không có lệnh hủy do Relay tự gửi: `CancelledBy` chỉ có `CUSTOMER` và `RECEPTIONIST`, phần 2 mục 7 ghi bên yêu cầu không tự hủy (K84), và `cancelledBy: PMS` thuộc đề xuất K93 của PR #13, mà PR #13 sẽ đóng nên Team 17 không đưa vào contract. Nếu về sau contract có lệnh hủy do PMS gửi thì lệnh đó luôn hoàn đủ. Luật khi chủ phòng từ chối hoặc lễ tân hủy nằm trong luật hủy gửi kèm báo giá, viết chung cho mọi squad |
| 6. Outcome mới mỗi khi trạng thái hoàn tiền đổi | Nhận, đổi chữ: phần phải báo Team 17 khi hoàn lỗi quá 24 giờ viết theo quy trình có sẵn (yêu cầu trong issue của `pms-master`, không kèm dữ liệu đơn), không tạo quy trình mới. Bảng người được xin phát lại ở phần 2 mục 10 hiện có `SQUAD-9` và `SQUAD-10`, chưa có Squad 4; Squad 4 thêm dòng của mình qua PR có thành viên Squad 4 duyệt, như phần 2 quy định. Cách báo: chặng chủ phòng gửi Relay dùng topic riêng khóa theo `orderId` (phần 3, mục 4.2 thêm topic và quyền truy cập), vì `pms.reservation.outcome` khóa theo `pmsBookingId`; chặng Relay gửi CP dùng lại `FUNDS_UPDATED` của CP-API-04 (xem mục 5). `orderId` chỉ duy nhất trong phạm vi squad đặt đơn, nên Relay cần biết CP nào đặt đơn để chuyển tiếp: tin của chủ phòng mang thêm `requestingSquadCode` (mục 5) |
| 7. Lệnh tạo sau `successUrl` không bị từ chối "chưa trả" nếu khách đã trả | Nhận, đổi chữ để không chỉ đúng với một cổng: chủ phòng xác minh với cổng lúc nhận lệnh tạo, không chỉ dựa vào webhook, và chỉ bật cách trả xác nhận ngay |
| 8. Bỏ `CAPTURED` và `capturedAt`; định nghĩa lại `PAYMENT_NOT_COMPLETED` | Nhận |
| 9. Chủ phòng xóa dữ liệu khách của lệnh tạo bị từ chối; CP ẩn đơn bỏ dở | Nhận |
| 10. Danh sách tên miền thanh toán | Nhận, đổi chữ: danh sách theo từng squad và từng môi trường. **PP Squad 9 dùng PayPal**, nên danh sách ghi tên miền PayPal của Squad 9, Stripe Checkout của Squad 10 và Squad 4 |

Vì cổng không giống nhau giữa các squad, phần thanh toán của contract viết theo kết quả (đã trả, đã hoàn, phiên hết hạn), không viết theo tên sự kiện của một cổng.

## 4. Lịch

| Việc | Hạn |
|---|---|
| PR #14 bỏ `PARTNER_COLLECTED` và `DUE` khỏi v1.0 | Đã mở 14/12; merge trước 15/12 nếu các squad review kịp |
| Nếu PR bỏ `PARTNER_COLLECTED` không merge kịp 15/12 | Team 17 nhờ Team 18 cho biết điều kiện của tin 20 có còn đúng không, hay Team 18 cho phép merge vài ngày sau đóng băng |
| Merge phần thanh toán của contract (PR riêng, nếu Team 18 miễn đóng băng) | Trước 22/12 (mục tiêu; Squad 4 chưa báo ngày giao bản soạn) |
| Link của Squad 10 chạy với CP | 27/12 |
| `successUrl` và `cancelUrl` | Dev nhận mọi port của `localhost`; domain demo trước 29/12 |

## 5. Ba điểm từ bản nháp của Squad 4 chạm tới CP

Squad 4 đã gửi bản nháp thanh toán viết chung cho ba squad. Ba điểm sau ảnh hưởng CP Squad 9.

| Điểm | Đề xuất của Squad 4 và vị trí của Team 17 |
|---|---|
| `requestedAt` | Yêu cầu hủy mang thêm `requestedAt` (UTC), do backend CP ghi lúc nhận yêu cầu hủy của khách, để chủ phòng xét hạn hủy theo giờ của khách chứ không theo `sentAt`. Team 17 **chọn cách của Squad 4** (đề xuất đưa vào contract): chủ phòng xét hủy theo luật hủy ghi trong báo giá của mình, dựa vào `requestedAt`. Hiện phần 2 mục 8 ghi CP tự áp luật hủy trước khi gửi yêu cầu, và mục 3 ghi chủ phòng nhận mọi yêu cầu hủy của booking còn hiệu lực; Team 17 sửa cả hai cho phòng của squad khác: CP vẫn gửi yêu cầu hủy, chủ phòng quyết. Chủ phòng từ chối theo luật thì trả một mã từ chối mới, Team 17 đề xuất tên `CANCELLATION_NOT_ALLOWED`, là kết quả cuối, Relay chuyển nguyên cho CP (hiện contract chỉ có `BOOKING_ENDED` và `CancelResult` chỉ có `CANCELLED` hoặc `OUTCOME_UNKNOWN`). `requestedAt` thêm vào yêu cầu hủy của CP (phần 2) và yêu cầu hủy Relay chuyển cho chủ phòng (phần 3). Vì `requestedAt` do CP khai, Team 17 đề xuất Relay từ chối bằng `INVALID_REQUEST` giá trị muộn hơn lúc Relay nhận yêu cầu cộng dung sai lệch đồng hồ 5 giây (như phần 2 mục 4.3). Luật hủy cho phòng của PP Squad 9 (PP-API-08) không đổi |
| Cập nhật khi hoàn tiền đổi trạng thái | **Team 17 chọn** (đề xuất đưa vào contract): chủ phòng gửi Relay trên topic riêng khóa theo `orderId` (Squad 4 đề xuất tên `pms.reservation.payment.outcome`), vì khóa của `pms.reservation.outcome` là `pmsBookingId` và khoản trả chưa có lệnh tạo thì chưa có mã này. Vì `orderId` chỉ duy nhất trong phạm vi squad đặt đơn, tin này mang `requestingSquadCode`; để định tuyến và để kiểm đúng chủ phòng, Relay lưu một bản ghi từ lúc báo giá, và contract thêm `orderId` (cùng `replacesOrderId` tùy chọn) vào yêu cầu báo giá ở PMS-API-06 và PMS-API-12, hiện chưa có. Relay gửi CP trên `pms.booking.outcome` (đã khóa theo `orderId`) bằng loại `FUNDS_UPDATED` có sẵn ở CP-API-04: hoàn tiền `PENDING` sang `SUCCEEDED` hoặc `FAILED` kèm `failureReason`. Ở bảng `BookingOutcome` của phần 2 mục 9, contract hiện ghi `FUNDS_UPDATED` never sent, `pmsBookingId` luôn có, `status` chỉ null khi `FAILED` và `funds` luôn là `NONE`; Team 17 sửa các dòng đó cho `FUNDS_UPDATED`: `pmsBookingId` và `bookingId` có thể null, `funds` mang trạng thái hoàn tiền. Team 17 thêm **một** giá trị `funds.movement` mới, đề xuất tên `OWNER_REFUND`, cho mọi khoản chủ phòng hoàn qua cổng thanh toán (tự hoàn khoản chưa dùng, hoàn khi từ chối hoặc hủy). Giá trị này chỉ ở contract PMS, không có trong `FundsMovement` của contract Squad 9. Team 18 xem CP Squad 9 xử lý `FUNDS_UPDATED` theo cách đó được không, gồm cả giá trị mới và `bookingId` null |
| Địa chỉ quay về | Mỗi CP gửi Squad 4 danh sách địa chỉ gốc của `successUrl` và `cancelUrl` cho từng môi trường (test, production). Dev nhận mọi cổng `localhost` |

Squad 4 cũng đề xuất sự kiện `CAPTURED_HELD` cho mỗi khoản thu. Team 17 chưa nhận, vì Team 18 chưa yêu cầu.

## 6. Nhờ Team 18

1. Xác nhận hạn 27/12 để Team 18 ghi vào kế hoạch.
2. Cập nhật Decisions Log (K95) theo bảng ở mục 3, đặc biệt các điểm đã đổi chữ.
3. Cho Team 17 biết CP Squad 9 xử lý `FUNDS_UPDATED` cho hoàn tiền (mục 5) được không, gồm giá trị `funds.movement` mới và `bookingId` null; ghi `requestedAt` lúc nhận yêu cầu hủy của khách được không; và gửi Squad 4 danh sách địa chỉ quay về.
4. Cho Team 17 biết phần thanh toán có được miễn đóng băng 15/12 không (mục 2, dòng "Đóng băng v1.0").

Cảm ơn Team 18,
Team 17

## 🔗 Liên kết kiến thức
- [[technical-documents/external-systems/phase-3-owner-collected-decision/questions/16-team-18-questions|Tin 16 gửi Team 18]]
- [[technical-documents/external-systems/phase-3-owner-collected-decision/answers/20-team-18-answers|Team 18 trả lời tin 16]]
- [[technical-documents/external-systems/phase-3-owner-collected-decision/answers/22-team-20-answers|Team 20 trả lời tin 18]]
- [[technical-documents/external-systems/phase-3-owner-collected-decision/questions/17-team-19-questions|Tin 17 gửi Team 19]]
- [[technical-documents/external-systems/phase-3-owner-collected-decision/answers/21-team-19-answers|Team 19 trả lời tin 17]]
- [[technical-documents/external-systems/phase-4-payment-contract-details/questions/27-squad-4-questions|Tin gửi Squad 4 trả lời tin 23]]
