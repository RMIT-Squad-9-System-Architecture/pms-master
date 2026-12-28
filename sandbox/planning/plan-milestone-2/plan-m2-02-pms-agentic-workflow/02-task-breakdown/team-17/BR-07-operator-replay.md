---
tags: [planning, milestone-2, pms, task-card, pps]
task: BR-07
team: team-17
pic: "[CẦN ĐIỀN] (đề xuất: Tran Dinh Hai)"
status: ⚪
depends: [BR-03, BR-06]
due: "06/01"
created: 2026-12-27
updated: 2026-12-27
---
# 🧩 BR-07 Gửi lại outcome khi squad báo bị mất

> [!abstract] Mục tiêu
> Người vận hành publish lại được outcome đã lưu, đúng `outcomeId` cũ.

**Điều hướng:** ⬆ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/00-index|Team 17]] · [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/00-index|Task Breakdown]]

| Loại | PIC | Hạn | Cần trước |
|---|---|---|---|
| Code trong `pms-service` | [CẦN ĐIỀN] (đề xuất: Tran Dinh Hai) | 06/01 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-03-reconcile-create-resolved\|BR-03]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/BR-06-refund-outcome\|BR-06]] |

## Đọc

P2 §10

Mở: [P2](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/02-booking-operations.md).

## Việc cần làm

1. Lệnh nội bộ nhận (`squadCode`, `orderId`), tìm routing record cả trong archive, publish lại outcome đã lưu.
2. Phát lại cả message hoàn tiền qua `booking.payment` (BR-06).
3. Không mở endpoint ra internet.
4. Viết runbook theo quy trình P2 §10: issue công khai không có dữ liệu đơn, chi tiết qua Teams, kiểm đúng người.

## Definition of Done

**Riêng card này**

- [ ] Replay phát đúng `outcomeId` cũ.
- [ ] Lệnh không gọi được từ cổng 443 công khai.
- [ ] Không có outcome lưu thì lệnh nói rõ rơi vào trường hợp nào trong ba trường hợp của contract.
- [ ] Runbook có trong repo, không chứa `orderId` thật.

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
