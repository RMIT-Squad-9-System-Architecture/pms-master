---
tags: [planning, milestone-2, pms, task-card, pps]
task: LP-01
team: team-20
pic: "Nguyen Phu Minh Quang"
status: ⚪
depends: []
due: "30/12"
created: 2026-12-27
updated: 2026-12-28
---
# 🧩 LP-01 Nhận đăng và cập nhật phòng (PMS-API-10)

> [!abstract] Mục tiêu
> Listing Publication giữ bản mới nhất của mỗi phòng, mỗi ID chỉ thuộc một squad.

**Điều hướng:** ⬆ [Team 20](../00-index.md) · [Task Breakdown](../../00-index.md)

| Loại | PIC | Hạn | Cần trước |
|---|---|---|---|
| Code trong `pms-service` | Nguyen Phu Minh Quang | 30/12 | Không |

## Đọc

P3 §4, §6.1, §13; P1 §10

Mở: [P1](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/01-search-operations.md), [P3](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/03-provider-portal-operations.md).

## Việc cần làm

1. Đọc `pms.listing.publish.request` trên broker của mọi squad; kiểm field bắt buộc, URL `https`, 1 đến 10 ảnh, không đạt thì `INVALID_LISTING`; hết hạn gói thì `SUBSCRIPTION_INACTIVE`.
2. Squad đầu tiên được nhận giữ `roomId` và `providerId`; squad khác thì `LISTING_ID_CONFLICT`, kiểm trước version.
3. Giữ bản `listingVersion` cao nhất, thay cả bản ghi, không gộp field; bản cũ hơn hoặc bằng thì `STALE_LISTING_VERSION`.
4. `pmsListingId` ổn định; trả `ListingAck` trên đúng broker.

## Definition of Done

**Riêng card này**

- [ ] Ví dụ P3 §6.1 chạy đúng.
- [ ] Ba mã lỗi `INVALID_LISTING`, `STALE_LISTING_VERSION`, `LISTING_ID_CONFLICT` có test.
- [ ] Gửi lại cùng `correlationId` nhận cùng response.
- [ ] Search và Relay đọc được phòng qua view `listing.active_listing`.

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
- [Definition of Done chung](../../01-definition-of-done.md)
- [Agent Kit](../../../04-agent-kit.md)
