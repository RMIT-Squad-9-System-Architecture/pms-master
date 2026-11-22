---
tags: [week1, c4-model, c4-level-2]
up: "[[c4-01-overview]]"
aliases: [C4 04 L2 Container]
---
# Level 2 — Container Diagram

> [!abstract] Tóm tắt
> **Mở hộp hệ thống ra**: bên trong gồm những **app** và **kho dữ liệu** nào, dùng **công nghệ** gì, gọi nhau bằng **giao thức** gì.

**Điều hướng:** [[knowledge/w1/03-c4-model/00-index|Mục lục thư mục]]

## 0. Tiêu chí breakdown

| **Tiêu Chí**                                         | **Nội Dung**                                                                                                                                                                   |
| ---------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| Triển khai riêng biệt (Independently Deployable)     | Nếu bạn muốn cập nhật thành phần này, bạn có thể build và deploy nó một mình mà không cần phải triển khai lại toàn bộ các phần khác của hệ thống.                              |
| Không gian tiến trình riêng (Separate Process Space) | Nó chạy trong một tiến trình bộ nhớ riêng (ví dụ: một máy chủ JVM, một trình duyệt web, etc.)                                                                                  |
| Giao tiếp qua mạng <br>(Inter-process Communication) | Các container không gọi hàm trực tiếp của nhau trong cùng một codebase. Chúng bắt buộc phải giao tiếp thông qua các giao thức mạng như HTTP/REST API, WebSockets, hoặc TCP/IP. |
**Ví dụ thực tế:**
- **Web Application (Frontend):** Một ứng dụng Next.js chạy trên trình duyệt của người dùng cuối hoặc được host trên Vercel.
- **API Application (Backend):** Một ứng dụng Java Spring Boot chứa logic nghiệp vụ cốt lõi, chạy trên một máy chủ độc lập.
- **Relational Database:** Một cơ sở dữ liệu PostgreSQL lưu trữ dữ liệu người dùng và lịch tập.
- **Cache/Key-Value Store:** Một Redis server riêng biệt để xử lý bộ nhớ đệm hoặc cơ chế đồng bộ IP.
- **Lưu ý:**
	- Trong mô hình C4, một hệ thống message broker như **Apache Kafka** (hoặc RabbitMQ, SQS) hoàn toàn được coi là một **Container**. 
		- Bạn chỉ vẽ một khối duy nhất đại diện cho toàn bộ hệ thống Kafka (ví dụ: đặt tên là _Event Broker_ hoặc _Kafka Cluster_). Không vẽ từng Kafka topic thành một Container riêng rẽ.
		- **Topic tương đương với Table:** Các topic (như `checkin-events`, `notification-events`) có vai trò giống như các bảng (table) trong cơ sở dữ liệu PostgreSQL. Chúng là chi tiết dữ liệu bên trong Container và không nên xuất hiện ở Mức 2.
	- **RIÊNG VỀ TRƯỜNG HỢP LAMBDA FUNCTIONS:** *Một Lambda function hoàn toàn thoả mãn 3 tiêu chí cốt lõi của một Container trong mô hình C4*
	 (Tuy nhiên, nếu bạn xây dựng toàn bộ backend bằng Serverless với hàng chục hoặc hàng trăm hàm Lambda (mỗi hàm xử lý một API endpoint), việc vẽ từng hàm thành một khối sẽ biến biểu đồ Container của bạn thành một "mớ mạng nhện" không thể đọc nổi.)
## 1. Container là gì?

> [!warning] Container trong C4 KHÔNG phải Docker
> Container = **một ứng dụng** hoặc **một kho dữ liệu** phải chạy để hệ thống hoạt động. Bản chất là **ranh giới runtime** bao lấy code đang chạy hoặc dữ liệu đang lưu.

| Loại | Ví dụ |
|---|---|
| **Server-side web app** | Java EE (Tomcat), ASP.NET MVC, Node.js, Rails |
| **Client-side web app** | Angular, React, Vue chạy trên trình duyệt |
| **Desktop / Mobile app** | WPF, macOS, iOS, Android, Flutter |
| **Console / Serverless / Script** | Batch job, AWS Lambda, Bash script |
| **Database & Storage** | MySQL, MongoDB, AWS S3, CDN, file system |

## 2. Thông số sơ đồ

| Thuộc tính | Giá trị |
|---|---|
| **Scope** | Một software system |
| **Primary elements** | Các container bên trong |
| **Supporting elements** | People + External systems nối trực tiếp với container |
| **Audience** | Dev, DevOps/vận hành, Architect |
| **Nên vẽ?** | ✅ Luôn luôn |

**Sơ đồ thể hiện:** hình dạng tổng thể của kiến trúc, phân bổ trách nhiệm, công nghệ chính, cách container giao tiếp.

## 3. Ví dụ chính thức: Internet Banking

![[Pasted image 20261024133046.png]]

*Chú giải:*
![[Pasted image 20261024134038.png]]

| Nhóm | Phần tử | Ý nghĩa |
|---|---|---|
| **Container** | Server-side Application | Backend xử lý logic |
| | Single-page Application | Frontend chạy trên trình duyệt |
| | Relational Database Schema | CSDL quan hệ |
| | AWS S3 Bucket | Object storage |
| | Directory | Thư mục file tĩnh |
| **Tác nhân & hệ thống ngoài** | Person, Customer | Người dùng |
| | AWS Simple Email Service | External System |
| | Core Banking System | Hệ thống lõi có sẵn |
| **Ranh giới & kết nối** | Boundary | Khung nhóm các container của hệ thống |
| | Relationship | Mũi tên đứt nét = tương tác / gọi API |

## 4. Ví dụ tự vẽ: FoodNow

```mermaid
flowchart TB
    cus["👤 Khách hàng<br/>[Person]"]
    res["👤 Nhà hàng<br/>[Person]"]
    subgraph FN["FoodNow [Software System]"]
        spa["Web App<br/>[Container: React SPA]<br/>Giao diện đặt món"]
        mob["Mobile App<br/>[Container: Flutter]<br/>Đặt món trên điện thoại"]
        api["API Application<br/>[Container: Spring Boot]<br/>Xử lý nghiệp vụ"]
        db[("Database<br/>[Container: PostgreSQL]<br/>Món, đơn, user")]
        s3[("Image Storage<br/>[Container: AWS S3]<br/>Ảnh món ăn")]
    end
    pay["VNPay<br/>[External System]"]
    mail["AWS SES<br/>[External System]"]
    cus -- "Dùng" --> spa
    cus -- "Dùng" --> mob
    res -- "Dùng" --> spa
    spa -- "Gọi API<br/>[JSON/HTTPS]" --> api
    mob -- "Gọi API<br/>[JSON/HTTPS]" --> api
    api -- "Đọc/ghi<br/>[SQL/TCP]" --> db
    api -- "Upload ảnh<br/>[HTTPS]" --> s3
    api -- "Tạo giao dịch<br/>[HTTPS]" --> pay
    api -- "Gửi email<br/>[SMTP]" --> mail
    classDef person fill:#08427b,color:#fff
    classDef container fill:#438dd5,color:#1a1a1a
    classDef ext fill:#999,color:#1a1a1a
    class cus,res person
    class spa,mob,api,db,s3 container
    class pay,mail ext
```

## 5. FAQ

> [!question]- Vì sao gọi là "Container"?
> Chỉ là thuật ngữ chung cho không gian runtime chứa code/dữ liệu. **Độc lập hạ tầng**: 3 web app chạy chung 1 server vẫn là **3 container**.

> [!question]- Web app vẽ 1 hay 2 container?
> - **1 container**: server render HTML (Spring MVC, Django).
> - **2 container**: Frontend SPA (React, Angular) tách khỏi Backend, gọi nhau qua API.

> [!question]- File JAR / DLL có phải container?
> **Không.** Đó là file tĩnh. Container phải là thứ **đang chạy**.

> [!question]- AWS S3, RDS là External System hay Container?
> **Container.** Dù chạy trên hạ tầng bên thứ ba, bạn kiểm soát bucket/schema bên trong. Ngược lại AWS SES chỉ được gọi API → External.

> [!check] Checklist L2
> - [ ] Có khung **boundary** bao các container của hệ thống
> - [ ] Mỗi container ghi **công nghệ**
> - [ ] Database vẽ hình **trụ**
> - [ ] Mũi tên ghi **mục đích + giao thức** (VD: *Đọc/ghi [SQL/TCP]*)

---
⬅️ [[c4-03-microservice-ownership]] · ➡️ [[c4-05-L3-component]]


## 🔗 Liên kết kiến thức
- [[knowledge/w1/03-c4-model/00-index|Mục lục thư mục]]