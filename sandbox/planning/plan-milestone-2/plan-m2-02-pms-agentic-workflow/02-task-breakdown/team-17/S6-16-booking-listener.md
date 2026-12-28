---
tags: [planning, milestone-2, pms, task-card, pps]
task: S6-16
team: team-17
pic: "Tran Nhat Minh"
status: ⚪
depends: [S5-57]
due: "05/01"
created: 2026-12-27
updated: 2026-12-27
---
# 🖥️ S6-16 Booking nhận quote, create, cancel từ PMS

> [!abstract] Mục tiêu
> Booking của PP giữ quote, tạo và hủy booking partner theo đúng luật chủ phòng.

**Điều hướng:** ⬆ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/00-index|Team 17]] · [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/00-index|Task Breakdown]]

| Loại | PIC | Hạn | Cần trước |
|---|---|---|---|
| Code trong repo portal của team | Tran Nhat Minh | 05/01 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/S5-57-pp-infra\|S5-57]] |

## Đọc

P3 §7 đến §10; P4 §3, §4, §7

Mở: [P3](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/03-provider-portal-operations.md), [P4](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/04-payment-operations.md).

## Việc cần làm

1. Lưu quote: một quote và một phiên trả tiền cho mỗi (`requestingSquadCode`, `orderId`); request khác cùng `orderId` thì `QUOTE_MISMATCH`; hết hạn sau 15 phút; không giữ phòng.
2. Create: tra `pmsBookingId` trước; kiểm khớp đơn; không tạo gì sau `deadlineAt` + 5 giây; kiểm còn phòng trong cùng transaction giữ phòng; tạo `PENDING_APPROVAL`.
3. Ghi bản ghi đóng khóa trước khi trả `keyClosed` `true` (D18-14).
4. Cancel: theo `cancellationPolicy` và `requestedAt`; `createUnresolved` thì nhận không xét; đang tạo thì `BOOKING_IN_PROGRESS`.
5. Phát `pp.booking.status-changed` khi lễ tân duyệt hay từ chối.

## Definition of Done

**Riêng card này**

- [ ] Gửi lại cùng `pmsBookingId` không tạo booking thứ hai.
- [ ] Create sau `deadlineAt` + 5 giây không tạo booking.
- [ ] Cancel đến trước create: create sau đó không tạo booking.
- [ ] Lễ tân duyệt thì có event trạng thái.

**Chung**

- [ ] Build và test của repo xanh.
- [ ] Message gửi và nhận khớp ví dụ trong contract.
- [ ] Đã chạy thử với PMS local (PC-05) hoặc PMS đã deploy.
- [ ] Một người trong team review, merge và deploy.
- [ ] Cập nhật trạng thái card và issue.

## Ghi chú

- US M2-04.4, issue #181. Cần PR Booking #5 đã lên `main`.

## Câu hỏi

Agent ghi chỗ contract không nói rõ vào đây rồi dừng. Chưa có.

## 🔗 Liên kết kiến thức
- [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/01-definition-of-done|Definition of Done chung]]
- [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/04-agent-kit|Agent Kit]]
