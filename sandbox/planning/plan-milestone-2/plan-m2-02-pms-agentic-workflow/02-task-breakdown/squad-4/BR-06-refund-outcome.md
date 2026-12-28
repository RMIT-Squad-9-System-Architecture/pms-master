---
tags: [planning, milestone-2, pms, task-card, pps]
task: BR-06
team: squad-4
pic: "[CẦN ĐIỀN] (Squad 4)"
status: ⚪
depends: [BR-03, BR-05]
due: "05/01"
created: 2026-12-27
updated: 2026-12-28
---
# 🧩 BR-06 Chuyển trạng thái hoàn tiền (FUNDS_UPDATED)

> [!abstract] Mục tiêu
> Squad đặt biết tiền đã hoàn hay hoàn lỗi, và create treo được kết thúc khi tiền đã trả lại.

**Điều hướng:** ⬆ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/00-index|Squad 4]] · [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/00-index|Task Breakdown]]

| Loại | PIC | Hạn | Cần trước |
|---|---|---|---|
| Code trong `pms-service` | [CẦN ĐIỀN] (Squad 4) | 05/01 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-03-reconcile-create-resolved\|BR-03]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-05-receptionist-decision\|BR-05]] |

## Đọc

P4 §5, §6; P2 §9

Mở: [P2](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/02-booking-operations.md), [P4](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/04-payment-operations.md).

## Việc cần làm

1. Đọc `pms.reservation.payment.outcome` (key `orderId`), chỉ nhận từ squad đã cấp quote cho (`requestingSquadCode`, `orderId`).
2. Lưu theo (`requestingSquadCode`, `orderId`) kèm `version`, kể cả khi chưa đọc create nào.
3. Publish `FUNDS_UPDATED` (`PENDING`, `SUCCEEDED`, `FAILED`), giữ nguyên `version`.
4. Chỉ `UNUSED_PAYMENT_RECOVERED` + `REFUNDED` mới kết thúc create treo: thêm `CREATE_RESOLVED` `FAILED` / `NOT_CREATED` với `outcomeId` riêng.
5. Cùng `version` mà nội dung khác: giữ bản đầu, ghi log cho người vận hành.
6. Cho BR-07 phát lại các message hoàn tiền đã lưu, giữ đúng `outcomeId` và `version`.

## Đã có trên `main` của pms-service (28/12)

PC-02 đến PC-07 đã merge ([#4](https://github.com/RMIT-Squad-9-System-Architecture/pms-service/pull/4), [#5](https://github.com/RMIT-Squad-9-System-Architecture/pms-service/pull/5)). Tách branch từ `main`, đọc `AGENTS.md`.

- Đọc một topic: thêm bean `MessageHandler` trong package `consumer` của module, trả `Reply.ok` hoặc `Reply.error`; `common` lo envelope và topic trả lời. Không tự tạo Kafka producer hay consumer.
- Gửi message không phải câu trả lời: `PmsOutbox.send(...)`; message hết giá trị sau một lúc thì truyền `sendBefore`.
- Test từ fixture trong `src/test/resources/contract/`, đọc bằng `ContractFixtures`.
- Chạy local: `docker compose up -d --wait`, `./mvnw spring-boot:run`, `tools/send.sh`.
- Viết trong `booking.payment`: interface `PaymentRules` (ở `booking`) và lớp `ForwardingPaymentRules` đã có; luật chưa viết đang ném lỗi kèm tên card.
- Đọc phòng chỉ qua view `listing.active_listing` (không ghi được).
- Request trả lời sau hoặc không trả lời thì `common` không ghi lại: mỗi lần gửi lại đều vào handler, module tự giữ bản ghi.
- Response và event chỉ được nhận diện theo `messageId`: tự nhận ra bản gửi lại theo khóa nghiệp vụ.
- Khi chuyển tiếp cho chủ phòng, envelope mang `squadCode` của squad đang đặt; nhận trả lời thì kiểm `Incoming.squadCode()` là squad chủ phòng.
- Event hoàn tiền lặp cùng `correlationId`: nhận ra bản gửi lại theo `outcomeId` hoặc `version`.

## Definition of Done

**Riêng card này**

- [ ] Nhánh A của P2 §9: hai `FUNDS_UPDATED` và một `CREATE_RESOLVED`.
- [ ] Nhánh B (đơn đã `CANCELLED`): không có `CREATE_RESOLVED`.
- [ ] `REFUND_PENDING`, `REFUND_FAILED` không kết thúc create.
- [ ] Message từ squad khác bị bỏ, có log.
- [ ] Phát lại một message hoàn tiền ra đúng `outcomeId` và `version` cũ.

**Chung**

- [ ] `./mvnw -B -ntp verify` xanh, kết quả dán vào PR.
- [ ] Chỉ sửa package và migration của module mình.
- [ ] Mỗi hành vi ở trên có test viết từ fixture; message trùng được xử lý một lần.
- [ ] Không secret, IP, em-dash trong diff.
- [ ] Một phiên agent khác review theo K1 đến K10, người của Squad 9 approve và merge.
- [ ] Cập nhật trạng thái card và issue.

## Ghi chú

- Code trong sub-package `booking.payment`. Routing record và `CREATE_RESOLVED` dùng phần của Team 17 (BR-01, BR-03, BR-05).

## Câu hỏi

Agent ghi chỗ contract không nói rõ vào đây rồi dừng. Chưa có.

## 🔗 Liên kết kiến thức
- [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/01-definition-of-done|Definition of Done chung]]
- [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/04-agent-kit|Agent Kit]]
