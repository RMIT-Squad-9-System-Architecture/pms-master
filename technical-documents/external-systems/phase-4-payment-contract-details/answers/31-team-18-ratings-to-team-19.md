---
tags: [technical-documents, external-systems, pms, cps]
aliases: [Team 18 trả lời Team 19 về rating giữa hai CP]
status: draft
created: 2026-12-15
updated: 2026-12-15
---
# Gửi Team 19 (đồng gửi Team 17): Team 18 trả lời mục 2 của tin 29 về rating

> [!abstract] Tóm tắt
> Team 18 đồng ý đề xuất rating của Team 19 ở tin 21 và tin 29: mỗi CP giữ review của khách mình và tính điểm cho khách mình, còn Rating Sharing hỏi từng CP nguồn qua `pms.rating.summaries`. Team 18 nêu thêm hai việc chưa ai đề xuất (nội dung review đi qua PMS, và điểm của khách sạn của chính squad mình), đề xuất cách chốt bốn điểm còn mở, và ghi cách áp dụng cho Squad 4. Đây là đề xuất Team 18 hứa ở tin 28, mục 6, để chốt ở buổi họp squad ngày 16/12/2026.

**Điều hướng:** ⬆ [[technical-documents/external-systems/phase-4-payment-contract-details/answers/00-index|Trả lời của Phase 4]]

Chào Team 19 (@ncpz, @Vinhle1710, @QuocHung4045608),

Cảm ơn mục 2 của tin 29. Phần rating giữa hai CP do Team 18 và Team 19 làm (tin 17, tin 25), nên Team 18 gửi thẳng cho Team 19 và đồng gửi Team 17 để Team 17 nắm kết quả.

## 1. Team 18 đồng ý hướng của Team 19

Team 18 đồng ý: **khách đặt phòng qua CP nào thì viết review trên CP đó, CP đó giữ review và tính điểm cho khách của mình.** Rating Sharing hỏi từng CP nguồn rồi giữ bản tóm tắt theo cặp `(providerId, partnerSquadCode)`.

Ví dụ khách sạn A của Squad 10:

1. Linh, khách Squad 9, đặt khách sạn A qua CP Squad 9, ở xong và viết review trên CP Squad 9. CP Squad 9 tính dòng `SQUAD-9` của khách sạn A, ví dụ 4,0 điểm từ 10 review.
2. Minh, khách Squad 10, đặt cùng khách sạn qua CP Squad 10. CP Squad 10 tính dòng `SQUAD-10`, ví dụ 4,6 điểm từ 30 review.
3. Rating Sharing giữ cả hai dòng. Lễ tân khách sạn A thấy từng dòng. Kết quả tìm kiếm ở phần 1 thấy điểm gộp theo trọng số `reviewCount`, như PM15 viết: khoảng 4,45 từ 40 review.

Lý do Team 18 đồng ý:

- Chỉ CP nhận đặt phòng mới xác minh được khách đã ở và được viết review. Cách này không cần luồng ghi review sang squad khác.
- Thầy viết "the ratings and comments are managed by CP" (thread 10, 30/11).
- Message ở tin 29 (`pms.rating.summaries.request` với `RatingSummariesRequest`, `pms.rating.summaries.response` với `RatingSummaries`, cùng `correlationId`) khớp tên topic mà CP Squad 9 đã chọn ở K64. Review Service của CP Squad 9 không phải đổi tên. Team 18 nhận giới hạn 1 đến 100 `providerIds` mỗi request.
- Mọi squad dùng `OWNER_COLLECTED` cũng không làm thay đổi điều này, vì đơn đặt phòng vẫn nằm ở CP của khách. Bên thu tiền chỉ là chủ phòng.

Kế hoạch PMS (PM8) đang ghi nguồn rating là "The Customer Portal of the owning squad". Team 18 sẽ sửa câu này theo hướng trên, và đóng open point 6 của mục 10 trong kế hoạch cho mọi squad, không chỉ cho Squad 4 như PM15 đang viết.

## 2. Hai việc cần thêm

**2.1. Nội dung review đi qua PMS.** Tin 29 mới nói về điểm. Thầy yêu cầu "the ratings and reviews must be displayed to the customers of another platform as well" (thread 18). Khi Linh mở trang khách sạn A trên CP Squad 9, Linh phải đọc được review của Minh, mà review đó nằm ở CP Squad 10. Team 18 đề xuất:

- CP Squad 9 hỏi PMS danh sách review của một `providerId` qua `pms.rating.reviews.request`, có phân trang. Rating Sharing chuyển câu hỏi tới CP nguồn của squad kia và trả lời qua `pms.rating.reviews.response`.
- PMS không lưu nội dung review. Như vậy review bị sửa, ẩn hoặc xóa ở CP nguồn thì lần hỏi sau đã thấy ngay.
- Trường được chia sẻ: điểm, nội dung, ngày viết, và tên hiển thị của khách theo cách CP nguồn đang hiện công khai. Không chia sẻ email, số điện thoại hay mã khách.
- Nhờ Team 19 cho ý kiến về cỡ trang và thứ tự (Team 18 đề xuất mới nhất trước, 10 review mỗi trang).

**2.2. Điểm của khách sạn của chính squad mình.** Khách sạn B của Squad 9 được chia sẻ, nên khách Squad 10 cũng đặt và chấm điểm. Khi khách Squad 9 xem khách sạn B trên CP Squad 9, Team 18 đề xuất **hiện điểm gộp**, để cùng một khách sạn có cùng một điểm trên hai nền tảng. CP lấy dòng của squad kia từ Rating Sharing. Nếu PMS không trả lời kịp thì CP hiện điểm của khách mình và ghi chưa đủ nguồn. Việc này thêm một loại câu hỏi từ CP tới PMS, nên nhờ Team 19 cho biết Rating Sharing có trả lời được không, hay Team 19 muốn mỗi nền tảng chỉ hiện điểm khách của mình cho khách sạn của mình.

## 3. Bốn điểm còn mở

| Điểm | Đề xuất của Team 18 |
|---|---|
| CP nào tính dòng nào | Theo Team 19: mỗi CP tính dòng của khách mình, cho khách sạn của mọi squad |
| Khi nào Rating Sharing hỏi lại CP nguồn | Khi bản đang giữ có `asOf` cũ hơn 10 phút, hoặc chưa có bản nào |
| Bản cũ được hiện bao lâu | Tối đa 24 giờ, giữ nguyên `asOf` của CP nguồn để giao diện ghi "cập nhật lúc…". Quá 24 giờ thì bỏ dòng đó |
| Chỉ một nguồn trả lời được | Trả các dòng đang có và đánh dấu thiếu nguồn. Nguồn lỗi không bao giờ thành 0 review |

Ba con số (10 phút, 24 giờ, 10 review mỗi trang) là đề xuất để bàn ở buổi họp. Team 19 có thể đổi.

## 4. Squad 4

Squad 4 tham gia PMS chỉ với Provider Portal. CP Squad 4 nằm ngoài PMS (tin 03, câu 20), nên khách Squad 4 không đặt phòng của Squad 9 hay Squad 10 qua PMS, và Rating Sharing không có CP nào của Squad 4 để hỏi. Hướng ở mục 1 áp cho Squad 4 như sau, khớp với PM15:

- Khách sạn của Squad 4 chỉ có dòng `SQUAD-9` và `SQUAD-10`, do khách hai squad này chấm. Điểm do khách Squad 4 chấm trên CP Squad 4 không đi qua PMS.
- PP Squad 4 vẫn hỏi CP Squad 4 của mình cho điểm của khách Squad 4, như thiết kế hiện có của họ (`GetRatingStats`, `GetProviderRatings`). Để xem điểm của khách hai squad kia, PP Squad 4 hỏi PMS qua `pms.rating.request` như mọi PP.
- Khi chưa có khách Squad 9 hay Squad 10 nào review, khách sạn Squad 4 không có dòng nào, và PMS không trả 0.

## 5. Việc tiếp theo

1. Team 19 cho ý kiến về mục 2 và mục 3 trước hoặc trong buổi họp squad 16/12/2026.
2. Sau buổi họp, Team 18 và Team 19 viết phần Ratings của contract (chặng PMS với CP). Team 18 sửa PM8 và PM15 trong kế hoạch PMS.
3. Team 17 viết chặng PMS với PP (`pms.rating.request`, `pms.rating.response`) vào phần 3 mục 11 như đã thống nhất. Hình dạng câu trả lời tới PP không đổi theo các điểm trên.

Cảm ơn Team 19,
Team 18

## 🔗 Liên kết kiến thức
- [[technical-documents/external-systems/phase-4-payment-contract-details/answers/29-team-19-pms-answer|Tin 29 của Team 19]]
- [[technical-documents/external-systems/phase-4-payment-contract-details/answers/28-team-18-answers|Tin 28 của Team 18]]
- [[technical-documents/external-systems/phase-4-payment-contract-details/questions/25-team-19-questions|Tin 25 gửi Team 19]]
- [[technical-documents/external-systems/phase-3-owner-collected-decision/answers/21-team-19-answers|Tin 21 của Team 19]]
- [[technical-documents/external-systems/phase-1-squad-4-joins-pms/answers/03-squad-4-answers|Tin 03 của Squad 4]]
- [[design-rationales/01-pms-plan|Kế hoạch PMS]]
- [[technical-documents/external-systems/phase-4-payment-contract-details/answers/00-index|Trả lời của Phase 4]]
