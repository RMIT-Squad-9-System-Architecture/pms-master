---
tags: [planning, milestone-2, pms, task-card, pps]
task: S6-15
team: team-17
pic: "Tran Nhat Minh"
status: ⚪
depends: [S5-54]
due: "04/01"
created: 2026-12-27
updated: 2026-12-27
---
# 🖥️ S6-15 API và nút bật chia sẻ phòng

> [!abstract] Mục tiêu
> Chủ phòng chọn phòng nào được chia sẻ.

**Điều hướng:** ⬆ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/00-index|Team 17]] · [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/00-index|Task Breakdown]]

| Loại | PIC | Hạn | Cần trước |
|---|---|---|---|
| Code trong repo portal của team | Tran Nhat Minh | 04/01 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/S5-54-subscription\|S5-54]] |

## Việc cần làm

1. Catalogue: API bật, tắt `shared_to_pms` cho phòng; web: nút trên màn phòng.
2. Không cho bật khi gói hết hạn.

## Definition of Done

**Riêng card này**

- [ ] Bật chia sẻ thì event phòng có `sharedToPms` = true.
- [ ] Gói hết hạn thì không bật được, màn nói lý do.

**Chung**

- [ ] Build và test của repo xanh.
- [ ] Message gửi và nhận khớp ví dụ trong contract.
- [ ] Đã chạy thử với PMS local (PC-05) hoặc PMS đã deploy.
- [ ] Một người trong team review, merge và deploy.
- [ ] Cập nhật trạng thái card và issue.

## Ghi chú

- US M2-04.3, issue #180.

## Câu hỏi

Agent ghi chỗ contract không nói rõ vào đây rồi dừng. Chưa có.

## 🔗 Liên kết kiến thức
- [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/01-definition-of-done|Definition of Done chung]]
- [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/04-agent-kit|Agent Kit]]
