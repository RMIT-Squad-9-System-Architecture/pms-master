---
tags: [planning, milestone-2, pms, task-card, pps]
task: BR-02
team: team-17
pic: "Tran Nhat Minh"
status: ⚪
depends: [BR-01]
due: "02/01"
created: 2026-12-27
updated: 2026-12-28
---
# 🧩 BR-02 Chuyển tạo booking (PMS-API-07, 13)

> [!abstract] Mục tiêu
> Một đơn chỉ ra tối đa một booking, kể cả khi mạng lỗi hay gửi lại.

**Điều hướng:** ⬆ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/00-index|Team 17]] · [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/00-index|Task Breakdown]]

| Loại | PIC | Hạn | Cần trước |
|---|---|---|---|
| Code trong `pms-service` | [CẦN ĐIỀN] (đề xuất: Tran Dinh Hai) | 02/01 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-01-quote-relay\|BR-01]] |

## Đọc

P2 §3, §4.3, §7; P3 §8

Mở: [P2](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/02-booking-operations.md), [P3](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/03-provider-portal-operations.md).

## Việc cần làm

1. Đọc create; khóa theo (`squadCode`, `orderId`); đơn đã xử lý thì trả kết quả đã lưu, sau khi `booking.payment` kiểm khớp đơn (BR-09).
2. Kiểm gói còn hạn lúc đọc attempt đầu trong cửa sổ 10 giây; `quoteId` không biết thì `QUOTE_NOT_FOUND`.
3. Chuyển cho chủ phòng: `pmsBookingId` làm key, `deadlineAt` = `sentAt` + 30 giây, `requestingSquadCode`, `guest` (4 field), `adults`, `children`, `payment` lấy từ `booking.payment` (BR-09).
4. Chờ 3 giây, gửi lại sau 1 giây; trong 7 giây trả `CREATED` kèm booking, hoặc `OUTCOME_UNKNOWN` (status `OK`, không có `error`).
5. Lời từ chối đọc được sau khi đã gửi lại chỉ là kết quả cuối khi có `details.keyClosed` `true`.
6. Attempt 4 đã quá cửa sổ mà chưa chuyển lần nào thì kết thúc `DEADLINE_EXPIRED`.
7. Giữ thông tin khách chỉ khi còn có thể phải gửi lại; xóa khi có kết quả cuối.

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

- [ ] Gửi lại cùng `orderId`: cùng kết quả; chủ phòng nhận cùng `pmsBookingId` và `deadlineAt`.
- [ ] Chủ phòng im lặng: `OUTCOME_UNKNOWN` trong 7 giây, không có `error`.
- [ ] Từ chối không có `keyClosed` sau khi gửi lại: vẫn `OUTCOME_UNKNOWN`.
- [ ] `NOT_ENOUGH_ROOMS` ở lần đọc đầu: response lỗi, `details` có `orderId` và `pmsBookingId`.
- [ ] Sau kết quả cuối, cột thông tin khách rỗng.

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
