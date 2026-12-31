---
tags: [planning, milestone-2, pms, task-card, pps]
task: LP-02
team: team-20
pic: "Nguyen Phu Minh Quang"
status: ⚪
depends: [LP-01]
due: "01/01"
created: 2026-12-27
updated: 2026-12-28
---
# 🧩 LP-02 Gỡ phòng, kể cả khi lệnh gỡ đến trước (PMS-API-11)

> [!abstract] Mục tiêu
> Phòng đã gỡ không sống lại vì một lệnh đăng đến muộn.

**Điều hướng:** ⬆ [Team 20](../00-index.md) · [Task Breakdown](../../00-index.md)

| Loại | PIC | Hạn | Cần trước |
|---|---|---|---|
| Code trong `pms-service` | Nguyen Phu Minh Quang | 01/01 | [LP-01](../phase-1/LP-01-publish.md) |

## Đọc

P3 §6.2

Mở: [P3](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/03-provider-portal-operations.md).

## Việc cần làm

1. So `squadCode` trước version; squad khác thì `LISTING_ID_CONFLICT`, listing giữ nguyên.
2. Phòng chưa biết: lưu mốc `WITHDRAWN` cho (`squadCode`, `roomId`), cấp `pmsListingId`, trả `OK`.
3. Sau mốc, đăng version không cao hơn thì `STALE_LISTING_VERSION`; cao hơn thì `PUBLISHED`, giữ `pmsListingId`.
4. Squad khác đăng được `roomId` mới chỉ có mốc; khi đó bỏ mốc của các squad còn lại.

## Definition of Done

**Riêng card này**

- [ ] Ba ví dụ của P3 §6.2 chạy đúng.
- [ ] Phòng gỡ biến mất khỏi view ngay; booking đã tạo không bị ảnh hưởng.
- [ ] Gửi lại cùng lệnh gỡ nhận cùng câu trả lời.

**Chung**

- [ ] `./mvnw -B -ntp verify` xanh, kết quả dán vào PR.
- [ ] Chỉ sửa package và migration của module mình.
- [ ] Mỗi hành vi ở trên có test viết từ fixture; message trùng được xử lý một lần.
- [ ] Không secret, IP, em-dash trong diff.
- [ ] Một phiên agent khác review theo K1 đến K10, người của Squad 9 approve và merge.
- [ ] Cập nhật trạng thái card và issue.

## Câu hỏi

PMS-API-11 nên trả mã lỗi nào khi envelope hợp lệ nhưng yêu cầu gỡ thiếu trường bắt buộc, có giá trị sai, hoặc Kafka key không khớp `roomId`? P3 §13 hiện chỉ liệt kê `INVALID_LISTING` cho PMS-API-10.

Đề xuất dùng `INVALID_LISTING` với `retryable: false` và nêu tên trường sai. [PR triển khai LP-02](https://github.com/RMIT-Squad-9-System-Architecture/pms-service/pull/16) đang dùng cách này. Cần các đội xác nhận trước khi cập nhật bảng lỗi của contract.

## 🔗 Liên kết kiến thức
- [Definition of Done chung](../../01-definition-of-done.md)
- [Agent Kit](../../../04-agent-kit.md)
