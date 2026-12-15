---
tags: [technical-documents, external-systems, pms, pps]
aliases: [Tin gửi Team 18 trả lời tin 14]
status: sent
created: 2026-12-13
updated: 2026-12-13
---
# Gửi Team 18: Team 17 trả lời tin 14

> [!abstract] Tóm tắt
> Team 17 trả lời tám câu của Team 18 ở tin 14 và ghi lại hai quyết định: cả ba squad dùng `OWNER_COLLECTED` cho mọi booking qua PMS, và PP đóng phiên link khi quote hết hạn. Team 17 nhờ Team 18 xác nhận bốn điểm. Đã gửi ngày 2026-12-13.

**Điều hướng:** ⬆ [[technical-documents/external-systems/phase-3-owner-collected-decision/questions/00-index|Câu hỏi của Phase 3]]

Chào Team 18,

Cảm ơn tin 14. **Contract và PR #12 chưa sửa**; mọi điểm dưới đây vẫn là đề xuất cho tới khi cả ba squad xác nhận. Team 20 và Squad 4 chưa trả lời về mục 1.1.

## 1. Hai quyết định

1. **Cả ba squad dùng `OWNER_COLLECTED` cho mọi booking qua PMS**, kể cả giữa Squad 9 và Squad 10. Team 17, Team 18 và Team 19 cùng hướng này. Team 17 hỏi Team 20 (PP Squad 10) cùng lúc, vì họ phải thu và hoàn tiền cho phòng của mình. Nếu cả ba squad xác nhận, Team 17 sẽ đề xuất bỏ `PARTNER_COLLECTED` và phần đối soát `DUE` khỏi contract, và giữ trường `payment.mode` để mở rộng sau.
2. **PP đóng phiên link khi quote hết hạn.** Team 17 từng rút ý này ở tin 11 và nay lấy lại, vì Team 18 chỉ ra khách có thể trả trên tab Stripe cũ sau khi Relay đã lưu lời từ chối cuối. Quy tắc cho người trả muộn vẫn giữ để bắt các khoản trả rơi vào khe hở lúc đóng: `paid_at` sau `expiresAt` thì `QUOTE_EXPIRED` và hoàn đủ. Squad 4 chưa xác nhận làm được.

## 2. Trả lời tám câu

1. **Khách đã trả mà không quay về CP.** Giữ cả hai đường. Job của order-service gửi lệnh tạo kèm `paymentSessionId` khi quote hết hạn, trong vòng một phút. Nếu quá một phút, PP hoàn tiền theo luật của Squad 4 (một phút sau mốc muộn hơn của lúc trả và lúc quote hết hạn). Lệnh tạo đến sau khi PP đã hoàn thì bị từ chối kèm `refunded = true`. Team 19 cũng yêu cầu test ca hai việc trùng nhau, nên cần có test này.
2. **Khách quay về khi chưa trả rồi trả trên tab cũ.** Nhận cả ba đề xuất của Team 18: tách `successUrl` và `cancelUrl` (CP chỉ gửi lệnh tạo khi khách về qua `successUrl`), PP đóng phiên khi quote hết hạn (mục 1.2), và `expiresAt` của quote `OWNER_COLLECTED` bằng giờ hết hạn của phiên. Khoản trả vào phiên của một `orderId` đã đóng thì PP hoàn.
3. **Relay tự kết thúc `FAILED`, ai báo Squad 4 hoàn tiền.** Chia theo việc lệnh tạo đã tới PP chủ phòng chưa. Nếu **chưa tới** (`ROOM_NOT_FOUND`, `CANCELLED` trước khi Relay chuyển lệnh, và `DEADLINE_EXPIRED` khi Relay chưa chuyển), luật hoàn sau một phút ở câu 1 bao các ca này. Nếu **đã tới** nhưng PP không trả lời kịp (`DEADLINE_EXPIRED` sau khi chuyển, `NOT_CREATED_TIME_LIMIT` nếu PR #13 được nhận), booking có thể xuất hiện muộn: Relay xử lý bằng lệnh hủy theo luật hiện có và PP hoàn theo luật hủy của mình. Contract đổi câu "The requester refunds" thành "the owner refunds" cho `OWNER_COLLECTED`. Team 17 sẽ viết bảng từng ca khi sửa contract và nhờ Team 18 rà bảng đó.
4. **`paymentSessionId`.** CP lấy từ câu trả lời báo giá và lưu cùng quote, không lấy từ query của `returnUrl`, vì query sửa được. PP chủ phòng kiểm session đúng `orderId`, đúng quote, đúng số tiền và loại tiền, và mỗi `orderId` có đúng một session. Team 19 đề nghị giá trị đi qua PMS là mã tham chiếu riêng, không phải mã session gốc của Stripe. Team 17 chuyển ý này cho Squad 4 quyết.
5. **Trạng thái hoàn tiền và luật hủy.** Câu trả lời hủy, từ chối và outcome mang một đối tượng hoàn tiền gồm số tiền, loại tiền và trạng thái (đang hoàn, đã hoàn, hoàn lỗi). Báo giá mang luật hủy của chủ phòng để CP hiện cho khách trước khi trả. Team 17 nhờ Squad 4 soạn phần này.
6. **Rating.**
   - **`rating` ở part 1:** không mất. Part 1 đọc bản tóm tắt mà Rating Sharing giữ, nên đổi chặng PP và PMS không chạm tới nó. Chặng PP và PMS đổi từ `pms.rating.snapshot` sang `pms.rating.request` và `pms.rating.response`.
   - **Hai chặng, hai tên:** Team 17 hiểu chặng PMS và CP là `pms.rating.summaries` và `pms.rating.reviews` (PM8), còn `pms.rating.request` và `pms.rating.response` là chặng PP và PMS. PP không nói chuyện với CP, nên ACL phía CP không đổi. Ở tin 14 Team 18 viết sẽ đổi tên `pms.rating.summaries.*` thành `pms.rating.request` và `pms.rating.response`. Nếu Team 18 định dùng cùng tên cho cả hai chặng thì nhờ báo, để hai bên xem lại.
7. **Settlement.** Có. Relay ghi `payment.mode` vào bản ghi định tuyến. Booking `OWNER_COLLECTED` không bao giờ thành `DUE`. Nếu cả ba squad xác nhận mục 1.1 thì phần đối soát bỏ hẳn.
8. **Squad 10.** Team 19 (CP Squad 10) đồng ý mục 1.1. Team 20 (PP Squad 10) đã nói luồng riêng của Squad 4 không ảnh hưởng họ, nhưng chưa được hỏi về mục 1.1. Team 17 hỏi cùng lúc với tin này và sẽ báo khi có trả lời. PR #13 nên giữ tới lúc đó, vì quy tắc "requester refunds" trong đó phụ thuộc vào chế độ thu tiền.

## 3. Nhờ Team 18 xác nhận

1. Mục 1.1 và 1.2.
2. Cách đặt tên hai chặng rating ở câu 6.
3. `paymentSessionId` lấy từ báo giá (câu 4).
4. Job gửi lệnh tạo khi quote hết hạn gửi trong vòng một phút (câu 1). Team 18 làm được không, và có mốc nào khác không?

Ngoài tám câu: Team 17 nhận đề nghị ở câu 1 của tin 14 là báo giá mang chế độ thanh toán (`payment.mode`), để CP chọn nhánh theo từng phòng. Team 17 ghi nhận Team 18 sẽ báo domain demo và port dev khi chốt nơi host, và danh sách thay đổi ở mục 4 của tin 14 (T126 làm ngay, phần còn lại chờ contract thanh toán).

Nhờ Team 18 trả lời trước buổi họp squad ngày 16/12/2026. Proposal đóng băng vào ngày 15/12/2026, nên nếu được thì trả lời sớm hơn.

Cảm ơn Team 18,
Team 17

## 🔗 Liên kết kiến thức
- [[technical-documents/external-systems/phase-2-payment-link-flow/questions/08-team-18-questions|Tin 08 gửi Team 18]]
- [[technical-documents/external-systems/phase-2-payment-link-flow/answers/14-team-18-answers|Team 18 trả lời tin 08]]
- [[technical-documents/external-systems/phase-2-payment-link-flow/answers/15-team-19-answers|Team 19 trả lời tin 09]]
- [[technical-documents/external-systems/phase-3-owner-collected-decision/questions/17-team-19-questions|Tin gửi Team 19]]
- [[technical-documents/external-systems/phase-3-owner-collected-decision/questions/18-team-20-questions|Tin gửi Team 20]]
- [[technical-documents/external-systems/phase-3-owner-collected-decision/questions/19-squad-4-questions|Tin gửi Squad 4]]
