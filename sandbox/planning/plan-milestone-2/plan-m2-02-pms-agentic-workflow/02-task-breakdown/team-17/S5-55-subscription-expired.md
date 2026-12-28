---
tags: [planning, milestone-2, pms, task-card, pps]
task: S5-55
team: team-17
pic: "Tran Nhat Minh"
status: ⚪
depends: [S5-54]
due: "03/01"
created: 2026-12-27
updated: 2026-12-27
---
# 🖥️ S5-55 Gói hết hạn thì chặn thao tác PMS

> [!abstract] Mục tiêu
> Phòng của provider hết gói không còn được đặt từ platform khác.

**Điều hướng:** ⬆ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/00-index|Team 17]] · [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/00-index|Task Breakdown]]

| Loại | PIC | Hạn | Cần trước |
|---|---|---|---|
| Code trong repo portal của team | Tran Nhat Minh | 03/01 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/S5-54-subscription\|S5-54]] |

## Đọc

P3 §3, §12

Mở: [P3](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/03-provider-portal-operations.md).

## Việc cần làm

1. Job kiểm hạn, đổi trạng thái gói.
2. Từ chối báo giá và lần ghi đầu của create bằng `SUBSCRIPTION_INACTIVE`; booking đã có vẫn chạy tiếp và vẫn hủy được.
3. Gỡ phòng đã chia với lý do `SUBSCRIPTION_ENDED` (sau khi có S6-13).

## Definition of Done

**Riêng card này**

- [ ] Sửa hạn về hôm qua, chạy job: màn hiện hết hạn, chuông có cảnh báo.
- [ ] Request partner sau hạn bị từ chối đúng mã; booking cũ vẫn hủy được.

**Chung**

- [ ] Build và test của repo xanh.
- [ ] Message gửi và nhận khớp ví dụ trong contract.
- [ ] Đã chạy thử với PMS local (PC-05) hoặc PMS đã deploy.
- [ ] Một người trong team review, merge và deploy.
- [ ] Cập nhật trạng thái card và issue.

## Ghi chú

- Issue #300.

## Câu hỏi

Agent ghi chỗ contract không nói rõ vào đây rồi dừng. Chưa có.

## 🔗 Liên kết kiến thức
- [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/01-definition-of-done|Definition of Done chung]]
- [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/04-agent-kit|Agent Kit]]
