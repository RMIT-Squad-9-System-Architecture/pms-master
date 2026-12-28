---
tags: [planning, milestone-2, pms, task-card, pps]
task: CP10-05
team: team-19
pic: "[CẦN ĐIỀN]"
status: ⚪
depends: [PC-07]
due: "04/01"
created: 2026-12-27
updated: 2026-12-28
---
# 🖥️ CP10-05 Trả lời rating của khách mình (PMS-API-17, 18)

> [!abstract] Mục tiêu
> PMS lấy được điểm và review mà khách của platform này đã viết.

**Điều hướng:** ⬆ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-19/00-index|Team 19]] · [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/00-index|Task Breakdown]]

| Loại | PIC | Hạn | Cần trước |
|---|---|---|---|
| Code trong repo portal của team | [CẦN ĐIỀN] | 04/01 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/PC-07-contract-fixtures\|PC-07]] |

## Đọc

P5 §3, §4, §5, §6

Mở: [P5](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/05-rating-operations.md).

## Việc cần làm

1. Consumer `pms.rating.summaries.request` (1 đến 100 provider): trả điểm, số review, `asOf`, chỉ review của khách mình; không có thì `reviewCount` 0.
2. Consumer `pms.rating.reviews.request`: tối đa 10 review, mới nhất trước, không có ID, email, số điện thoại khách; preset feedback gửi bằng nhãn.
3. Trả lời trong 3 giây.

## PMS local (có từ 28/12)

Clone `pms-service`, chạy `docker compose up -d --wait` rồi `./mvnw spring-boot:run`: broker SQUAD-9 ở `localhost:19092`, SQUAD-10 ở `localhost:29092`, SQUAD-4 ở `localhost:39092`. Gửi thử bằng `tools/send.sh`. PMS chỉ trả lời khi module tương ứng đã viết handler.

## Definition of Done

**Riêng card này**

- [ ] Response khớp fixture P5 §5, §6.
- [ ] Review đã xóa không còn được trả.
- [ ] Payload không có dữ liệu nhận diện khách.

**Chung**

- [ ] Build và test của repo xanh.
- [ ] Message gửi và nhận khớp ví dụ trong contract.
- [ ] Đã chạy thử với PMS local (PC-05) hoặc PMS đã deploy.
- [ ] Một người trong team review, merge và deploy.
- [ ] Cập nhật trạng thái card và issue.

## Ghi chú

- Repo và cách review là của team CP. DoD ghi ở đây là mức tối thiểu để nối được với PMS.

## Câu hỏi

Agent ghi chỗ contract không nói rõ vào đây rồi dừng. Chưa có.

## 🔗 Liên kết kiến thức
- [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/01-definition-of-done|Definition of Done chung]]
- [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/04-agent-kit|Agent Kit]]
