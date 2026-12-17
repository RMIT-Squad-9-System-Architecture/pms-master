---
tags: [moc, technical-documents, external-systems, pms, pps]
aliases: [Answers Phase 4]
---
# Phase 4: chi tiết phần thanh toán của contract — Answers

> [!abstract] Phạm vi
> 3 tin. Trả lời nhận về từ team và squad khác, giữ như nhận. Số thứ tự là số chung của thư mục `external-systems`.

**Điều hướng:** ⬆ [[technical-documents/external-systems/phase-4-payment-contract-details/00-index|Phase 4: chi tiết phần thanh toán của contract]] · [[technical-documents/external-systems/00-index|External Systems]]

## 📚 Danh sách

| # | Tài liệu | Nội dung |
|---|---|---|
| 28 | [[technical-documents/external-systems/phase-4-payment-contract-details/answers/28-team-18-answers\|Team 18 trả lời tin 24]] | Team 18 nhận tin 24 và bốn việc ở mục 6; đồng ý đóng PR #13 khi phần thanh toán merge, dù Team 20 và Squad 4 có gửi `keyClosed` hay không; nhận `requestedAt`, `CANCELLATION_NOT_ALLOWED` và `FUNDS_UPDATED`, kèm đề xuất tin báo từ chối hủy, hoàn đủ khi hủy lúc lệnh tạo chưa có kết quả, số tiền hoàn trong tin kết quả, thứ tự theo `version`; bảng địa chỉ quay về theo CP và môi trường (2026-12-14) |
| 31 | [[technical-documents/external-systems/phase-4-payment-contract-details/answers/31-team-18-ratings-to-team-19\|Team 18 trả lời Team 19 về rating]] | Team 18 đồng ý hướng rating của Team 19 (tin 21, 29): mỗi CP giữ review và tính điểm cho khách mình, Rating Sharing hỏi CP nguồn qua `pms.rating.summaries`; thêm nội dung review qua `pms.rating.reviews` và điểm gộp cho khách sạn của chính squad mình; đề xuất bốn điểm còn mở; cách áp cho Squad 4; đồng gửi Team 17 (2026-12-15) |
| 32 | [[technical-documents/external-systems/phase-4-payment-contract-details/answers/32-team-19-ratings-answer\|Team 19 trả lời tin 31 về rating]] | Team 19 đồng ý toàn bộ tin 31: `pms.rating.reviews` (10 review mỗi trang, mới nhất trước, PMS không lưu), điểm gộp theo `reviewCount` cho khách sạn của chính squad mình, bốn điểm còn mở (10 phút, 24 giờ, thiếu nguồn không thành 0) để chốt ngày 16/12, cách áp cho Squad 4; thêm "No reviews yet" thay cho 0 sao; bình luận trên commit 419ede4 (2026-12-15) |

## 🔗 Liên kết kiến thức
- [[technical-documents/external-systems/phase-4-payment-contract-details/00-index|Phase 4: chi tiết phần thanh toán của contract]]
- [[technical-documents/external-systems/00-index|External Systems]]
