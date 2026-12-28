---
tags: [planning, milestone-2, pms, task-card, pps]
task: PC-08
team: team-17
pic: "Tran Nhat Minh"
status: ⚪
depends: []
due: "29/12"
created: 2026-12-27
updated: 2026-12-28
---
# 🔧 PC-08 Cho PMS vào broker của Squad 9

> [!abstract] Mục tiêu
> PMS trên Máy 5 nối được broker Máy 4 của Squad 9 với user riêng, chỉ đụng topic `pms.*`.

**Điều hướng:** ⬆ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/00-index|Team 17]] · [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/00-index|Task Breakdown]]

| Loại | PIC | Hạn | Cần trước |
|---|---|---|---|
| Hạ tầng | [CẦN ĐIỀN] (đề xuất: Luong Chi Bach) | 29/12 | Không |

## Đọc

P1 §4.2; P3 §4.2; PMS plan §5

Mở: [P1](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/01-search-operations.md), [P3](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/03-provider-portal-operations.md), [PMS plan](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/design-rationales/01-pms-plan.md).

## Việc cần làm

1. Tạo user SASL/SCRAM riêng cho PMS trên broker Máy 4.
2. Khai báo ACL chỉ cho `pms.*`; không cho `rs.*`, `cp.*`, `pp.*`.
3. Chỉ mở cổng broker cho Máy 5; đưa CA nội bộ của PP vào truststore của PMS.
4. Cấp user `pp-pms` quyền ghi và đọc đúng topic ở P3 §4.2.
5. Ghi tên biến vào registry DevOps, không ghi giá trị.

## Definition of Done

**Riêng card này**

- [ ] Từ Máy 5, client dùng user PMS đọc ghi được một topic `pms.*`.
- [ ] Sau khi INF-TD-02 bật authorizer: cùng user bị từ chối trên một topic `pp.*`. Trước đó ghi rõ là ACL đã khai nhưng chưa có hiệu lực.
- [ ] Repo không có IP hay mật khẩu.

**Chung**

- [ ] Có lệnh kiểm kèm kết quả dán vào issue.
- [ ] Không secret, IP nào trong repo.
- [ ] Tên biến mới ghi vào registry DevOps.
- [ ] Cập nhật trạng thái card và issue.

## Câu hỏi

Agent ghi chỗ contract không nói rõ vào đây rồi dừng. Chưa có.

## Ghi chú

- 28/12, theo code trên `main`: PMS dùng SASL/SCRAM-SHA-512 qua TLS, consumer group `pms`, và tự tạo topic (3 partition) nên user cần quyền tạo, đọc, ghi trên `pms.*`, gồm cả topic `<topic>.dlt` của listing, booking và reservation. Biến: `PMS_KAFKA_SQUAD9_BOOTSTRAP_SERVERS`, `_USERNAME`, `_PASSWORD`, `_TRUSTSTORE` (file CA dạng PEM).

## 🔗 Liên kết kiến thức
- [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/01-definition-of-done|Definition of Done chung]]
- [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/04-agent-kit|Agent Kit]]
