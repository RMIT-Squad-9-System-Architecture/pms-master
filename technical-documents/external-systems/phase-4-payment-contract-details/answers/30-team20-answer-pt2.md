---
tags: [technical-documents, external-systems, pms, pps]
aliases: [Tin gửi Team 20 và Squad 4 về luật FAILED của OWNER_REFUND]
status: draft
created: 2026-12-14
updated: 2026-12-14
---
# Gửi Team 20 và Squad 4: luật `FAILED` của `OWNER_REFUND`

> [!abstract] Tóm tắt
> Team 18 đề xuất, và Team 17 nhận, luật về khi nào chủ phòng gửi `FAILED` cho một khoản hoàn: `FAILED` là kết quả cuối, chủ phòng giữ `PENDING` khi đang tự thử lại và gửi `FAILED` chậm nhất 24 giờ sau lần hoàn đầu. Tin này hỏi Team 20 và Squad 4 xem luật làm được không, và hỏi về khoản hoàn đã báo thành công mà lỗi muộn. Đây là bản nháp, chưa gửi.

**Điều hướng:** ⬆ [[technical-documents/external-systems/phase-4-payment-contract-details/questions/00-index|Câu hỏi của Phase 4]]

Chào Team 20 và Squad 4,

Tin này bổ sung tin 29 (Team 20) và tin 30 (Squad 4). Team 20 và Squad 4 không cần trả lời riêng: gộp vào câu trả lời tin 26, 27, 29 hoặc 30. Contract chưa sửa.

## 1. Luật Team 18 đề xuất và Team 17 nhận

Ở tin 29 và 30, Team 17 viết chủ phòng "tự thử lại" khoản hoàn lỗi và outcome hoàn lỗi mang mã. Team 18 chỉ ra một chỗ chưa rõ: nếu chủ phòng gửi `FAILED` sau mỗi lần thử hỏng rồi gửi `PENDING` khi thử lại, CP báo khách "hoàn tiền lỗi" cho một khoản cuối cùng vẫn về. Luật đề xuất:

> Với `OWNER_REFUND`, `FAILED` là kết quả cuối. Chủ phòng giữ `PENDING` trong lúc tự thử lại, và gửi `FAILED` khi thôi thử, chậm nhất 24 giờ sau lần thử hoàn đầu tiên. Lỗi mà thử lại không giúp được (`CARD_UNUSABLE`) thì gửi ngay. Sau `FAILED`, chủ phòng không gửi thêm `FUNDS_UPDATED` cho khoản hoàn đó.

Ví dụ: Linh được hoàn 360 USD lúc 10:00. Cổng của chủ phòng sập tới 12:00 và chủ phòng hoàn được lúc 12:05: CP nhận `PENDING` lúc 10:00 rồi `SUCCEEDED` lúc 12:05, không có `FAILED`. Nếu cổng sập quá 24 giờ, CP nhận `FAILED` với `GATEWAY_UNAVAILABLE` lúc 10:00 hôm sau. Nếu thẻ của Linh đã đóng, CP nhận `FAILED` với `CARD_UNUSABLE` ngay khi chủ phòng biết.

## 2. Việc nhắc khi chủ phòng im lặng

Khi một khoản `OWNER_REFUND` còn `PENDING` sau 26 giờ mà không có `SUCCEEDED` hay `FAILED`, CP Squad 9 xin Relay phát lại outcome. Nếu vẫn không có tin, Team 18 báo Team 17 `squadCode` của chủ phòng và mã yêu cầu phát lại (không kèm dữ liệu đơn), và Team 17 nhắc chủ phòng đó. Nhờ Team 20 và Squad 4 cho Team 17 biết ai là người nhận lời nhắc.

## 3. Việc nhờ Team 20 và Squad 4

1. Luật ở mục 1: làm được không, hoặc cần đổi chỗ nào?
team 20 có thể làm được, với điều kiện squad/team phụ trách cung cấp một file .md tổng hợp những yêu cầu cuối cùng dành cho provider portal trước 18/12. có rất nhiều yêu cầu bổ sung dành cho provider portal, nên team 20 cần một bản yêu cầu final để keep track cũng như implement kịp thời hạn

2. Khoản hoàn đã báo thành công có thể lỗi muộn hơn không (cổng hoặc ngân hàng trả lại)? Nếu có, Stripe báo thế nào và PP xử lý ra sao? Team 17 chưa kiểm điều này cho Stripe lẫn PayPal. Câu trả lời quyết định luật "sau `FAILED` không gửi thêm" và "`SUCCEEDED` là cuối" có đủ không.
nếu team 17 chưa kiểm, team 20 đang giả dụ như sau:
về mặt chính sách 'kinh doanh', PP định chỉ cho phép refund trc ngày nhận phòng x - n (n là một số ngày). và, việc refund thành công sẽ được gửi khi prrovider portal nhận tiền của prroivder, và p portal bắn tiền đó đi, lúc đó mới thành công.
team 17 cứ đưa ra giải pháp, và team 20 sẽ làm theo, với điều kiện squad/team phụ trách cung cấp một file .md tổng hợp những yêu cầu cuối cùng dành cho provider portal trước 18/12.

3. Người nhận lời nhắc ở mục 2.
Bảo phụ trách chính. Quang chỉ hỗ trợ nếu Bảo không làm kịp.


Nhờ Team 20 và Squad 4 trả lời trước buổi họp squad 16/12/2026 nếu được, cùng lúc với câu trả lời tin 26, 27, 29, 30.

Cảm ơn Team 20 và Squad 4,
Team 17

## 🔗 Liên kết kiến thức
- [[technical-documents/external-systems/phase-4-payment-contract-details/answers/32-team-18-answers|Team 18 trả lời tin 31 (tin 32)]]
- [[technical-documents/external-systems/phase-4-payment-contract-details/questions/29-team-20-questions|Tin 29 gửi Team 20]]
- [[technical-documents/external-systems/phase-4-payment-contract-details/questions/30-squad-4-questions|Tin 30 gửi Squad 4]]
- [[technical-documents/external-systems/phase-4-payment-contract-details/questions/33-team-18-questions|Tin 33 gửi Team 18]]
