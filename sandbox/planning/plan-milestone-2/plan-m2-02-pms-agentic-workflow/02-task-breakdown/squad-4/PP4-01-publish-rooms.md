---
tags: [planning, milestone-2, pms, task-card, pps]
task: PP4-01
team: squad-4
pic: "[CẦN ĐIỀN]"
status: ⚪
depends: [SEC-4]
due: "02/01"
created: 2026-12-27
updated: 2026-12-28
---
# 🖥️ PP4-01 Đăng và gỡ phòng từ Provider Portal

> [!abstract] Mục tiêu
> Phòng của Squad 4 được chia sẻ đúng và gỡ đúng lúc.

**Điều hướng:** ⬆ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/00-index|Squad 4]] · [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/00-index|Task Breakdown]]

| Loại | PIC | Hạn | Cần trước |
|---|---|---|---|
| Code trong repo portal của team | [CẦN ĐIỀN] | 02/01 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/squad-4/SEC-4-broker-security\|SEC-4]] |

## Đọc

P3 §3, §4.3, §6, §12

Mở: [P3](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/03-provider-portal-operations.md).

## Việc cần làm

1. Dựng `SharedListing` đủ field P3 §6.1; chỉ thành phố `FR`, `DE`; `listingVersion` tăng mỗi lần đổi.
2. Publish lại khi phòng, chi nhánh, hồ sơ, gói đổi; gỡ với đúng `WithdrawalReason`.
3. Chờ 10 giây, gửi lại sau 2, 4, 8 giây; chỉ áp dụng câu trả lời của request mới nhất.
4. Chỉ gửi dữ liệu công khai.

## PMS local (có từ 28/12)

Clone `pms-service`, chạy `docker compose up -d --wait` rồi `./mvnw spring-boot:run`: broker SQUAD-9 ở `localhost:19092`, SQUAD-10 ở `localhost:29092`, SQUAD-4 ở `localhost:39092`. Gửi thử bằng `tools/send.sh`. PMS chỉ trả lời khi module tương ứng đã viết handler.

## Definition of Done

**Riêng card này**

- [ ] Phòng xuất hiện trong search của squad khác.
- [ ] Lưu trữ phòng hoặc hết gói thì phòng biến mất.
- [ ] Hết hạn tính theo `Europe/Paris`, `Europe/Berlin`, có giờ mùa hè.

**Chung**

- [ ] Build và test của repo xanh.
- [ ] Message gửi và nhận khớp ví dụ trong contract.
- [ ] Đã chạy thử với PMS local (PC-05) hoặc PMS đã deploy.
- [ ] Một người trong team review, merge và deploy.
- [ ] Cập nhật trạng thái card và issue.

## Câu hỏi

Agent ghi chỗ contract không nói rõ vào đây rồi dừng. Chưa có.

## 🔗 Liên kết kiến thức
- [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/01-definition-of-done|Definition of Done chung]]
- [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/04-agent-kit|Agent Kit]]
