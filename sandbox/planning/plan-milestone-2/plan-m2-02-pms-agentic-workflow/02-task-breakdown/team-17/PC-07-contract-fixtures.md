---
tags: [planning, milestone-2, pms, task-card, pps]
task: PC-07
team: team-17
pic: "[CẦN ĐIỀN] (đề xuất: Luong Chi Bach)"
status: ⚪
depends: [PC-03]
due: "29/12"
created: 2026-12-27
updated: 2026-12-27
---
# 🧩 PC-07 Fixture từ ví dụ trong contract

> [!abstract] Mục tiêu
> Mọi module viết test từ cùng một bộ ví dụ, không tự chế message.

**Điều hướng:** ⬆ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/00-index|Team 17]] · [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/00-index|Task Breakdown]]

| Loại | PIC | Hạn | Cần trước |
|---|---|---|---|
| Code trong `pms-service` | [CẦN ĐIỀN] (đề xuất: Luong Chi Bach) | 29/12 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/PC-03-module-skeleton\|PC-03]] |

## Việc cần làm

1. Chép các ví dụ JSON trong part 1 đến 5 vào `src/test/resources/contract/<part>/`, tên file ghi số mục.
2. Viết helper so sánh message, bỏ qua `messageId` và `sentAt`.
3. Viết test đọc được mọi fixture.

## Definition of Done

**Riêng card này**

- [ ] Mỗi PMS-API từ 01 đến 20 có ít nhất một fixture request và response (API một chiều chỉ có message gửi).
- [ ] Test đọc toàn bộ fixture xanh.
- [ ] Chỗ ví dụ lệch với bảng field được ghi thành câu hỏi cho người giữ contract (PQ-3505).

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
