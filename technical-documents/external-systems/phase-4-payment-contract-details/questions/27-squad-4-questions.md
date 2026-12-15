---
tags: [technical-documents, external-systems, pms, pps]
aliases: [Tin gửi Squad 4 trả lời tin 23]
status: draft
created: 2026-12-14
updated: 2026-12-14
---
# Gửi Squad 4: Team 17 trả lời bản nháp thanh toán (tin 23)

> [!abstract] Tóm tắt
> Team 17 trả lời bản nháp thanh toán của Squad 4 (file 23), kèm luật `keyClosed` Squad 4 chưa có và các việc của chủ phòng mà Team 17 đã nhận từ Team 18. Team 17 giữ việc chủ phòng đóng phiên khi báo giá hết hạn ở mức cố gắng hết sức, còn luật đối soát của Squad 4 là phần bắt buộc, và đổi mốc tự hoàn từ 1 phút sang 5 phút. Khi đổi báo giá, CP dùng `orderId` mới và báo mã đơn bị thay. Team 17 nhận các mã lỗi, đăng ký địa chỉ quay về và topic riêng cho cập nhật hoàn tiền, nhận `requestedAt`, và chưa nhận `CAPTURED_HELD`. Đây là bản nháp, chưa gửi.

**Điều hướng:** ⬆ [[technical-documents/external-systems/phase-4-payment-contract-details/questions/00-index|Câu hỏi của Phase 4]]

Chào Squad 4,

Cảm ơn bản nháp thanh toán ở tin 23. **Contract và PR #12 chưa sửa**; mọi điểm dưới đây là đề xuất của Team 17 cho tới khi ba squad xác nhận. Team 20 chưa trả lời phần này. **Hai điểm có thể đổi sau buổi họp squad 16/12:** `orderId` mới cho mỗi báo giá (Team 19 muốn giữ mã, Team 20 chưa trả lời) và việc dùng `FUNDS_UPDATED` cho cập nhật hoàn tiền (Team 18 và Team 19 chưa xác nhận CP xử lý được). Đến khi hai điểm này rõ, Squad 4 nên viết các đoạn liên quan theo hướng đã nêu và dễ sửa, không đóng bản soạn cuối. Team 17 sẽ báo Squad 4 kết quả ngay sau buổi họp.

## 1. Bốn điểm ảnh hưởng nhiều chỗ trong bản nháp

| Điểm | Quyết định của Team 17 |
|---|---|
| Đóng phiên khi báo giá hết hạn (mục 3.1) | **Giữ, ở hai tầng.** Bắt buộc: khoản trả sau `expiresAt` bị từ chối bằng `QUOTE_EXPIRED` và hoàn đủ, đúng luật đối soát của Squad 4. Cố gắng hết sức: chủ phòng đóng link khi hết hạn nếu cổng thanh toán cho phép; đóng không được thì không coi là lỗi. Với Squad 4 là gọi API đóng phiên của Stripe. Với PP Squad 9 là không capture sau `expiresAt`, vì theo tài liệu PayPal mà Team 17 đã đọc thì PayPal không có API hủy order (Team 17 sẽ gửi liên kết tài liệu và chưa kiểm hạn hết hạn của order PayPal) |
| Mốc tự hoàn (mục 3.6) | **5 phút** sau mốc muộn hơn của lúc trả và `expiresAt`, không phải 60 giây. Lần gửi đầu của lệnh tạo không đi sau `expiresAt` cộng 3 phút, và chủ phòng còn được tạo booking tới `sentAt` cộng 35 giây (khoảng giây 79 của chuỗi gửi lại, vì các lần gửi lại của lần đó vẫn chạy). Cộng lại khoảng 4 phút 19 giây. Mốc 1 phút đã dùng từ các tin trước; Team 18 chỉ ra nó quá ngắn và Team 17 đã nhận mốc 5 phút |
| Đổi báo giá của cùng một lượt đặt (mục 3.3) | **`orderId` mới cho mỗi báo giá mới**, kèm một trường tùy chọn trong yêu cầu báo giá báo mã đơn bị thay (Team 17 đề xuất tên `replacesOrderId`). Chủ phòng nhận trường này thì đóng link của đơn cũ theo cách cố gắng hết sức ở trên. Một `orderId` có đúng một báo giá thành công và một phiên, như bản nháp của Squad 4. Yêu cầu báo giá hiện chưa có `orderId`; contract thêm `orderId` và `replacesOrderId` vào PMS-API-06 và PMS-API-12. Team 19 muốn giữ mã; Team 18 và Squad 4 đã theo hướng mã mới, nên Team 17 chọn hướng này và báo Team 19 |
| Lời từ chối dứt điểm (`keyClosed`) | Bản nháp của Squad 4 chưa có, và phần 2 mục 7 của contract hiện miễn Squad 4 khỏi `keyClosed`. Luật mới thay miễn trừ đó. Khi chủ phòng từ chối một lệnh tạo mà chắc chắn không bao giờ tạo booking cho `orderId` đó (đã hoàn tiền, hoặc khách chưa trả và phiên đã đóng), lời từ chối mang `error.details.keyClosed = true`. Tin chủ phòng báo đã hoàn **khoản chưa dùng** (không có booking nào được giữ, `reason = UNUSED_PAYMENT_RECOVERED`) là kết quả cuối, nên Relay kết thúc lệnh tạo bằng `FAILED`, `failureCode` `NOT_CREATED`; tin hoàn một phần, hoặc hoàn vì hủy booking đã tạo, không làm vậy. Lời trả "không tìm thấy" trần hoặc im lặng vẫn là `OUTCOME_UNKNOWN`, và Relay tiếp tục đối soát. Luật này thay hạn một giờ K93 (Team 18 đề xuất ở PR #13); PR #13 sẽ đóng nên không còn dùng. Mục 2.3 của Squad 4 cần thêm `keyClosed` vào mọi lời từ chối dứt điểm, không chỉ lời từ chối sau thu tiền: cả phiên chưa trả đã đóng, và lời trả cho lệnh hủy đến trước lệnh tạo |

Hệ quả: phần soạn ở mục 2 và 3.1, 3.3, 3.6 đổi theo bốn dòng trên. Khi đối soát thắng, mốc đối soát trong ví dụ của mục 3.6 là `max(paid_at, expiresAt)` cộng 5 phút, tức 09:20:01 thay cho 09:16:01. Lệnh tạo lúc 09:20:02 trong ví dụ đó chỉ còn là lần Relay gửi lại khi đối soát, vì CP không gửi lệnh mới sau `expiresAt` cộng 3 phút (09:18:01). Các ví dụ có giờ cụ thể cần tính lại.

## 2. Mã lỗi và số khách (mục 1 và mục 2.3)

| Điểm | Quyết định của Team 17 |
|---|---|
| Mở rộng `QUOTE_MISMATCH` cho tên khách, phiên thanh toán hoặc đơn gắn với báo giá khác | Nhận |
| `INVALID_REQUEST` cho URL không hợp lệ, thiếu trường bắt buộc, số khách sai định dạng, sai mode | Nhận làm mã mới, `retryable = false`. Contract hiện chỉ có mã riêng lẻ (`INVALID_DATE_RANGE`, `INVALID_QUANTITY`), không có mã chung |
| `QUOTE_MISMATCH` ở bước báo giá | Mã này hiện chỉ dùng ở lúc tạo booking (PMS-API-07, PMS-API-13). Team 17 đề xuất thêm PMS-API-06 và PMS-API-12 vào các thao tác của mã, để yêu cầu báo giá khác dưới cùng `orderId` bị từ chối bằng mã này |
| Phiên đã kết thúc mà chưa thanh toán | Dùng `PAYMENT_NOT_COMPLETED` đã có, định nghĩa lại theo điểm 8 của Team 18, không dùng `INVALID_REQUEST` |
| `PAYMENT_MISMATCH` | Giữ tên `PAYMENT_AMOUNT_MISMATCH` của contract hiện tại, chỉ sửa định nghĩa. Nếu Squad 4 muốn đổi tên thì báo lại |
| `QUOTE_SUPERSEDED` | Nhận làm mã mới |
| `QUOTE_EXPIRED` kèm `details.reason = UNUSED_PAYMENT_RECOVERED` | Nhận. Contract hiện định nghĩa `QUOTE_EXPIRED` theo `payment.capturedAt` sau `expiresAt`; Team 17 viết lại theo kết quả (khoản trả sau hạn hoặc khoản chưa dùng đã được đối soát) |

## 3. Bảy câu hỏi

1. **3.1, đóng phiên.** Xem mục 1. Hai ví dụ giờ trả (09:15:00 đúng hạn, 09:15:01 trễ) giữ nguyên.
2. **3.2, hai địa chỉ quay về.** Nhận `successUrl`, `cancelUrl`, luật hai đích khác nhau và bảng ví dụ. Một điều chỉnh: ở môi trường dev Team 17 đã hứa với Team 18 là nhận mọi cổng của `localhost`, kể cả `http`, nên luật "chỉ `https`" của mục 3.7 chỉ áp dụng cho test và production.
3. **3.3, một mã tham chiếu.** Nhận `paymentSessionId` là UUID do chủ phòng cấp. Phần "đổi đơn" theo mục 1: bảng bốn tình huống dùng được, chỉ thêm `replacesOrderId` ở dòng "khách đổi ngày, phòng, số khách" và ở dòng "báo giá hết hạn" (khi cần thanh toán lại, CP cấp `orderId` mới kèm `replacesOrderId`). Nghĩa vụ "chỉ một thao tác thắng giữa thay đơn và gửi lệnh tạo cho đơn cũ" thuộc CP; Team 17 đã chuyển cho Team 18 và Team 19.
4. **3.4, hoàn tiền và cập nhật thanh toán.**
   - Nhận `refund` với `amount`, `status`, `version` và bộ đếm `version` dùng chung. Nhận Relay chuyển cập nhật theo CP và `orderId` kể cả khi chưa có `pmsBookingId` hoặc Relay đã báo `FAILED`, và nhận kết quả booking đến trước cập nhật tiền.
   - **Topic và khóa: Team 17 chọn topic riêng của Squad 4 (tên `pms.reservation.payment.outcome`) và đặt khóa theo `orderId`; khóa này là Team 17 thêm, Squad 4 chưa đề xuất.** Chủ phòng gửi Relay cập nhật hoàn tiền trên topic đó, vì khóa của `pms.reservation.outcome` là `pmsBookingId` và khoản trả chưa có lệnh tạo thì chưa có mã này. Phần 3, mục 4.2 thêm topic này và quyền truy cập, và mục 4.1 thêm kiểu tin. Team 17 nhận tên `PartnerPaymentOutcomeChanged` và trường `paymentStatus` của Squad 4 làm tên kiểu tin và tên trường, trừ khi Squad 4 muốn đổi. Ba điều chỉnh:
     1. `orderId` chỉ duy nhất cùng với `squadCode` của bên đặt (phần 2), và trên topic do chủ phòng gửi thì `squadCode` ở envelope là của chủ phòng (phần 3 mục 4.1). Payload JSON của Squad 4 chưa có squad của bên đặt, nên cần thêm `requestingSquadCode`.
     2. Yêu cầu báo giá hiện chưa có `orderId` (PMS-API-06, PMS-API-12). Contract thêm `orderId` và `replacesOrderId`, và Relay lưu một bản ghi từ lúc báo giá để định tuyến và để kiểm tin hoàn tiền đến từ đúng chủ phòng của đơn.
     3. Chặng Relay gửi CP dùng loại `FUNDS_UPDATED` có sẵn (CP-API-04), với trạng thái hoàn tiền `PENDING`, `SUCCEEDED`, `FAILED`. Squad 4 gửi `REFUND_PENDING`, `REFUNDED`, `REFUND_FAILED` kèm `version` như bản nháp, và Relay ánh xạ sang ba trạng thái đó. Payload JSON của Squad 4 chưa có trường `reason`; Team 17 nhờ Squad 4 thêm `reason`, vì luật "hoàn khoản chưa dùng là kết quả cuối" ở mục 1 chỉ áp dụng khi tin mang `reason = UNUSED_PAYMENT_RECOVERED`. Team 17 sửa các dòng ở phần 2 mục 9 đang ghi `FUNDS_UPDATED` never sent, `pmsBookingId` luôn có, `status` chỉ null khi `FAILED` và `funds` luôn là `NONE`, cho loại này. Có **một** giá trị `funds.movement` mới, đề xuất tên `OWNER_REFUND`, cho mọi khoản chủ phòng hoàn qua cổng thanh toán. Team 17 chưa kiểm cách hai CP xử lý `FUNDS_UPDATED` với `bookingId` null và giá trị mới này; Team 17 đang hỏi Team 18 và Team 19.
   - **`CAPTURED_HELD`: chưa nhận.** Team 18 và Team 19 chưa yêu cầu, và nó thêm một message cho mỗi khoản thu của mọi PP. Squad 4 cho Team 17 biết CP cần nó để làm gì thì Team 17 xét lại.
5. **3.5, luật hủy.** Nhận `payload.cancellationPolicy`. `requestedAt`: Team 17 nhận cách của Squad 4. Chủ phòng xét hủy theo luật hủy ghi trong báo giá, dựa vào `requestedAt` (UTC) do backend CP ghi lúc nhận yêu cầu hủy của khách. Contract hiện ghi CP tự áp luật hủy trước khi gửi (phần 2, mục 8) và chủ phòng nhận mọi yêu cầu hủy (mục 3); Team 17 sửa cả hai cho phòng của squad khác thành CP gửi yêu cầu hủy và chủ phòng quyết. Khi từ chối theo luật, PP trả mã mới `CANCELLATION_NOT_ALLOWED` (đề xuất của Team 17), là kết quả cuối, Relay chuyển nguyên cho CP; hiện contract chỉ có `BOOKING_ENDED` và `CancelResult` chỉ có `CANCELLED` hoặc `OUTCOME_UNKNOWN`. `requestedAt` thêm vào yêu cầu hủy của CP (phần 2) và yêu cầu hủy Relay chuyển cho chủ phòng (phần 3). Relay giữ nguyên giá trị khi chuyển, gửi lại hoặc đối soát, và, vì CP tự khai giá trị này, Team 17 đề xuất Relay từ chối bằng `INVALID_REQUEST` giá trị muộn hơn lúc Relay nhận yêu cầu cộng dung sai lệch đồng hồ 5 giây (như phần 2 mục 4.3). Câu "nếu Relay tự hủy booking xuất hiện muộn và khách chưa yêu cầu hủy, Relay dùng thời điểm quyết định hủy lần đầu" chỉ áp dụng nếu contract có lệnh hủy do Relay tự gửi. Contract hiện không có lệnh này (phần 2 mục 7 ghi bên yêu cầu không tự hủy, K84; `cancelledBy` chỉ có `CUSTOMER` và `RECEPTIONIST`); Team 17 không đưa lệnh này vào contract.
6. **3.6, lệnh tạo đến sau khi PP đã xử lý khoản chưa dùng.** Nhận luật, thay mốc 60 giây bằng 5 phút. Nhận việc mở rộng nghĩa của `QUOTE_EXPIRED` ở mục 2. Một điều không nhận: đoạn cuối của mục 3.6 viết "nếu lệnh đã tới PP và phát hiện booking được tạo muộn, Relay gửi hủy; PP áp dụng luật hủy của booking và chỉ hoàn tiền nếu hủy thành công". Contract hiện không có lệnh hủy do Relay tự gửi (xem mục 3.5), và Team 17 đã nhận với Team 18 rằng nếu có lệnh hủy do PMS gửi thì lệnh đó luôn hoàn đủ, vì khách không hủy gì. Nhờ Squad 4 bỏ câu đó hoặc ghi lại theo điều kiện này.
7. **3.7, đăng ký địa chỉ quay về.** Nhận. Team 17 chuyển đề nghị cho Team 18, Team 19 và Team 20: mỗi CP gửi Squad 4 danh sách địa chỉ gốc cho từng môi trường. Danh sách chung theo từng squad và môi trường cũng nằm trong contract, gồm tên miền thanh toán của PayPal cho PP Squad 9.

## 4. Chỗ phần soạn cần viết lại cho cả ba squad

Phần soạn dùng Stripe làm ví dụ, còn PP Squad 9 dùng PayPal. Contract viết theo kết quả của khoản thanh toán (đã trả, đã hoàn, phiên hết hạn), không theo tên sự kiện của một cổng như `payment_intent.succeeded`. Riêng `paid_at`, Team 17 sẽ ghi định nghĩa theo từng cổng: Stripe theo `created` của sự kiện đã xác minh như tin 12. Với PayPal, lúc khách duyệt và lúc tiền được thu (capture) là hai thời điểm khác nhau, nên PP Squad 9 phải định nghĩa `paid_at` trước khi áp luật tự hoàn 5 phút; Team 17 ghi khi viết phần của PP Squad 9.

## 5. Việc của chủ phòng mà Team 17 đã nhận từ Team 18

Team 18 đề xuất các việc sau cho PP chủ phòng (tin 20) và Team 17 đã nhận. Bản nháp của Squad 4 chưa có, hoặc có chỗ ngược. Vì Squad 4 soạn chữ phần thanh toán, Team 17 nhờ Squad 4 đưa vào bản soạn.

| Việc | Điều Squad 4 cần làm |
|---|---|
| Hoàn tiền khi khách không phải người hủy | Nếu contract có lệnh hủy do PMS gửi (hiện không có, xem mục 3.5), lệnh đó luôn hoàn đủ. Sửa câu ngược ở cuối mục 3.6 của Squad 4. Luật khi chủ phòng từ chối hoặc lễ tân hủy nằm trong `cancellationPolicy` |
| Hoàn lỗi quá 24 giờ | PP tự thử lại; quá 24 giờ vẫn lỗi thì PP liên hệ khách và báo Team 17 theo quy trình có sẵn (yêu cầu trong issue của `pms-master`, không kèm dữ liệu đơn) |
| Kiểm khi nhận lệnh tạo | PP xác minh với cổng lúc nhận lệnh tạo, không chỉ dựa vào webhook; lệnh tạo sau `successUrl` không bị từ chối "chưa trả" nếu khách đã trả. Chỉ bật cách trả xác nhận ngay |
| Dữ liệu khách | PP xóa dữ liệu khách của mọi lệnh tạo mà PP từ chối, ngay khi trả lời |
| Tên miền thanh toán | Trang thanh toán (Stripe Checkout cho Squad 4) nằm trong danh sách tên miền của squad; danh sách theo từng squad và môi trường |

## 6. Các việc còn lại

| Việc | Trả lời của Team 17 |
|---|---|
| Đầu mối cập nhật yêu cầu báo giá, phản hồi hủy và outcome | Team 17 sửa contract phần 2 và phần 3. Squad 4 soạn ba message; Team 17 rà |
| Thời điểm đổi đồng bộ UUID và luật hủy | Cùng lúc merge phần thanh toán, mục tiêu trước 22/12 |
| Ngày Squad 4 giao bản soạn cuối | Đề nghị Squad 4 giao trước 18/12 để Team 17 rà kịp trước 22/12 |
| Địa chỉ Máy 5 và lịch broker | Team 17 trả lời riêng |
| PR bỏ `PARTNER_COLLECTED` và `DUE` | Team 17 đã mở PR #14 (https://github.com/RMIT-Squad-9-System-Architecture/pms-master/pull/14, ngày 14/12/2026); phần soạn của Squad 4 không còn nhắc tới chúng. PR #12 (Squad 4 vào PMS) sửa cùng các file nên sẽ có conflict, và plan mục 13 của PR #12 còn ghi `PARTNER_COLLECTED`; PR nào merge sau thì đổi mục 13 sang `OWNER_COLLECTED`. Team 17 đã hỏi Team 18 xem phần thanh toán còn lại có được miễn đóng băng v1.0 ở 15/12 không; Team 17 báo Squad 4 khi có câu trả lời |
| Danh sách người được xin phát lại outcome | Phần 2 mục 10 hiện có dòng `SQUAD-9` và `SQUAD-10`; Squad 4 thêm dòng của mình (một hoặc hai người) qua PR có thành viên Squad 4 duyệt |

Cảm ơn Squad 4,
Team 17

## 🔗 Liên kết kiến thức
- [[technical-documents/external-systems/phase-3-owner-collected-decision/questions/19-squad-4-questions|Tin 19 gửi Squad 4]]
- [[technical-documents/external-systems/phase-3-owner-collected-decision/answers/23-squad-4-answers|Squad 4 trả lời tin 19]]
- [[technical-documents/external-systems/phase-4-payment-contract-details/questions/24-team-18-questions|Tin gửi Team 18 trả lời tin 20]]
- [[technical-documents/external-systems/phase-3-owner-collected-decision/answers/21-team-19-answers|Team 19 trả lời tin 17]]
- [[technical-documents/external-systems/phase-4-payment-contract-details/questions/26-team-20-questions|Tin gửi Team 20]]
