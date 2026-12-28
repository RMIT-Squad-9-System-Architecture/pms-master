---
tags: [planning, milestone-2, pms, task-card, pps]
task: BR-09
team: squad-4
pic: "[CẦN ĐIỀN] (Squad 4)"
status: ⚪
depends: [BR-08, BR-02]
due: "03/01"
created: 2026-12-27
updated: 2026-12-28
---
# 🧩 BR-09 Payment khi tạo booking (PMS-API-07, 13)

> [!abstract] Mục tiêu
> Create chỉ đi tiếp khi đúng đơn, đúng quote, đúng phiên trả tiền, và lỗi thanh toán về CP đúng mã.

**Điều hướng:** ⬆ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/00-index|Squad 4]] · [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/00-index|Task Breakdown]]

| Loại | PIC | Hạn | Cần trước |
|---|---|---|---|
| Code trong `pms-service` | [CẦN ĐIỀN] (Squad 4) | 03/01 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/BR-08-payment-quote\|BR-08]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-02-create-relay\|BR-02]] |

## Đọc

P4 §4, §9; P3 §8; P2 §4.3, §7, §10

Mở: [P2](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/02-booking-operations.md), [P3](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/03-provider-portal-operations.md), [P4](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/04-payment-operations.md).

## Việc cần làm

1. `payment` của create chỉ có `mode` (`OWNER_COLLECTED`) và `paymentSessionId`; sai thì `INVALID_REQUEST`.
2. Kiểm (`requestingSquadCode`, `orderId`, `quoteId`, `paymentSessionId`) khớp routing record trước khi trả kết quả đã lưu; lệch thì `QUOTE_MISMATCH` không kèm dữ liệu booking, kết quả đã lưu giữ nguyên.
3. Chuyển đúng `QUOTE_EXPIRED`, `QUOTE_SUPERSEDED`, `PAYMENT_NOT_COMPLETED`, `PAYMENT_AMOUNT_MISMATCH` cùng `details.reason`, `details.keyClosed`, `details.refunded`.
4. Đổi `refund` trong lời từ chối thành `funds`.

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

## Definition of Done

**Riêng card này**

- [ ] Message create tới chủ phòng không có `capturedAt`, `status`, `amount`, `collectedBySquadCode`, `gateway`, `reference`, `payoutReceiver`.
- [ ] Create mang `paymentSessionId` của đơn khác nhận `QUOTE_MISMATCH`, không lộ booking, kết quả gốc không đổi.
- [ ] Bốn mã lỗi thanh toán đều có test.
- [ ] Từ chối kèm `refund` `REFUND_PENDING` ra `funds` `OWNER_REFUND` / `PENDING` có `version`.

**Chung**

- [ ] `./mvnw -B -ntp verify` xanh, kết quả dán vào PR.
- [ ] Chỉ sửa package và migration của module mình.
- [ ] Mỗi hành vi ở trên có test viết từ fixture; message trùng được xử lý một lần.
- [ ] Không secret, IP, em-dash trong diff.
- [ ] Một phiên agent khác review theo K1 đến K10, người của Squad 9 approve và merge.
- [ ] Cập nhật trạng thái card và issue.

## Ghi chú

- Broker Squad 4 không có topic `pms.booking.*`: test với broker `SQUAD-9`, `SQUAD-10` local (PC-05).

## Câu hỏi

Agent ghi chỗ contract không nói rõ vào đây rồi dừng. Chưa có.

## 🔗 Liên kết kiến thức
- [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/01-definition-of-done|Definition of Done chung]]
- [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/04-agent-kit|Agent Kit]]
