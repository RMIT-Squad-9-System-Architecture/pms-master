---
tags: [planning, milestone-2, pms, task-card, pps]
task: CP10-01
team: team-19
pic: "[CẦN ĐIỀN]"
status: ⚪
depends: [LS-01]
due: "02/01"
created: 2026-12-27
updated: 2026-12-28
---
# 🖥️ CP10-01 Tìm phòng của squad khác trên CP

> [!abstract] Mục tiêu
> Khách của Squad 10 thấy provider và phòng của squad khác, kể cả Squad 4.

**Điều hướng:** ⬆ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-19/00-index|Team 19]] · [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/00-index|Task Breakdown]]

| Loại | PIC | Hạn | Cần trước |
|---|---|---|---|
| Code trong repo portal của team | [CẦN ĐIỀN] | 02/01 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-18/LS-01-cities\|LS-01]] |

## Đọc

P1 §3 đến §9

Mở: [P1](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/01-search-operations.md).

## Việc cần làm

1. Gọi PMS-API-01 đến 05 trên broker của squad; không gửi ngày.
2. Giữ `squadCode` cùng `providerId`, `roomId` để đặt phòng.
3. Ghi rõ 'Availability is checked when you book'; hiện rating và nói khi thiếu nguồn.
4. Timeout hay lỗi thì báo tìm lại, không bao giờ hiện danh sách rỗng.

## PMS local (có từ 28/12)

Clone `pms-service`, chạy `docker compose up -d --wait` rồi `./mvnw spring-boot:run`: broker SQUAD-9 ở `localhost:19092`, SQUAD-10 ở `localhost:29092`, SQUAD-4 ở `localhost:39092`. Gửi thử bằng `tools/send.sh`. PMS chỉ trả lời khi module tương ứng đã viết handler.

## Definition of Done

**Riêng card này**

- [ ] Tìm một thành phố của squad khác ra kết quả trên web.
- [ ] Tắt PMS: web báo không tìm được, không báo 'không có phòng'.
- [ ] Provider thiếu rating không hiện 0 sao.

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
