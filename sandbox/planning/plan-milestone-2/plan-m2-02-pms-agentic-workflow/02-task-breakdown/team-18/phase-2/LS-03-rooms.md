---
tags: [planning, milestone-2, pms, task-card, pps]
task: LS-03
team: team-18
pic: "Dao Duc Lam"
status: 🟡
depends: [LS-01]
due: "01/01"
created: 2026-12-27
updated: 2026-12-30
---
# 🧩 LS-03 Danh sách phòng và chi tiết phòng (PMS-API-04, 05)

> [!abstract] Mục tiêu
> Khách xem được phòng của provider thuộc squad khác.

**Điều hướng:** ⬆ [Team 18](../00-index.md) · [Task Breakdown](../../00-index.md)

| Loại | PIC | Hạn | Cần trước |
|---|---|---|---|
| Code trong `pms-service` | Dao Duc Lam | 01/01 | [LS-01](../phase-1/LS-01-cities.md) |

## Đọc

P1 §9, §11

Mở: [P1](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/01-search-operations.md).

## Việc cần làm

1. Đọc `pms.search.rooms.request` theo `providerId`, `cityCode`, có `roomId` thì trả một phòng.
2. `availableQuantity` là tổng số phòng của loại, giá là giá gốc, `premiumDiscount` luôn null; bỏ qua `checkIn`, `checkOut`.
3. Lỗi: `PROVIDER_NOT_FOUND`, `ROOM_NOT_FOUND`, `INVALID_CURSOR`.

## Definition of Done

**Riêng card này**

- [x] Phòng đã gỡ và phòng không thuộc `providerId` đều trả `ROOM_NOT_FOUND`.
- [x] Link mở thẳng một phòng (không tìm trước) chạy đúng.
- [x] Response khớp fixture.

**Chung**

- [x] `./mvnw -B -ntp verify` xanh, kết quả dán vào PR.
- [x] Chỉ sửa package và migration của module mình.
- [x] Mỗi hành vi ở trên có test viết từ fixture; message trùng được xử lý một lần.
- [x] Không secret, IP, em-dash trong diff.
- [ ] Một phiên agent khác review theo K1 đến K10, người của Squad 9 approve và merge.
- [ ] Cập nhật trạng thái card và issue.

## Câu hỏi

Agent ghi chỗ contract không nói rõ vào đây rồi dừng.

PR: [pms-service #15](https://github.com/RMIT-Squad-9-System-Architecture/pms-service/pull/15), chờ review, merge sau [#14](https://github.com/RMIT-Squad-9-System-Architecture/pms-service/pull/14) của LS-02. Cách làm: [Listing Search, mục 6](../../../../../../../technical-documents/sdd/01-listing-search-providers.md).

| # | Câu hỏi | Câu trả lời | Trạng thái |
|---|---|---|---|
| 1 | Mở link một phòng khi provider không còn phòng nào được chia sẻ trong thành phố thì trả mã nào? | `ROOM_NOT_FOUND`, theo ví dụ ở P1 §3. [pms-master #25](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/pull/25) đã chọn §3 khi §3 và §11 khác nhau. Danh sách phòng trả `PROVIDER_NOT_FOUND` | 🟢 Đã trả lời |
| 2 | Danh sách phòng xếp theo thứ tự nào? P1 §9 không ghi | Code xếp theo tên phòng, rồi `roomId`. Cursor chỉ PMS đọc, nên đổi thứ tự không đổi contract | 🟡 Chờ Minh xem trong PR |
| 3 | PMS-API-05 với một provider không ai biết: `ROOM_NOT_FOUND` (P1 §3) hay `PROVIDER_NOT_FOUND` (P1 §11)? | `ROOM_NOT_FOUND`. `PROVIDER_NOT_FOUND` chỉ khi `providerId` thiếu hoặc không phải UUID. Một PR contract riêng sửa §11 cho khớp | 🟡 Chờ duyệt PR contract |

## 🔗 Liên kết kiến thức
- [Definition of Done chung](../../01-definition-of-done.md)
- [Agent Kit](../../../04-agent-kit.md)
