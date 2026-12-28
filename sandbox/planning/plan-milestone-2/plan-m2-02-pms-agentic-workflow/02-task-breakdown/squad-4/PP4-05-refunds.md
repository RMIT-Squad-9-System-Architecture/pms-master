---
tags: [planning, milestone-2, pms, task-card, pps]
task: PP4-05
team: squad-4
pic: "[CẦN ĐIỀN]"
status: ⚪
depends: [PP4-03, BR-06]
due: "06/01"
created: 2026-12-27
updated: 2026-12-28
---
# 🖥️ PP4-05 Hoàn tiền và báo trạng thái hoàn

> [!abstract] Mục tiêu
> Khoản trả không có booking được hoàn đúng một lần.

**Điều hướng:** ⬆ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/00-index|Squad 4]] · [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/00-index|Task Breakdown]]

| Loại | PIC | Hạn | Cần trước |
|---|---|---|---|
| Code trong repo portal của team | [CẦN ĐIỀN] | 06/01 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/PP4-03-partner-create\|PP4-03]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/BR-06-refund-outcome\|BR-06]] |

## Đọc

P3 §16.1; P4 §5, §6

Mở: [P3](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/03-provider-portal-operations.md), [P4](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/04-payment-operations.md).

## Việc cần làm

1. Quét đơn chưa có booking, chưa hoàn; hoàn đủ sau 5 phút từ `max(paid_at, expiresAt)` (luật R1 đến R8).
2. Đóng khóa cùng transaction ghi `REFUND_PENDING`; một idempotency key cho mỗi đơn.
3. Publish `pms.reservation.payment.outcome` với `version` và `failureReason` chuẩn.

## PMS local (có từ 28/12)

Clone `pms-service`, chạy `docker compose up -d --wait` rồi `./mvnw spring-boot:run`: broker SQUAD-9 ở `localhost:19092`, SQUAD-10 ở `localhost:29092`, SQUAD-4 ở `localhost:39092`. Gửi thử bằng `tools/send.sh`. PMS chỉ trả lời khi module tương ứng đã viết handler.

## Definition of Done

**Riêng card này**

- [ ] Khách trả rồi đóng trình duyệt vẫn được hoàn.
- [ ] Khởi động lại không hoàn hai lần.
- [ ] Mỗi lần đổi trạng thái một message, `version` tăng.

**Chung**

- [ ] Build và test của repo xanh.
- [ ] Message gửi và nhận khớp ví dụ trong contract.
- [ ] Đã chạy thử với PMS local (PC-05) hoặc PMS đã deploy.
- [ ] Một người trong team review, merge và deploy.
- [ ] Cập nhật trạng thái card và issue.

## Ghi chú

- Stripe giữ idempotency key ít nhất 24 giờ; lỗi Stripe đổi sang `failureReason` theo bảng P3 §16.1.

## Câu hỏi

Agent ghi chỗ contract không nói rõ vào đây rồi dừng. Chưa có.

## 🔗 Liên kết kiến thức
- [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/01-definition-of-done|Definition of Done chung]]
- [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/04-agent-kit|Agent Kit]]
