---
tags: [technical-documents, external-systems, pms, pps]
aliases: [Tin gửi Squad 4 về luồng thanh toán bằng link]
status: sent
created: 2026-12-12
---
# Gửi Squad 4: chốt luồng thanh toán bằng link và việc cần làm

> [!abstract] Tóm tắt
> Squad 9 và Squad 4 đã thống nhất ngoài đời là phòng của Squad 4 thanh toán bằng link Stripe do PP Squad 4 tạo. Tin này ghi lại luồng đó, nêu những điểm khác với tin trước, bốn việc Squad 4 cần đề xuất và các câu còn chưa trả lời. Mong nhận phản hồi **trước ngày 13/12/2026**; mốc chốt đề xuất là 15/12/2026.

**Điều hướng:** ⬆ [[technical-documents/external-systems/phase-2-payment-link-flow/questions/00-index|Câu hỏi của Phase 2]]

Chào Squad 4,

Cảm ơn các bạn đã trả lời tin trước và đã thống nhất dùng luồng link. Luồng này **thay** dòng *Thanh toán* trong tin trước (khi đó Squad 9 đề xuất `PARTNER_COLLECTED`). **Mọi điểm dưới đây vẫn là đề xuất** cho tới khi Team 18 (CP Squad 9) và Squad 10 xác nhận. Lúc này chưa ai sửa contract PMS.

## 1. Luồng đã thống nhất (xin Squad 4 xác nhận bằng văn bản)

Áp dụng cho phòng của Squad 4:

1. CP xin báo giá, gửi kèm URL để khách quay về.
2. PP Squad 4 trả giá kèm link Stripe.
3. Khách trả trên link rồi quay về CP.
4. CP gửi lệnh tạo booking với `payment.mode` mới, ví dụ `OWNER_COLLECTED`.
5. PP Squad 4 tự kiểm với Stripe là đã trả rồi mới giữ phòng.
6. Từ chối hoặc hủy thì Squad 4 hoàn tiền.

## 2. Điểm khác với tin trước

| Chủ đề | Tin trước | Theo luồng link |
|---|---|---|
| Thanh toán | Squad của khách thu tiền, PP không capture, không hoàn tiền | PP Squad 4 thu tiền qua Stripe của Squad 4 |
| Hủy phòng | Theo luật của squad thu tiền | Theo luật của Squad 4, vì Squad 4 là bên giữ tiền và hoàn tiền (xin xác nhận) |
| Mã thanh toán | "Không có `paymentIntentId`" | Lệnh tạo phải mang mã phiên thanh toán để bước 5 kiểm được |
| Sổ đối soát (`DUE`, `NOT_DUE`) | PMS giữ sổ cho tiền của Squad 4 | Không cần cho phòng Squad 4, vì tiền vào thẳng Stripe của Squad 4 |

Giữa Squad 9 và Squad 10 chưa có gì đổi: hai squad này vẫn dùng `PARTNER_COLLECTED`.

## 3. Bốn việc Squad 4 cần đề xuất

Các điểm này làm luồng ở mục 1 chạy đúng. Nhờ Squad 4 viết đề xuất cho từng điểm.

| # | Vấn đề | Gợi ý của Squad 9 | Ai phải đồng ý |
|---|---|---|---|
| 1 | Link Stripe sống tối thiểu 30 phút, quote chỉ 15 phút | PP hủy phiên thanh toán khi quote hết hạn (Stripe có endpoint `expire` cho phiên đang mở) | Squad 4 tự làm |
| 2 | Khách trả xong mới thấy hết phòng, vì quote không giữ phòng | PP tự hoàn tiền và trả mã lỗi trong câu trả lời tạo booking; Squad 4 đặt tên mã và nói rõ field báo đã hoàn tiền | Team 17 chuyển tiếp mã; CP hiện thông báo cho khách |
| 3 | Khách trả rồi nhưng lệnh tạo không tới (tắt tab, CP lỗi) | PP nhận webhook của Stripe; nếu sau **N phút** không có lệnh tạo thì tự hoàn tiền. Squad 4 đề xuất N | Squad 4 tự làm; CP chỉ cần biết N |
| 4 | Lệnh tạo phải gắn với phiên thanh toán và quote | Thêm `returnUrl` (quote request), `paymentUrl` (quote response), `payment.mode` mới, mã phiên thanh toán (create request). Mỗi phiên chỉ dùng cho một quote. PP chỉ nhận `returnUrl` thuộc domain đã đăng ký của từng CP | Team 17, Team 18 và Squad 10 |

Tên field ở dòng 4 chỉ là ví dụ; Squad 4 đề xuất tên cuối. Domain `returnUrl` của CP Squad 9 sẽ do Team 18 gửi sau.

**Cách gửi đề xuất:** viết thành đoạn sửa cho contract PMS (phần 2 về đặt phòng, phần 3 về Provider Portal), rồi mở PR vào `pms-master` hoặc gửi file cho Squad 9 để đưa vào PR. Team 17 review trước, sau đó Team 18 và Squad 10 xác nhận.

## 4. Câu còn chưa trả lời từ tin trước

1. Các dòng mục 2 của tin trước chưa có trả lời: quote hết hạn, đơn không rõ kết quả, `deadlineAt`, envelope, TLS và SASL/SCRAM, dữ liệu khách. Riêng quote hết hạn, theo luồng link thì phiên thanh toán hết cùng lúc với quote nên điểm này gần như không còn.
2. Khi lệnh hủy đến trước lệnh tạo và đã được ghi lại, các bạn gửi được `details.keyClosed: true` không? Không làm được cũng chấp nhận.

Cảm ơn các bạn,
Squad 9

## 🔗 Liên kết kiến thức
- [[technical-documents/external-systems/phase-1-squad-4-joins-pms/answers/03-squad-4-answers|Phản hồi của Squad 4]]
- [[technical-documents/external-systems/phase-1-squad-4-joins-pms/questions/04-squad-4-questions|Tin trước gửi Squad 4]]
- [[technical-documents/external-systems/phase-1-squad-4-joins-pms/questions/05-squad-4-questions|Phản hồi lần hai của Squad 4]]
- [[design-rationales/integration-design-rationales/06-pms-squad4-scope-change-rationale|Rationale thay đổi phạm vi PMS vì Squad 4]]
