---
tags: [planning, milestone-2, pms, task-card, pps]
task: BR-07
team: team-17
pic: "Tran Nhat Minh"
status: ⚪
depends: [BR-03, BR-06]
due: "03/01"
created: 2026-12-27
updated: 2026-12-28
---
# 🧩 BR-07 Gửi lại outcome khi squad báo bị mất

> [!abstract] Mục tiêu
> Người vận hành publish lại được outcome đã lưu, đúng `outcomeId` cũ.

**Điều hướng:** ⬆ [Team 17](../00-index.md) · [Task Breakdown](../../00-index.md)

| Loại | PIC | Hạn | Cần trước |
|---|---|---|---|
| Code trong `pms-service` | Tran Nhat Minh | 03/01 | [BR-03](../phase-2/BR-03-reconcile-create-resolved.md), [BR-06](../../squad-4/phase-3/BR-06-refund-outcome.md) |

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
- [Definition of Done chung](../../01-definition-of-done.md)
- [Agent Kit](../../../04-agent-kit.md)
