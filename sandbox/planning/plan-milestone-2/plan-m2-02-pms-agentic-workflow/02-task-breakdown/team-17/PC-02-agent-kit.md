---
tags: [planning, milestone-2, pms, task-card, pps]
task: PC-02
team: team-17
pic: "Tran Nhat Minh"
status: 🟡
depends: []
due: "28/12"
created: 2026-12-27
updated: 2026-12-28
---
# 🧩 PC-02 AGENTS.md và bộ kit cho agent trong pms-service

> [!abstract] Mục tiêu
> Agent của bất kỳ squad nào mở repo đều biết mình được sửa gì, đọc gì, dừng khi nào.

**Điều hướng:** ⬆ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/00-index|Team 17]] · [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/00-index|Task Breakdown]]

| Loại | PIC | Hạn | Cần trước |
|---|---|---|---|
| Code trong `pms-service` | Tran Nhat Minh | 28/12 | Không |

## Việc cần làm

1. Thêm `AGENTS.md` theo [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/04-agent-kit|Agent Kit mục 1]].
2. Thêm `CLAUDE.md` chỉ có dòng `@AGENTS.md`.
3. Thêm vào PR template ô ghi mã card và ô dán kết quả `./mvnw verify`.
4. Chép hook chặn secret `.githooks/pre-commit` từ repo tài liệu của PP, ghi cách bật vào README.

## Definition of Done

**Riêng card này**

- [x] Mở phiên agent mới, hỏi ba câu (module nào của team nào, contract ở đâu, khi nào phải dừng) và trả lời đúng cả ba.
- [x] Commit thử một file có địa chỉ IP bị hook chặn.

**Chung**

- [x] `./mvnw -B -ntp verify` xanh, kết quả dán vào PR.
- [x] Chỉ sửa package và migration của module mình.
- [x] Mỗi hành vi ở trên có test viết từ fixture; message trùng được xử lý một lần. (không áp dụng: card tài liệu)
- [x] Không secret, IP, em-dash trong diff.
- [ ] Một phiên agent khác review theo K1 đến K10, người của Squad 9 approve và merge.
- [ ] Cập nhật trạng thái card và issue.

## Ghi chú

- Làm chung một PR: [pms-service #4](https://github.com/RMIT-Squad-9-System-Architecture/pms-service/pull/4). Đã kiểm ngày 27/12: hook chặn commit có địa chỉ IP. Ngày 28/12: phiên agent mới (`claude -p`, chỉ đọc, bản clone sạch) trả lời đúng cả ba câu. Agent khác đã review K1 đến K10, đã sửa RC-01 đến RC-09.
- 28/12: code đã vào `main` qua pms-service [#4](https://github.com/RMIT-Squad-9-System-Architecture/pms-service/pull/4). Chưa tick: approve của người Squad 9 (đã merge ngày 28/12 khi chưa có approve) và issue trên GitHub Project.

## Câu hỏi

Agent ghi chỗ contract không nói rõ vào đây rồi dừng. Chưa có.

## 🔗 Liên kết kiến thức
- [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/01-definition-of-done|Definition of Done chung]]
- [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/04-agent-kit|Agent Kit]]
