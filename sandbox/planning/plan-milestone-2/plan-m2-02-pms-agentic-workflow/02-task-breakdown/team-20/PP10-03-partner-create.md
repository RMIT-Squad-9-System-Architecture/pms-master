---
tags: [planning, milestone-2, pms, task-card, pps]
task: PP10-03
team: team-20
pic: "[CẦN ĐIỀN]"
status: ⚪
depends: [PP10-02, BR-02, BR-09]
due: "03/01"
created: 2026-12-27
updated: 2026-12-28
---
# 🖥️ PP10-03 Tạo booking partner sau khi kiểm tiền

> [!abstract] Mục tiêu
> Chỉ tiền đã kiểm mới ra booking, và một key chỉ ra một booking.

**Điều hướng:** ⬆ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-20/00-index|Team 20]] · [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/00-index|Task Breakdown]]

| Loại | PIC | Hạn | Cần trước |
|---|---|---|---|
| Code trong repo portal của team | [CẦN ĐIỀN] | 03/01 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-20/PP10-02-partner-quote\|PP10-02]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-02-create-relay\|BR-02]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/BR-09-payment-create\|BR-09]] |

## Đọc

P3 §8; P4 §4

Mở: [P3](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/03-provider-portal-operations.md), [P4](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/04-payment-operations.md).

## Việc cần làm

1. Tra `pmsBookingId` trước; kiểm khớp đơn; không tạo sau `deadlineAt` + 5 giây.
2. Tự hỏi cổng thanh toán; xử lý đủ bảng tình huống P4 §4.
3. Kiểm còn phòng trong cùng transaction giữ phòng; booking `PENDING_APPROVAL`, không hết hạn.
4. Gửi `keyClosed` chỉ sau khi đã ghi khóa đóng.

## PMS local (có từ 28/12)

Clone `pms-service`, chạy `docker compose up -d --wait` rồi `./mvnw spring-boot:run`: broker SQUAD-9 ở `localhost:19092`, SQUAD-10 ở `localhost:29092`, SQUAD-4 ở `localhost:39092`. Gửi thử bằng `tools/send.sh`. PMS chỉ trả lời khi module tương ứng đã viết handler.

## Definition of Done

**Riêng card này**

- [ ] Gửi lại create không tạo booking thứ hai.
- [ ] Hết phòng: `NOT_ENOUGH_ROOMS` và hoàn đủ.
- [ ] Trả muộn: `QUOTE_EXPIRED`.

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
