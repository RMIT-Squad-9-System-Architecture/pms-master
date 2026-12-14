---
tags: [technical-documents, external-systems, pms, cps]
aliases: [Team 19 trả lời Team 17 về tin 25]
status: draft
created: 2026-12-14
updated: 2026-12-14
---
# Team 19 trả lời Team 17 về tin 25

## 1. Cấp `orderId` mới khi đổi báo giá

**Có.** Team 19 từng đề xuất giữ `orderId` khi đổi báo giá. Về kỹ thuật, CP có thể cấp `orderId` mới trên PMS cho mỗi báo giá mới mà vẫn theo dõi cùng một lượt đặt. Khi thay báo giá, CP gửi mã cũ trong `replacesOrderId`. Khi gửi lại cùng yêu cầu hoặc tạo booking, CP dùng đúng `orderId` của báo giá tương ứng.

Nếu khách mở hai tab, thao tác thay đơn và thao tác gửi lệnh tạo booking cho đơn cũ phải loại trừ nhau. Khi đơn đã bị thay, quay lại từ link cũ không được tạo booking. Khách phải chấp nhận lại giá mới.

**CP chỉ mở thanh toán mới khi đã xác nhận link cũ không còn dùng được và đơn cũ chưa thu tiền.** Nếu khách đang trả, đã trả hoặc chưa rõ kết quả, CP giữ đơn cũ để tra soát. Nếu link cũ vẫn thu được tiền sau khi đơn đã bị thay, chủ phòng cần hoàn đủ khi xác nhận đơn cũ không thể tạo booking nữa. Khoản này không ảnh hưởng đơn mới.

## 2. Rating Sharing hỏi CP nguồn bằng message nào?

**Team 19 đề xuất dùng `pms.rating.summaries` để lấy điểm tổng hợp.** `pms.rating.reviews` chỉ dùng để lấy nội dung review.

| Chiều | Topic và message | Dữ liệu |
|---|---|---|
| PMS gửi CP nguồn | `pms.rating.summaries.request` · `RatingSummariesRequest` | `providerIds` gồm 1–100 mã provider |
| CP nguồn trả PMS | `pms.rating.summaries.response` · `RatingSummaries` | Mỗi dòng trong `items` có `providerId`, `overallAverage`, `reviewCount`, `asOf` |

Đề xuất dùng cùng `correlationId` cho hai chiều, không cần khóa Kafka riêng cho cả lô. PMS ghép từng dòng theo `(providerId, partnerSquadCode)`. Chỉ cần thêm `partnerSquadCode` một lần trong phản hồi nếu PMS chưa xác định được CP nguồn từ kênh trả lời.

**Team 19 đề xuất** mỗi CP tính điểm từ review của khách mình và PMS hỏi lại CP nguồn khi cần bản tóm tắt còn thiếu hoặc đã quá hạn. Team 18 và Team 19 chưa chốt CP nào tính từng dòng, thời điểm hỏi lại, thời hạn hiển thị bản cũ và cách trả kết quả khi một nguồn lỗi. Lỗi nguồn không có nghĩa là 0 review.

## 3. Năm việc mới của CP Squad 10

**Cả năm đều khả thi về thiết kế.** Để áp dụng `OWNER_COLLECTED`, cần cập nhật contract, bổ sung xử lý ở CP và kiểm thử liên squad.

| Việc | Phản hồi của Team 19 |
|---|---|
| 1. `keyClosed` | Có thể xử lý từ chối dứt điểm theo mục 4 dưới đây. |
| 2. Hạn gửi lệnh tạo | Lần đầu gửi chậm nhất `expiresAt + 3 phút`. Các lần gửi lại vẫn tiếp tục. Chủ phòng tự hoàn khoản chưa dùng 5 phút sau mốc muộn hơn giữa lúc trả tiền và `expiresAt`. |
| 3. Địa chỉ quay về | CP có thể gửi `successUrl` và `cancelUrl` khi xin giá. Chỉ môi trường dev cho phép mọi cổng `localhost`. Team 19 chưa xác nhận địa chỉ HTTPS cho test, demo và production. |
| 4. `FUNDS_UPDATED` | **Có thể xử lý cả khi `bookingId` và `pmsBookingId` đều null** nhờ đối chiếu theo squad đặt phòng và `orderId`. Cần bổ sung xử lý `FUNDS_UPDATED` với `funds.movement = OWNER_REFUND` trên `pms.booking.outcome`. |
| 5. `paymentUrl` | Chỉ chuyển khách đến URL HTTPS có tên miền khớp chính xác với danh sách cho phép của chủ phòng theo môi trường. |

**Hoàn tiền.** CP cần số tiền, loại tiền, trạng thái (`PENDING`, `SUCCEEDED`, `FAILED`) và mã `failureReason` khi lỗi. CP bỏ qua tin trùng theo `outcomeId` và chỉ cập nhật khi nhận được `version` mới hơn của cùng đơn. Để làm được việc này, Relay cần chuyển nguyên `version` do chủ phòng cấp. Chủ phòng hoàn tiền, CP chỉ cập nhật kết quả.

**Hủy phòng.** Backend CP có thể ghi `requestedAt` theo UTC lúc nhận yêu cầu, giữ nguyên khi gửi lại và để chủ phòng xét theo báo giá. Có thể áp dụng `INVALID_REQUEST` nếu `requestedAt` muộn hơn lúc Relay nhận yêu cầu trên 5 giây. `CANCELLATION_NOT_ALLOWED` là từ chối cuối cùng.

**Mã lỗi.** CP không thử lại `INVALID_REQUEST` với cùng dữ liệu, dừng tạo booking cho `QUOTE_SUPERSEDED` và có thể xử lý `QUOTE_MISMATCH` ngay khi xin giá.

## 4. Thay mốc một giờ của K93 và đóng PR #13

Về kỹ thuật, hai luật dưới đây có thể thay mốc một giờ của K93 cho `OWNER_COLLECTED`. **Team 19 chưa xác nhận việc đóng PR #13.** Bên mình đề xuất chỉ xem xét đóng PR sau khi cả hai luật được gộp vào contract thanh toán.

1. `keyClosed = true` xác nhận chủ phòng đã từ chối dứt điểm và không thể tạo booking muộn.
2. Khi chủ phòng đã hoàn đủ khoản chưa dùng (`SUCCEEDED`, `reason = UNUSED_PAYMENT_RECOVERED`) và không thể tạo booking muộn, Relay kết thúc lệnh tạo bằng `FAILED` với `failureCode = NOT_CREATED`.

Hoàn một phần, hoàn do hủy booking, đang hoàn hoặc hoàn lỗi đều không kết thúc lệnh tạo. Nếu chủ phòng im lặng hoặc chỉ trả “không tìm thấy”, CP giữ `OUTCOME_UNKNOWN`, không tự hoàn tiền và để Relay tiếp tục đối soát.

Cảm ơn,  
Team 19 · Customer Portal, Squad 10