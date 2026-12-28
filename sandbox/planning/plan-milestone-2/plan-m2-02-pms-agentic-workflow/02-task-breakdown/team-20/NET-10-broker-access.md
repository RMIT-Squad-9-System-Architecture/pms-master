---
tags: [planning, milestone-2, pms, task-card, pps]
task: NET-10
team: team-20
pic: "[CẦN ĐIỀN]"
status: ⚪
depends: []
due: "31/12"
created: 2026-12-27
updated: 2026-12-28
---
# 🔧 NET-10 Cho PMS vào broker của Squad 10

> [!abstract] Mục tiêu
> PMS trên Máy 5 nối được broker Squad 10 với quyền chỉ trên `pms.*`.

**Điều hướng:** ⬆ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-20/00-index|Team 20]] · [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/00-index|Task Breakdown]]

| Loại | PIC | Hạn | Cần trước |
|---|---|---|---|
| Hạ tầng | [CẦN ĐIỀN] | 31/12 | Không |

## Đọc

P1 §4.2; PMS plan §5, §10 điểm 3

Mở: [P1](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/01-search-operations.md), [PMS plan](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/design-rationales/01-pms-plan.md).

## Việc cần làm

1. Tạo user SASL/SCRAM qua TLS cho PMS, ACL chỉ `pms.*`, chỉ nhận từ địa chỉ Máy 5 (Squad 9 gửi riêng).
2. Gửi Squad 9 địa chỉ, cổng, CA qua kênh riêng.
3. Đồng bộ NTP trên mọi máy đọc, ghi `pms.*`.

## Definition of Done

**Riêng card này**

- [ ] PMS nối được và đọc ghi một topic thử.
- [ ] User PMS không đọc được topic ngoài `pms.*`.
- [ ] Không địa chỉ, mật khẩu nào nằm trong repo.

**Chung**

- [ ] Có lệnh kiểm kèm kết quả dán vào issue.
- [ ] Không secret, IP nào trong repo.
- [ ] Tên biến mới ghi vào registry DevOps.
- [ ] Cập nhật trạng thái card và issue.

## Ghi chú

- Squad 10 tự chốt team nào giữ broker.
- 28/12, theo code trên `main` của pms-service: PMS dùng SASL/SCRAM-SHA-512 qua TLS, consumer group `pms`, và tự tạo topic (3 partition) nên user cần quyền tạo, đọc, ghi trên `pms.*`, gồm cả topic `<topic>.dlt` của listing, booking và reservation. Gửi Squad 9 địa chỉ, cổng, user, mật khẩu và file CA qua kênh riêng.

## Câu hỏi

Agent ghi chỗ contract không nói rõ vào đây rồi dừng. Chưa có.

## 🔗 Liên kết kiến thức
- [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/01-definition-of-done|Definition of Done chung]]
- [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/04-agent-kit|Agent Kit]]
