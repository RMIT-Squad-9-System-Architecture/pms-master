---
tags: [architecture-views, 4plus1, uml, w2]
aliases: [4+1 View Model, Kruchten 4+1]
---
# 👁️ 4+1 View Model

> [!abstract] TL;DR
> Nhìn kiến trúc qua **4 góc nhìn** (Logical, Process, Development, Physical) cho **4 nhóm stakeholder**, được xâu chuỗi và kiểm chứng bởi **+1 Scenarios (use cases)**.

**Điều hướng:** [[w2/00-index|🏠 W2 Index]] · ← Prev [[w2/04-misconceptions-in-c4-modeling|C4 Misconceptions]] · Next → [[w2/06-backend-architecture-style|Backend Styles]]

---

## 1. Khái niệm chung

- Do **Philippe Kruchten** đề xuất năm **1995** để mô tả kiến trúc hệ thống phần mềm lớn, phức tạp.
- Nhìn hệ thống qua **5 góc nhìn (views)** phục vụ các stakeholder khác nhau: người dùng, lập trình viên, kỹ sư hệ thống, quản lý.
- **"+1"** là tâm điểm: **Scenarios (Use cases)** dùng để kiểm chứng và xâu chuỗi 4 view còn lại.

```mermaid
flowchart TB
    LV["🧠 Logical View<br/>End-user · Functionality"]
    DV["💻 Development View<br/>Programmers · Software management"]
    PV["⚙️ Process View<br/>Integrators · Performance, Scalability"]
    PHV["🖥️ Physical View<br/>System engineers · Topology, Communication"]
    SC(("🎬 +1 Scenarios<br/>Use cases"))

    LV <--> DV
    PV <--> PHV
    LV <--> PV
    DV <--> PHV
    SC --- LV & DV & PV & PHV

    style SC fill:#fdebd0,stroke:#e67e22,stroke-width:3px,color:#1a1a1a
    style LV fill:#d6eaf8,stroke:#2980b9,color:#1a1a1a
    style DV fill:#d5f5e3,stroke:#27ae60,color:#1a1a1a
    style PV fill:#f4ecf7,stroke:#8e44ad,color:#1a1a1a
    style PHV fill:#fef9e7,stroke:#f1c40f,color:#1a1a1a
```

---

## 2. Chi tiết 5 góc nhìn

| **View** | **Stakeholder** | **Mục đích chính** | **Khía cạnh kỹ thuật** | **Sơ đồ UML thường dùng** |
|---|---|---|---|---|
| **1. Logical View**<br>_(Logic)_ | **End-user** | Giải quyết **yêu cầu chức năng** (Functional requirements). Phân rã hệ thống thành các khối trừu tượng (objects, classes) dựa trên kế thừa, đóng gói. | • Mô hình hướng đối tượng.<br>• Xác định class, class templates, class categories. | • Class diagram<br>• Sequence diagram<br>• Statechart / Object / Package diagram |
| **2. Process View**<br>_(Tiến trình)_ | **Integrators**, quản lý hiệu năng | Giải quyết **yêu cầu phi chức năng** (Non-functional): performance, availability. | • Concurrency & distribution.<br>• Toàn vẹn, fault-tolerance. | • Activity diagram<br>• Sequence diagram<br>• Communication diagram |
| **3. Development View**<br>_(Phát triển)_ | **Programmers**, quản lý phần mềm | Tổ chức mã nguồn thực tế: libraries, subsystems do dev/nhóm nhỏ đảm nhận. | • Tổ chức theo **layers** phân cấp.<br>• Quản lý phụ thuộc biên dịch (import/export) giữa module. | • Component diagram<br>• Package diagram |
| **4. Physical View**<br>_(Vật lý)_ | **System engineers**, quản trị mạng | Ánh xạ phần mềm lên phần cứng: topology, truyền thông, hiệu năng, độ tin cậy. | • Gắn process/phần mềm vào node, thiết bị.<br>• Băng thông, đường truyền. | • Deployment diagram |
| **+1. Scenarios**<br>_(Kịch bản)_ | **Tất cả** | **Trung tâm** xâu chuỗi 4 view qua use case thực tế. | • Trực quan hóa & kiểm chứng kiến trúc.<br>• Điểm khởi đầu viết test prototype. | • Use Case diagram<br>• Activity diagram<br>• Object scenario / interaction diagrams |

> [!note] Sửa lỗi so với bản ghi cũ
> Logical View giải quyết **yêu cầu chức năng** (functional), còn Process View mới là **phi chức năng** (non-functional).

---

## 3. Ví dụ: áp 4+1 cho hệ thống đặt hàng (Order)

```mermaid
flowchart LR
    subgraph S["🎬 Scenario: Khách đặt hàng"]
        s1["Khách bấm Đặt hàng"]
    end
    subgraph L["🧠 Logical"]
        l1["Order"] --- l2["Product"] --- l3["Customer"]
    end
    subgraph P["⚙️ Process"]
        p1["OrderService"] -- "OrderCreated (async)" --> p2["ProductService"]
    end
    subgraph D["💻 Development"]
        d1["order-module/<br/>external · internal"]
    end
    subgraph PH["🖥️ Physical"]
        ph1["K8s Node 1"] --- ph2[("DB Server")]
    end
    s1 --> L & P & D & PH
```

| View | Hệ thống Order trả lời gì? | Note liên quan |
|---|---|---|
| Logical | Có những class/entity nào (Order, Product, Customer)? | [[w5/01-overview\|Design Patterns]] |
| Process | Order và Product giao tiếp đồng bộ hay bất đồng bộ? | [[w2/07-eda-event-driven-architecture\|EDA]] |
| Development | Code chia module/package thế nào? | [[w2/06-backend-architecture-style\|Backend Styles]] |
| Physical | Service chạy ở node nào, DB ở đâu? | [[w2/01-n-tier-architecture\|N-tier (tiers)]] |

---

## 4. Tóm tắt ý nghĩa thực tiễn

```mermaid
%%{init: {"theme": "base", "themeVariables": {"git0": "#2C3E50", "gitBranchLabel0": "#ffffff", "cScale0": "#1F618D", "cScaleLabel0": "#ffffff", "cScale1": "#1E8449", "cScaleLabel1": "#ffffff", "cScale2": "#935116", "cScaleLabel2": "#ffffff", "cScale3": "#922B21", "cScaleLabel3": "#ffffff", "cScale4": "#6C3483", "cScaleLabel4": "#ffffff", "cScale5": "#117A65", "cScaleLabel5": "#ffffff", "cScale6": "#A04000", "cScaleLabel6": "#ffffff", "cScale7": "#1A5276", "cScaleLabel7": "#ffffff", "cScale8": "#7D6608", "cScaleLabel8": "#ffffff", "cScale9": "#4A235A", "cScaleLabel9": "#ffffff", "cScale10": "#0E6655", "cScaleLabel10": "#ffffff", "cScale11": "#2C3E50", "cScaleLabel11": "#ffffff"}}}%%
mindmap
  root((4+1))
    Đúng người đúng việc
      Dev → Development View
      Ops → Physical View
      User → Logical View
    Tránh mâu thuẫn thiết kế
      Tĩnh: Development
      Nghiệp vụ: Logical
      Động: Process
      Phần cứng: Physical
    Kiểm chứng thực tế
      +1 Scenarios
```

1. **Đúng người, đúng việc:** Mỗi stakeholder nhận đúng thông tin chuyên môn.
2. **Tránh mâu thuẫn thiết kế:** Nhìn toàn diện từ code tĩnh (Development), nghiệp vụ (Logical), vận hành động (Process) đến phần cứng (Physical).
3. **Kiểm chứng thực tế:** "+1 Scenarios" chiếu mọi thiết kế qua kịch bản sử dụng thực tế.

---

## 🔗 Liên kết kiến thức
- So sánh với C4 (mức zoom thay vì góc nhìn) → [[w2/04-misconceptions-in-c4-modeling|C4 Misconceptions]]
- Physical View ↔ tiers; Development View ↔ layers → [[w2/01-n-tier-architecture|N-tier]]
- Process View của hệ phân tán → [[w2/07-eda-event-driven-architecture|EDA]] · [[w2/03-microservice-architecture/02-microservice-architecture|Microservices]]
