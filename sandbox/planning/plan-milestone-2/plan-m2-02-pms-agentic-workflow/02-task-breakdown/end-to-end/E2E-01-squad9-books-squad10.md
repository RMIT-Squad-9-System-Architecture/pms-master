---
tags: [planning, milestone-2, pms, task-card, pps]
task: E2E-01
team: end-to-end
pic: "[CẦN ĐIỀN]"
status: ⚪
depends: [CP9-04, PP10-05, BR-06, LS-03, NET-10, PC-09]
due: "07/01"
created: 2026-12-27
updated: 2026-12-27
---
# 🧪 E2E-01 Khách Squad 9 đặt và hủy phòng Squad 10

> [!abstract] Mục tiêu
> Chạy trọn vòng trên môi trường chung. Tham gia: Team 18, Team 17, Team 20.

**Điều hướng:** ⬆ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/end-to-end/00-index|End-to-end]] · [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/00-index|Task Breakdown]]

| Loại | PIC | Hạn | Cần trước |
|---|---|---|---|
| Kiểm liên squad | [CẦN ĐIỀN] | 07/01 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-18/CP9-04-cancel-and-outcome\|CP9-04]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-20/PP10-05-refunds\|PP10-05]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/BR-06-refund-outcome\|BR-06]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-18/LS-03-rooms\|LS-03]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-20/NET-10-broker-access\|NET-10]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/PC-09-deploy-machine-5\|PC-09]] |

## Việc cần làm

1. Tìm phòng Tokyo hoặc Seoul trên CP Squad 9.
2. Báo giá, trả bằng Stripe test, tạo booking.
3. Lễ tân Squad 10 duyệt.
4. Khách hủy, hoàn tiền tới `SUCCEEDED`.

## Definition of Done

**Riêng card này**

- [ ] Mỗi bước có ảnh màn hình hoặc log kèm `correlationId`.
- [ ] PIC của mỗi team tham gia xác nhận trên issue.
- [ ] Lỗi tìm thấy được ghi, sửa, deploy và chạy lại đến khi đạt.

**Chung**

- [ ] Bằng chứng lưu trên issue để đưa vào report.
- [ ] Cập nhật trạng thái card và issue.

## Câu hỏi

Agent ghi chỗ contract không nói rõ vào đây rồi dừng. Chưa có.

## 🔗 Liên kết kiến thức
- [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/01-definition-of-done|Definition of Done chung]]
- [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/04-agent-kit|Agent Kit]]
