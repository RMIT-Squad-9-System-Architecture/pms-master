---
tags: [technical-documents, sdd, pms, search]
aliases: [Listing Search, Tìm provider qua PMS]
status: proposed
created: 2026-12-30
updated: 2026-12-30
---
# Listing Search: tìm provider và phòng (PMS-API-02 đến PMS-API-05)

> [!abstract] Tóm tắt
> Cách module `search` của `pms-service` tìm provider của squad khác, đọc chi tiết một provider, và giữ thứ tự kết quả `ANY` trong 10 phút. Mục 6 là danh sách phòng và chi tiết phòng. Team 18 viết cùng code của card LS-02 và LS-03. Quy tắc nghiệp vụ nằm trong contract, note này chỉ ghi cách làm.

**Điều hướng:** ⬆ [[technical-documents/sdd/00-index|SDD]] · [[technical-documents/pms-contract/01-search-operations|PMS Contract, phần 1]]

## 1. Một message đi qua đâu

| Bước | Lớp | Việc |
|---|---|---|
| 1 | `ProviderSearchHandler` | Nhận `pms.search.providers.request`. Có `providerId` thì là PMS-API-03, không có thì là PMS-API-02 |
| 2 | `SearchPayload` | Đọc và kiểm từng field, trả mã lỗi của contract mục 11 |
| 3 | `ProviderSearchService` | Kiểm thành phố và cursor, xếp thứ tự, tính các giá trị tổng hợp |
| 4 | `ProviderRepository` | Đọc phòng từ view `listing.active_listing`, một câu SQL cho một trang |
| 5 | `ProviderOrderRepository` | Lưu và đọc thứ tự của `ANY` |

Module chỉ đọc bằng `JdbcClient` và không đặt `@Transactional`. Khi câu đọc lỗi, `common` quay về savepoint rồi vẫn gửi được `SEARCH_UNAVAILABLE`.

## 2. `ALL` và `ANY`

| | `ALL` | `ANY` |
|---|---|---|
| Khớp | `q` nằm trong tên provider; một phòng có loại phòng được chọn và đủ mọi tiện nghi | Full-text của PostgreSQL trên tên, loại provider, tên phòng, loại phòng, tiện nghi |
| Thứ tự | Tên, `squadCode`, `providerId` | Số từ và bộ lọc khớp, rating, tên, `squadCode`, `providerId` |
| Trang sau | Đọc tiếp sau provider cuối của trang trước | Đọc tiếp theo thứ tự đã lưu |

Full-text dùng cấu hình `simple`, vì tên có nhiều ngôn ngữ. Hệ quả: từ phải khớp nguyên từ, `lago` không ra "Lagoon".

Cursor chứa mã băm của tiêu chí tìm. Đổi thành phố, `q`, bộ lọc, `matchMode` hoặc squad hỏi thì cursor cũ nhận `INVALID_CURSOR`. Đổi `limit` thì cursor vẫn dùng được.

## 3. Bảng trong schema `search`

| Bảng | Giữ gì |
|---|---|
| `provider_order` | Một dòng cho một lần tìm `ANY`: mã băm của tiêu chí, giờ hết hạn (10 phút) |
| `provider_order_item` | Vị trí, `squadCode`, `providerId`, `matchScore` của từng provider |

Hai bảng không có dữ liệu khách. Không có job dọn: mỗi lần tìm `ANY` mới xóa tối đa 20 thứ tự đã hết hạn hơn một phút.

## 4. Rating

Service hỏi rating qua interface `ProviderRatings`. Bản hiện tại trả `SQUAD-9` và `SQUAD-10` trong `missingSources` cho mọi provider. Khi Team 19 có view của card RS-01, thay `MissingProviderRatings` bằng một repository đọc view đó. Tới lúc đó `ANY` chỉ xếp theo số từ khớp và tên.

## 5. Lựa chọn khác đã xét

| Lựa chọn | Vì sao không chọn |
|---|---|
| Giữ thứ tự `ANY` trong bộ nhớ | PMS chạy hai bản, trang 2 có thể đến bản kia |
| Ghi cả danh sách provider vào cursor | Cursor dài theo số kết quả |
| Bảng full-text có index riêng | Phải đồng bộ với dữ liệu của Listing Publication. Số phòng của một thành phố đủ nhỏ: test với 3.000 phòng trả lời dưới 1 giây |

## 6. Phòng của một provider (PMS-API-04, PMS-API-05)

`RoomListingHandler` nhận `pms.search.rooms.request`. Có `roomId` thì trả một phòng, không có thì trả danh sách. `RoomListingService` và `RoomRepository` đọc cùng view `listing.active_listing`, không có bảng riêng.

| Tình huống | Danh sách phòng | Một phòng |
|---|---|---|
| `providerId` thiếu hoặc không phải UUID | `PROVIDER_NOT_FOUND` | `PROVIDER_NOT_FOUND` |
| Provider không còn phòng nào được chia sẻ trong thành phố | `PROVIDER_NOT_FOUND` | `ROOM_NOT_FOUND` |
| Phòng đã gỡ, hết hạn gói, của provider khác hoặc của squad hỏi | Không có trong danh sách | `ROOM_NOT_FOUND` |
| `limit` hoặc `cursor` sai | `INVALID_FILTER`, `INVALID_CURSOR` | Bỏ qua |

Danh sách xếp theo tên phòng, rồi `roomId`. Cursor chứa squad hỏi, thành phố, provider và phòng cuối của trang trước. Nếu các phòng còn lại bị gỡ giữa hai trang, trang sau là danh sách rỗng.

## 🔗 Liên kết kiến thức
- [[technical-documents/pms-contract/01-search-operations|PMS Contract, phần 1]]
- [[technical-documents/pms-contract/05-rating-operations|PMS Contract, phần 5]]
- [[design-rationales/01-pms-plan|PMS Plan]]
