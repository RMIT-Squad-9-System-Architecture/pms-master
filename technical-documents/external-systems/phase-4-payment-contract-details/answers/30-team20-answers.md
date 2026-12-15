---
tags: [technical-documents, external-systems, pms, pps]
aliases: [Tin gửi Team 20 bổ sung tin 26]
status: draft
created: 2026-12-14
updated: 2026-12-14
---
# Gửi Team 20: bổ sung tin 26 sau trả lời của Team 18

> [!abstract] Tóm tắt
> Team 18 trả lời tin 24 của Team 17. Tin này bổ sung tin 26 cho Team 20: một chỗ cần đính chính (hoàn lỗi quá 24 giờ), các điểm Team 18 đã xác nhận, và sáu điểm Team 18 đề xuất thêm cho PP chủ phòng. Team 17 nhận cả sáu điểm Team 18 đề xuất; chúng chưa vào contract; Team 20 trả lời cùng lúc với tin 26, trước buổi họp squad 16/12. Đây là bản nháp, chưa gửi.

**Điều hướng:** ⬆ [[technical-documents/external-systems/phase-4-payment-contract-details/questions/00-index|Câu hỏi của Phase 4]]

Chào Team 20,

Team 18 đã trả lời tin 24 của Team 17 (tin 28). Tin này bổ sung tin 26. Team 20 không cần trả lời riêng: gộp vào câu trả lời tin 26.

## 1. Đính chính tin 26

Dòng "Outcome hoàn tiền" ở mục 1 của tin 26 có câu: "quá 24 giờ vẫn lỗi thì PP liên hệ khách và báo theo quy trình yêu cầu trong issue của `pms-master`". **Bỏ câu này.** Team 18 chỉ ra ba lý do: PP chủ phòng xóa email của khách ngay khi từ chối lệnh tạo; Team 17 không giữ tiền của chủ phòng nên nhận báo cũng không làm được gì; quy trình trong issue dành cho bên đặt phòng xin phát lại outcome. Thay vào đó:
- PP tự thử lại khoản hoàn lỗi.
- Outcome hoàn lỗi mang mã lỗi (điểm 4 mục 3 dưới đây).
- CP báo khách khi nhận outcome hoàn lỗi, vì CP có email của khách.

Khoản hoàn lỗi hẳn (ví dụ thẻ của khách đã đóng và tiền quay về số dư của chủ phòng) được ghi là giới hạn đã biết của sandbox.

## 2. Điều Team 18 đã xác nhận

| Điểm | Team 18 trả lời |
|---|---|
| Hạn 27/12 | Nhận làm hạn đề nghị cho tới khi Team 20 nhận. Team 18 nhờ Team 17 chuyển câu trả lời của Team 20 cho câu 2 ở tin 26 |
| `keyClosed` và PR #13 | Team 18 đóng PR #13 khi phần thanh toán merge, dù Team 20 có gửi `keyClosed` hay không. Cờ giữ trong contract. Team 17 vẫn đề nghị PP Squad 10 gửi cờ như tin 26; chưa gửi được thì ca khách chưa trả mà lời từ chối đến sau lần gửi lại treo ở `OUTCOME_UNKNOWN`, và Team 18 nhận đó là giới hạn đã biết |
| `FUNDS_UPDATED` cho hoàn tiền | CP Squad 9 xử lý được `OWNER_REFUND` với `bookingId` null, kèm ba điều kiện ở mục 3 (điểm 2, 3, 4). Team 19 chưa trả lời điểm này |
| Luật hủy theo `requestedAt` | Nhận. CP ghi `requestedAt` lúc khách bấm hủy và, khi phải gửi lại, gửi lại với đúng `requestedAt` đó cho tới khi có kết quả cuối, kể cả khi phải gửi một yêu cầu hủy mới. PMS ngừng một lúc không làm khách mất quyền hủy |
| Mã lỗi | CP Squad 9 xử lý `INVALID_REQUEST`, `QUOTE_SUPERSEDED`, `QUOTE_MISMATCH` ở bước báo giá. CP không cần `CAPTURED_HELD` |
| Miễn đóng băng v1.0 | Team 18 không dùng luật đóng băng để chặn phần thanh toán. Phần thanh toán sửa và xóa thẳng chữ của contract, không cần bản v1.1. Mục tiêu merge trước 22/12 |

## 3. Sáu điểm Team 18 đề xuất thêm cho PP chủ phòng

**Team 17 nhận cả sáu điểm.** Contract chưa sửa; các điểm sẽ vào contract cùng phần thanh toán, mục tiêu merge trước 22/12. Team 20 cho biết điểm nào làm được trước 27/12, điểm nào cần giảm hoặc bàn lại.

1. **Hủy khi lệnh tạo chưa có kết quả cuối.** Relay đánh dấu trong lệnh hủy chuyển cho chủ phòng khi lệnh tạo của đơn đó còn mở. Gặp dấu này, PP nhận hủy và hoàn đủ, không xét `cancellationPolicy`. Team 17 đề xuất tên trường `createUnresolved` (boolean, chỉ có khi `true`); Team 20 cho biết nếu muốn tên khác.
   - Ví dụ: Linh trả 360 USD. PP tạo booking rồi ngừng, nên CP hiện "chưa rõ kết quả". Sau 30 phút Linh bấm "hủy để được hoàn tiền". Nếu PP xét luật hủy (sát ngày nhận phòng) thì hoàn 0 USD, và Linh mất tiền cho một booking cô chưa được báo là có.
team 20 có thể làm điều này với điều kiện/đề xuất mới sau: Trạng thái lệnh tạo thuộc Relay, không để PP tự suy đoán. Chỉ triển khai khi contract quy định rõ cờ và các bên đảm bảo hoàn tiền không thể chạy đồng thời với việc tạo booking muộn cho cùng đơn.

2. **Số tiền hoàn ngay trong câu trả lời.** Câu trả lời hủy và lời từ chối lệnh tạo kèm `funds`: `movement` là `OWNER_REFUND`, `amount` là số tiền PP sẽ hoàn, `status` là `PENDING`; hoặc `movement` là `NONE` khi không hoàn. Sau đó cập nhật hoàn tiền chỉ đổi `status`. Lý do: không có số tiền này thì CP không phân biệt được "không hoàn" với "chưa bắt đầu hoàn", và không biết số tiền khi luật hủy cho hoàn một phần.
team 20 có thể làm, với điều kiện:
- CP cần biết rõ số tiền hoàn hoặc không hoàn để hiển thị đúng. Contract phải đảm bảo số tiền và loại tiền chính xác; PENDING chỉ được dùng khi khoản hoàn đã được khởi tạo.


3. **Thứ tự các tin hoàn tiền.** Mỗi tin hoàn tiền mang `version` của chủ phòng (bộ đếm tăng dần theo đơn), và `occurredAt` là giờ PP đổi trạng thái, không phải giờ Relay đọc. CP giữ tin có `version` lớn nhất. Lý do: hai tin trong cùng một giây (ví dụ `REFUND_PENDING` rồi `REFUNDED`) có thể trùng `occurredAt`. Cần Team 20 cho biết PP Squad 10 có sẵn bộ đếm kiểu này không.
team 20 có thể làm với điều kiện:
Cần để CP không giữ nhầm trạng thái cũ khi tin đến sai thứ tự. PP cần xác nhận có thể tăng version theo từng đơn một cách bền vững, tốt nhất trong cùng giao dịch DB cập nhật refund; không dùng Kafka offset làm version nghiệp vụ.

4. **Lý do hoàn lỗi là mã.** Với hoàn lỗi, `failureReason` là một mã trong danh sách cố định của contract, không phải chữ tự do của cổng thanh toán, để không lọt dữ liệu khách. Team 17 đề xuất danh sách không phụ thuộc cổng: `CARD_UNUSABLE` (thẻ hoặc tài khoản của khách đã đóng, hết hạn hoặc không nhận tiền), `INSUFFICIENT_FUNDS` (chủ phòng thiếu số dư để hoàn), `GATEWAY_DECLINED` (cổng từ chối vì lý do khác), `GATEWAY_UNAVAILABLE` (cổng không trả lời), `OTHER`. Team 20 cho biết các lý do hoàn lỗi của Stripe thuộc mã nào, và mã nào thiếu.
Xác nhận có điều kiện: Mã cố định tránh đưa thông tin nhạy cảm hoặc thông báo không ổn định của gateway vào contract. Team 17 cần chốt danh sách mã; PP chỉ lưu chi tiết gateway trong log nội bộ có kiểm soát.

5. **Khi không hỏi được cổng thanh toán.** PP xác minh đã trả với cổng lúc nhận lệnh tạo (tin 26). Nếu cổng không trả lời thì PP tự thử lại tới `deadlineAt` cộng 5 giây. `deadlineAt` là `sentAt` cộng 30 giây nên mốc này là `sentAt` cộng 35 giây. Quá hạn đó mà vẫn chưa xác minh được thì PP không tạo booking và không từ chối "chưa trả"; luật tự hoàn lo phần tiền. Lý do: lần gửi lại kế tiếp tới sau khoảng 1 phút, quá `deadlineAt`, nên PP không chờ lần gửi lại để xác minh được; và từ chối "chưa trả" cho khách đã trả sẽ báo sai cho khách.
Team 20 thấy cách xử lý này chưa phù hợp. Timeout không chứng minh khách chưa trả, và không đảm bảo tự hoàn sẽ xử lý được. PP nên retry trong giới hạn; nếu vẫn chưa rõ thì giữ kết quả chưa xác định và đối soát. Chỉ hoàn khi đã xác minh khoản tiền và đảm bảo đơn không thể tạo booking muộn; trường hợp kéo dài chuyển hỗ trợ kiểm tra thủ công.

6. **Bảng địa chỉ quay về trong contract.** Thay cho việc mỗi CP gửi danh sách riêng cho Squad 4 (tin 27), Team 18 đề xuất một bảng trong contract theo từng squad CP và từng môi trường (dev, demo). Dev là mọi cổng `localhost`. Team 18 điền dòng `SQUAD-9` của môi trường demo trước 22/12. PP chủ phòng lấy địa chỉ hợp lệ từ bảng này. Team 19 sẽ được hỏi dòng của CP Squad 10.
team 20 có thể follow được với điều kiện: Bảng URL nên do Team 17/18 quản lý trong contract hoặc cấu hình chung, không hard-code riêng trong PP. CP cung cấp URL; PP xác thực theo danh sách đó. Chỉ cho phép mọi cổng localhost ở dev; demo/production cần danh sách URL cụ thể.

## 4. Việc nhờ Team 20

1. Sáu điểm ở mục 3: điểm nào làm được trước 27/12, điểm nào cần giảm hoặc bàn lại.
xem chi tiết ở mục 3. tất cả suggestion kèm điều kiện:
squad/team phụ trách cung cấp một file .md tổng hợp những yêu cầu cuối cùng dành cho provider portal trước 18/12. có rất nhiều yêu cầu bổ sung dành cho provider portal, nên team 20 cần một bản yêu cầu final để keep track cũng như implement kịp thời hạn


2. Mục 3 điểm 3: PP Squad 10 có bộ đếm `version` theo đơn không?
team 20 chưa có.

3. Mục 3 điểm 1 và 4: tên trường `createUnresolved` và danh sách mã `failureReason` có ổn không, và các lý do hoàn lỗi của Stripe thuộc mã nào.
team 20 có thể làm được, với điều kiện squad/team phụ trách cung cấp một file .md tổng hợp những yêu cầu cuối cùng dành cho provider portal trước 18/12.

Nhờ Team 20 trả lời cùng tin 26 trước buổi họp squad 16/12/2026. Team 17 báo Team 20 kết quả họp ngay sau đó.

Cảm ơn Team 20,
Team 17

## 🔗 Liên kết kiến thức
- [[technical-documents/external-systems/phase-4-payment-contract-details/questions/26-team-20-questions|Tin 26 gửi Team 20]]
- [[technical-documents/external-systems/phase-4-payment-contract-details/answers/28-team-18-answers|Team 18 trả lời tin 24 (tin 28)]]
- [[technical-documents/external-systems/phase-4-payment-contract-details/questions/24-team-18-questions|Tin 24 gửi Team 18]]
- [[technical-documents/external-systems/phase-3-owner-collected-decision/answers/22-team-20-answers|Team 20 trả lời tin 18]]
