---
tags: [planning, milestone-2, pms, task-card, pps]
task: PP4-02
team: squad-4
pic: "[CẦN ĐIỀN]"
status: ⚪
depends: [BR-01, BR-08]
due: "03/01"
created: 2026-12-27
updated: 2026-12-28
---
# 🖥️ PP4-02 Trả báo giá kèm link trả tiền

> [!abstract] Mục tiêu
> Khách của squad khác nhận được giá và trang trả tiền của mình.

**Điều hướng:** ⬆ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/00-index|Squad 4]] · [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/00-index|Task Breakdown]]

| Loại | PIC | Hạn | Cần trước |
|---|---|---|---|
| Code trong repo portal của team | [CẦN ĐIỀN] | 03/01 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-01-quote-relay\|BR-01]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/BR-08-payment-quote\|BR-08]] |

## Đọc

P3 §7; P4 §3, §8

Mở: [P3](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/03-provider-portal-operations.md), [P4](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/04-payment-operations.md).

## Việc cần làm

1. Consumer `pms.reservation.quote.request`; trả trong 2 giây; không giữ phòng.
2. Tạo phiên thanh toán (Stripe, chỉ coi là đã trả khi `payment_status` `paid` đọc cùng PaymentIntent (P3 §16.1)); trả `paymentUrl`, `paymentSessionId`, `cancellationPolicy`, `expiresAt` 15 phút.
3. Lưu quote theo (`requestingSquadCode`, `orderId`); cùng request thì cùng quote, khác thì `QUOTE_MISMATCH`.
4. Chỉ nhận return URL trong bảng P4 §8; làm đúng luật `replacesOrderId` của P4 §3.

## PMS local (có từ 28/12)

Clone `pms-service`, chạy `docker compose up -d --wait` rồi `./mvnw spring-boot:run`: broker SQUAD-9 ở `localhost:19092`, SQUAD-10 ở `localhost:29092`, SQUAD-4 ở `localhost:39092`. Gửi thử bằng `tools/send.sh`. PMS chỉ trả lời khi module tương ứng đã viết handler.

## Definition of Done

**Riêng card này**

- [ ] Quote khớp fixture, `total` = giá gốc x đêm x số phòng, `discount` null.
- [ ] Replay trả cùng link.
- [ ] Đơn thay thế đóng phiên cũ trước.

**Chung**

- [ ] Build và test của repo xanh.
- [ ] Message gửi và nhận khớp ví dụ trong contract.
- [ ] Đã chạy thử với PMS local (PC-05) hoặc PMS đã deploy.
- [ ] Một người trong team review, merge và deploy.
- [ ] Cập nhật trạng thái card và issue.

## Câu hỏi

Agent ghi chỗ contract không nói rõ vào đây rồi dừng. Chưa có.

## 🔗 Liên kết kiến thức
- [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/01-definition-of-done|Definition of Done chung]]
- [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/04-agent-kit|Agent Kit]]
