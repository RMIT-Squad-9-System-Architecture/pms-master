---
tags: [planning, milestone-2, pms, task-card, pps]
task: LS-02
team: team-18
pic: "Dao Duc Lam"
status: 🟢
depends: [LS-01]
due: "01/01"
created: 2026-12-27
updated: 2027-01-02
---
# 🧩 LS-02 Tìm provider và chi tiết provider (PMS-API-02, 03)

> [!abstract] Mục tiêu
> Khách tìm được provider của squad khác theo tên và bộ lọc.

**Điều hướng:** ⬆ [Team 18](../00-index.md) · [Task Breakdown](../../00-index.md)

| Loại | PIC | Hạn | Cần trước |
|---|---|---|---|
| Code trong `pms-service` | Dao Duc Lam | 01/01 | [LS-01](../phase-1/LS-01-cities.md) |

## Đọc

P1 §3, §5, §7, §8, §11

Mở: [P1](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/01-search-operations.md).

## Việc cần làm

1. `ALL`: `q` là chuỗi con của tên, lọc category; một phòng phải khớp `roomTypes` và có đủ mọi `amenities`.
2. `ANY`: tách từ, full-text trên tên, category, tên phòng, loại phòng, tiện nghi; sắp theo số từ khớp, rating, tên; giữ snapshot thứ tự 10 phút.
3. Phân trang keyset, `limit` 1 đến 50, mặc định 20.
4. Chi tiết provider (`providerId` + `cityCode`) gồm liên hệ công khai và `branches[].roomCount`.
5. `rating` đọc từ view của RS-01; chưa có thì ghi mọi nguồn vào `missingSources`. Không chờ CP nguồn.
6. Lỗi: `CITY_REQUIRED`, `UNKNOWN_CITY` (chỉ khi tìm, xem câu hỏi 1), `INVALID_FILTER`, `INVALID_CURSOR`, `PROVIDER_NOT_FOUND`.

## Definition of Done

**Riêng card này**

- [x] Hai ví dụ amenities của P1 §7 cho đúng kết quả.
- [x] Đổi rating giữa hai trang `ANY` không lặp hay sót provider.
- [x] Gói hết hạn thì provider không còn trong kết quả.
- [ ] Trả lời trong 1 giây với dữ liệu seed. Chưa có bộ dữ liệu seed. Test với 1.500 provider và 7.500 phòng có lần quá 1 giây trên `main`, [pms-service #15](https://github.com/RMIT-Squad-9-System-Architecture/pms-service/pull/15) sửa câu truy vấn.

**Chung**

- [x] `./mvnw -B -ntp verify` xanh, kết quả dán vào PR.
- [x] Chỉ sửa package và migration của module mình.
- [x] Mỗi hành vi ở trên có test viết từ fixture; message trùng được xử lý một lần.
- [x] Không secret, IP, em-dash trong diff.
- [x] Một phiên agent khác review theo K1 đến K10, người của Squad 9 approve và merge.
- [ ] Cập nhật trạng thái card và issue.

## Câu hỏi

Agent ghi chỗ contract không nói rõ vào đây rồi dừng.

PR: [pms-service #14](https://github.com/RMIT-Squad-9-System-Architecture/pms-service/pull/14), `Nekoishere` approve và merge ngày 02/01 (`ed8d916`). Cách làm: [Listing Search: tìm provider](../../../../../../../technical-documents/sdd/01-listing-search-providers.md).

Năm câu dưới đây đã viết vào P1 §7, §8, §9, §11. Squad 9 (`Nekoishere`) và Squad 10 (`Vinhle1710`) đã approve [pms-master #25](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/pull/25), merge ngày 30/12.

| # | Câu hỏi | Câu trả lời | Trạng thái |
|---|---|---|---|
| 1 | Xem chi tiết provider khi thành phố không còn phòng nào được chia sẻ thì trả mã nào? P1 §3 ghi `PROVIDER_NOT_FOUND`, §11 ghi `UNKNOWN_CITY` | `PROVIDER_NOT_FOUND`. `UNKNOWN_CITY` chỉ dùng cho PMS-API-02. Danh sách phòng và chi tiết phòng (LS-03) theo cùng quy tắc | 🟢 Đã trả lời |
| 2 | Trong `ANY`, cụm có từ đồng nghĩa như "single bed" tính mấy điểm? | Một điểm | 🟢 Đã trả lời |
| 3 | `ANY` không có `q` và không có bộ lọc thì trả gì? | Mọi provider có phòng chia sẻ trong thành phố, `matchScore` 0 | 🟢 Đã trả lời |
| 4 | Kết quả `ALL` xếp theo thứ tự nào? | Theo tên, rồi `squadCode`, rồi `providerId` | 🟢 Đã trả lời |
| 5 | Provider trong snapshot `ANY` còn phòng chia sẻ nhưng không phòng nào còn khớp thì sao? | Giữ nguyên vị trí, các trường tổng hợp tính trên mọi phòng đang chia sẻ trong thành phố | 🟢 Đã trả lời |

## 🔗 Liên kết kiến thức
- [Definition of Done chung](../../01-definition-of-done.md)
- [Agent Kit](../../../04-agent-kit.md)
