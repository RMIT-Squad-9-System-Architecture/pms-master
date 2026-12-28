---
tags: [planning, milestone-2, pms, task-card, pps]
task: S5-56
team: team-17
pic: "Tran Nhat Minh"
status: ⚪
depends: [S5-57]
due: "03/01"
created: 2026-12-27
updated: 2026-12-27
---
# 🖥️ S5-56 Bản sao provider, chi nhánh, phòng từ event

> [!abstract] Mục tiêu
> PMS Integration có đủ dữ liệu để publish mà không gọi service khác.

**Điều hướng:** ⬆ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/00-index|Team 17]] · [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/00-index|Task Breakdown]]

| Loại | PIC | Hạn | Cần trước |
|---|---|---|---|
| Code trong repo portal của team | Tran Nhat Minh | 03/01 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/S5-57-pp-infra\|S5-57]] |

## Việc cần làm

1. Consumer `ProviderChanged`, event chi nhánh và listing; upsert theo ID, bỏ event cũ theo version.
2. Dựng lại được từ đầu topic. Database `pms_integration`.

## Definition of Done

**Riêng card này**

- [ ] Tạo provider, chi nhánh, phòng trên app: thấy hàng trong `pms_integration`.
- [ ] Đọc lại topic không tạo hàng trùng; event version cũ bị bỏ.

**Chung**

- [ ] Build và test của repo xanh.
- [ ] Message gửi và nhận khớp ví dụ trong contract.
- [ ] Đã chạy thử với PMS local (PC-05) hoặc PMS đã deploy.
- [ ] Một người trong team review, merge và deploy.
- [ ] Cập nhật trạng thái card và issue.

## Ghi chú

- Issue #301. Cần S5-28, S5-29 đã lên `main`.

## Câu hỏi

Agent ghi chỗ contract không nói rõ vào đây rồi dừng. Chưa có.

## 🔗 Liên kết kiến thức
- [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/01-definition-of-done|Definition of Done chung]]
- [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/04-agent-kit|Agent Kit]]
