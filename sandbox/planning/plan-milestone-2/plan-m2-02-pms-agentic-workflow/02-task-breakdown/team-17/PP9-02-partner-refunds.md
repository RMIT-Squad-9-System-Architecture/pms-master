---
tags: [planning, milestone-2, pms, task-card, pps]
task: PP9-02
team: team-17
pic: "Tran Nhat Minh"
status: ⚪
depends: [PP9-01]
due: "06/01"
created: 2026-12-27
updated: 2026-12-28
---
# 🖥️ PP9-02 Hoàn tiền và báo trạng thái hoàn

> [!abstract] Mục tiêu
> Không khoản tiền nào đã trả mà không có booking lại nằm lại ở Squad 9, và không hoàn hai lần.

**Điều hướng:** ⬆ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/00-index|Team 17]] · [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/00-index|Task Breakdown]]

| Loại | PIC | Hạn | Cần trước |
|---|---|---|---|
| Code trong repo portal của team | Tran Nhat Minh | 06/01 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/PP9-01-partner-payment\|PP9-01]] |

## Đọc

P4 §5, §6, §7

Mở: [P4](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/04-payment-operations.md).

## Việc cần làm

1. Quét mọi đơn chưa có booking và chưa hoàn xong, không phụ thuộc thông báo của PayPal.
2. Hoàn đủ sau 5 phút tính từ `max(paid_at, expiresAt)`; đóng khóa cùng transaction ghi `REFUND_PENDING`.
3. Một refund operation key cho mỗi đơn, dùng làm idempotency ở PayPal; sau lỗi thì tra trước khi gọi lại.
4. Publish `pms.reservation.payment.outcome` với `version` tăng theo đơn; `REFUND_FAILED` kèm `failureReason`.

## PMS local (có từ 28/12)

Clone `pms-service`, chạy `docker compose up -d --wait` rồi `./mvnw spring-boot:run`: broker SQUAD-9 ở `localhost:19092`, SQUAD-10 ở `localhost:29092`, SQUAD-4 ở `localhost:39092`. Gửi thử bằng `tools/send.sh`. PMS chỉ trả lời khi module tương ứng đã viết handler.

## Definition of Done

**Riêng card này**

- [ ] Khách trả rồi bỏ: tự hoàn sau mốc 5 phút.
- [ ] Refund và create chạy cùng lúc: chỉ một bên thắng.
- [ ] Khởi động lại giữa lúc hoàn không hoàn lần hai.
- [ ] Mỗi lần đổi trạng thái có đúng một message, `version` tăng.

**Chung**

- [ ] Build và test của repo xanh.
- [ ] Message gửi và nhận khớp ví dụ trong contract.
- [ ] Đã chạy thử với PMS local (PC-05) hoặc PMS đã deploy.
- [ ] Một người trong team review, merge và deploy.
- [ ] Cập nhật trạng thái card và issue.

## Ghi chú

- Chưa có trong Sprint 5, 6.

## Câu hỏi

Agent ghi chỗ contract không nói rõ vào đây rồi dừng. Chưa có.

## 🔗 Liên kết kiến thức
- [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/01-definition-of-done|Definition of Done chung]]
- [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/04-agent-kit|Agent Kit]]
