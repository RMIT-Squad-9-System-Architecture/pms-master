---
tags: [planning, milestone-2, pms, task-card, pps]
task: BR-05
team: team-17
pic: "[CẦN ĐIỀN] (đề xuất: Tran Dinh Hai)"
status: ⚪
depends: [BR-02]
due: "04/01"
created: 2026-12-27
updated: 2026-12-27
---
# 🧩 BR-05 Chuyển quyết định của lễ tân (PMS-API-15, 09)

> [!abstract] Mục tiêu
> Khách ở platform khác thấy booking được duyệt hay bị từ chối.

**Điều hướng:** ⬆ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/00-index|Team 17]] · [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/00-index|Task Breakdown]]

| Loại | PIC | Hạn | Cần trước |
|---|---|---|---|
| Code trong `pms-service` | [CẦN ĐIỀN] (đề xuất: Tran Dinh Hai) | 04/01 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-02-create-relay\|BR-02]] |

## Đọc

P2 §9; P3 §10

Mở: [P2](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/02-booking-operations.md), [P3](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/03-provider-portal-operations.md).

## Việc cần làm

1. Đọc `pms.reservation.outcome` trên broker chủ phòng; chỉ nhận từ squad sở hữu routing record.
2. Mỗi `outcomeId` xử lý một lần.
3. `CONFIRMED` thành `BOOKING_CONFIRMED`; `CANCELLED` thành `BOOKING_CANCELLED` trên broker squad đặt.
4. `funds` của outcome lấy từ `booking.payment` (BR-10).
5. Đơn đã hủy không được message cũ mở lại.

## Definition of Done

**Riêng card này**

- [ ] Duyệt: đúng một `BOOKING_CONFIRMED` trên đúng broker.
- [ ] Cùng `outcomeId` hai lần: một lần publish.
- [ ] Outcome từ squad không sở hữu bị bỏ, có log.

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
