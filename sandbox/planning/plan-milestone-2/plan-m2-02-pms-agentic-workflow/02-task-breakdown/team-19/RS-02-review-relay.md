---
tags: [planning, milestone-2, pms, task-card, pps]
task: RS-02
team: team-19
pic: "[CẦN ĐIỀN]"
status: ⚪
depends: [RS-01]
due: "05/01"
created: 2026-12-27
updated: 2026-12-28
---
# 🧩 RS-02 Chuyển review giữa hai platform (PMS-API-18, 20)

> [!abstract] Mục tiêu
> Khách của platform này đọc được review viết ở platform kia, PMS không lưu nội dung.

**Điều hướng:** ⬆ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-19/00-index|Team 19]] · [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/00-index|Task Breakdown]]

| Loại | PIC | Hạn | Cần trước |
|---|---|---|---|
| Code trong `pms-service` | [CẦN ĐIỀN] | 05/01 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-19/RS-01-summary-copy\|RS-01]] |

## Đọc

P5 §3.5 đến §3.7, §6, §8, §10

Mở: [P5](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/05-rating-operations.md).

## Việc cần làm

1. Đọc `pms.rating.partner-reviews.request`, hỏi CP nguồn bằng PMS-API-18, trả nguyên payload hoặc nguyên mã lỗi.
2. Chờ tối đa 7 giây, không trả lời thì `RATING_SOURCE_UNAVAILABLE` kèm `details.partnerSquadCode`.
3. Provider không chia sẻ thì `PROVIDER_NOT_FOUND`; `partnerSquadCode` trùng squad hỏi thì `INVALID_REQUEST`.
4. Topic response chứa review mà PMS tạo đặt retention 1 giờ.

## Đã có trên `main` của pms-service (28/12)

PC-02 đến PC-07 đã merge ([#4](https://github.com/RMIT-Squad-9-System-Architecture/pms-service/pull/4), [#5](https://github.com/RMIT-Squad-9-System-Architecture/pms-service/pull/5)). Tách branch từ `main`, đọc `AGENTS.md`.

- Đọc một topic: thêm bean `MessageHandler` trong package `consumer` của module, trả `Reply.ok` hoặc `Reply.error`; `common` lo envelope và topic trả lời. Không tự tạo Kafka producer hay consumer.
- Gửi message không phải câu trả lời: `PmsOutbox.send(...)`; message hết giá trị sau một lúc thì truyền `sendBefore`.
- Test từ fixture trong `src/test/resources/contract/`, đọc bằng `ContractFixtures`.
- Chạy local: `docker compose up -d --wait`, `./mvnw spring-boot:run`, `tools/send.sh`.
- Topic search và rating không có dead-letter; handler không đổi dữ liệu được dùng `Deduplication.NONE`.
- Retention 1 giờ của `pms.rating.reviews.response` (bước 4): `common` đặt khi tạo topic (pms-service PR [#6](https://github.com/RMIT-Squad-9-System-Architecture/pms-service/pull/6), đã merge ngày 28/12).
- Handler của `partner-reviews` trả `Deduplication.NONE`, để `common` không lưu nội dung review (P5 §3.5: PMS không lưu review).

## Definition of Done

**Riêng card này**

- [ ] Test case 6 đến 9 của P5 §11 đạt.
- [ ] Database của PMS không có nội dung review.
- [ ] Log không in nội dung review.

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
