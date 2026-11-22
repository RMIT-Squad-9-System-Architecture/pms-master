---
tags: [knowledge]
aliases: [Overview]
---
# Overview

> [!abstract] Tóm tắt
> Ghi chú về **Overview**; nội dung này tổng hợp kiến thức và hướng dẫn liên quan.

**Điều hướng:** [[knowledge/w4/00-index|Mục lục thư mục]]

---

**1. Quá trình Thiết kế Phần mềm**

|**Khái niệm**|**Chi tiết**|
|---|---|
|**Định nghĩa**|Biến vấn đề thành giải pháp, chuyển đổi đặc tả yêu cầu thành mô tả phần mềm chi tiết, bao gồm cả giải pháp và lý do căn bản.|
|**Quy trình**|Thường tuân theo vòng lặp: Xây dựng (Build) -> Đo lường (Measure) -> Học hỏi (Learn).|

**2. Tính Trừu tượng (Abstraction)**

|**Khái niệm**|**Chi tiết**|
|---|---|
|**Định nghĩa**|Loại bỏ chi tiết không cần thiết, giữ lại các đặc tính cốt lõi của cấu trúc. Tập trung vào vấn đề chính thay vì các chi tiết triển khai nhỏ lẻ.|
|**Hệ quả**|Tăng tính trừu tượng đồng nghĩa với việc giảm bớt sự kiểm soát.|
Ví dụ: Dịch vụ đặt hàng chỉ cần gọi lệnh "thanh toán", không cần quan tâm bên dưới phải tạo chữ ký số hay gọi API HTTP như thế nào.


```
// 1. Mức trừu tượng (Interface): Chỉ bộc lộ hành vi cần thiết
public interface PaymentGateway {
    boolean processPayment(double amount);
}

// 2. Chi tiết triển khai: Chứa logic phức tạp (bị ẩn đi với phần còn lại của hệ thống)
public class VnPayGateway implements PaymentGateway {
    @Override
    public boolean processPayment(double amount) {
        // Logic phức tạp bị che giấu:
        // - Khởi tạo HTTP Client
        // - Tạo chữ ký số (HMAC SHA512)
        // - Gửi request đến server VNPay và đợi phản hồi
        System.out.println("Đang xử lý thanh toán " + amount + " qua VNPay...");
        return true;
    }
}

// 3. Client sử dụng: Rất đơn giản và gọn gàng
public class OrderService {
    private PaymentGateway paymentGateway;

    // Inject interface, không phụ thuộc vào class VnPay cụ thể
    public OrderService(PaymentGateway paymentGateway) {
        this.paymentGateway = paymentGateway; 
    }

    public void checkout(double totalAmount) {
        // OrderService không cần biết VNPay hoạt động ra sao, chỉ cần gọi hàm
        boolean isSuccess = paymentGateway.processPayment(totalAmount);
        
        if (isSuccess) {
            System.out.println("Thanh toán thành công!");
        }
    }
}
```

Bạn có muốn xem thêm cách áp dụng tính trừu tượng này kết hợp với
**3. Các nguyên tắc thiết kế SOLID**

|**Nguyên tắc**|**Mô tả chi tiết**|
|---|---|
|**S - Single Responsibility**|Lớp chỉ nên có một nhiệm vụ chính duy nhất, giúp tránh tạo ra các lớp ôm đồm quá nhiều việc (God Class).|
|**O - Open/Closed**|Mở để dễ dàng mở rộng (nên thông qua lớp con), nhưng phải đóng đối với việc sửa đổi mã nguồn hiện tại.|
|**L - Liskov Substitution**|Lớp con phải có hành vi tương đồng với lớp cha; chương trình vẫn phải hoạt động đúng khi hoán đổi hai lớp con cho nhau.|
|**I - Interface Segregation**|Không ép buộc client phụ thuộc vào phương thức không sử dụng. Nên phân tách thành nhiều giao diện nhỏ theo từng mối quan tâm.|
|**D - Dependency Inversion**|Module cấp cao không nên phụ thuộc module cấp thấp. Cả hai nên phụ thuộc vào giao diện (interfaces) thay vì các lớp cụ thể.|
**Ví dụ: Với S - Single Responsibility**
Quản lý hội viên phòng gym.
- **Sai:** Lớp `MemberService` vừa lưu thông tin hội viên vào cơ sở dữ liệu, vừa xử lý logic gửi email chào mừng.
- **Đúng:** Tách riêng thành `MemberRepository` (lưu trữ) và `NotificationService` (gửi email).

```
// ĐÚNG: Lớp này chỉ chịu trách nhiệm quản lý nghiệp vụ hội viên
public class MemberService {
    private final MemberRepository repository;
    private final NotificationService notification;

    public MemberService(MemberRepository repo, NotificationService notif) {
        this.repository = repo;
        this.notification = notif;
    }

    public void registerMember(Member member) {
        repository.save(member); // Trách nhiệm lưu trữ giao cho Repository
        notification.sendWelcomeEmail(member.getEmail()); // Trách nhiệm email giao cho NotificationService
    }
}
```

**Ví dụ: Với O - Open/Closed**
Hệ thống nên mở để mở rộng tính năng mới, nhưng đóng với việc sửa đổi mã nguồn đã có. Khi có yêu cầu mới, bạn nên viết thêm code mới (ví dụ: tạo lớp mới) thay vì sửa đổi các câu lệnh `if/else`
cũ.
Tính toán chi phí gói tập (Discount).
- **Sai:** Dùng một chuỗi `if (type == "STUDENT") ... else if (type == "VIP")` trong lớp `Calculator`. Khi có thêm gói "DOANH_NGHIEP", bạn phải sửa class cũ.
- **Đúng:** Dùng Interface và đa hình (Strategy Pattern).

```
public interface PricingStrategy {
    double calculate(double basePrice);
}

// Mở rộng bằng cách viết thêm class mới, không sửa code cũ
public class StudentPricing implements PricingStrategy {
    public double calculate(double basePrice) { return basePrice * 0.8; } // Giảm 20%
}

public class VipPricing implements PricingStrategy {
    public double calculate(double basePrice) { return basePrice * 0.5; } // Giảm 50%
}

public class CheckoutService {
    // Hoạt động trơn tru với mọi chiến lược giá mới được thêm vào sau này
    public double checkout(double basePrice, PricingStrategy strategy) {
        return strategy.calculate(basePrice);
    }
}
```

**Ví dụ: Với L - Liskov Substitution Principles**
Các đối tượng của lớp con phải có thể thay thế hoàn toàn đối tượng của lớp cha mà không làm sai lệch tính đúng đắn của chương trình. Lớp con không được làm thay đổi hành vi mặc định hoặc ném ra các ngoại lệ vô lý khi thực thi hàm của lớp cha.
**Ví dụ:** Lịch đặt phòng tập.
- **Sai:** Lớp cha là `GymSession` có hàm `joinOnline()`. Lớp con là `YogaOfflineSession` kế thừa nhưng khi gọi `joinOnline()` lại ném ra lỗi `NotSupportedException`.
- **Đúng:** Tách cấu trúc kế thừa hợp lý hơn để đảm bảo mọi lớp con đều thực thi đúng những gì lớp cha đã hứa.
Java
```
// Lớp cha quy định hành vi chung
public abstract class GymClass {
    public abstract int getCapacity();
}

// Lớp con thay thế hoàn hảo cho lớp cha, trả về đúng kiểu dữ liệu và ý nghĩa
public class YogaClass extends GymClass {
    @Override
    public int getCapacity() {
        return 20; 
    }
}

public class CardioClass extends GymClass {
    @Override
    public int getCapacity() {
        return 40;
    }
}

// Client dùng lớp cha, không quan tâm đó là lớp con nào, chương trình vẫn chạy đúng
public void printCapacity(GymClass gymClass) {
    System.out.println("Sức chứa: " + gymClass.getCapacity());
}
```

**Ví dụ với I - Interface Segregation Principle (Phân tách Giao diện)**
Thay vì tạo ra một giao diện (interface) khổng lồ chứa mọi phương thức, hãy chia nhỏ nó ra thành các giao diện đặc thù. Không nên ép một lớp phải "implement" những phương thức mà nó không bao giờ dùng tới.
**Ví dụ:** Quản lý thiết bị máy tập.
- **Sai:** Giao diện `Machine` chứa `adjustWeight()` (chỉnh tạ) và `setSpeed()` (chỉnh tốc độ). Lớp `Tạ Đơn` (Dumbbell) implement `Machine` sẽ phải để trống hoặc báo lỗi hàm `setSpeed()`.
- **Đúng:** Tách thành `WeightEquipment` và `CardioEquipment`.
Java

```
// ĐÚNG: Tách nhỏ giao diện
public interface WeightEquipment {
    void adjustWeight(int kg);
}

public interface CardioEquipment {
    void setSpeed(double kmh);
}

// Tạ khối chỉ cần implement thứ nó thực sự có
public class CableMachine implements WeightEquipment {
    public void adjustWeight(int kg) {
        System.out.println("Đã chỉnh tạ mức: " + kg + "kg");
    }
}

// Máy chạy bộ có thể implement cả chức năng chỉnh tốc độ và độ dốc (nếu có interface khác)
public class Treadmill implements CardioEquipment {
    public void setSpeed(double kmh) {
        System.out.println("Tốc độ chạy: " + kmh + " km/h");
    }
}
```


**Ví dụ với D - Dependency Inversion Principle (Đảo ngược Phụ thuộc)**
Module cấp cao (chứa logic nghiệp vụ lõi) không nên phụ thuộc vào module cấp thấp (chứa chi tiết công nghệ như Database, API bên thứ ba). Cả hai nên phụ thuộc vào sự trừu tượng (Interface).

**Ví dụ:** Tích hợp hệ thống thông báo gửi mã QR check-in.
- **Sai:** Lớp `CheckInService` khởi tạo trực tiếp đối tượng `SendGridEmailApi`. Nếu muốn đổi sang gửi SMS, bạn phải đập bỏ code trong `CheckInService`.
- **Đúng:** `CheckInService` chỉ gọi giao diện `MessageSender`. Việc gửi qua Email hay Redis/SMS được tiêm (inject) vào từ bên ngoài (thường dùng Spring Dependency Injection).
Java
```
// 1. Giao diện trừu tượng
public interface MessageSender {
    void send(String to, String content);
}

// 2. Các module cấp thấp thực thi chi tiết
public class EmailSender implements MessageSender {
    public void send(String to, String content) {
        System.out.println("Gửi Email tới " + to);
    }
}

public class SmsSender implements MessageSender {
    public void send(String to, String content) {
        System.out.println("Gửi SMS tới " + to);
    }
}

// 3. Module cấp cao (Logic nghiệp vụ lõi) hoàn toàn không biết cấu hình Email hay SMS
public class CheckInService {
    private final MessageSender sender;

    // Inject qua constructor (Dependency Injection)
    public CheckInService(MessageSender sender) {
        this.sender = sender;
    }

    public void generateQr(String user) {
        String qrCode = "QR_12345";
        // Logic lõi chỉ gọi interface
        sender.send(user, "Mã check-in của bạn là: " + qrCode); 
    }
}
```

##### Nhận xét: Nguyên tắc nào trong 5 nguyên tắc này là khó áp dụng hoặc dễ bị vi phạm nhất khi thiết kế kiến trúc thực tế?
Dưới góc độ triển khai thực tế, **Single Responsibility (SRP) là nguyên tắc dễ bị vi phạm nhất**, trong khi **Open/Closed (OCP) là nguyên tắc khó áp dụng chuẩn xác nhất**.
-  SRP (Đơn trách nhiệm) - Dễ vi phạm nhất vì ranh giới mờ nhạt và áp lực thời gian
	- Khái niệm "một lý do duy nhất để thay đổi" mang tính chủ quan rất cao. Ranh giới giữa các trách nhiệm thường không rõ ràng ngay từ đầu.
	- Khi phát triển các backend services (như trong Java Spring Boot), một lớp service ban đầu có thể rất gọn gàng. Nhưng qua nhiều sprint, khi có yêu cầu mới, việc gõ thêm vài dòng code trực tiếp vào class có sẵn luôn "tiện" và nhanh hơn việc tách class mới, cấu hình lại cấu trúc thư mục, thiết lập Dependency Injection và viết lại Unit Test.
	- Hệ quả là các class dần phình to một cách vô thức, ôm đồm cả việc truy vấn Database, xử lý nghiệp vụ lõi (Domain logic), cho đến việc tương tác với các hệ thống bên ngoài (như định tuyến message qua RabbitMQ/AMQP). Nó phá vỡ hoàn toàn ranh giới phân lớp và biến thành các "God Class" khó bảo trì.
- OCP (Đóng/Mở) - Khó áp dụng nhất vì dễ sa đà vào "Over-engineering"
	- Để hệ thống tuân thủ OCP, bạn phải trừu tượng hóa đúng chỗ. Điều này đòi hỏi bạn phải _dự đoán_ được tương lai tính năng đó sẽ mở rộng theo hướng nào.
	- Nếu đoán sai hoặc quá tham lam, bạn sẽ tạo ra hàng tá Interface, Abstract Class và cấu trúc phức tạp cho những module... không bao giờ thay đổi. Điều này đi ngược lại nguyên tắc thiết kế YAGNI (You Ain't Gonna Need It - Đừng làm khi chưa thực sự cần).
	- Ngay cả khi áp dụng các mẫu kiến trúc sinh ra để linh hoạt như Hexagonal Architecture (Ports and Adapters) hay Domain-Driven Design, việc xác định chính xác ranh giới nào cần mở để cắm adapter linh hoạt ngay từ ngày đầu tiên là cực kỳ khó. Hầu hết kiến trúc OCP chuẩn xác đều đến từ việc đập đi xây lại (refactor) khi hệ thống đã bộc lộ rõ nhu cầu mở rộng, chứ hiếm khi thiết kế đúng ngay từ vạch xuất phát.

**4. Coupling (Khớp nối) và Cohesion (Gắn kết)**

| **Thuộc tính**          | **Định nghĩa**                                                         | **Các mức độ phân loại**                                                                                                                                                                        |
| ----------------------- | ---------------------------------------------------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Coupling (Khớp nối)** | Mức độ tương tác hoặc giao tiếp giữa các module.                       | **Từ tệ đến tốt:** Content <br>(can thiệp dữ liệu private) -> Common (chung biến global) -> Control (điều khiển luồng) -> Data (qua tham số) -> Message (qua Message Broker) -> NO Interaction. |
| **Cohesion (Gắn kết)**  | Mức độ nhóm các phần tử có liên quan về chức năng vào cùng một module. | **Từ thấp đến cao:** Coincidental -> Logical -> Temporal -> Procedural -> Communication -> Sequential -> Functional (Tốt nhất, thực hiện 1 nhiệm vụ duy nhất).                                  |
**4.1. Phân loại các mức độ Coupling (Khớp nối)**

|**Mức độ Coupling**|**Trạng thái**|**Giải thích chi tiết**|
|---|---|---|
|**Content**|Tệ nhất|Một module can thiệp, đọc hoặc sửa đổi trực tiếp dữ liệu/trạng thái nội bộ (private) của module khác.|
|**Common**|Kém|Nhiều module cùng chia sẻ và thay đổi chung một cấu trúc dữ liệu hoặc biến toàn cục (global variables).|
|**Control**|Trung bình yếu|Một module truyền các biến cờ (flags/boolean) sang module khác để điều khiển luồng thực thi (logic if/else) của module đó.|
|**Data**|Trung bình tốt|Các module giao tiếp bằng cách truyền các tham số dữ liệu cần thiết thông qua các hàm/phương thức.|
|**Message**|Tốt|Giao tiếp thông qua việc gửi thông điệp (message passing/broker) không đồng bộ, module gửi và nhận không cần biết trực tiếp về nhau.|
|**No Interaction**|Tốt nhất|Các module hoàn toàn độc lập, không có bất kỳ sự giao tiếp hay phụ thuộc nào với nhau.|
**4.2. Phân loại mức độ Gắn kết (Cohesion) - Xếp từ Thấp nhất đến Cao nhất**

|**Mức độ Cohesion**|**Trạng thái**|**Giải thích chi tiết**|
|---|---|---|
|**Coincidental**|Thấp nhất|Các thành phần được đặt chung trong một module một cách ngẫu nhiên, hoàn toàn không có mối liên hệ nào.|
|**Logical**|Rất thấp|Các thành phần có chung một logic phân loại chung chung (ví dụ: gom mọi hàm đọc file, đọc database vào chung một class `InputOutput`).|
|**Temporal**|Thấp|Các thành phần được gom lại vì chúng được gọi thực thi vào cùng một thời điểm (ví dụ: hàm `init()` gọi khởi tạo log, khởi tạo UI, khởi tạo DB).|
|**Procedural**|Trung bình|Các phần tử được nhóm lại vì chúng phải luôn thực thi theo một trình tự các bước nhất định để hoàn thành thao tác.|
|**Communication**|Khá|Các phần tử trong module cùng đọc hoặc ghi trên cùng một cấu trúc dữ liệu đầu vào hoặc đầu ra.|
|**Sequential**|Tốt|Đầu ra (output) của phần tử này trực tiếp là đầu vào (input) của phần tử tiếp theo ngay trong cùng một module.|
|**Functional**|Tốt nhất|Mọi phần tử trong module phối hợp chặt chẽ chỉ để thực hiện một và chỉ một nhiệm vụ cốt lõi duy nhất.|


**5. Tổng kết các nguyên tắc và chỉ nam**

| **Chủ đề**            | **Nội dung cốt lõi**                                                                                                                              |
| --------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Mục tiêu thiết kế** | Hướng tới Low Coupling, High Cohesion, Trừu tượng hóa phù hợp, Tính mô-đun, Đóng gói và Tính dễ mở rộng.                                          |
| **Thuật ngữ bổ sung** | - **DRY** (Không lặp lại code)<br>- **SoC** (Phân tách mối quan tâm)<br>- **KISS** (Giữ đơn giản)<br>- **YAGNI** (Đừng làm khi chưa thực sự cần). |
| **Lưu ý cốt lõi**     | Các nguyên tắc trên đều là hướng dẫn, không phải giải pháp vạn năng. Việc thiết kế luôn phụ thuộc vào ngữ cảnh hệ thống cụ thể.                   |

## 🔗 Liên kết kiến thức
- [[knowledge/w4/00-index|Mục lục thư mục]]

## ?? Li?n k?t ki?n th?c
- [[knowledge/w4/00-index|M?c l?c th? m?c]]
