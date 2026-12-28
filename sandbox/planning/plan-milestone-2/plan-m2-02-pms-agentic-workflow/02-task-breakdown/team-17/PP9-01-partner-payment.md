---
tags: [planning, milestone-2, pms, task-card, pps]
task: PP9-01
team: team-17
pic: "Tran Nhat Minh"
status: ⚪
depends: [S6-16]
due: "05/01"
created: 2026-12-27
updated: 2026-12-28
---
# 🖥️ PP9-01 Thu tiền PayPal cho booking partner

> [!abstract] Mục tiêu
> Khách của squad khác trả tiền trên trang PayPal của Squad 9, và chỉ tiền đã kiểm mới ra booking.

**Điều hướng:** ⬆ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/00-index|Team 17]] · [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/00-index|Task Breakdown]]

| Loại | PIC | Hạn | Cần trước |
|---|---|---|---|
| Code trong repo portal của team | Tran Nhat Minh | 05/01 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/S6-16-booking-listener\|S6-16]] |

## Đọc

P4 §2, §3, §4, §8, §9

Mở: [P4](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/04-payment-operations.md).

## Việc cần làm

1. Tạo link PayPal khi trả quote; cấp `paymentSessionId`, `cancellationPolicy`, `expiresAt` 15 phút. Không tạo được link thì `BOOKING_UNAVAILABLE`.
2. Chỉ nhận `successUrl`, `cancelUrl` có origin trong bảng P4 §8.
3. `replacesOrderId`: đóng hoặc vô hiệu đơn cũ trước khi cấp đơn mới; `PREVIOUS_SESSION_NOT_CLOSED`, `PREVIOUS_ORDER_PAID` đúng P4 §3.
4. Khi nhận create: tự hỏi PayPal, kiểm đúng phiên, đơn, quote, số tiền, tiền tệ; capture đơn `APPROVED`; xử lý theo bảng P4 §4.

## PMS local (có từ 28/12)

Clone `pms-service`, chạy `docker compose up -d --wait` rồi `./mvnw spring-boot:run`: broker SQUAD-9 ở `localhost:19092`, SQUAD-10 ở `localhost:29092`, SQUAD-4 ở `localhost:39092`. Gửi thử bằng `tools/send.sh`. PMS chỉ trả lời khi module tương ứng đã viết handler.

## Definition of Done

**Riêng card này**

- [ ] Trả tiền rồi tạo booking: `PENDING_APPROVAL`.
- [ ] Trả sau `expiresAt`: `QUOTE_EXPIRED` và hoàn đủ.
- [ ] Sai phiên của đơn khác: `QUOTE_MISMATCH`, không hoàn đơn nào.
- [ ] PayPal `PENDING`: `BOOKING_UNAVAILABLE`, không tạo, không từ chối là chưa trả.

**Chung**

- [ ] Build và test của repo xanh.
- [ ] Message gửi và nhận khớp ví dụ trong contract.
- [ ] Đã chạy thử với PMS local (PC-05) hoặc PMS đã deploy.
- [ ] Một người trong team review, merge và deploy.
- [ ] Cập nhật trạng thái card và issue.

## Ghi chú

- Chưa có trong Sprint 5, 6. Cần PayPal Sandbox (INF-TD-01).

## Câu hỏi

Agent ghi chỗ contract không nói rõ vào đây rồi dừng. Chưa có.

## 🔗 Liên kết kiến thức
- [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/01-definition-of-done|Definition of Done chung]]
- [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/04-agent-kit|Agent Kit]]
