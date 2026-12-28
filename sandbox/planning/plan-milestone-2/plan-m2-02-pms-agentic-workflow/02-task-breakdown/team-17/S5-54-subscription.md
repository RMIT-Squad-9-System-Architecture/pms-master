---
tags: [planning, milestone-2, pms, task-card, pps]
task: S5-54
team: team-17
pic: "Tran Nhat Minh"
status: ⚪
depends: [S5-57]
due: "30/12"
created: 2026-12-27
updated: 2026-12-27
---
# 🖥️ S5-54 Mua, gia hạn, tự động gia hạn gói PMS 200 USD

> [!abstract] Mục tiêu
> Provider mua và gia hạn gói PMS trên màn PMS.

**Điều hướng:** ⬆ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/00-index|Team 17]] · [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/00-index|Task Breakdown]]

| Loại | PIC | Hạn | Cần trước |
|---|---|---|---|
| Code trong repo portal của team | Tran Nhat Minh | 30/12 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/S5-57-pp-infra\|S5-57]] |

## Đọc

P3 §12

Mở: [P3](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/03-provider-portal-operations.md).

## Việc cần làm

1. API `GET /api/v1/pms/subscription`, `POST /api/v1/pms/subscription/checkout`, `PUT /api/v1/pms/subscription/auto-renew`.
2. Thanh toán qua adapter PayPal (trả thành công giả tới khi có sandbox, đổi thật không sửa API).
3. Kích hoạt 365 ngày; gia hạn cộng tiếp từ hạn cũ; lưu từng lần thanh toán.
4. Cho gia hạn trong 30 ngày cuối; năm mới bắt đầu sau ngày hết hạn (D18-3).
5. Màn: thẻ gói (trạng thái, hạn, ngày còn lại), quyền lợi, bảng lịch sử.

## Definition of Done

**Riêng card này**

- [ ] `owner.th` đăng ký thì còn 365 ngày.
- [ ] `owner.vn` gia hạn thì hạn cũ cộng 1 năm, thêm một dòng thanh toán.
- [ ] Màn chạy với `VITE_USE_MOCK=false`.

**Chung**

- [ ] Build và test của repo xanh.
- [ ] Message gửi và nhận khớp ví dụ trong contract.
- [ ] Đã chạy thử với PMS local (PC-05) hoặc PMS đã deploy.
- [ ] Một người trong team review, merge và deploy.
- [ ] Cập nhật trạng thái card và issue.

## Ghi chú

- Issue #299.

## Câu hỏi

Agent ghi chỗ contract không nói rõ vào đây rồi dừng. Chưa có.

## 🔗 Liên kết kiến thức
- [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/01-definition-of-done|Definition of Done chung]]
- [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/04-agent-kit|Agent Kit]]
