---
tags: [planning, milestone-2, pms, task-card, pps]
task: LP-01
team: team-20
pic: "[CẦN ĐIỀN]"
status: ⚪
depends: [PC-04, PC-06, PC-07]
due: "31/12"
created: 2026-12-27
updated: 2026-12-28
---
# 🧩 LP-01 Nhận đăng và cập nhật phòng (PMS-API-10)

> [!abstract] Mục tiêu
> Listing Publication giữ bản mới nhất của mỗi phòng, mỗi ID chỉ thuộc một squad.

**Điều hướng:** ⬆ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-20/00-index|Team 20]] · [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/00-index|Task Breakdown]]

| Loại | PIC | Hạn | Cần trước |
|---|---|---|---|
| Code trong `pms-service` | [CẦN ĐIỀN] | 31/12 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/PC-04-multi-broker-kafka\|PC-04]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/PC-06-listing-read-view\|PC-06]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/PC-07-contract-fixtures\|PC-07]] |

## Đọc

P3 §4, §6.1, §13; P1 §10

Mở: [P1](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/01-search-operations.md), [P3](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/03-provider-portal-operations.md).

## Việc cần làm

1. Đọc `pms.listing.publish.request` trên broker của mọi squad; kiểm field bắt buộc, URL `https`, 1 đến 10 ảnh, không đạt thì `INVALID_LISTING`; hết hạn gói thì `SUBSCRIPTION_INACTIVE`.
2. Squad đầu tiên được nhận giữ `roomId` và `providerId`; squad khác thì `LISTING_ID_CONFLICT`, kiểm trước version.
3. Giữ bản `listingVersion` cao nhất, thay cả bản ghi, không gộp field; bản cũ hơn hoặc bằng thì `STALE_LISTING_VERSION`.
4. `pmsListingId` ổn định; trả `ListingAck` trên đúng broker.

## Đã có trên `main` của pms-service (28/12)

PC-02 đến PC-07 đã merge ([#4](https://github.com/RMIT-Squad-9-System-Architecture/pms-service/pull/4), [#5](https://github.com/RMIT-Squad-9-System-Architecture/pms-service/pull/5)). Tách branch từ `main`, đọc `AGENTS.md`.

- Đọc một topic: thêm bean `MessageHandler` trong package `consumer` của module, trả `Reply.ok` hoặc `Reply.error`; `common` lo envelope và topic trả lời. Không tự tạo Kafka producer hay consumer.
- Gửi message không phải câu trả lời: `PmsOutbox.send(...)`; message hết giá trị sau một lúc thì truyền `sendBefore`.
- Test từ fixture trong `src/test/resources/contract/`, đọc bằng `ContractFixtures`.
- Chạy local: `docker compose up -d --wait`, `./mvnw spring-boot:run`, `tools/send.sh`.
- Bảng `listing.shared_room`, `listing.provider_holder` và view `listing.active_listing` đã có (migration V2). Đổi bảng thì thêm migration mới, không sửa V2, và các team đọc bảng cần review.

## Definition of Done

**Riêng card này**

- [ ] Ví dụ P3 §6.1 chạy đúng.
- [ ] Ba mã lỗi `INVALID_LISTING`, `STALE_LISTING_VERSION`, `LISTING_ID_CONFLICT` có test.
- [ ] Gửi lại cùng `correlationId` nhận cùng response.
- [ ] Search và Relay đọc được phòng qua view PC-06.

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
