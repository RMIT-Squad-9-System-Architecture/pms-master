---
tags: [planning, milestone-2, pms, task-card, pps]
task: LS-02
team: team-18
pic: "[CẦN ĐIỀN]"
status: ⚪
depends: [LS-01]
due: "01/01"
created: 2026-12-27
updated: 2026-12-28
---
# 🧩 LS-02 Tìm provider và chi tiết provider (PMS-API-02, 03)

> [!abstract] Mục tiêu
> Khách tìm được provider của squad khác theo tên và bộ lọc.

**Điều hướng:** ⬆ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-18/00-index|Team 18]] · [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/00-index|Task Breakdown]]

| Loại | PIC | Hạn | Cần trước |
|---|---|---|---|
| Code trong `pms-service` | [CẦN ĐIỀN] | 01/01 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-18/LS-01-cities\|LS-01]] |

## Đọc

P1 §3, §5, §7, §8, §11

Mở: [P1](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/01-search-operations.md).

## Việc cần làm

1. `ALL`: `q` là chuỗi con của tên, lọc category; một phòng phải khớp `roomTypes` và có đủ mọi `amenities`.
2. `ANY`: tách từ, full-text trên tên, category, tên phòng, loại phòng, tiện nghi; sắp theo số từ khớp, rating, tên; giữ snapshot thứ tự 10 phút.
3. Phân trang keyset, `limit` 1 đến 50, mặc định 20.
4. Chi tiết provider (`providerId` + `cityCode`) gồm liên hệ công khai và `branches[].roomCount`.
5. `rating` đọc từ view của RS-01; chưa có thì ghi mọi nguồn vào `missingSources`. Không chờ CP nguồn.
6. Lỗi: `CITY_REQUIRED`, `UNKNOWN_CITY`, `INVALID_FILTER`, `INVALID_CURSOR`, `PROVIDER_NOT_FOUND`.

## Đã có trên `main` của pms-service (28/12)

PC-02 đến PC-07 đã merge ([#4](https://github.com/RMIT-Squad-9-System-Architecture/pms-service/pull/4), [#5](https://github.com/RMIT-Squad-9-System-Architecture/pms-service/pull/5)). Tách branch từ `main`, đọc `AGENTS.md`.

- Đọc một topic: thêm bean `MessageHandler` trong package `consumer` của module, trả `Reply.ok` hoặc `Reply.error`; `common` lo envelope và topic trả lời. Không tự tạo Kafka producer hay consumer.
- Gửi message không phải câu trả lời: `PmsOutbox.send(...)`; message hết giá trị sau một lúc thì truyền `sendBefore`.
- Test từ fixture trong `src/test/resources/contract/`, đọc bằng `ContractFixtures`.
- Chạy local: `docker compose up -d --wait`, `./mvnw spring-boot:run`, `tools/send.sh`.
- Đọc phòng chỉ qua view `listing.active_listing` (không ghi được).
- Topic search và rating không có dead-letter; handler không đổi dữ liệu được dùng `Deduplication.NONE`.

## Definition of Done

**Riêng card này**

- [ ] Hai ví dụ amenities của P1 §7 cho đúng kết quả.
- [ ] Đổi rating giữa hai trang `ANY` không lặp hay sót provider.
- [ ] Gói hết hạn thì provider không còn trong kết quả.
- [ ] Trả lời trong 1 giây với dữ liệu seed.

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
