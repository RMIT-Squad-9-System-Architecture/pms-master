---
tags: [planning, milestone-2, pms, task-card, pps]
task: BR-03
team: team-17
pic: "[CẦN ĐIỀN] (đề xuất: Tran Dinh Hai)"
status: ⚪
depends: [BR-02]
due: "03/01"
created: 2026-12-27
updated: 2026-12-27
---
# 🧩 BR-03 Đối soát và CREATE_RESOLVED

> [!abstract] Mục tiêu
> Mọi create kết thúc bằng đúng một `CREATE_RESOLVED`, không bao giờ tự coi hết giờ là thất bại.

**Điều hướng:** ⬆ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/00-index|Team 17]] · [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/00-index|Task Breakdown]]

| Loại | PIC | Hạn | Cần trước |
|---|---|---|---|
| Code trong `pms-service` | [CẦN ĐIỀN] (đề xuất: Tran Dinh Hai) | 03/01 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-02-create-relay\|BR-02]] |

## Đọc

P2 §7, §9, §10; P3 §8

Mở: [P2](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/02-booking-operations.md), [P3](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/03-provider-portal-operations.md).

## Việc cần làm

1. Job gửi lại create chưa có kết quả: mỗi phút trong 30 phút, sau đó khoảng 10 phút, giữ `pmsBookingId` và `deadlineAt` gốc.
2. Kết quả cuối: `CREATED`, hoặc `FAILED` kèm `failureCode` (mã từ chối có `keyClosed`, `NOT_CREATED`, `DEADLINE_EXPIRED`, `CANCELLED`).
3. Lưu outcome trước, rồi publish `pms.booking.outcome` qua outbox, key `orderId`, `correlationId` = `outcomeId`.
4. `BOOKING_NOT_FOUND` không có `keyClosed` thì tiếp tục gửi lại; không bao giờ chuyển mã này cho CP.
5. Ghi log cảnh báo khi một key chờ quá 30 phút.

## Definition of Done

**Riêng card này**

- [ ] Tắt chủ phòng giả, tạo booking, bật lại: đúng một `CREATE_RESOLVED`.
- [ ] Khởi động lại PMS giữa chừng vẫn ra kết quả.
- [ ] `BOOKING_NOT_FOUND` trần không sinh outcome; có `keyClosed` thì `FAILED` / `NOT_CREATED`.
- [ ] Outcome lưu trong database không có `reason`, `cancellationReason`.
- [ ] Có dòng log cho key chờ quá 30 phút.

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
