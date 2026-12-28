---
tags: [planning, milestone-2, pms, task-card, pps]
task: CP9-02
team: team-18
pic: "[CẦN ĐIỀN]"
status: ⚪
depends: [CP9-01, BR-01, BR-08]
due: "03/01"
created: 2026-12-27
updated: 2026-12-28
---
# 🖥️ CP9-02 Báo giá và chuyển khách sang trang trả tiền

> [!abstract] Mục tiêu
> Khách thấy giá, chính sách hủy và trả tiền trên trang của chủ phòng.

**Điều hướng:** ⬆ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-18/00-index|Team 18]] · [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/00-index|Task Breakdown]]

| Loại | PIC | Hạn | Cần trước |
|---|---|---|---|
| Code trong repo portal của team | [CẦN ĐIỀN] | 03/01 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-18/CP9-01-search-client\|CP9-01]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/BR-01-quote-relay\|BR-01]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/BR-08-payment-quote\|BR-08]] |

## Đọc

P2 §6; P4 §2, §3, §8

Mở: [P2](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/02-booking-operations.md), [P4](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/04-payment-operations.md).

## Việc cần làm

1. Gửi PMS-API-06 với `orderId` mới, `squadCode` chủ phòng, `guests`, `successUrl`, `cancelUrl`.
2. Chỉ chuyển khách tới `paymentUrl` có domain trong bảng P4 §8; hiện `cancellationPolicy` nguyên văn trước đó.
3. Đổi ngày hay phòng cùng chủ thì gửi `replacesOrderId`; giữ một quyết định bền `REPLACED` hoặc `CREATE_QUEUED` cho đơn cũ.
4. Đọc `details.reason` trước `code`. CP không capture, không giữ, không hoàn tiền.

## PMS local (có từ 28/12)

Clone `pms-service`, chạy `docker compose up -d --wait` rồi `./mvnw spring-boot:run`: broker SQUAD-9 ở `localhost:19092`, SQUAD-10 ở `localhost:29092`, SQUAD-4 ở `localhost:39092`. Gửi thử bằng `tools/send.sh`. PMS chỉ trả lời khi module tương ứng đã viết handler.

## Definition of Done

**Riêng card này**

- [ ] Đi hết luồng tới trang trả tiền sandbox.
- [ ] `paymentUrl` domain lạ bị chặn.
- [ ] Gặp `PREVIOUS_ORDER_PAID` thì không xin lại quote thay thế.

**Chung**

- [ ] Build và test của repo xanh.
- [ ] Message gửi và nhận khớp ví dụ trong contract.
- [ ] Đã chạy thử với PMS local (PC-05) hoặc PMS đã deploy.
- [ ] Một người trong team review, merge và deploy.
- [ ] Cập nhật trạng thái card và issue.

## Ghi chú

- Repo và cách review là của team CP. DoD ghi ở đây là mức tối thiểu để nối được với PMS.
- Origin được nhận của `SQUAD-9`: `localhost` khi dev, `https://app-cp.roomscanner.me` khi production.

## Câu hỏi

Agent ghi chỗ contract không nói rõ vào đây rồi dừng. Chưa có.

## 🔗 Liên kết kiến thức
- [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/01-definition-of-done|Definition of Done chung]]
- [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/04-agent-kit|Agent Kit]]
