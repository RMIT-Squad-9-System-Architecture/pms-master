---
tags: [planning, milestone-2, pms, task-card, pps]
task: CP10-04
team: team-19
pic: "[CẦN ĐIỀN]"
status: ⚪
depends: [CP10-03, BR-04, BR-05, BR-10]
due: "05/01"
created: 2026-12-27
updated: 2026-12-28
---
# 🖥️ CP10-04 Hủy phòng và xử lý outcome

> [!abstract] Mục tiêu
> Khách hủy được và thấy đúng trạng thái booking, hoàn tiền.

**Điều hướng:** ⬆ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-19/00-index|Team 19]] · [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/00-index|Task Breakdown]]

| Loại | PIC | Hạn | Cần trước |
|---|---|---|---|
| Code trong repo portal của team | [CẦN ĐIỀN] | 05/01 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-19/CP10-03-create-booking\|CP10-03]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-04-cancel-relay\|BR-04]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-05-receptionist-decision\|BR-05]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/BR-10-payment-cancel\|BR-10]] |

## Đọc

P2 §8, §9, §10; P4 §6, §7

Mở: [P2](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/02-booking-operations.md), [P4](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/04-payment-operations.md).

## Việc cần làm

1. Gửi PMS-API-08 theo `orderId` với `requestedAt`; gửi lại giữ nguyên `requestedAt`.
2. Consumer `pms.booking.outcome`: bỏ `outcomeId` trùng; `funds` giữ bản `version` cao nhất; đơn đã hủy không mở lại.
3. `CANCELLATION_REFUSED`: báo khách lý do, giữ trạng thái booking.
4. Hoàn tiền `PENDING` quá 26 giờ thì xin replay theo P2 §10.

## PMS local (có từ 28/12)

Clone `pms-service`, chạy `docker compose up -d --wait` rồi `./mvnw spring-boot:run`: broker SQUAD-9 ở `localhost:19092`, SQUAD-10 ở `localhost:29092`, SQUAD-4 ở `localhost:39092`. Gửi thử bằng `tools/send.sh`. PMS chỉ trả lời khi module tương ứng đã viết handler.

## Definition of Done

**Riêng card này**

- [ ] Đủ 5 loại outcome được xử lý (test bằng fixture).
- [ ] `OUTCOME_UNKNOWN` hiện đang hủy.
- [ ] Outcome cũ đến sau không làm booking đã hủy sống lại.

**Chung**

- [ ] Build và test của repo xanh.
- [ ] Message gửi và nhận khớp ví dụ trong contract.
- [ ] Đã chạy thử với PMS local (PC-05) hoặc PMS đã deploy.
- [ ] Một người trong team review, merge và deploy.
- [ ] Cập nhật trạng thái card và issue.

## Ghi chú

- Repo và cách review là của team CP. DoD ghi ở đây là mức tối thiểu để nối được với PMS.

## Câu hỏi

Agent ghi chỗ contract không nói rõ vào đây rồi dừng. Chưa có.

## 🔗 Liên kết kiến thức
- [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/01-definition-of-done|Definition of Done chung]]
- [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/04-agent-kit|Agent Kit]]
