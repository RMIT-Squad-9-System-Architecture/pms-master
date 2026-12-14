---
tags: [moc, technical-documents, external-systems, pps]
aliases: [External Systems]
---
# External Systems — Mục lục

> [!abstract] Phạm vi
> Ghi nhận các hệ thống ngoài, hợp đồng API và Kafka, cùng tài liệu triển khai tích hợp giữa các service. Các tin trao đổi với team và squad khác về PMS chia theo bốn phase; mỗi phase có hai thư mục con riêng: `questions` (tin Team 17 gửi và bản nháp) và `answers` (trả lời nhận về). Số thứ tự của tin chạy liên tục qua các phase và giữ nguyên so với trước khi chia.

**Điều hướng:** ⬆ [[technical-documents/00-index|Technical Documents]]

## 📚 Tài liệu kỹ thuật

| # | Tài liệu | Nội dung |
|---|---|---|
| 01 | [[technical-documents/external-systems/01-pp-kafka-message-catalog\|Danh mục message Kafka PP]] | Catalog `pp.*`, envelope, key, consumer group, retention và JSON mẫu (D06, đề xuất) |

## 💬 Trao đổi về PMS theo phase

| Phase | Thư mục | Nội dung |
|---|---|---|
| 1 | [[technical-documents/external-systems/phase-1-squad-4-joins-pms/00-index\|Phase 1: Squad 4 tham gia PMS]] | 2026-12-10 đến 2026-12-12 · tin 03 đến 05 (3 tin). Phạm vi tham gia PMS của Squad 4 (chỉ Provider Portal), chỗ khác đề xuất, việc cần làm, câu hỏi cho Squad 4. |
| 2 | [[technical-documents/external-systems/phase-2-payment-link-flow/00-index\|Phase 2: luồng thanh toán bằng link]] | 2026-12-12 đến 2026-12-13 · tin 06 đến 15 (10 tin). Luồng link thanh toán của Squad 4, việc của CP và PP hai squad, lệnh rút phòng, `orderId`, số khách, rating theo yêu cầu, đề xuất `OWNER_COLLECTED` của Team 19. |
| 3 | [[technical-documents/external-systems/phase-3-owner-collected-decision/00-index\|Phase 3: chốt OWNER_COLLECTED cho cả ba squad]] | 2026-12-13 đến 2026-12-14 · tin 16 đến 23 (8 tin). `OWNER_COLLECTED`, đóng phiên khi quote hết hạn, mốc tự hoàn 5 phút, bỏ `PARTNER_COLLECTED` trong v1.0, cách cấp `orderId` khi đổi báo giá, `successUrl`/`cancelUrl`, `paymentSessionId`, `refund`. |
| 4 | [[technical-documents/external-systems/phase-4-payment-contract-details/00-index\|Phase 4: chi tiết phần thanh toán của contract]] | 2026-12-13 đến 2026-12-14 (bản nháp, chưa gửi) · tin 24 đến 27 (4 tin). `replacesOrderId`, đóng phiên hai tầng, `keyClosed`, topic hoàn tiền khóa `orderId`, `requestedAt`, `CANCELLATION_NOT_ALLOWED`, hạn 27/12, rating theo yêu cầu, PR #14. |

## 🔗 Liên kết kiến thức
- [[technical-documents/SRS/00-index|SRS]]
- [[design-rationales/00-index|Design Rationales]]
