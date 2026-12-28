---
tags: [planning, milestone-2, pms, task-card, pps]
task: CP10-06
team: team-19
pic: "[CẦN ĐIỀN]"
status: ⚪
depends: [CP10-05, RS-02, RS-03]
due: "05/01"
created: 2026-12-27
updated: 2026-12-28
---
# 🖥️ CP10-06 Hiện rating và review của platform khác

> [!abstract] Mục tiêu
> Provider có cùng một điểm trên hai platform.

**Điều hướng:** ⬆ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-19/00-index|Team 19]] · [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/00-index|Task Breakdown]]

| Loại | PIC | Hạn | Cần trước |
|---|---|---|---|
| Code trong repo portal của team | [CẦN ĐIỀN] | 05/01 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-19/CP10-05-rating-source\|CP10-05]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-19/RS-02-review-relay\|RS-02]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-19/RS-03-partner-summaries\|RS-03]] |

## Đọc

P5 §3, §7, §8, §11

Mở: [P5](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/05-rating-operations.md).

## Việc cần làm

1. Provider của squad mình: gọi PMS-API-19 rồi gộp với điểm của mình theo P5 §3.4.
2. Review của platform khác: PMS-API-20, cache tối đa 60 giây, hiện như văn bản thuần.
3. Nguồn thiếu không bao giờ tính là 0 review.

## PMS local (có từ 28/12)

Clone `pms-service`, chạy `docker compose up -d --wait` rồi `./mvnw spring-boot:run`: broker SQUAD-9 ở `localhost:19092`, SQUAD-10 ở `localhost:29092`, SQUAD-4 ở `localhost:39092`. Gửi thử bằng `tools/send.sh`. PMS chỉ trả lời khi module tương ứng đã viết handler.

## Definition of Done

**Riêng card này**

- [ ] Ca 1: 4.0 từ 10 và 4.6 từ 30 hiện 4.5 từ 40.
- [ ] Ca 2, 4, 8, 9 của P5 §11 đạt.

**Chung**

- [ ] Build và test của repo xanh.
- [ ] Message gửi và nhận khớp ví dụ trong contract.
- [ ] Đã chạy thử với PMS local (PC-05) hoặc PMS đã deploy.
- [ ] Một người trong team review, merge và deploy.
- [ ] Cập nhật trạng thái card và issue.

## Ghi chú

- Repo và cách review là của team CP. DoD ghi ở đây là mức tối thiểu để nối được với PMS.
- Portal đọc `pms.rating.partner-reviews.response` nên là bên tạo topic: đặt retention 1 giờ (P5 §3.5).

## Câu hỏi

Agent ghi chỗ contract không nói rõ vào đây rồi dừng. Chưa có.

## 🔗 Liên kết kiến thức
- [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/01-definition-of-done|Definition of Done chung]]
- [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/04-agent-kit|Agent Kit]]
