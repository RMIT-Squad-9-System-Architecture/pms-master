---
tags: [planning, milestone-2, pms, task-card, pps]
task: S5-57
team: team-17
pic: "Tran Nhat Minh"
status: ⚪
depends: []
due: "28/12"
created: 2026-12-27
updated: 2026-12-27
---
# 🖥️ S5-57 Topic và biến môi trường cho PMS Integration

> [!abstract] Mục tiêu
> Service PMS Integration của PP có đủ cấu hình để nói chuyện với broker.

**Điều hướng:** ⬆ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/00-index|Team 17]] · [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/00-index|Task Breakdown]]

| Loại | PIC | Hạn | Cần trước |
|---|---|---|---|
| Code trong repo portal của team | Tran Nhat Minh | 28/12 | Không |

## Đọc

P3 §4.2

Mở: [P3](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/03-provider-portal-operations.md).

## Việc cần làm

1. PR `pps-deploy`: biến môi trường của PMS Integration trên Máy 2; khóa PayPal để trống tới khi có sandbox.
2. Tạo các topic mà PP tiêu thụ: `pms.reservation.*.request`, `pms.listing.*.response`, `pms.rating.response`.
3. Báo CP trước khi bật quyền Kafka (INF-TD-02).

## Definition of Done

**Riêng card này**

- [ ] Service nhận đủ biến, log khởi động không báo thiếu.
- [ ] Topic có trên broker với 3 partition.

**Chung**

- [ ] Build và test của repo xanh.
- [ ] Message gửi và nhận khớp ví dụ trong contract.
- [ ] Đã chạy thử với PMS local (PC-05) hoặc PMS đã deploy.
- [ ] Một người trong team review, merge và deploy.
- [ ] Cập nhật trạng thái card và issue.

## Ghi chú

- Issue #302 trên repo tài liệu của PP.

## Câu hỏi

Agent ghi chỗ contract không nói rõ vào đây rồi dừng. Chưa có.

## 🔗 Liên kết kiến thức
- [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/01-definition-of-done|Definition of Done chung]]
- [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/04-agent-kit|Agent Kit]]
