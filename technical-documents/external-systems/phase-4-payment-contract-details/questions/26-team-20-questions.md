---
tags: [technical-documents, external-systems, pms, pps]
aliases: [Tin gửi Team 20 về việc thêm của PP chủ phòng, orderId mới, hạn 27/12 và rating]
status: draft
created: 2026-12-13
updated: 2026-12-14
---
# Gửi Team 20: việc thêm của PP chủ phòng, `orderId` mới, hạn 27/12 và rating

> [!abstract] Tóm tắt
> Team 20 đã đồng ý `OWNER_COLLECTED` ở tin 22 khi biết bốn việc của tin 18. Sau đó Team 18 đề xuất thêm các luật cho phần thanh toán và Team 17 đã nhận, nên PP chủ phòng, gồm PP Squad 10, có thêm việc. Team 17 gửi Team 20 danh sách để Team 20 cho biết phần nào làm được. Team 17 đặt hạn 27/12 cho link Stripe của Squad 10 chạy với CP Squad 9, và hỏi Team 20 về việc rating chuyển sang gọi theo yêu cầu. Tin này cũng báo quyết định `orderId` mới cho mỗi báo giá, và ngày mới (16/12) cho bản yêu cầu Listing Publication. Đây là bản nháp, chưa gửi.

**Điều hướng:** ⬆ [[technical-documents/external-systems/phase-4-payment-contract-details/questions/00-index|Câu hỏi của Phase 4]]

Chào Team 20,

Cảm ơn Team 20 đã trả lời tin 18. Ở tin 22, Team 20 viết bốn việc (tạo phiên và link, xác minh đã trả, hoàn tiền, đóng phiên) "đã chốt trước M1", và điều Team 20 cần biết là proposal của Squad 4 có ảnh hưởng Team 20 không. **Có ảnh hưởng.** Sau tin 18, Team 18 đề xuất thêm các luật cho phần thanh toán và Team 17 đã nhận; các luật này đè lên PP chủ phòng, kể cả PP Squad 10. Team 17 gửi danh sách để Team 20 xem trước khi chúng vào contract. **Contract chưa sửa**; mọi điểm dưới đây là việc sẽ ghi vào contract, và các tên do Team 17 đặt (`replacesOrderId`, `CANCELLATION_NOT_ALLOWED`) cùng hai mã Squad 4 đề xuất mà Team 17 nhận (`INVALID_REQUEST`, `QUOTE_SUPERSEDED`) là đề xuất. Team 20 đã xin (12/12) một bản tổng hợp các yêu cầu trong repo `pms-master`; Team 17 sẽ gộp phần việc của PP chủ phòng thành bản đó khi phần thanh toán của contract được merge.

## 1. Việc thêm của PP chủ phòng

| Việc | Cụ thể |
|---|---|
| Tự hoàn tiền | Sau khi quote hết hạn cộng 5 phút (hoặc 5 phút sau lúc trả, nếu trả muộn hơn), mọi khoản đã trả vào phiên của một `orderId` mà PP không giữ booking nào thì PP hoàn đủ. Lệnh tạo đến sau đó bị từ chối kèm `refunded = true` |
| Hoàn tiền và tạo booking không cùng xảy ra | Với một `orderId`, hoàn tiền và tạo booking loại trừ nhau, kể cả với lệnh tạo đang chạy dở. Contract chỉ quy định kết quả, PP chọn cách làm |
| `keyClosed` | Khi PP từ chối một lệnh tạo mà chắc chắn không bao giờ tạo booking cho `orderId` đó (đã hoàn tiền, hoặc khách chưa trả và phiên đã đóng), lời từ chối mang `keyClosed = true`. PP lưu khóa đã đóng lâu dài. Đây cũng là điểm còn mở ở contract phần 3, mục 14.2 (M1 Team 20 không lưu lời từ chối riêng). **Lưu ý:** Team 20 đã xác nhận hạn một giờ K93 ("we can do this", 12/12), theo đó PP không gửi `keyClosed`. K93 và PR #13 sẽ không còn dùng: luật `keyClosed` này thay chúng, nên PP Squad 10 phải gửi `keyClosed`. Nếu PP chưa gửi được `keyClosed`: đơn đã trả vẫn kết thúc nhờ tin báo hoàn khoản chưa dùng (dòng dưới), còn đơn chưa trả thì treo ở `OUTCOME_UNKNOWN` vì Relay chỉ đối soát tiếp |
| Outcome hoàn tiền | PP gửi một outcome mỗi khi trạng thái hoàn tiền của một `orderId` đổi, kể cả lần tự hoàn, trên một topic riêng khóa theo `orderId`, kèm `requestingSquadCode` vì `orderId` chỉ duy nhất trong phạm vi squad đặt đơn. Tin báo hoàn **khoản chưa dùng** (không có booking nào được giữ) là kết quả cuối của lệnh tạo; tin hoàn một phần hoặc hoàn vì hủy booking đã tạo thì không. Khi hoàn lỗi thì PP tự thử lại; quá 24 giờ vẫn lỗi thì PP liên hệ khách và báo theo quy trình yêu cầu trong issue của `pms-master` |
| Kiểm khi nhận lệnh tạo | PP xác minh với cổng lúc nhận lệnh tạo, không chỉ dựa vào webhook; lệnh tạo gửi sau khi khách về `successUrl` không bị từ chối "chưa trả" nếu khách đã trả. Chỉ bật cách trả xác nhận ngay |
| Hoàn tiền khi khách không hủy | Luật khi PP từ chối hoặc lễ tân hủy nằm trong luật hủy gửi kèm báo giá. Nếu contract có lệnh hủy do PMS gửi thì lệnh đó luôn hoàn đủ; hiện contract không có lệnh này và Team 17 không đưa vào, nên đây là điều kiện, chưa phải việc phải làm |
| Dữ liệu khách | PP xóa dữ liệu khách của mọi lệnh tạo mà PP từ chối, ngay khi trả lời |
| Mã lỗi và định nghĩa | PP chủ phòng phát các mã sau khi contract cập nhật: `INVALID_REQUEST` (mã đầu vào chung mới, không thử lại); `QUOTE_EXPIRED` có `details.reason = UNUSED_PAYMENT_RECOVERED` khi lệnh tạo khớp đơn mà PP đã hoàn khoản chưa dùng; `PAYMENT_NOT_COMPLETED` cho phiên đã kết thúc mà chưa trả; `QUOTE_MISMATCH` mở rộng cho tên khách, phiên hoặc đơn gắn với báo giá khác. Hai định nghĩa cũ đổi: `QUOTE_EXPIRED` không còn theo `payment.capturedAt`, và trường `capturedAt` bị bỏ |
| Tên miền thanh toán | Trang thanh toán phải nằm trong danh sách tên miền của squad (Stripe Checkout cho Squad 10) |
| `successUrl` và `cancelUrl` | Ở môi trường dev, PP nhận mọi port của `localhost` |

PP Squad 9 cũng là PP chủ phòng và làm các việc tương tự (dùng PayPal).

**Việc thứ mười một: xét hủy theo luật của PP.** Khách của squad khác hủy booking thì PP chủ phòng quyết theo luật hủy ghi trong báo giá của mình, dựa vào `requestedAt` (UTC) trong yêu cầu hủy, tức giờ CP nhận yêu cầu hủy của khách, không dựa vào `sentAt`. Ví dụ **của Squad 4** (luật của Squad 4 cho booking đã `CONFIRMED`): giờ nhận phòng là 14:00 theo giờ chi nhánh, yêu cầu CP nhận lúc 13:59 vẫn được hủy dù tới PP lúc 14:01, yêu cầu từ đúng 14:00 thì từ chối. Luật của PP Squad 10 do Team 20 viết trong `cancellationPolicy` của báo giá; contract hiện xét hủy theo ngày `checkIn`, không theo giờ. Hiện contract ghi CP tự áp luật trước khi gửi (phần 2 mục 8) và chủ phòng nhận mọi yêu cầu hủy (mục 3); Team 17 đổi cho phòng của squad khác thành CP gửi yêu cầu và chủ phòng quyết. Khi từ chối theo luật, PP trả mã mới `CANCELLATION_NOT_ALLOWED` (đề xuất), là kết quả cuối. Hiện contract chỉ có `BOOKING_ENDED`.

## 2. `orderId` mới cho mỗi báo giá

Khi khách đổi ngày, phòng hoặc số khách, hoặc xin giá lại sau khi báo giá cũ hết hạn, CP dùng **`orderId` mới** cho báo giá mới. Yêu cầu báo giá mới có thêm một trường tùy chọn báo mã đơn bị thay (Team 17 đề xuất tên `replacesOrderId`). Ở tin 22, Team 20 viết sẽ làm theo Team 19 về số khách. Điểm này thì Team 19 và Team 17 chọn khác nhau: Team 19 đề xuất giữ `orderId` và thay báo giá, Team 18 và Squad 4 chọn mã mới. Team 17 chọn mã mới vì mỗi `orderId` cần gắn với đúng một phiên và một mức giá, để luật hoàn tiền và tạo booking loại trừ nhau theo `orderId` rõ ràng, và khoản trả muộn trên link cũ không lệch số tiền với báo giá mới.

| Việc của PP chủ phòng | Cụ thể |
|---|---|
| Một báo giá và một phiên cho mỗi đơn | Với cùng CP và `orderId`, PP chỉ cấp tối đa một báo giá thành công kèm một phiên thanh toán. Gửi lại đúng yêu cầu cũ thì trả lại cùng báo giá, hạn, link và `paymentSessionId`. Yêu cầu báo giá khác dưới cùng `orderId` bị từ chối bằng `QUOTE_MISMATCH` (mã có sẵn, hiện chỉ dùng ở lúc tạo booking; Team 17 đề xuất thêm hai thao tác báo giá và mở rộng cho đơn gắn với báo giá khác). Yêu cầu báo giá ở PMS-API-12 hiện chưa có `orderId`; contract thêm `orderId` và `replacesOrderId` tùy chọn |
| Đóng phiên của đơn cũ | Khi nhận `replacesOrderId`, PP đóng phiên của đơn bị thay nếu cổng thanh toán cho phép. Đóng không được thì không coi là lỗi |
| Lệnh tạo cho đơn bị thay | CP không gửi lệnh tạo cho đơn đã bị thay. Nếu lệnh vẫn đến, PP từ chối bằng `QUOTE_SUPERSEDED` (mã dự kiến thêm vào contract) |
| Khoản trả vào đơn cũ | Khách có thể trả nhầm trên link cũ. Nếu khoản đó không có lệnh tạo nào dùng được thì PP hoàn đủ theo luật tự hoàn 5 phút ở mục 1. Khoản này không ảnh hưởng đơn mới |

**Đóng phiên khi báo giá hết hạn.** Ở tin 22, Team 20 nhận việc đóng phiên. Team 17 làm rõ: đóng phiên khi hết hạn là cố gắng hết sức, không bắt buộc thành công. Phần bắt buộc là khoản trả sau `expiresAt` bị từ chối bằng `QUOTE_EXPIRED` và hoàn đủ. Squad 4 nói với Stripe thì phải gọi API đóng phiên của Stripe, vì hạn tự động tối thiểu của Stripe dài hơn hạn báo giá. Team 17 chưa kiểm số liệu này; nhờ Team 20 kiểm với tài khoản Stripe của mình.

## 3. Hạn

Team 17 đặt hạn **27/12/2026** để link Stripe của PP Squad 10 chạy với CP Squad 9. Nếu tới hạn chưa xong thì CP Squad 9 demo phần đặt phòng Squad 10 bằng mock. 27/12 là Chủ nhật; nếu Team 20 muốn đổi ngày thì nói ở câu 2 mục 5.

## 4. Rating

Team 17 đề xuất rating theo yêu cầu cho cả ba squad: PP gửi `pms.rating.request` và đọc `pms.rating.response`, chờ 5 giây và gửi lại tối đa hai lần cùng `correlationId`, thay cho việc PMS đẩy bản tóm tắt xuống PP. PP bỏ bản tóm tắt đã lưu (`Rating Snapshot`). Team 18 đã nhận tên hai chặng và Team 19 đã đồng ý các điểm rating; phần 3 mục 14 điểm 4 vẫn chờ Squad 10 xác nhận, và chưa ai hỏi Team 20 về điểm này, nên Team 17 hỏi ở đây.

## 5. Việc nhờ Team 20 trả lời

1. Trong mười một việc ở mục 1 (mười dòng của bảng và việc xét hủy), việc nào Team 20 làm được trước 27/12? Việc nào cần giảm, hoặc cần Team 17 bàn lại?
2. Hạn 27/12 có được không? Nếu không, ngày nào Team 20 làm được?
3. Chuyển rating sang gọi theo yêu cầu có vấn đề gì với PP Squad 10 không?
4. Câu "chia việc" ở tin 13: Team 20 cần Team 17 hỗ trợ phần nào của hệ thống publishing? Team 17 cần biết cụ thể để sắp xếp.
5. Việc nào ở bảng mục 2 (`orderId` mới) Team 20 chưa làm được? Tên trường `replacesOrderId` có ổn không, hay Team 20 muốn tên khác?

Nhờ Team 20 trả lời trước buổi họp squad 16/12/2026, cùng hạn với Team 19 cho câu hỏi `orderId`.

## 6. Bản yêu cầu Listing Publication

Team 17 đã hẹn gửi bản yêu cầu cuối cho Listing Publication trước 15/12 ở tin 18. Team 17 chuyển sang gửi sau khi sửa xong phần 3 của contract, vì bản yêu cầu lấy trực tiếp từ đó. **Ngày gửi mới: 16/12/2026**. Nội dung không đổi: mốc rút `WITHDRAWN` ở v2, lệnh đăng v1 đến muộn bị `STALE_LISTING_VERSION`, cách dùng lại ID khi đăng v3, và kiểm chủ phòng trước khi so version.

Cảm ơn Team 20,
Team 17

## 🔗 Liên kết kiến thức
- [[technical-documents/external-systems/phase-3-owner-collected-decision/questions/18-team-20-questions|Tin 18 gửi Team 20]]
- [[technical-documents/external-systems/phase-3-owner-collected-decision/answers/22-team-20-answers|Team 20 trả lời tin 18]]
- [[technical-documents/external-systems/phase-3-owner-collected-decision/answers/20-team-18-answers|Team 18 trả lời tin 16]]
- [[technical-documents/external-systems/phase-4-payment-contract-details/questions/24-team-18-questions|Tin gửi Team 18 trả lời tin 20]]
- [[technical-documents/external-systems/phase-3-owner-collected-decision/answers/21-team-19-answers|Team 19 trả lời tin 17]]
- [[technical-documents/external-systems/phase-4-payment-contract-details/questions/25-team-19-questions|Tin gửi Team 19 trả lời tin 21]]
