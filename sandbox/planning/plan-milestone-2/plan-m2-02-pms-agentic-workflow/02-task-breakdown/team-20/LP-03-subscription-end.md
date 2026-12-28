---
tags: [planning, milestone-2, pms, task-card, pps]
task: LP-03
team: team-20
pic: "[CẦN ĐIỀN]"
status: ⚪
depends: [LP-01]
due: "02/01"
created: 2026-12-27
updated: 2026-12-28
---
# 🧩 LP-03 Gỡ phòng khi gói hết hạn và đăng lại khi gia hạn

> [!abstract] Mục tiêu
> Không platform nào còn thấy phòng của provider hết gói.

**Điều hướng:** ⬆ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-20/00-index|Team 20]] · [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/00-index|Task Breakdown]]

| Loại | PIC | Hạn | Cần trước |
|---|---|---|---|
| Code trong `pms-service` | [CẦN ĐIỀN] | 02/01 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-20/LP-01-publish\|LP-01]] |

## Đọc

P3 §3, §12; P1 §3

Mở: [P1](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/01-search-operations.md), [P3](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/03-provider-portal-operations.md).

## Việc cần làm

1. Job mỗi phút gỡ phòng quá mốc 00:00 ngày sau `subscriptionValidTo` theo múi giờ chi nhánh.
2. Đăng lại với hạn mới giữ nguyên `pmsListingId`.

## Đã có trên `main` của pms-service (28/12)

PC-02 đến PC-07 đã merge ([#4](https://github.com/RMIT-Squad-9-System-Architecture/pms-service/pull/4), [#5](https://github.com/RMIT-Squad-9-System-Architecture/pms-service/pull/5)). Tách branch từ `main`, đọc `AGENTS.md`.

- Đọc một topic: thêm bean `MessageHandler` trong package `consumer` của module, trả `Reply.ok` hoặc `Reply.error`; `common` lo envelope và topic trả lời. Không tự tạo Kafka producer hay consumer.
- Gửi message không phải câu trả lời: `PmsOutbox.send(...)`; message hết giá trị sau một lúc thì truyền `sendBefore`.
- Test từ fixture trong `src/test/resources/contract/`, đọc bằng `ContractFixtures`.
- Chạy local: `docker compose up -d --wait`, `./mvnw spring-boot:run`, `tools/send.sh`.
- Bảng `listing.shared_room`, `listing.provider_holder` và view `listing.active_listing` đã có (migration V2). Đổi bảng thì thêm migration mới, không sửa V2, và các team đọc bảng cần review.
- View đã tự loại phòng hết gói theo múi giờ chi nhánh (hàm `subscription_ends_at`); job của card này lo phần đổi trạng thái phòng.

## Definition of Done

**Riêng card này**

- [ ] Tokyo `2026-12-20` hết lúc `15:00:00Z`; Seoul `2027-03-31` hết lúc `15:00:00Z`.
- [ ] Chạy job hai lần không đổi gì thêm.
- [ ] Gia hạn trước ngày hết thì phòng không bao giờ bị gỡ.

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
