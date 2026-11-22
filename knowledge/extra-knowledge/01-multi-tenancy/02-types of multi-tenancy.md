---
tags: [knowledge]
aliases: [Types Of Multi Tenancy]
---
# Types Of Multi Tenancy

> [!abstract] Tóm tắt
> Ghi chú về **Types Of Multi Tenancy**; nội dung này tổng hợp kiến thức và hướng dẫn liên quan.

**Điều hướng:** [[knowledge/extra-knowledge/01-multi-tenancy/00-index|Mục lục thư mục]]

---

Các mô hình multi-tenancy đều có **một điểm chung cốt lõi**: 
- Mọi khách hàng (tenant) đều đang sử dụng chung một phiên bản mã nguồn (codebase).
- Chung một quy trình CI/CD và được vận hành bởi một Control Plane (trung tâm quản lý) duy nhất. 
____
Sự khác biệt giữa các loại kiến trúc này nằm hoàn toàn ở cách bạn phân vùng dữ liệu và phân bổ tài nguyên cơ sở hạ tầng ở tầng dưới.
____
Dưới đây là 3 mô hình multi-tenancy phổ biến nhất, xếp từ mức độ dùng chung cao nhất đến mức độ cô lập cao nhất.
![[Pasted image 20261108122030.png]]

___
## 1. Dùng chung Database, Chung Schema (Row-based Isolation) 

| **Đặc điểm**         | **Chi tiết**                                                                                                                                                                        |
| -------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Bản chất**         | Tất cả khách hàng lưu chung vào một database và dùng chung các bảng (tables). Dữ liệu được phân tách hoàn toàn dựa vào cột `tenant_id` ở mỗi dòng.                                  |
| **Use case phù hợp** | Các ứng dụng B2C, ứng dụng Freemium, phần mềm quản lý thói quen/lịch tập cá nhân có lượng user lớn nhưng dữ liệu không thuộc cấp độ tuyệt mật.                                      |
| **Điểm mạnh (Pros)** | Chi phí hạ tầng rẻ nhất. Tận dụng tối đa phần cứng. Quá trình tạo mới khách hàng (onboarding) diễn ra tức thì. Dễ bảo trì vì chỉ có 1 cấu trúc DB.                                  |
| **Điểm yếu (Cons)**  | Rủi ro rò rỉ dữ liệu chéo cực cao (nếu code sót logic filter). Dễ dính lỗi "Noisy Neighbor" (một tenant làm chậm toàn hệ thống). Rất khó restore bản backup cho riêng 1 khách hàng. |
| Technical Name       | Pool Model (Mô hình bể chung)                                                                                                                                                       |
____
## 2. Dùng chung Database, Riêng Schema (Schema-based Isolation)

| **Đặc điểm**         | **Chi tiết**                                                                                                                                                          |
| -------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Bản chất**         | Dùng chung một hệ quản trị Database (như 1 server PostgreSQL), nhưng mỗi tenant có một không gian làm việc (Schema) hoàn toàn độc lập với các bảng riêng.             |
| **Use case phù hợp** | Phần mềm B2B SaaS quy mô vừa (từ vài chục đến vài chục nghìn khách hàng (50-5,000 tenants), các hệ thống ERP, CRM hoặc phần mềm quản lý nội bộ doanh nghiệp.          |
| **Điểm mạnh (Pros)** | Cân bằng xuất sắc giữa chi phí và bảo mật. Tránh rò rỉ dữ liệu chéo do cấu hình ở cấp độ session. Rất dễ backup, restore hoặc xóa sạch dữ liệu của riêng 1 tenant.    |
| **Điểm yếu (Cons)**  | Database engine sẽ bị giảm hiệu năng nếu phải gánh hàng ngàn schemas. Quá trình cập nhật cấu trúc DB (migration) tốn thời gian và dễ lỗi vì phải lặp qua từng schema. |
| Technical Name       | Bridge Model (Mô hình cầu nối/Lai(Hybrid Model))                                                                                                                      |
## 3. Database Riêng Biệt (Database-per-Tenant)

| **Đặc điểm**         | **Chi tiết**                                                                                                                                                    |
| -------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Bản chất**         | Mỗi tenant được cấp phát một cơ sở dữ liệu (Database Instance) vật lý hoặc logic hoàn toàn riêng biệt. Ứng dụng web vẫn chạy chung trên một cụm server.         |
| **Use case phù hợp** | Hệ thống y tế lưu hồ sơ bệnh án, phần mềm tài chính, ngân hàng, hoặc các gói dịch vụ B2B Enterprise cao cấp có yêu cầu pháp lý khắt khe.                        |
| **Điểm mạnh (Pros)** | Bảo mật và cô lập dữ liệu tuyệt đối. Khắc phục triệt để "Noisy Neighbor". Cho phép linh hoạt đặt DB ở nhiều quốc gia khác nhau để tuân thủ Data Residency.      |
| **Điểm yếu (Cons)**  | Chi phí duy trì hạ tầng đắt đỏ nhất. Gây lãng phí tài nguyên nếu tenant ít hoạt động. Yêu cầu hệ thống định tuyến (Routing) và Connection Pool cực kỳ phức tạp. |
| Technical Name       | **Silo Model** (Mô hình Tháp cô lập)                                                                                                                            |


## 🔗 Liên kết kiến thức
- [[knowledge/extra-knowledge/01-multi-tenancy/00-index|Mục lục thư mục]]

## ?? Li?n k?t ki?n th?c
- [[knowledge/extra-knowledge/01-multi-tenancy/00-index|M?c l?c th? m?c]]
