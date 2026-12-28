---
tags: [planning, milestone-2, pms, task-card, pps]
task: PC-06
team: team-17
pic: "[CẦN ĐIỀN] (đề xuất: Luong Chi Bach)"
status: ⚪
depends: [PC-03]
due: "29/12"
created: 2026-12-27
updated: 2026-12-27
---
# 🧩 PC-06 Bảng listing dùng chung và view chỉ đọc

> [!abstract] Mục tiêu
> Search và Booking Relay đọc cùng một định nghĩa 'phòng đang được chia sẻ'.

**Điều hướng:** ⬆ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/00-index|Team 17]] · [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/00-index|Task Breakdown]]

| Loại | PIC | Hạn | Cần trước |
|---|---|---|---|
| Code trong `pms-service` | [CẦN ĐIỀN] (đề xuất: Luong Chi Bach) | 29/12 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/PC-03-module-skeleton\|PC-03]] |

## Đọc

P1 §3, §10; P3 §3, §6

Mở: [P1](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/01-search-operations.md), [P3](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/03-provider-portal-operations.md).

## Việc cần làm

1. Viết migration cho bảng listing trong schema `listing` theo danh sách field của P1 §10 và P3 §6.1, gồm mốc `WITHDRAWN` và squad giữ `providerId`.
2. Viết view chỉ đọc: chỉ phòng `PUBLISHED` mà gói chưa hết (00:00 ngày sau `subscriptionValidTo` theo `timeZone` của chi nhánh).
3. Cấp cho `search`, `booking` và `rating` quyền đọc view, không ghi.
4. Thêm index cho `cityCode`, `providerId`, `roomId`.

## Definition of Done

**Riêng card này**

- [ ] Team 18 và Team 20 approve PR.
- [ ] Test mốc giờ: Tokyo `2026-12-20` hết hạn lúc `2026-12-20T15:00:00Z`; TP.HCM `2027-11-27` hết hạn lúc `2027-11-27T17:00:00Z`.
- [ ] Phòng đã gỡ hoặc hết gói không xuất hiện trong view.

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
