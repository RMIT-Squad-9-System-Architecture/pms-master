---
tags: [planning, milestone-2, pms, task-card, pps]
task: PP4-04
team: squad-4
pic: "[CẦN ĐIỀN]"
status: ⚪
depends: [PP4-03, BR-04, BR-05, BR-10]
due: "04/01"
created: 2026-12-27
updated: 2026-12-28
---
# 🖥️ PP4-04 Hủy booking và quyết định của lễ tân

> [!abstract] Mục tiêu
> Lễ tân duyệt hay từ chối, khách hủy được theo đúng chính sách đã báo.

**Điều hướng:** ⬆ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/00-index|Squad 4]] · [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/00-index|Task Breakdown]]

| Loại | PIC | Hạn | Cần trước |
|---|---|---|---|
| Code trong repo portal của team | [CẦN ĐIỀN] | 04/01 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/PP4-03-partner-create\|PP4-03]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-04-cancel-relay\|BR-04]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-05-receptionist-decision\|BR-05]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/BR-10-payment-cancel\|BR-10]] |

## Đọc

P3 §9, §10, §16.2; P4 §7

Mở: [P3](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/03-provider-portal-operations.md), [P4](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/04-payment-operations.md).

## Việc cần làm

1. Consumer cancel: xét theo `cancellationPolicy` và `requestedAt`; `createUnresolved` thì nhận và hoàn đủ.
2. Đang tạo thì `BOOKING_IN_PROGRESS`; hủy đến trước create thì ghi khóa đã hủy.
3. Quyết định lễ tân publish `pms.reservation.outcome` qua outbox, kèm `refund` khi hủy.

## PMS local (có từ 28/12)

Clone `pms-service`, chạy `docker compose up -d --wait` rồi `./mvnw spring-boot:run`: broker SQUAD-9 ở `localhost:19092`, SQUAD-10 ở `localhost:29092`, SQUAD-4 ở `localhost:39092`. Gửi thử bằng `tools/send.sh`. PMS chỉ trả lời khi module tương ứng đã viết handler.

## Definition of Done

**Riêng card này**

- [ ] Bốn ca hủy: cho hủy, chính sách từ chối, đã trả phòng, đến trước create.
- [ ] Lễ tân duyệt: khách bên kia thấy `CONFIRMED`.

**Chung**

- [ ] Build và test của repo xanh.
- [ ] Message gửi và nhận khớp ví dụ trong contract.
- [ ] Đã chạy thử với PMS local (PC-05) hoặc PMS đã deploy.
- [ ] Một người trong team review, merge và deploy.
- [ ] Cập nhật trạng thái card và issue.

## Ghi chú

- Squad 4 hủy đơn `PENDING_APPROVAL` bất cứ lúc nào, hoàn đủ (P3 §16.2).

## Câu hỏi

Agent ghi chỗ contract không nói rõ vào đây rồi dừng. Chưa có.

## 🔗 Liên kết kiến thức
- [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/01-definition-of-done|Definition of Done chung]]
- [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/04-agent-kit|Agent Kit]]
