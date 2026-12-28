---
tags: [planning, milestone-2, pms, task-card, pps]
task: S6-14
team: team-17
pic: "Tran Nhat Minh"
status: ⚪
depends: [S6-13, S6-16]
due: "06/01"
created: 2026-12-27
updated: 2026-12-28
---
# 🖥️ S6-14 PMS Integration chuyển booking partner sang Booking

> [!abstract] Mục tiêu
> Ba cặp request và response của chủ phòng chạy trọn vòng giữa Shared PMS và Booking.

**Điều hướng:** ⬆ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/00-index|Team 17]] · [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/00-index|Task Breakdown]]

| Loại | PIC | Hạn | Cần trước |
|---|---|---|---|
| Code trong repo portal của team | Tran Nhat Minh | 06/01 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/S6-13-publish-rooms\|S6-13]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/S6-16-booking-listener\|S6-16]] |

## Đọc

P3 §3 đến §10

Mở: [P3](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/03-provider-portal-operations.md).

## Việc cần làm

1. Đọc `pms.reservation.quote`, `create`, `cancel`; kiểm `squadCode`; gọi Booking theo D06; trả response đúng `correlationId`.
2. Trả lời trong 2 giây; không kịp thì `BOOKING_UNAVAILABLE`.
3. Đưa quyết định lễ tân lên `pms.reservation.outcome` qua outbox.

## PMS local (có từ 28/12)

Clone `pms-service`, chạy `docker compose up -d --wait` rồi `./mvnw spring-boot:run`: broker SQUAD-9 ở `localhost:19092`, SQUAD-10 ở `localhost:29092`, SQUAD-4 ở `localhost:39092`. Gửi thử bằng `tools/send.sh`. PMS chỉ trả lời khi module tương ứng đã viết handler.

## Definition of Done

**Riêng card này**

- [ ] Quote, create, cancel của partner chạy trọn vòng với Shared PMS.
- [ ] Gửi lại cùng `correlationId` nhận cùng response.
- [ ] Tắt Booking: PMS nhận `BOOKING_UNAVAILABLE`, không nhận `FAILED`.

**Chung**

- [ ] Build và test của repo xanh.
- [ ] Message gửi và nhận khớp ví dụ trong contract.
- [ ] Đã chạy thử với PMS local (PC-05) hoặc PMS đã deploy.
- [ ] Một người trong team review, merge và deploy.
- [ ] Cập nhật trạng thái card và issue.

## Ghi chú

- US M2-04.4, issue #181.

## Câu hỏi

Agent ghi chỗ contract không nói rõ vào đây rồi dừng. Chưa có.

## 🔗 Liên kết kiến thức
- [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/01-definition-of-done|Definition of Done chung]]
- [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/04-agent-kit|Agent Kit]]
