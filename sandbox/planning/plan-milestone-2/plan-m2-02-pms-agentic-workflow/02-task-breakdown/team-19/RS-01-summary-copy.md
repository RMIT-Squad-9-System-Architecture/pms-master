---
tags: [planning, milestone-2, pms, task-card, pps]
task: RS-01
team: team-19
pic: "[CẦN ĐIỀN]"
status: ⚪
depends: [PC-04, PC-07]
due: "04/01"
created: 2026-12-27
updated: 2026-12-28
---
# 🧩 RS-01 Bản sao điểm rating và cách gộp (PMS-API-17)

> [!abstract] Mục tiêu
> PMS giữ điểm mới nhất của mỗi nguồn và không bao giờ biến nguồn thiếu thành 0.

**Điều hướng:** ⬆ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-19/00-index|Team 19]] · [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/00-index|Task Breakdown]]

| Loại | PIC | Hạn | Cần trước |
|---|---|---|---|
| Code trong `pms-service` | [CẦN ĐIỀN] | 04/01 | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/PC-04-multi-broker-kafka\|PC-04]], [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/PC-07-contract-fixtures\|PC-07]] |

## Đọc

P5 §3, §4, §5, §11; PMS plan PM15

Mở: [P5](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/05-rating-operations.md), [PMS plan](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/design-rationales/01-pms-plan.md).

## Việc cần làm

1. Bảng (`providerId`, `partnerSquadCode`, điểm, số review, `asOf`); không lưu review.
2. Hỏi CP nguồn khi chưa có hoặc `asOf` cũ hơn 10 phút; nhiều người đọc cùng lúc dùng chung một request; chờ 3 giây, gửi lại sau 1 giây, chờ thêm 3 giây.
3. Dùng tối đa 24 giờ; `asOf` cũ hơn không ghi đè bản mới hơn.
4. Gộp theo P5 §3.4: tổng số, trung bình có trọng số bằng decimal, làm tròn nửa lên 1 chữ số, `missingSources`.
5. Mở view chỉ đọc cho Listing Search.

## Đã có trên `main` của pms-service (28/12)

PC-02 đến PC-07 đã merge ([#4](https://github.com/RMIT-Squad-9-System-Architecture/pms-service/pull/4), [#5](https://github.com/RMIT-Squad-9-System-Architecture/pms-service/pull/5)). Tách branch từ `main`, đọc `AGENTS.md`.

- Đọc một topic: thêm bean `MessageHandler` trong package `consumer` của module, trả `Reply.ok` hoặc `Reply.error`; `common` lo envelope và topic trả lời. Không tự tạo Kafka producer hay consumer.
- Gửi message không phải câu trả lời: `PmsOutbox.send(...)`; message hết giá trị sau một lúc thì truyền `sendBefore`.
- Test từ fixture trong `src/test/resources/contract/`, đọc bằng `ContractFixtures`.
- Chạy local: `docker compose up -d --wait`, `./mvnw spring-boot:run`, `tools/send.sh`.
- Topic search và rating không có dead-letter; handler không đổi dữ liệu được dùng `Deduplication.NONE`.

## Definition of Done

**Riêng card này**

- [ ] Test case 1 đến 5 của P5 §11 đạt.
- [ ] Tắt một CP: nguồn còn trong hạn 24 giờ vẫn dùng, quá hạn vào `missingSources`.
- [ ] Team 18 approve view.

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
