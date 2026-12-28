---
tags: [planning, milestone-2, pms, task-card, pps]
task: PC-05
team: team-17
pic: "Tran Nhat Minh"
status: 🟡
depends: [PC-03]
due: "29/12"
created: 2026-12-27
updated: 2026-12-28
---
# 🧩 PC-05 Môi trường local cho mọi squad

> [!abstract] Mục tiêu
> PIC của bất kỳ team nào chạy PMS và gửi thử message trên máy mình bằng một lệnh.

**Điều hướng:** ⬆ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/00-index|Team 17]] · [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/00-index|Task Breakdown]]

| Loại | PIC | Hạn | Cần trước |
|---|---|---|---|
| Code trong `pms-service` | [CẦN ĐIỀN] (đề xuất: Luong Chi Bach) | 29/12 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/PC-03-module-skeleton\|PC-03]] |

## Việc cần làm

1. `docker-compose.yml` gồm PostgreSQL, một Kafka broker cho `SQUAD-9`, một cho `SQUAD-10`, một cho `SQUAD-4`.
2. Script gửi một file JSON vào topic của một broker và in message trả về.
3. Ghi các bước vào README.

## Definition of Done

**Riêng card này**

- [x] Từ máy sạch chỉ cần `docker compose up` và `./mvnw spring-boot:run`. (kiểm trên bản clone mới của `main`, máy đã có sẵn image và thư viện)
- [x] Script gửi một fixture và in được response. (kiểm bằng một handler tạm, không commit)
- [ ] Một người ngoài Team 17 làm theo README và chạy được.

**Chung**

- [x] `./mvnw -B -ntp verify` xanh, kết quả dán vào PR.
- [x] Chỉ sửa package và migration của module mình.
- [x] Mỗi hành vi ở trên có test viết từ fixture; message trùng được xử lý một lần.
- [x] Không secret, IP, em-dash trong diff.
- [ ] Một phiên agent khác review theo K1 đến K10, người của Squad 9 approve và merge.
- [ ] Cập nhật trạng thái card và issue.

## Câu hỏi

Agent ghi chỗ contract không nói rõ vào đây rồi dừng. Chưa có.

## Ghi chú

- 28/12: code đã vào `main` qua pms-service [#5](https://github.com/RMIT-Squad-9-System-Architecture/pms-service/pull/5). Chưa tick: approve của người Squad 9 (đã merge ngày 28/12 khi chưa có approve) và issue trên GitHub Project, và một người ngoài Team 17 làm theo README.

## 🔗 Liên kết kiến thức
- [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/01-definition-of-done|Definition of Done chung]]
- [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/04-agent-kit|Agent Kit]]
