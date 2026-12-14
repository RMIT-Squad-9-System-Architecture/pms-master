---
tags: [technical-documents, external-systems, pms, cps]
aliases: [Team 19 trả lời Squad 9 về OWNER_COLLECTED và Rating Sharing]
status: draft
created: 2026-12-12
updated: 2026-12-13
---
# Team 19 trả lời Squad 9 về PM14, Rating Sharing và `orderId`

## 1. Tách PM14 khỏi phần thanh toán

**Team 19 đồng ý duyệt PM14 trước** để Squad 4 tham gia PMS bằng Provider Portal (PP). Phần thanh toán duyệt riêng sau khi cập nhật contract. Team 19 đồng ý rà soát cả hai phần từ phía CP, gồm phần thanh toán trong ba message do Squad 4 soạn và các thay đổi của Team 17 ở PM13, PM17, Part 2 và Part 3 cùng các ví dụ đi kèm.

Bên mình vẫn ủng hộ `OWNER_COLLECTED` cho mọi booking mới qua PMS khi cả ba squad thống nhất áp dụng. Đơn đang xử lý giữ nguyên `payment.mode` lúc báo giá. Việc mở checkout còn phụ thuộc vào contract và kết quả kiểm thử liên squad.

## 2. Rating Sharing và PMS-API-16

**Team 19 đồng ý dùng cả bốn điểm của Team 17 làm cơ sở sửa PMS-API-16 cho cả ba squad.** PP chỉ hiển thị kết quả, không lưu hay tính rating. Hai topic request/response thay cho `pms.rating.snapshot` ở chặng PP ↔ PMS.

| Điểm cần xác nhận | Phản hồi của Team 19 |
|---|---|
| Hai chặng Kafka | PP gửi `pms.rating.request` và nhận `pms.rating.response`. Chặng PMS ↔ CP nguồn giữ hai nhóm `pms.rating.summaries` và `pms.rating.reviews` theo PM8. |
| Thời gian chờ | Đồng ý thử mức chờ 5 giây mỗi lần, gửi lại tối đa 2 lần với cùng `correlationId`. Tổng thời gian PP chờ PMS dự kiến khoảng 15 giây. |
| Quyền truy cập | PP được ghi `pms.rating.request` và đọc `pms.rating.response`. PMS đọc request và ghi response. |
| Nội dung trả lời | Chưa có tóm tắt của một squad thì bỏ dòng đó. Nếu CP nguồn xác nhận có 0 review, trả `overallAverage = null`, `reviewCount = 0`. Nếu PMS không thể trả lời do lỗi, trả `status = ERROR`, `payload = null`. |

### Nguồn chính thức và trách nhiệm cập nhật

**Theo thiết kế của Team 19, CP nào xác minh lượt lưu trú và nhận review thì CP đó giữ bản gốc và tính điểm tổng hợp từ các review của khách bên mình.** Mỗi dòng lễ tân xem ứng với một cặp `(providerId, partnerSquadCode)`.

- Với khách sạn Squad 4, CP Squad 9 tính dòng `SQUAD-9` và CP Squad 10 tính dòng `SQUAD-10` theo đề xuất PM15.
- Với khách sạn Squad 9, bên mình đề xuất CP Squad 10 tính dòng `SQUAD-10`. Theo chiều ngược lại, CP Squad 9 tính dòng `SQUAD-9` cho khách sạn Squad 10. Đây là điểm hai CP còn cần thống nhất.

**CP nguồn** cập nhật số liệu sau khi khách thêm, sửa hoặc xóa review. **Rating Sharing của Team 19** cập nhật bản sao trên PMS khi nhận được tóm tắt mới từ CP nguồn.

**Team 19 đề xuất làm mới theo yêu cầu.** Khi PP hoặc Listing Search cần số liệu, Rating Sharing dùng bản còn hạn và hỏi lại CP nguồn nếu bản tóm tắt còn thiếu hoặc đã quá hạn. Với cùng một cặp `(providerId, partnerSquadCode)`, kết quả có `asOf` cũ hơn không được ghi đè kết quả mới hơn.

Nếu CP nguồn tạm thời không trả lời, [kế hoạch PMS](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/d1b35fe6f6e4515a50b1fb93d14584b64fcce6eb/design-rationales/01-pms-plan.md#L203) đề xuất dùng bản gần nhất. Nếu dùng lại, bên mình đề xuất giữ nguyên `asOf` của nguồn và ghi rõ đây là dữ liệu cũ. Các bên chưa chốt thời điểm hỏi lại CP, thời hạn hiển thị bản cũ và cách xử lý khi chỉ một nguồn trả lời được.

## 3. Quy tắc dùng `orderId` giữa hai CP

**Team 19 đồng ý với quy tắc chung của Team 17.** Với `OWNER_COLLECTED`, mỗi CP cấp `orderId` duy nhất trong phạm vi squad mình khi xin giá. Lệnh tạo booking phải dùng đúng `orderId` của báo giá khách đã chấp nhận. Gửi lại cùng yêu cầu thì giữ nguyên mã.

**Khi khách xin giá mới cho cùng một lượt đặt chưa thanh toán**, Team 19 vẫn đề xuất giữ `orderId` và thay báo giá. [Đề xuất K95 của Team 18](https://github.com/RMIT-Squad-9-System-Architecture/cps-customer-portal-master/blob/c654b53d734f818279318a3d05d6cb2fd250bc20/design-rationales/01-decisions-log.md#L133) cấp `orderId` mới cho mỗi quote mới và cho phép gửi kèm mã đơn bị thay để chủ phòng đóng phiên cũ.

Hai CP chưa chốt cách cấp mã khi thay báo giá. Bên mình đề xuất Team 18 và Team 19 kiểm thử cả hai cách trong tình huống khách mở link thanh toán ở một tab rồi xin giá mới ở tab khác. Phương án giữ mã chỉ phù hợp nếu vẫn bảo đảm mỗi `orderId` có tối đa một phiên thanh toán và link cũ không còn thu tiền được. Khách phải chấp nhận lại báo giá mới. Nếu khách đã trả, đang thanh toán hoặc chưa rõ kết quả, CP giữ nguyên đơn để tra soát và không mở thêm phiên.

Cảm ơn các bạn,  
Team 19 · Customer Portal, Squad 10
