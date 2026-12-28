---
tags: [planning, milestone-2, pms, task-card, pps]
task: BR-08
team: squad-4
pic: "[CẦN ĐIỀN] (Squad 4)"
status: ⚪
depends: [PC-03, PC-07]
due: "01/01"
created: 2026-12-27
updated: 2026-12-28
---
# 🧩 BR-08 Payment trong báo giá (PMS-API-06, 12)

> [!abstract] Mục tiêu
> Khách của squad này nhận được link trả tiền và chính sách hủy của chủ phòng.

**Điều hướng:** ⬆ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/00-index|Squad 4]] · [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/00-index|Task Breakdown]]

| Loại | PIC | Hạn | Cần trước |
|---|---|---|---|
| Code trong `pms-service` | [CẦN ĐIỀN] (Squad 4) | 01/01 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/PC-03-module-skeleton\|PC-03]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/PC-07-contract-fixtures\|PC-07]] |

## Đọc

P4 §2, §3, §9; P3 §7; P2 §6, §10

Mở: [P2](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/02-booking-operations.md), [P3](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/03-provider-portal-operations.md), [P4](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/04-payment-operations.md).

## Việc cần làm

1. Viết phần báo giá của `booking.payment`; Booking Relay (BR-01) gọi qua interface do PC-03 tạo.
2. Chuyển `orderId`, `replacesOrderId`, `guests`, `successUrl`, `cancelUrl` tới chủ phòng.
3. Chuyển `payment.mode`, `paymentUrl`, `paymentSessionId`, `cancellationPolicy`, `expiresAt` về CP.
4. Giữ nguyên `details.reason` (`PREVIOUS_SESSION_NOT_CLOSED`, `PREVIOUS_ORDER_PAID`) và mã đi kèm.
5. Không lưu lỗi retryable của báo giá làm kết quả của `correlationId`: mỗi lần gửi lại đều được chuyển và kiểm lại, kể cả sau 4 attempt.
6. Đưa `quoteId`, `paymentSessionId` vào routing record.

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

- [ ] Response báo giá tới CP đủ 5 field thanh toán, khớp fixture.
- [ ] `QUOTE_MISMATCH` kèm `PREVIOUS_ORDER_PAID` tới CP nguyên vẹn.
- [ ] Gửi lại sau `PREVIOUS_SESSION_NOT_CLOSED` được chuyển tiếp tới chủ phòng, không trả lỗi đã lưu.
- [ ] PMS không lưu dữ liệu thẻ, tài khoản PayPal hay mã tham chiếu thanh toán.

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
