---
tags: [planning, milestone-2, pms, task-card, pps]
task: BR-01
team: team-17
pic: "Tran Nhat Minh"
status: ⚪
depends: [PC-04, PC-06]
due: "31/12"
created: 2026-12-27
updated: 2026-12-28
---
# 🧩 BR-01 Chuyển báo giá (PMS-API-06, 12)

> [!abstract] Mục tiêu
> Khách của squad này xin được giá cho phòng của squad khác trong 7 giây.

**Điều hướng:** ⬆ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/00-index|Team 17]] · [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/00-index|Task Breakdown]]

| Loại | PIC | Hạn | Cần trước |
|---|---|---|---|
| Code trong `pms-service` | [CẦN ĐIỀN] (đề xuất: Tran Dinh Hai) | 31/12 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/PC-04-multi-broker-kafka\|PC-04]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/PC-06-listing-read-view\|PC-06]] |

## Đọc

P2 §3, §4, §6; P3 §7

Mở: [P2](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/02-booking-operations.md), [P3](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/03-provider-portal-operations.md).

## Việc cần làm

1. Đọc `pms.booking.quote.request` trên broker của mọi squad có CP.
2. Kiểm qua view PC-06: phòng đang chia sẻ, `squadCode` trong payload đúng chủ, chủ khác squad hỏi. Sai thì `ROOM_NOT_FOUND`, không chuyển tiếp.
3. Chuyển sang broker chủ phòng trên `pms.reservation.quote.request`, key `roomId`, thêm `pmsListingId`, field thanh toán đi qua `booking.payment` (BR-08).
4. Chờ 3 giây, gửi lại một lần sau 1 giây; hết thì trả `BOOKING_UNAVAILABLE` (retryable) và không lưu lỗi này.
5. Khi thành công: cấp `pmsBookingId`, mở routing record, trả `Quote` kèm `squadCode` chủ phòng.
6. Đổi `LISTING_NOT_PUBLISHED`, `SUBSCRIPTION_INACTIVE` thành `ROOM_NOT_FOUND`.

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

- [ ] Đúng bảng Tokyo của P2 §3: quote lúc 14:59:59 được chuyển, lúc 15:00:01 trả `ROOM_NOT_FOUND`.
- [ ] Chủ phòng im lặng: trả lỗi trong 7 giây, gửi lại đúng một lần.
- [ ] Gửi lại cùng `correlationId` sau khi thành công: cùng quote; lỗi đến muộn bị bỏ qua.
- [ ] Phòng của chính squad hỏi trả `ROOM_NOT_FOUND`.
- [ ] Attempt quá 10 giây tính từ `sentAt` không được chuyển tiếp.
- [ ] Routing record không có dữ liệu khách.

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
