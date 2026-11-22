---
tags: [knowledge]
aliases: [Design Approaches]
---
# Design Approaches

> [!abstract] Tóm tắt
> Ghi chú về **Design Approaches**; nội dung này tổng hợp kiến thức và hướng dẫn liên quan.

**Điều hướng:** [[knowledge/w4/00-index|Mục lục thư mục]]

---

**1. Các phương pháp tiếp cận thiết kế phần mềm**

|**Phương pháp**|**Đặc điểm cốt lõi**|**Ứng dụng phù hợp**|
|---|---|---|
|**Top-down** (Từ trên xuống)|Bắt đầu từ hệ thống tổng thể (bức tranh lớn). Phân rã dần thành các hệ thống con hoặc thành phần nhỏ hơn. Mức độ chi tiết tăng dần ở các cấp thấp hơn.|Rất phù hợp khi cần thiết kế một giải pháp phần mềm từ đầu (from scratch). Áp dụng khi các chi tiết cụ thể của hệ thống vẫn chưa được biết rõ.|
|**Bottom-up** (Từ dưới lên)|Bắt đầu thiết kế từ các thành phần cơ bản và cụ thể nhất. Ghép nối các thành phần nhỏ để tạo ra các thành phần ở cấp cao hơn, lặp lại cho đến khi tạo thành hệ thống hoàn chỉnh. Tính trừu tượng tăng dần ở các cấp cao hơn.|Thích hợp khi tạo ra một hệ thống mới dựa trên một hệ thống đã có sẵn. Hiệu quả khi có thể tái sử dụng các thành phần cơ bản (primitives) cho hệ thống mới.|

**2. Thiết kế hướng cấu trúc (Structured Design) và Hướng hàm (Function-Oriented Design)**

|**Khái niệm**|**Mô tả chi tiết**|
|---|---|
|**Bản chất hướng cấu trúc**|Sử dụng phương pháp "chia để trị", khái niệm hóa bài toán thành nhiều phần tử giải pháp được tổ chức tốt. Các module giao tiếp bằng cách truyền dữ liệu và sử dụng thông tin trạng thái toàn cục của hệ thống.|
|**Thuộc tính của Module**|Một module có 4 thuộc tính: input/output, chức năng (function), cơ chế logic (mechanics) và dữ liệu nội bộ (internal data).|
|**Thiết kế hướng hàm**|Hệ thống gồm nhiều hệ thống con nhỏ hơn gọi là các hàm (functions). Sử dụng mô hình Trừu tượng hóa thủ tục (Procedural Abstraction). Phù hợp khi chương trình làm việc dựa trên dữ liệu đầu vào (input) thay vì phụ thuộc vào trạng thái.|
|**Quy trình thiết kế**|Sử dụng phương pháp tiếp cận Top-down. Biểu diễn cách dữ liệu chảy qua hệ thống bằng Sơ đồ luồng dữ liệu (Data Flow Diagram - DFD).|

**3. Thiết kế Hướng đối tượng (Object-Oriented Design - OOD)**

|**Thành phần**|**Đặc điểm chi tiết**|
|---|---|
|**Bản chất hệ thống**|Thiết kế xoay quanh các thực thể (entities), bao gồm thuộc tính, hàm, mối quan hệ và giao tiếp của chúng. Trạng thái của hệ thống được phân tán, mỗi đối tượng tự quản lý thông tin trạng thái độc lập của riêng nó.|
|**Đối tượng (Object)**|Là các thực thể tham gia vào thiết kế giải pháp. Mỗi đối tượng sở hữu các thuộc tính (attributes) và phương thức (methods) riêng.|
|**Lớp (Class)**|Một tập hợp các đối tượng tương tự nhau. Lớp là bản mô tả tổng quát định nghĩa các thuộc tính và phương thức mà một đối tượng có thể có.|
|**Quy trình thiết kế**|Bắt đầu từ đặc tả yêu cầu (SRS) hoặc biểu đồ tuần tự. Các đối tượng được nhận diện và nhóm thành các Lớp (dựa trên thuộc tính) hoặc Giao diện (dựa trên chức năng). Hệ thống phân cấp và khung ứng dụng (framework) được định nghĩa.|

**4. Mẫu thiết kế (Design Patterns)**

|**Yếu tố**|**Nội dung**|
|---|---|
|**Định nghĩa**|Là các giải pháp chung cho những vấn đề thiết kế thường xuyên lặp lại. Độc lập với ngôn ngữ lập trình và không thể áp dụng một cách máy móc mà phải tùy biến theo ngữ cảnh.|
|**Cấu trúc 4 phần**|Một mẫu thiết kế bao gồm: Tên (Name), Vấn đề (Problem), Giải pháp (Solution), và Hệ quả/Sự đánh đổi (Consequences / trade-offs).|
|**Phân loại GoF**|Được chia theo 3 mục đích: Khởi tạo (Creational), Cấu trúc (Structural), Hành vi (Behavioral). Mẫu thiết kế áp dụng trên 2 phạm vi: Lớp (Class) và Đối tượng (Object).|
|**Lợi ích**|Giúp việc giao tiếp dễ dàng hơn qua từ vựng chung. Tận dụng kiến thức thiết kế sẵn có, tăng tính linh hoạt và khả năng tái sử dụng mã nguồn.|

**5. So sánh Thiết kế Hướng Cấu trúc vs Hướng Đối tượng**

|**Tiêu chí**|**Hướng cấu trúc (Structured Design)**|**Hướng đối tượng (Object-Oriented Design)**|
|---|---|---|
|**Phương pháp chung**|Khái niệm hóa vấn đề thành các phần tử giải pháp. Nhận diện thông qua các "động từ" (verbs).|Thiết kế xoay quanh các thực thể và đặc điểm của chúng. Nhận diện thông qua các "danh từ" (nouns).|
|**Trừu tượng & Phân rã**|Trừu tượng hóa qua các hàm/module. Hệ thống phân rã thành các cấp độ hàm/thủ tục.|Trừu tượng hóa dữ liệu. Hệ thống phân rã thành các cấp độ lớp (classes).|
|**Gắn kết (Cohesion)**|Nhóm các hàm lại nếu chúng cấu thành một hàm ở cấp cao hơn.|Nhóm các hàm dựa trên nền tảng dữ liệu mà chúng thao tác.|
|**Giao tiếp (Coupling)**|Giao tiếp thông qua đầu vào/đầu ra và truyền tham số.|Giao tiếp thông qua giao diện (interfaces) và tính kế thừa.|
|**Trạng thái & Tiếp cận**|Sử dụng trạng thái hệ thống toàn cục (Global). Dùng cách tiếp cận Top-down.|Trạng thái được phân tán cho các đối tượng. Dùng cách tiếp cận Bottom-up.|

Bạn có muốn đi sâu vào phân tích sự khác biệt giữa các nhóm Mẫu thiết kế (Creational, Structural, Behavioral) để xem ví dụ thực tế của từng loại không?

## 🔗 Liên kết kiến thức
- [[knowledge/w4/00-index|Mục lục thư mục]]

## ?? Li?n k?t ki?n th?c
- [[knowledge/w4/00-index|M?c l?c th? m?c]]
