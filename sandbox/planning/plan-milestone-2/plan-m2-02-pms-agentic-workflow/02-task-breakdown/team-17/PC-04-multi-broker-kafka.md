---
tags: [planning, milestone-2, pms, task-card, pps]
task: PC-04
team: team-17
pic: "Tran Nhat Minh"
status: 🟡
depends: [PC-03]
due: "29/12"
created: 2026-12-27
updated: 2026-12-28
---
# 🧩 PC-04 Kafka nhiều broker theo từng squad

> [!abstract] Mục tiêu
> PMS đọc và ghi đúng broker của từng squad, và một squad không giả được squad khác.

**Điều hướng:** ⬆ [Team 17](00-index.md) · [Task Breakdown](../00-index.md)

| Loại | PIC | Hạn | Cần trước |
|---|---|---|---|
| Code trong `pms-service` | [CẦN ĐIỀN] (đề xuất: Luong Chi Bach) | 29/12 | [PC-03](PC-03-module-skeleton.md) |

## Đọc

P1 §4; P3 §3, §4; PMS plan §5 và PM14

Mở: [P1](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/01-search-operations.md), [P3](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/03-provider-portal-operations.md), [PMS plan](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/design-rationales/01-pms-plan.md).

## Việc cần làm

1. Cấu hình một nhóm kết nối cho mỗi squad: `squadCode`, bootstrap, cơ chế SASL, user, truststore, vai trò (có CP, có PP). Mật khẩu lấy từ biến môi trường.
2. Viết envelope chung theo P1 §4.1; response copy `correlationId` và `squadCode` của request.
3. Bỏ message có `squadCode` khác với broker nó đến, ghi log.
4. Tạo topic mà PMS tiêu thụ trên từng broker, 3 partition. Với `SQUAD-4` chỉ tạo topic của part 3.
5. Viết phần dùng chung: chống xử lý trùng theo `correlationId`, outbox để publish, dead-letter cho message không đọc được, log có `correlationId`.

## Definition of Done

**Riêng card này**

- [x] Test với hai broker (Testcontainers): request từ broker A được trả lời trên A.
- [x] Message trên broker A mang `squadCode` của B bị bỏ, có log.
- [x] Cấu hình `SQUAD-4` không tạo topic `pms.search.*`, `pms.booking.*`, `pms.rating.summaries.*`.
- [x] Gửi lại cùng một message không tạo hiệu ứng lần hai.

**Chung**

- [x] `./mvnw -B -ntp verify` xanh, kết quả dán vào PR.
- [x] Chỉ sửa package và migration của module mình.
- [x] Mỗi hành vi ở trên có test viết từ fixture; message trùng được xử lý một lần.
- [x] Không secret, IP, em-dash trong diff.
- [ ] Một phiên agent khác review theo K1 đến K10, người của Squad 9 approve và merge.
- [ ] Cập nhật trạng thái card và issue.

## Câu hỏi

Agent ghi chỗ contract không nói rõ vào đây rồi dừng. Chưa có.

## Ghi chú

- 28/12: code đã vào `main` qua pms-service [#5](https://github.com/RMIT-Squad-9-System-Architecture/pms-service/pull/5). Chưa tick: approve của người Squad 9 (đã merge ngày 28/12 khi chưa có approve) và issue trên GitHub Project. Test ở `MessagingTests`; chưa thử SASL qua TLS và hai bản PMS chạy cùng lúc.

## 🔗 Liên kết kiến thức
- [Definition of Done chung](../01-definition-of-done.md)
- [Agent Kit](../../04-agent-kit.md)
