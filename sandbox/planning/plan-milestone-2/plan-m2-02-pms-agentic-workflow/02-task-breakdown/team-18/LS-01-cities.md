---
tags: [planning, milestone-2, pms, task-card, pps]
task: LS-01
team: team-18
pic: "[CẦN ĐIỀN]"
status: ⚪
depends: [PC-04, PC-06, PC-07]
due: "31/12"
created: 2026-12-27
updated: 2026-12-27
---
# 🧩 LS-01 Danh sách thành phố của squad khác (PMS-API-01)

> [!abstract] Mục tiêu
> CP hiện được thành phố có phòng của squad khác.

**Điều hướng:** ⬆ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-18/00-index|Team 18]] · [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/00-index|Task Breakdown]]

| Loại | PIC | Hạn | Cần trước |
|---|---|---|---|
| Code trong `pms-service` | [CẦN ĐIỀN] | 31/12 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/PC-04-multi-broker-kafka\|PC-04]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/PC-06-listing-read-view\|PC-06]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/PC-07-contract-fixtures\|PC-07]] |

## Đọc

P1 §3, §4, §6

Mở: [P1](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/01-search-operations.md).

## Việc cần làm

1. Đọc `pms.search.cities.request`; đọc từ view PC-06, bỏ squad đang hỏi.
2. Trả mọi thành phố có ít nhất một phòng đang chia sẻ, kèm `squadCode`, sắp theo `countryCode` rồi `name`.
3. Database lỗi thì `SEARCH_UNAVAILABLE`.

## Definition of Done

**Riêng card này**

- [ ] Request của `SQUAD-9` không trả thành phố chỉ có phòng Squad 9.
- [ ] Gỡ hết phòng của một thành phố thì thành phố biến mất.
- [ ] Response khớp fixture.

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
