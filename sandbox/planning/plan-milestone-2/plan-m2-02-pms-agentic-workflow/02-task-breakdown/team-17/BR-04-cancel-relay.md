---
tags: [planning, milestone-2, pms, task-card, pps]
task: BR-04
team: team-17
pic: "Tran Nhat Minh"
status: ⚪
depends: [BR-02]
due: "03/01"
created: 2026-12-27
updated: 2026-12-28
---
# 🧩 BR-04 Chuyển hủy (PMS-API-08, 14)

> [!abstract] Mục tiêu
> Khách hủy được cả khi chưa biết booking đã tạo hay chưa.

**Điều hướng:** ⬆ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/00-index|Team 17]] · [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/00-index|Task Breakdown]]

| Loại | PIC | Hạn | Cần trước |
|---|---|---|---|
| Code trong `pms-service` | [CẦN ĐIỀN] (đề xuất: Tran Dinh Hai) | 03/01 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-02-create-relay\|BR-02]] |

## Đọc

P2 §8; P3 §9

Mở: [P2](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/02-booking-operations.md), [P3](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/03-provider-portal-operations.md).

## Việc cần làm

1. Đọc cancel theo (`squadCode`, `orderId`); đơn không có thì `BOOKING_NOT_FOUND`. Luật `requestedAt` do `booking.payment` kiểm (BR-10).
2. Chưa chuyển create nào: đánh dấu hủy, trả `CANCELLED` ngay, vẫn chuyển cancel cho chủ phòng và không bao giờ chuyển create sau đó.
3. Create chưa có kết quả: chuyển cancel theo key; cờ `createUnresolved` do `booking.payment` đặt (BR-10).
4. `CANCELLED` kèm booking hoặc `BOOKING_NOT_FOUND` có `keyClosed` là kết quả cuối; `BOOKING_IN_PROGRESS`, trả lời trần hay im lặng thì `OUTCOME_UNKNOWN` và gửi lại.
5. Từ chối cuối (`CANCELLATION_NOT_ALLOWED`, `BOOKING_ENDED`, `INVALID_REQUEST`): response lỗi và đúng một `CANCELLATION_REFUSED`.
6. Mỗi lần hủy xong phát một `BOOKING_CANCELLED` kèm `funds` lấy từ `booking.payment` (BR-10).

## Đã có trên `main` của pms-service (28/12)

PC-02 đến PC-07 đã merge ([#4](https://github.com/RMIT-Squad-9-System-Architecture/pms-service/pull/4), [#5](https://github.com/RMIT-Squad-9-System-Architecture/pms-service/pull/5)). Tách branch từ `main`, đọc `AGENTS.md`.

- Đọc một topic: thêm bean `MessageHandler` trong package `consumer` của module, trả `Reply.ok` hoặc `Reply.error`; `common` lo envelope và topic trả lời. Không tự tạo Kafka producer hay consumer.
- Gửi message không phải câu trả lời: `PmsOutbox.send(...)`; message hết giá trị sau một lúc thì truyền `sendBefore`.
- Test từ fixture trong `src/test/resources/contract/`, đọc bằng `ContractFixtures`.
- Chạy local: `docker compose up -d --wait`, `./mvnw spring-boot:run`, `tools/send.sh`.
- Đọc phòng chỉ qua view `listing.active_listing` (không ghi được).
- Request trả lời sau hoặc không trả lời thì `common` không ghi lại: mỗi lần gửi lại đều vào handler, module tự giữ bản ghi.
- Response và event chỉ được nhận diện theo `messageId`: tự nhận ra bản gửi lại theo khóa nghiệp vụ.
- Khi chuyển tiếp cho chủ phòng, envelope mang `squadCode` của squad đang đặt; nhận trả lời thì kiểm `Incoming.squadCode()` là squad chủ phòng.

## Definition of Done

**Riêng card này**

- [ ] Hủy trước create: `CANCELLED`, create đến sau không được chuyển.
- [ ] Chủ phòng trả `BOOKING_IN_PROGRESS`: `OUTCOME_UNKNOWN`, sau đó `BOOKING_CANCELLED`.
- [ ] Bị chính sách từ chối: có response lỗi và đúng một `CANCELLATION_REFUSED`.
- [ ] Gửi lại cancel đã xong: kết quả cũ.
- [ ] Hủy làm create kết thúc: một `CREATE_RESOLVED` `FAILED` / `CANCELLED`, không có cái thứ hai.

**Chung**

- [ ] `./mvnw -B -ntp verify` xanh, kết quả dán vào PR.
- [ ] Chỉ sửa package và migration của module mình.
- [ ] Mỗi hành vi ở trên có test viết từ fixture; message trùng được xử lý một lần.
- [ ] Không secret, IP, em-dash trong diff.
- [ ] Một phiên agent khác review theo K1 đến K10, người của Squad 9 approve và merge.
- [ ] Cập nhật trạng thái card và issue.

## Câu hỏi

Agent ghi chỗ contract không nói rõ vào đây rồi dừng. Chưa có.

## 🔗 Liên kết kiến thức
- [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/01-definition-of-done|Definition of Done chung]]
- [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/04-agent-kit|Agent Kit]]
