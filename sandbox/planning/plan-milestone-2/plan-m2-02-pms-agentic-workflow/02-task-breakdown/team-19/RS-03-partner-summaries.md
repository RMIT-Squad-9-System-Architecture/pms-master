---
tags: [planning, milestone-2, pms, task-card, pps]
task: RS-03
team: team-19
pic: "[CẦN ĐIỀN]"
status: ⚪
depends: [RS-01]
due: "05/01"
created: 2026-12-27
updated: 2026-12-28
---
# 🧩 RS-03 Trả điểm cho CP và PP (PMS-API-16, 19)

> [!abstract] Mục tiêu
> Lễ tân và khách thấy điểm từ các platform kèm nguồn nào đang thiếu.

**Điều hướng:** ⬆ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-19/00-index|Team 19]] · [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/00-index|Task Breakdown]]

| Loại | PIC | Hạn | Cần trước |
|---|---|---|---|
| Code trong `pms-service` | [CẦN ĐIỀN] | 05/01 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-19/RS-01-summary-copy\|RS-01]] |

## Đọc

P3 §11; P5 §4.3, §7, §9

Mở: [P3](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/03-provider-portal-operations.md), [P5](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/05-rating-operations.md).

## Việc cần làm

1. PMS-API-19 (CP hỏi): bỏ dòng của squad đang hỏi; provider không chia sẻ bị bỏ khỏi cả hai mảng.
2. PMS-API-16 (PP hỏi): 1 đến 100 provider của chính squad có phòng chia sẻ, sai thì `INVALID_REQUEST` kèm `details.providerIds`; có dòng của mọi nguồn.
3. Trả lời trong khoảng 3 giây với những gì đang có.

## Đã có trên `main` của pms-service (28/12)

PC-02 đến PC-07 đã merge ([#4](https://github.com/RMIT-Squad-9-System-Architecture/pms-service/pull/4), [#5](https://github.com/RMIT-Squad-9-System-Architecture/pms-service/pull/5)). Tách branch từ `main`, đọc `AGENTS.md`.

- Đọc một topic: thêm bean `MessageHandler` trong package `consumer` của module, trả `Reply.ok` hoặc `Reply.error`; `common` lo envelope và topic trả lời. Không tự tạo Kafka producer hay consumer.
- Gửi message không phải câu trả lời: `PmsOutbox.send(...)`; message hết giá trị sau một lúc thì truyền `sendBefore`.
- Test từ fixture trong `src/test/resources/contract/`, đọc bằng `ContractFixtures`.
- Chạy local: `docker compose up -d --wait`, `./mvnw spring-boot:run`, `tools/send.sh`.
- Topic search và rating không có dead-letter; handler không đổi dữ liệu được dùng `Deduplication.NONE`.

## Definition of Done

**Riêng card này**

- [ ] PP nhận `SQUAD-9`, `SQUAD-10`; CP không nhận dòng của chính mình.
- [ ] Một CP tắt: response vẫn đến trong 3 giây và có `missingSources`.
- [ ] Response khớp fixture P3 §11, P5 §7.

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
