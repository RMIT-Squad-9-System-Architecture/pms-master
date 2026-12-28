---
tags: [planning, milestone-2, pms, task-card, pps]
task: E2E-05
team: end-to-end
pic: "[CẦN ĐIỀN]"
status: ⚪
depends: [BR-03, PC-09]
due: "08/01"
created: 2026-12-27
updated: 2026-12-27
---
# 🧪 E2E-05 Diễn tập lỗi: chủ phòng tắt và một instance PMS tắt

> [!abstract] Mục tiêu
> Chạy trọn vòng trên môi trường chung. Tham gia: Team 17 và một squad đối tác.

**Điều hướng:** ⬆ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/end-to-end/00-index|End-to-end]] · [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/00-index|Task Breakdown]]

| Loại | PIC | Hạn | Cần trước |
|---|---|---|---|
| Kiểm liên squad | [CẦN ĐIỀN] | 08/01 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-03-reconcile-create-resolved\|BR-03]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/PC-09-deploy-machine-5\|PC-09]] |

## Việc cần làm

1. Tắt PP chủ phòng rồi tạo booking: đơn ở `OUTCOME_UNKNOWN`.
2. Bật lại: đơn tự có kết quả.
3. Tắt `pms-1`, chạy lại một lần tìm và đặt.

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
