---
tags: [planning, milestone-2, pms, task-card, pps]
task: CP10-03
team: team-19
pic: "[CẦN ĐIỀN]"
status: ⚪
depends: [CP10-02, BR-02, BR-09]
due: "04/01"
created: 2026-12-27
updated: 2026-12-28
---
# 🖥️ CP10-03 Tạo booking khi khách trả xong

> [!abstract] Mục tiêu
> Khách trả xong thì có booking, và đơn chưa rõ kết quả không bị coi là lỗi.

**Điều hướng:** ⬆ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-19/00-index|Team 19]] · [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/00-index|Task Breakdown]]

| Loại | PIC | Hạn | Cần trước |
|---|---|---|---|
| Code trong repo portal của team | [CẦN ĐIỀN] | 04/01 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-19/CP10-02-quote-and-pay\|CP10-02]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-02-create-relay\|BR-02]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/BR-09-payment-create\|BR-09]] |

## Đọc

P2 §4.3, §7; P4 §4

Mở: [P2](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/02-booking-operations.md), [P4](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/04-payment-operations.md).

## Việc cần làm

1. Gửi PMS-API-07 khi khách quay về `successUrl` (thêm job cho khách không quay về), với `quoteId`, `paymentSessionId`, 4 field khách.
2. Không gửi create mới sau `expiresAt` + 3 phút.
3. `OUTCOME_UNKNOWN`: giữ đơn chờ, không hoàn, không báo lỗi.
4. Áp dụng kết quả cuối đầu tiên đọc được, từ response hoặc `CREATE_RESOLVED`.

## PMS local (có từ 28/12)

Clone `pms-service`, chạy `docker compose up -d --wait` rồi `./mvnw spring-boot:run`: broker SQUAD-9 ở `localhost:19092`, SQUAD-10 ở `localhost:29092`, SQUAD-4 ở `localhost:39092`. Gửi thử bằng `tools/send.sh`. PMS chỉ trả lời khi module tương ứng đã viết handler.

## Definition of Done

**Riêng card này**

- [ ] Refresh trang `successUrl` nhiều lần chỉ ra một booking.
- [ ] Tắt chủ phòng giả: web hiện đang chờ, sau đó tự cập nhật.
- [ ] Không có đường nào CP tự hoàn tiền.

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
