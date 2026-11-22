---
tags: [knowledge]
aliases: [Erp]
---
# Erp

> [!abstract] Tóm tắt
> Ghi chú về **Erp**; nội dung này tổng hợp kiến thức và hướng dẫn liên quan.

**Điều hướng:** [[knowledge/w1/07-business-tools/00-index|Mục lục thư mục]]

---

**ERP (Enterprise Resource Planning - Hệ thống Hoạch định Nguồn lực Doanh nghiệp)** là phần mềm quản trị tổng thể, đóng vai trò như "hệ thần kinh trung ương" của một công ty. Thay vì mỗi phòng ban sử dụng một phần mềm riêng lẻ và rời rạc, ERP gom toàn bộ quy trình kinh doanh vào một hệ thống duy nhất để quản lý vòng đời của mọi nguồn lực: tiền bạc, nhân sự, hàng hóa và máy móc.

___
![[Pasted image 20261028003423.png]]


___
## 1. Các tính chất cốt lõi của ERP

Để một phần mềm được gọi là ERP thực thụ, nó bắt buộc phải sở hữu những đặc tính sau:

- **Tập trung dữ liệu (Single Source of Truth):** Tất cả các phân hệ (Kế toán, Sales, Kho, Nhân sự) đều cùng đọc và ghi trên một cơ sở dữ liệu duy nhất. Không có tình trạng phòng Sales báo có hàng nhưng Kho lại báo hết hàng.
    
- **Tính thời gian thực (Real-time Processing):** Mọi giao dịch phát sinh ở một phòng ban sẽ lập tức cập nhật số liệu ở các phòng ban khác. Khi nhân viên Sales chốt đơn, tồn kho tự động trừ và bộ phận Kế toán lập tức ghi nhận công nợ.
    
- **Tính phân hệ (Modular Architecture):** ERP được thiết kế theo dạng các module độc lập nhưng có khả năng liên kết chặt chẽ. Doanh nghiệp thiếu mảng nào có thể "lắp ráp" mua thêm module mảng đó mà không phải đập đi xây lại toàn bộ hệ thống.
    
- **Chuẩn hóa quy trình (Best Practices):** Các hãng làm ERP lớn (SAP, Oracle, Microsoft) đã nhúng sẵn các quy trình chuẩn mực nhất thế giới vào phần mềm. Khi triển khai, doanh nghiệp thường phải điều chỉnh lại cách làm việc của mình cho khớp với quy trình chuẩn của ERP để tối ưu hóa vận hành.
    
- **Khả năng kiểm toán và Truy xuất dấu vết (Traceability):** Mọi hành động thêm, sửa, xóa dữ liệu của bất kỳ user nào đều được lưu vết. Bạn có thể truy xuất ngược một sản phẩm lỗi từ tay khách hàng về tận lô nguyên vật liệu đầu vào và ai là người phê duyệt nhập lô đó.
___
## 2. Các Use Case sử dụng phổ biến

ERP có thể được ứng dụng theo từng chức năng phòng ban nội bộ, hoặc tinh chỉnh cho đặc thù của từng ngành nghề.

### Use Case theo phòng ban (Chức năng nội bộ)
| **Phân hệ ERP**                                      | **Use Case & Chức năng chi tiết**                                                                    | **Quy trình Tự động hóa**                                                                                                                          |
| ---------------------------------------------------- | ---------------------------------------------------------------------------------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Tài chính - Kế toán**<br>_(FICO)_                  | Thay thế việc gom file Excel thủ công từ các phòng ban để làm báo cáo cuối tháng.                    | Tự động đối soát ngân hàng; tự động lập Báo cáo kết quả hoạt động kinh doanh (P&L) và Bảng cân đối kế toán.                                        |
| **Mua sắm & Tồn kho**<br>_(Procurement & Inventory)_ | Đảm bảo luôn đủ nguyên vật liệu/hàng hóa kinh doanh thông qua mức tồn kho tối thiểu (Safety Stock).  | Khi hàng dưới mức an toàn ➔ Tự động tạo Đề nghị mua hàng (PR) ➔ Trình duyệt ➔ Chuyển thành Đơn mua hàng (PO) gửi nhà cung cấp.                     |
| **Sản xuất**<br>_(Manufacturing / MRP)_              | Lập kế hoạch sản xuất chính xác dựa trên đơn hàng thực tế (Ví dụ: lệnh sản xuất 1.000 chiếc xe đạp). | Tự động "bung" định mức nguyên vật liệu (BOM) ➔ Đối chiếu tồn kho hiện tại ➔ Tính toán chính xác vật tư nào đủ, vật tư nào cần mua gấp.            |
| **Bán hàng**<br>_(Sales / CRM)_                      | Quản lý xuyên suốt từ khâu tìm kiếm khách hàng tiềm năng đến khi chốt đơn và giao hàng.              | Quản lý phễu khách hàng; chuyển đổi mượt mà bằng 1 click chuột: Báo giá (Quotation) ➔ Đơn bán hàng (Sales Order) ➔ Lệnh giao hàng (Delivery Note). |
| **Nhân sự**<br>_(HRM)_                               | Quản lý tập trung hồ sơ nhân sự, hợp đồng lao động và quy trình trả lương phức tạp.                  | Tự động đồng bộ dữ liệu máy chấm công; tự động tính lương (Payroll) kết hợp dữ liệu chéo (KPI từ phòng Sales, ca kíp từ xưởng sản xuất).           |
    
### Use Case theo ngành nghề đặc thù

|**Ngành nghề ứng dụng**|**Trọng tâm phân hệ ERP**|**Chức năng giải quyết bài toán đặc thù**|
|---|---|---|
|**Ngành Sản xuất - Lắp ráp**|Quản lý Sản xuất & Chuỗi cung ứng|Tính toán công suất máy móc, điều phối nhân công xưởng và quản lý chính xác nguyên vật liệu để đảm bảo dây chuyền không bị dừng lại chỉ vì thiếu một con ốc.|
|**Ngành Bán lẻ (Retail)**|Điểm bán hàng (POS) & Tồn kho đa kênh|Cung cấp hệ thống POS mạnh mẽ giúp đồng bộ dữ liệu tồn kho ngay lập tức (thời gian thực) giữa hàng chục cửa hàng vật lý và nền tảng bán hàng online.|
|**Ngành Dịch vụ & Công nghệ**|Quản lý Dự án (Project Management)|Theo dõi giờ làm việc tính phí (billable hours) của nhân sự, phân bổ chi phí và tự động tính toán tỷ suất lợi nhuận trên từng dự án phần mềm hoặc hợp đồng tư vấn.|
___
## 3. Convention khi thiết kế hệ thống
Hiện nay, hệ thống ERP thường được xây dựng theo một trong ba trường phái kiến trúc sau:
#### 3.1. Kiến trúc Nguyên khối (Monolithic) - "Một cục" truyền thống
Đây là cách làm phổ biến của các hệ thống ERP đời cũ hoặc các ERP mã nguồn mở quy mô vừa.

|**Thành phần**|**Đặc điểm thiết kế**|
|---|---|
|**Backend**|Tất cả các phân hệ (FICO, HRM, Kho...) đều nằm chung trong một source code duy nhất và được đóng gói, deploy lên **chung một container duy nhất** (ví dụ: build ra đúng một file chạy duy nhất). Các "phân hệ" thực chất chỉ là các package/folder code khác nhau gọi hàm trực tiếp cho nhau.|
|**Database**|Tất cả dùng chung **một Database vật lý siêu lớn** (có thể lên tới hàng ngàn bảng).|
|**Frontend**|Chỉ có **một ứng dụng client (Web App) duy nhất**. Sự khác biệt giữa các bộ phận nằm ở Cơ chế Phân quyền (Role-Based Access Control - RBAC). Người dùng đăng nhập vào hệ thống, client sẽ gọi API lấy thông tin quyền hạn; nếu là Kế toán, UI sẽ render ra menu Kế toán và ẩn đi các menu Kho hay Sản xuất.|
#### 3.2. Kiến trúc Vi dịch vụ (Microservices) - Tiêu chuẩn ERP hiện đại
Với các hệ thống ERP quy mô Enterprise hiện nay, kiến trúc Monolithic quá rủi ro (lỗi phân hệ này kéo sập toàn bộ hệ thống). Do đó, người ta chia nhỏ ERP ra.

| **Thành phần**               | **Đặc điểm thiết kế**                                                                                                                                                                                                                                                                                                                                                                                                                         |
| ---------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Backend**                  | Mỗi phân hệ là một (hoặc một cụm) service riêng biệt, chạy trong các **container Docker độc lập**. Ví dụ: Phân hệ Kế toán có thể chạy Java Spring Boot, trong khi phân hệ Sales chạy Node.js. Nếu module HR quá tải ngày tính lương, hệ thống chỉ cần scale up thêm container cho HR mà không ảnh hưởng đến Sales.                                                                                                                            |
| **Database**                 | Mỗi phân hệ sở hữu **một Database riêng** theo nguyên tắc Database-per-service để đảm bảo tính đóng gói (Domain-Driven Design).                                                                                                                                                                                                                                                                                                               |
| Giao tiếp<br>_(Integration)_ | Do khác container và khác DB, chúng không gọi hàm trực tiếp mà giao tiếp qua **API Gateway** hoặc sử dụng kiến trúc hướng sự kiện (Event-Driven) qua các **Message Queue/Event Bus** (như Kafka, RabbitMQ).                                                                                                                                                                                                                                   |
| **Frontend**                 | Thường có hai cách tiếp cận:<br>1. **Micro-frontends**: Giao diện cũng được chia nhỏ theo phân hệ, mỗi team dev tự làm UI cho phân hệ của mình, sau đó "ghép" lại thành một trang web tổng thể.<br>2. **Single SPA + API Gateway**: Dùng chung một Frontend duy nhất (ví dụ bằng Next.js hay React), client này sẽ gọi request lên một API Gateway, và Gateway sẽ tự động điều hướng request về đúng container backend của phân hệ tương ứng. |

#### 3.3 Kiến trúc Nguyên khối phân hệ (Modular Monolith) - Sự giao thoa
Đây là xu hướng kiến trúc rất được ưa chuộng gần đây (ví dụ như khi áp dụng mô hình Spring Modulith).
- **Bản chất:** Nó vẫn được deploy dưới dạng **một backend container duy nhất** và một frontend duy nhất để tiết kiệm chi phí vận hành, giảm độ phức tạp của hạ tầng.
- **Khác biệt:** Ở tầng code (Hexagonal Architecture), các phân hệ được cô lập cực kỳ nghiêm ngặt. Phân hệ Kế toán không được phép query trực tiếp vào bảng DB của phân hệ Kho, mà phải giao tiếp thông qua các interface nội bộ hoặc event nội bộ. Việc này giúp hệ thống dễ dàng được "chẻ" ra thành Microservices sau này khi công ty phình to ra.
*(Bản chất cái này là DDD (Domain Driven Design))*

**Tóm lại:** Nếu bạn dùng một ERP hiện đại quy mô lớn, mỗi phân hệ thực chất là các backend container chạy độc lập (Microservices), dùng chung một cổng API Gateway để đẩy dữ liệu lên một UI duy nhất.
  

## 🔗 Liên kết kiến thức
- [[knowledge/w1/07-business-tools/00-index|Mục lục thư mục]]

## ?? Li?n k?t ki?n th?c
- [[knowledge/w1/07-business-tools/00-index|M?c l?c th? m?c]]
