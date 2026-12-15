---
tags: [technical-documents, external-systems, pms, pps]
aliases: [Squad 4 trả lời tin 05 và 06]
status: draft
created: 2026-12-12
updated: 2026-12-13
---
# Squad 4 gửi Squad 9: trả lời tin 05 và tin 06

> [!abstract] Tóm tắt
> Squad 4 dùng link thanh toán của PP. Mục 2.3 và 3.4 minh họa cách chuyển nguyên mã báo giá, mã booking và số khách. Mục 6 phân biệt hủy đến trước, đang tạo và tạo bị từ chối. Các thay đổi contract liên squad vẫn chờ xác nhận.

Chào Squad 9,

Squad 4 đồng ý với luồng thanh toán bằng link trong tin 06. Với đơn chưa rõ kết quả ở tin 05, Squad 4 rút đề xuất thêm truy vấn trạng thái riêng. Các thay đổi liên squad vẫn là đề xuất cho đến khi Team 18 và Squad 10 xác nhận.

Nhờ Team 18 và Squad 10 xác nhận các trường thanh toán ở mục 2.3, định dạng ID và số khách ở mục 3.4. Nhờ Team 20 xác nhận cách xử lý lệnh rút đến trước ở mục 5. Mục 6 đề xuất mã lỗi khi lệnh tạo đã bị từ chối mà không có booking. Mục 7 đề xuất sửa contract cho phần rating.

## 1. Phản hồi từng điểm trong mục 2 của tin 05

| Chủ đề | Trả lời của Squad 4 |
| - | - |
| Thanh toán | PP tạo link Stripe, tự kiểm tra thanh toán và chịu trách nhiệm hoàn tiền. Xem mục 2. |
| Quote hết hạn | PP xét thời điểm khách trả tiền. Lệnh tạo đến sau khi quote hết hạn vẫn phải qua kiểm tra `deadlineAt`, gói và tình trạng phòng. |
| Hủy phòng | PMS chuyển yêu cầu. PP áp dụng quy tắc hủy của Squad 4 và trả kết quả. |
| Đơn chưa rõ kết quả | Rút đề xuất thêm truy vấn chỉ đọc theo `pmsBookingId`. PMS gửi lại thao tác gốc để đối soát. Xem tình huống ở mục 3.4. |
| `deadlineAt` | Đồng ý bắt buộc trên lệnh tạo. Gửi lại vẫn giữ hạn gốc. |
| Envelope | PP chuyển đổi message tại adapter của Squad 4. Contract giữa PP và CP nội bộ giữ nguyên. |
| TLS và SASL/SCRAM | Đồng ý với yêu cầu kết nối ở tin 05. Xem cách cấu hình ở mục 3.1 và lịch dự kiến ở mục 4. |
| Thông tin khách | Squad 4 rút đề xuất mã hóa riêng từng trường ở câu 18 của tin 03. Giữ bốn trường theo contract hiện tại, xem ví dụ ở mục 3.1.1. PP có thể thu thêm ngày sinh, quốc tịch và địa chỉ khi check-in nếu khách muốn cung cấp. |
| Sổ đối soát | Phòng của Squad 4 không cần sổ `DUE` / `NOT_DUE` vì tiền vào Stripe của Squad 4. |

## 2. Thanh toán bằng link theo tin 06

### 2.1. Từ tìm phòng đến đặt phòng

Squad 4 đồng ý với luồng thanh toán qua link. CP dưới đây là nền tảng của khách ở squad đối tác. Khi khách tìm phòng, Shared PMS tra catalog. Khi khách chọn phòng, PP mới kiểm tra tồn và báo giá. Báo giá có hiệu lực 15 phút và chưa giữ phòng.

```mermaid
sequenceDiagram
    participant C as CP đối tác
    participant M as Shared PMS
    participant P as PP Squad 4
    participant S as Stripe
    P->>M: Đăng phòng và giá gốc
    C->>M: Tìm phòng
    M-->>C: Kết quả từ catalog
    C->>M: Xin báo giá
    M->>P: Quote kèm mã đơn và returnUrl
    P->>S: Tạo phiên Checkout cho quote
    S-->>P: Link thanh toán
    P-->>M: Giá, hạn quote và paymentUrl
    M-->>C: Chuyển báo giá và link
    Note over C,S: Khách thanh toán trên Stripe rồi quay về CP
    S-->>P: Thông báo thanh toán qua webhook
    C->>M: Yêu cầu tạo booking
    M->>P: Create kèm paymentSessionId và deadlineAt
    P->>P: Kiểm tra thanh toán, hạn và tồn phòng
    alt Đủ điều kiện
        P-->>M: Đã giữ phòng, chờ duyệt
    else Đã trả nhưng hết phòng
        P->>S: Yêu cầu hoàn tiền
        P-->>M: Từ chối vì hết phòng
    end
    M-->>C: Kết quả tạo booking
```

Ở ví dụ này, webhook đến trước lệnh tạo. PP tự xác minh phiên thanh toán thuộc đúng quote, số tiền và loại tiền. Việc khách quay về `returnUrl` chưa đủ để PP giữ phòng.

### 2.2. Xử lý thanh toán và hoàn tiền

| Tình huống | Cách PP xử lý |
| - | - |
| Link còn mở sau khi quote hết hạn | Link Stripe có thời hạn tối thiểu 30 phút. PP không chủ động hủy link khi quote hết hạn. Nếu khách trả sau `expiresAt`, PP từ chối với `QUOTE_EXPIRED` và hoàn đủ tiền. Khách trả đúng hạn vẫn có thể đặt nếu phiên chưa được xử lý và các điều kiện tạo còn hiệu lực. |
| Khách trả xong nhưng hết phòng | PP ghi `REJECTED` vì `INSUFFICIENT_INVENTORY`, hoàn đủ tiền và báo `refunded: true`. CP không hoàn lần nữa. |
| Khách đã trả nhưng lệnh tạo không tới | Nếu phiên vẫn chưa dùng, PP ghi đơn bị từ chối và hoàn tiền một phút sau mốc muộn hơn giữa lúc thanh toán và lúc quote hết hạn. |
| Dữ liệu cần chuyển | Bảng và ví dụ ở mục 2.3 dùng chung một đơn để đối chiếu giữa ba message. |

Khi lễ tân từ chối hoặc booking được hủy theo quy tắc của PP, Squad 4 chịu trách nhiệm hoàn tiền.

### 2.3. Ví dụ một đơn qua ba message

Nhóm 4 người lớn, không có trẻ em, đặt **2 phòng × 2 đêm × 120 USD = 480 USD**. Các tên trường thanh toán dưới đây là đề xuất của Squad 4. JSON minh họa chỉ trích những trường cần đối chiếu, trừ ví dụ ghi rõ là message đầy đủ.

| Message | Trường cần thống nhất | Mục đích |
| - | - | - |
| Quote request | `bookingRequestKey` | Nhờ Squad 9 gửi mã đơn ngay khi báo giá để PP xử lý được khoản đã trả dù lệnh tạo không đến. |
| Quote request | `returnUrl` | Địa chỉ HTTPS có host đã đăng ký với PP cho từng CP. |
| Quote request | `guests.adults` và `guests.children` | PP kiểm tra số phòng và sức chứa trước khi tạo link thanh toán. |
| Quote response | `paymentUrl` | PP tạo một phiên Stripe Checkout cho mỗi quote và trả link cùng giá. |
| Create request | `paymentSessionId` và `payment.mode = OWNER_COLLECTED` | `paymentSessionId` là mã phiên Stripe để PP xác minh thanh toán. `OWNER_COLLECTED` là giá trị mới của `payment.mode` theo gợi ý của tin 06, báo rằng khách đã trả trên link của PP; Squad 4 đồng ý dùng. PP vẫn dựa vào `paymentSessionId` để kiểm Stripe. |

**PMS → PP · `pms.reservation.quote.request`**\
Toàn bộ `payload` theo phương án của Squad 4.

```json
{
  "pmsListingId": "pms-listing-104",
  "roomId": "a1b2c3d4-0001-4001-8001-000000000001",
  "checkIn": "2027-01-12",
  "checkOut": "2027-01-14",
  "quantity": 2,
  "guests": { "adults": 4, "children": 0 },
  "bookingRequestKey": "cp-order-104",
  "returnUrl": "https://partner.example/orders/104"
}
```

**PP → PMS · `pms.reservation.quote.response`**\
Trích `payload`. PP trả tổng giá gốc, không áp dụng giảm giá thành viên.

```json
{
  "quoteId": "s1_50b890e1432247a79ec1794f801d732b",
  "pricePerNight": { "currency": "USD", "value": "120.00" },
  "subtotal": { "currency": "USD", "value": "480.00" },
  "discount": null,
  "total": { "currency": "USD", "value": "480.00" },
  "expiresAt": "2026-12-13T09:15:01Z",
  "paymentUrl": "https://checkout.example/pay/cs_test_example104"
}
```

**PMS → PP · `pms.reservation.create.request`**\
Trích message. `deadlineAt` nằm ngoài `payload`. `quoteId` nối với báo giá vừa nhận, còn `pmsBookingId` theo đơn qua các lần tạo và hủy. Ví dụ dùng đề xuất ở mục 3.4. Relay gửi lại nguyên mã báo giá PP đã cấp.

```json
{
  "sentAt": "2026-12-13T09:05:00Z",
  "deadlineAt": "2026-12-13T09:05:30Z",
  "payload": {
    "pmsBookingId": "pms-order-104",
    "quoteId": "s1_50b890e1432247a79ec1794f801d732b",
    "adults": 4,
    "children": 0,
    "paymentSessionId": "cs_test_example104",
    "payment": { "mode": "OWNER_COLLECTED" }
  }
}
```

Nếu không tạo được link, PP đề xuất trả `TEMPORARILY_UNAVAILABLE` để CP gửi lại cùng yêu cầu. PP không trả báo giá thiếu link. Nhờ Team 18 và Squad 10 gửi danh sách host `returnUrl` của từng CP.

## 3. Tích hợp kỹ thuật theo mục 3 của tin 05

### 3.1. Broker

Squad 4 sẽ bật SASL/SCRAM qua TLS và đồng bộ giờ qua NTP. Tài khoản riêng của PMS chỉ được phép truy cập các topic cần thiết thuộc `pms.*`, từ địa chỉ Machine 5.

Squad 4 cung cấp địa chỉ broker, port và CA khi cấu hình. Nhờ Squad 9 cung cấp địa chỉ Machine 5. Trước khi bật listing, Squad 4 và Team 20 cần xác nhận kết nối và chạy thử thành công qua broker thật. Lịch dự kiến ở mục 4.

#### 3.1.1. Bảo vệ thông tin khách khi tạo booking

**Squad 4 đề xuất giữ nguyên cách gửi thông tin khách trong contract PMS.** Ở câu 18 của tin 03, Squad 4 từng đề xuất CP mã hóa từng trường bằng khóa công khai của PP. Squad 4 rút đề xuất đó và đồng ý dùng SASL/SCRAM qua TLS theo tin 05. Cách này giữ nguyên cấu trúc dữ liệu khách. CP và PP không cần trao đổi thêm khóa để mã hóa và giải mã từng trường.

TLS bảo vệ dữ liệu trên đường truyền. **Booking Relay vẫn đọc được thông tin khách** khi nhận yêu cầu từ CP và chuyển tiếp cho PP. Squad 4 chấp nhận cách xử lý này trong phạm vi tạo booking và gửi lại yêu cầu khi chưa rõ kết quả.

**Ví dụ với đơn `pms-order-104` ở mục 2.3.** Dưới đây là phần thông tin khách trong `payload` của lệnh tạo gửi tới PP. Ví dụ dùng dữ liệu giả.

```json
{
  "guest": {
    "fullName": "Alex Example",
    "email": "alex@example.org",
    "phone": "+12025550109",
    "countryCode": "US"
  }
}
```

| Bước | Cách xử lý |
| --- | --- |
| CP đối tác gửi yêu cầu | CP gửi bốn trường trên trong `payload.customer` qua `pms.booking.create.request`. Số điện thoại theo định dạng E.164. `US` là mã nước cư trú của khách. |
| Booking Relay chuyển cho PP | Relay đổi tên `customer` thành `guest`, giữ nguyên bốn giá trị và gửi qua `pms.reservation.create.request`. Số khách và ngày ở nằm ngoài `guest`. PP đọc trực tiếp `payload.guest` để xử lý booking. |
| PP đã tạo booking nhưng phản hồi bị mất | Relay dùng bản tạm để gửi lại cùng lệnh tạo, giữ nguyên bốn giá trị, `pmsBookingId`, `correlationId` và `deadlineAt` theo mục 3.4. PP trả lại kết quả đã ghi cho đơn này. Khách vẫn chỉ có một booking. |
| Relay nhận kết quả tạo cuối cùng | Dù PP tạo thành công hay từ chối, Relay xóa bản tạm dùng để gửi lại. Bản ghi định tuyến của Relay không chứa bốn trường này. Việc lưu hồ sơ khách tại PP được xử lý riêng. |

Hai chặng trên theo [PMS-API-07](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/d1b35fe6f6e4515a50b1fb93d14584b64fcce6eb/technical-documents/pms-contract/02-booking-operations.md#L299-L311) và [PMS-API-13](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/d1b35fe6f6e4515a50b1fb93d14584b64fcce6eb/technical-documents/pms-contract/03-provider-portal-operations.md#L259-L273). Thời điểm xóa bản tạm theo [phần 2, mục 10](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/d1b35fe6f6e4515a50b1fb93d14584b64fcce6eb/technical-documents/pms-contract/02-booking-operations.md#L699).

**Cách kiểm thử đề xuất.** Dùng dữ liệu giả ở trên và mô phỏng mất phản hồi đầu tiên sau khi PP đã tạo booking. Hai bên đối chiếu bằng `correlationId` và `pmsBookingId` để kiểm tra ba điểm.

1. Lần gửi lại trả về đúng `bookingId` đã tạo. PP chỉ giữ phòng một lần.
2. Relay còn bản tạm khi cần gửi lại và xóa bản đó khi nhận kết quả cuối cùng.
3. Log và thông báo lỗi của hai bên không chứa tên, email, số điện thoại hay mã nước lấy từ `customer` hoặc `guest`.

**Squad 9 có đồng ý giữ nguyên cách gửi bốn trường như trên không?** Nếu Squad 9 yêu cầu mã hóa thêm ở tầng ứng dụng, Squad 4 đồng ý thực hiện. Nhờ các bạn nêu rõ trường nào cần mã hóa và bên nào được phép đọc.

Nếu yêu cầu là giữ kín thông tin khách với Relay và các bạn cho phép mã hóa chung, Squad 4 đề xuất CP mã hóa cả nhóm bốn trường một lần bằng khóa công khai của PP. Relay chuyển nguyên khối dữ liệu đã mã hóa. PP giải mã và kiểm tra bốn trường khi nhận. Khi đó các bên cần thống nhất định dạng message, cách trao đổi và thay khóa trước khi triển khai.

### 3.2. Message và topic

Metadata nằm trong body JSON. Bên nhận tạo topic với 3 partition. PP và PMS dùng cùng Kafka key cho cả yêu cầu và phản hồi, kể cả khi `payload` của phản hồi lỗi là `null`.

| Thao tác | Topic yêu cầu hoặc sự kiện | Bên nhận | Kafka key |
| - | - | - | - |
| Đăng hoặc cập nhật phòng | `pms.listing.publish.request` | PMS | `roomId` |
| Rút phòng | `pms.listing.withdraw.request` | PMS | `roomId` |
| Báo giá | `pms.reservation.quote.request` | PP | `roomId` |
| Tạo booking | `pms.reservation.create.request` | PP | `pmsBookingId` |
| Hủy booking | `pms.reservation.cancel.request` | PP | `pmsBookingId` |
| Báo quyết định | `pms.reservation.outcome` | PMS | `pmsBookingId` |

Năm thao tác đầu trả lời trên topic cố định cùng tên, đổi đuôi `.request` thành `.response`. Phản hồi giữ nguyên `correlationId` và `squadCode` của bên yêu cầu. Outcome gửi một chiều, `squadCode` là `SQUAD-4`.

### 3.3. Dữ liệu phòng

Trích `payload` của `pms.listing.publish.request` cho phòng trong ví dụ ở mục 2.3.

```json
{
  "roomId": "a1b2c3d4-0001-4001-8001-000000000001",
  "listingVersion": 3,
  "provider": {
    "publicContact": {
      "website": null
    }
  },
  "branch": {
    "city": {
      "cityCode": "FR-PAR",
      "name": "Paris",
      "countryCode": "FR",
      "timeZone": "Europe/Paris"
    }
  },
  "basePricePerNight": { "currency": "USD", "value": "120.00" },
  "imageUrls": [
    "https://pp.squad4.example/media/cee0cbc4-0b0c-400f-89be-f220305a390a",
    "https://pp.squad4.example/media/535081bf-532a-4bda-a9d9-9c904de14bd4"
  ],
  "subscriptionValidTo": "2027-12-12"
}
```

- `cityCode` có tiền tố quốc gia. `timeZone` là múi giờ của chi nhánh.

- Mỗi `roomId` có một dãy `listingVersion`, bắt đầu từ 1. Đăng, cập nhật và rút đều tăng version. Khi đăng lại, PP tiếp tục dãy cũ. Thay đổi phòng, chi nhánh, hồ sơ công khai hoặc gói đều dùng dãy này.

- Khi gửi lại cùng yêu cầu, PP giữ nguyên nội dung, `listingVersion` và `correlationId`.

- `imageUrls` có từ 1 đến 10 URL HTTPS. Ảnh đầu là ảnh bìa.

- `subscriptionValidTo` là ngày cuối còn hiệu lực tại chi nhánh, bằng `period_end` trừ một ngày. Trong ví dụ, gói hết hiệu lực lúc 00:00 ngày 13/12/2027 tại Paris.

### 3.4. Đặt phòng và đối soát khi mất phản hồi

**Mã báo giá và mã đặt phòng (PMS-API-12 đến 15).** Squad 4 đề xuất PMS nhận `quoteId` và `bookingId` dưới dạng chuỗi từ 1 đến 40 ký tự. Relay giữ nguyên tiền tố và chữ hoa, chữ thường. Ví dụ, PP trả `quoteId = s1_AbC123` thì lệnh tạo cũng gửi `s1_AbC123`. Khi PP trả `bookingId = s1_XyZ456`, phản hồi gửi lại và sự kiện cập nhật booking đều dùng `s1_XyZ456`. Khi hủy, Relay vẫn dùng `pmsBookingId` do PMS cấp.

**Số khách khi báo giá.** Với phòng của Squad 4, nhờ CP gửi `guests` ngay khi xin báo giá (PMS-API-06) và Booking Relay chuyển nguyên `guests` cho PP (PMS-API-12) như ví dụ ở mục 2.3. Theo `GetBookingQuote` của PP, cả hai trường đều bắt buộc và là số nguyên. `adults` tối thiểu là 1, `children` tối thiểu là 0. Nếu không có trẻ em, gửi `children: 0`. PP tự cộng hai số để kiểm tra số phòng và sức chứa trước khi gửi link.

Khi tạo booking, giữ `adults` và `children` ở cấp `payload`. PP đối chiếu từng số với báo giá. Ví dụ, nếu báo giá cho 3 người lớn và 1 trẻ em nhưng lệnh tạo ghi 4 người lớn và 0 trẻ em, PP trả `VALIDATION_FAILED`, chưa giữ phòng và chưa sử dụng phiên thanh toán. CP cần xin báo giá mới dù tổng vẫn là 4 khách.

**Ba mốc thời gian có ý nghĩa khác nhau.** Ví dụ ở mục 2.3 dùng giờ UTC.

| Mốc | Ý nghĩa |
| --- | --- |
| `09:05:00` | Bên yêu cầu gửi lệnh tạo. PMS đặt `deadlineAt` là `09:05:30` và giữ nguyên khi gửi lại. |
| `09:05:35` | Mốc cuối được phép giữ phòng lần đầu, đã tính 5 giây dung sai. Sau mốc này, nếu chưa có khóa hay booking, PP trả `BOOKING_NOT_FOUND` cho lệnh tạo. Nếu lệnh trước vẫn đang chạy, xem mục 6. |
| `09:15:01` | Hạn thanh toán của báo giá. Thanh toán đúng hạn không kéo dài thời hạn tạo booking. |

PMS giới hạn 30 đêm và 1–20 phòng. PP kiểm tra lại gói, trạng thái chia sẻ và hạn tạo ngay trước khi giữ phòng. PP dùng giá gốc USD, `discount = null` và `total = subtotal`. PMS không gửi `membershipTier`.

**Vì sao Squad 4 rút đề xuất truy vấn chỉ đọc?** Lần đọc chỉ cho biết dữ liệu đã ghi tại thời điểm đó. Ví dụ giả định dùng một đơn khác. Khi Relay hỏi trạng thái ở giây thứ ba, PP vẫn đang xử lý lệnh tạo.

```mermaid
sequenceDiagram
    participant M as Booking Relay
    participant P as PP Squad 4
    participant D as DB booking
    M->>P: 09:05:00 Tạo đơn pms-order-105
    P->>P: Đang xác minh thanh toán
    Note over M,P: Sau 3 giây, Relay chưa nhận phản hồi
    M->>P: Tra cứu giả định theo pmsBookingId
    P->>D: Đọc dữ liệu đã lưu
    D-->>P: Chưa có booking
    P-->>M: 09:05:03 Chưa tìm thấy
    P->>D: 09:05:04 Lệnh tạo ban đầu ghi thành công
    Note over M,D: Khách vẫn có booking dù lần tra cứu trả về rỗng
```

**Cách đối soát.** Squad 4 rút đề xuất thêm API hoặc topic tra cứu riêng giữa PMS và PP. PP vẫn kiểm tra kết quả đã lưu trong nội bộ. Nếu chưa nhận phản hồi, Booking Relay gửi lại đúng thao tác ban đầu. Chỉ gửi lệnh hủy khi có yêu cầu hủy.

- PP đặt mục tiêu phản hồi trong 2 giây, chưa đo thực tế. PMS đợi 3 giây, nghỉ 1 giây rồi gửi lại một lần.

- Khi gửi lại, thay `messageId`, cập nhật `sentAt` và tăng `attempt`. Giữ `correlationId`, nội dung nghiệp vụ và hạn tạo ban đầu. Chỉ lệnh tạo có `deadlineAt`.

- Nếu kết quả tạo hoặc hủy vẫn chưa rõ, PMS tiếp tục đối soát mỗi phút trong 30 phút đầu, sau đó khoảng 10 phút một lần. Timeout hoặc một lần tra cứu rỗng chưa đủ để kết luận thất bại hay bắt đầu hoàn tiền.

- Khi lệnh tạo và lệnh hủy đến gần nhau, PP xử lý theo cùng `pmsBookingId`. Mục 6 phân biệt trường hợp cần thử lại với trường hợp Relay có thể kết thúc đơn.

### 3.5. Quyết định của lễ tân và đánh giá

Squad 4 gửi `pms.reservation.outcome` qua outbox và giữ nguyên `outcomeId` khi gửi lại.

| Quyết định của PP | Kết quả gửi PMS |
| - | - |
| `APPROVED` | `CONFIRMED` |
| Lễ tân từ chối hoặc booking bị hủy | `CANCELLED` kèm `cancelledBy` và `reason` |
| Check-in, no-show, thay đổi thanh toán | Không gửi qua topic này |

Squad 4 không nhận `pms.rating.snapshot` như đang viết và đề xuất cách khác ở mục 7.

## 4. Trả lời năm câu hỏi của tin 05

1. **Phạm vi đồng ý.** Xem mục 1 và 2.

2. **`keyClosed`.** Squad 4 đồng ý trả `details.keyClosed = true` khi PP đã ghi nhận hủy trước khi tạo và chặn được mọi lệnh tạo cùng mã. Quá hạn hoặc chưa thấy booking chưa đủ để trả cờ này.

3. **Lịch cấu hình broker.** Dự kiến khoảng **26/12/2026**. Team đang làm phần xác thực. Squad 4 sẽ báo nếu lịch thay đổi và phối hợp chạy thử qua Machine 5 sau khi cấu hình.

4. **Người phụ trách tích hợp PMS.** Squad 4 chưa phân công và sẽ báo theo lịch của các thành viên.

5. **Ước tính tải.** Khoảng 20 phòng chia sẻ cho demo, ít thay đổi. Phần lớn yêu cầu là tìm kiếm và báo giá. Đây là ước tính, chưa đo.

## 5. Nhờ Team 20 xác nhận khi lệnh rút đến trước lần đăng đầu tiên

PP gửi lệnh đăng và rút qua hai topic Kafka khác nhau. Cùng một `roomId` vẫn có thể đến PMS theo thứ tự đảo ngược. Ví dụ dưới đây dùng một phòng khác với phòng ở mục 2.

**Message đầy đủ trên `pms.listing.withdraw.request`.** PP đã gửi lệnh đăng v1 trước đó, nhưng PMS nhận lệnh rút v2 trước.

```json
{
  "messageId": "9453291c-e7b5-4263-96fa-30f7eddccf07",
  "correlationId": "b98d7b71-d300-46b9-a7e3-97367d662523",
  "type": "ListingWithdrawal",
  "version": 1,
  "source": "PP",
  "squadCode": "SQUAD-4",
  "replyTo": "pms.listing.withdraw.response",
  "attempt": 1,
  "sentAt": "2026-12-13T08:15:00Z",
  "payload": {
    "roomId": "a1b2c3d4-0001-4001-8001-000000000002",
    "listingVersion": 2,
    "reason": "PROVIDER_UNSHARED"
  }
}
```

```mermaid
flowchart TD
    A["PMS nhận lệnh rút v2 trước"] --> B{"PMS có lưu mốc v2?"}
    B -->|Không| C["Lệnh đăng v1 đến muộn"]
    C --> D["Phòng có thể hiện lại"]
    B -->|Có| E["Từ chối v1 đến muộn"]
    E --> F["Phòng vẫn ẩn"]
    F --> G["Cho phép đăng lại bằng v3 hợp lệ"]
```

Squad 4 đề nghị PMS lưu mốc `WITHDRAWN` ở v2 ngay cả khi chưa có listing. Với phòng chưa có chủ, lưu mốc theo `squadCode` đã xác thực và `roomId` để một squad không thể giữ chỗ ID của squad khác. Với phòng đã có chủ, kiểm tra chủ sở hữu trước khi so version. Lệnh từ squad khác không được thay đổi listing hoặc mốc version.

Theo đề xuất này, lệnh đăng v1 đến muộn nhận `STALE_LISTING_VERSION`. Gửi lại cùng lệnh rút v2 cho cùng kết quả. Lần đăng hợp lệ tiếp theo ở v3 vẫn được chấp nhận.

Để hai bên có thể kiểm thử cùng một tình huống, nhờ Team 20 làm rõ hai điểm sau trong [contract phần 3, mục 6](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/d1b35fe6f6e4515a50b1fb93d14584b64fcce6eb/technical-documents/pms-contract/03-provider-portal-operations.md#L234-L242).

1. PMS có lưu mốc v2 và từ chối lệnh đăng v1 đến muộn trong trường hợp trên không?

2. Khi chưa có `pmsListingId`, PMS có thể cấp một ID ổn định cho bản ghi đã rút, trả `OK` với `state = WITHDRAWN` và `listingVersion = 2` rồi dùng lại ID đó khi đăng v3 không? Nếu vẫn trả `ROOM_NOT_FOUND`, nhờ các bạn xác nhận mốc v2 có được giữ ngay cả sau khi hết thời gian lưu kết quả retry hay không.

Khi nhận `ROOM_NOT_FOUND`, PP vẫn chặn quote và booking mới, ghi nhận lệnh rút chưa được xác nhận và không tự động gửi lại. Nếu bên PMS xác nhận phòng cũ vẫn đang hiển thị, PP sẽ kiểm tra lại lựa chọn hiện tại của provider trước khi gửi một lệnh rút mới. Nếu provider đã bật chia sẻ lại, PP bỏ qua yêu cầu xử lý cũ.

## 6. Chống đặt trùng và xử lý lệnh hủy khi chưa rõ kết quả tạo

**Mỗi `pmsBookingId` tạo tối đa một booking.** PP dùng chung một khóa cho lệnh tạo và hủy trên mọi nhà cung cấp. PMS có thể gửi lệnh hủy chỉ với mã này và thông tin hủy. PP tự tìm đúng nhà cung cấp nếu đã có booking. `bookingRequestKey` vẫn dùng để đối chiếu đơn thanh toán từ lúc báo giá.

**Khi gửi lại.** PP kiểm tra đúng bên yêu cầu. Lệnh tạo phải giữ nguyên nội dung và `deadlineAt`. PP từ chối yêu cầu thay đổi dữ liệu dưới cùng mã và không tiết lộ kết quả của bên khác. PP lưu riêng kết quả tạo và hủy. Nếu lệnh tạo được gửi lại sau khi đã hủy, PP trả kết quả tạo ban đầu và booking vẫn ở trạng thái đã hủy.

**Khi hai lệnh đến gần nhau.** PP xét thao tác nào ghi thành công trước. Nếu PP gặp lỗi khi ghi hủy, Relay chưa thể coi khóa đã đóng. Nếu đã có booking, PP áp dụng chính sách hủy kể cả khi phòng đã ngừng chia sẻ hoặc gói đã hết hạn.

```mermaid
flowchart TD
    A["PP nhận lệnh hủy hợp lệ"] --> B{"Đã lưu kết quả hủy?"}
    B -->|Rồi| C["Trả lại kết quả hủy"]
    B -->|Chưa| D{"Trạng thái của mã đặt phòng"}
    D -->|Chưa có khóa| E{"Ghi đóng khóa thành công?"}
    E -->|Có| F["Trả keyClosed = true"]
    E -->|Lỗi ghi| G["Chưa xác nhận đóng khóa"]
    D -->|Đang tạo| H["BOOKING_IN_PROGRESS"]
    D -->|Đã có booking| I["Áp dụng chính sách hủy"]
    D -->|Đã từ chối tạo, không có booking| J["BOOKING_NOT_CREATED (đề xuất)"]
```

| Tình huống | Phản hồi của PP | Booking Relay xử lý |
| --- | --- | --- |
| Nhận hủy khi lệnh tạo đang chạy | `BOOKING_IN_PROGRESS`, `retryable = true` | Gửi lại lệnh hủy sau một giây. PP kiểm tra lại trạng thái ở lần thử tiếp theo. |
| Lệnh tạo gửi lại đã quá hạn, không tìm thấy khóa hoặc booking | `BOOKING_NOT_FOUND`, không có `keyClosed` | Tiếp tục đối soát nếu lệnh trước đã được chuyển đi mà chưa rõ kết quả. |
| PP ghi hủy thành công trước lệnh tạo | `BOOKING_NOT_FOUND` kèm `details.keyClosed = true` | Kết thúc đơn đang chờ theo hướng đã hủy. Gửi lại lệnh hủy sẽ nhận cùng kết quả. |
| PP đã từ chối tạo dứt điểm và không có booking | Đề xuất `BOOKING_NOT_CREATED`, `retryable = false`, kèm nguyên nhân tạo thất bại. | Dừng gửi lại lệnh hủy. Giữ kết quả tạo thất bại và nguyên nhân ban đầu. |

Ví dụ trích phần `error` của hai phản hồi có cùng mã lỗi. Trường hợp thứ nhất trả lời **lệnh tạo gửi lại sau hạn**.

```json
{
  "code": "BOOKING_NOT_FOUND",
  "message": "No booking found for this key within the original deadline.",
  "retryable": false
}
```

Trường hợp thứ hai trả lời **lệnh hủy đã được ghi nhận trước khi tạo**. PP chỉ gửi cờ này sau khi ghi thành công cả trạng thái đóng khóa và kết quả hủy. Mọi lệnh tạo cùng mã, dù đến đồng thời hay muộn hơn, đều không thể giữ phòng.

```json
{
  "code": "BOOKING_NOT_FOUND",
  "message": "Cancellation recorded before creation. This key cannot reserve a room.",
  "retryable": false,
  "details": {
    "pmsBookingId": "pms-order-104",
    "keyClosed": true
  }
}
```

PP tự xử lý hoàn tiền cho phiên đã trả nhưng chưa dùng theo mục 2.2. Relay không khởi động hoàn tiền khi mất phản hồi.

**Đề xuất cho PMS-API-14 khi PP đã từ chối tạo.** Ví dụ, PP đã ghi nhận kết quả từ chối đơn `pms-order-106` vì gói dịch vụ hết hiệu lực. Không có booking và mọi lệnh tạo cùng mã đều không thể giữ phòng nữa. Relay mất phản hồi tạo, sau đó khách yêu cầu hủy. PP đề xuất trả phần `error` sau cho lệnh hủy.

```json
{
  "code": "BOOKING_NOT_CREATED",
  "message": "The create request was refused. There is no booking to cancel.",
  "retryable": false,
  "details": {
    "pmsBookingId": "pms-order-106",
    "createFailureCode": "SUBSCRIPTION_INACTIVE"
  }
}
```

PP giữ nguyên kết quả tạo ban đầu, bỏ `keyClosed` và không phát sinh thêm lần hoàn tiền. Nếu booking đã có ID rồi bị lễ tân từ chối, PP vẫn áp dụng chính sách hủy cho booking đó. Nhờ Squad 9 xác nhận Relay sẽ dừng gửi lại lệnh hủy và giữ nguyên lý do tạo thất bại.

## 7. Rating của đối tác: đề xuất sửa contract phần 3, mục 11 (PMS-API-16)

**Vấn đề.** Mục 11 hiện cho Provider Portal giữ bản tóm tắt mới nhất của từng `providerId` và `partnerSquadCode`. Thầy đã quyết định ngày 26/11 rằng Provider Portal không được lưu hay tính thống kê rating, nên Squad 4 không nhận `pms.rating.snapshot` theo cách đó được.

**Đề xuất.** Giữ nguyên các field của Squad 9. Chỉ đổi cách nhận: Provider Portal hỏi PMS khi lễ tân mở trang rating, hiển thị đúng những gì nhận được và không lưu gì. Rating Sharing đã giữ bản mới nhất (PM8) nên chỉ cần trả lời từ đó. Squad 4 dùng cùng cách này với Customer Portal của mình.

| Topic | Gửi | Nhận | Tạo bởi | Key | Payload |
|---|---|---|---|---|---|
| `pms.rating.request` | Provider Portal | PMS, Rating Sharing | PMS | `providerId` | `PartnerRatingRequest` |
| `pms.rating.response` | PMS, Rating Sharing | Provider Portal đã gửi | Provider Portal đó | `providerId` | `PartnerRatingSummaries` |

Envelope theo phần 1, mục 4.1: `type`, `source`, `squadCode` (squad của Provider Portal chủ), `correlationId`, `replyTo`, `attempt`. Response giữ nguyên `correlationId` và `squadCode`, có `status`; khi lỗi `payload` là `null` và có `error`. Mỗi topic 3 partition.

`PartnerRatingRequest` chỉ có `providerId` (UUID, provider của Provider Portal chủ có ít nhất một phòng đang chia sẻ).

`PartnerRatingSummaries` có `providerId` và `items`: mỗi squad đối tác đã có bản tóm tắt là một item, rỗng nếu chưa có. Mỗi item gồm:

| Field | Kiểu | Quy tắc |
|---|---|---|
| `partnerSquadCode` | string | Squad có khách viết đánh giá |
| `overallAverage` | số hoặc null | Một chữ số thập phân; null khi bản tóm tắt đó chưa có đánh giá nào |
| `reviewCount` | số nguyên | |
| `asOf` | timestamp | Lúc Customer Portal đối tác tính các giá trị |

**Quy tắc.**
- Squad đối tác chưa có bản tóm tắt thì không có item, Provider Portal hiện "chưa có tóm tắt", không bao giờ hiện số 0. `overallAverage` null cùng `reviewCount` 0 nghĩa là bản tóm tắt đã đến và đếm được 0 đánh giá. Cách này tách hai trường hợp như Group 19 đã yêu cầu ngày 30/11.
- Nếu Rating Sharing không trả lời được (ví dụ Customer Portal đối tác không liên lạc được và PMS chưa giữ gì), PMS trả lỗi trong `status`, không bao giờ trả 0 khi có sự cố.
- Provider Portal hiển thị từng item như nhận được, mỗi squad đối tác một dòng, không tính trung bình, không gộp, không xếp hạng và không lưu. Yêu cầu đang chờ chỉ nằm trong bộ nhớ.
- Provider Portal đợi 5 giây và gửi lại tối đa 2 lần với cùng `correlationId`. Sau đó trang báo tạm thời chưa có số liệu và cho thử lại.
- Chỉ nhận bản tóm tắt, không nhận các đánh giá phía sau.

**Nhờ Squad 9 trả lời.**
1. Rating Sharing có trả lời theo yêu cầu từ bản đang giữ như trên được không?
2. Nếu Squad 9 muốn giữ `pms.rating.snapshot` cho bên khác, Squad 4 sẽ không nhận topic đó. Có chấp nhận được không?

Cảm ơn các bạn,\
Squad 4


## 🔗 Liên kết kiến thức
- [[technical-documents/external-systems/phase-1-squad-4-joins-pms/answers/03-squad-4-answers|Phản hồi của Squad 4]]
- [[technical-documents/external-systems/phase-1-squad-4-joins-pms/questions/05-squad-4-questions|Tin 05]]
- [[technical-documents/external-systems/phase-2-payment-link-flow/questions/06-squad-4-questions|Tin 06]]
