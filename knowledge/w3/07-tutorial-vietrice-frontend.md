---
tags: [tutorial, frontend, c4, vietrice, w3]
aliases: [Week 3 Tutorial, VietRice Frontend Architecture, Frontend C4 checklist]
---
# 🍚 Week 3 Tutorial — Frontend Architecture Design (VietRice)

> [!abstract] TL;DR
> Tutorial tuần 3 tiếp nối bài **VietRice** tuần trước, lần này thiết kế **frontend**: vẽ **C4 Container** và **C4 Component** cho phần React, **chọn kiến trúc** (Layer-based / Componentized UI / Headless UI) dựa trên trade-off cho cả hiện tại và tương lai. **Không có đáp án chuẩn** — quan trọng là lý giải trade-off. Note này = **đề + checklist chung**; lời giải mẫu ở [[w3/08-vietrice-frontend-worked-example|VietRice — worked example]].

**Điều hướng:** [[w3/00-index|🏠 W3 Index]] · ← Prev [[w3/06-interactive-c4-labs|Interactive labs]] · Next → [[w3/08-vietrice-frontend-worked-example|Worked example]]

**Nguồn:** `Tutorial/Week 3 Tutorial - Frontend Architecture.pdf` (EEET2582/ISYS3461). Thiết kế backend VietRice đã làm → [[tutorials/vietrice-design-notes|VietRice design notes]].

## 📑 Mục lục

| # | Phần | Nội dung chính |
|---|---|---|
| 1 | [[#1. Đề bài VietRice tóm tắt]] | Bối cảnh, lưu lượng, yêu cầu |
| 2 | [[#2. Users và External systems]] | 6 user, 8 hệ ngoài |
| 3 | [[#3. Nhiệm vụ C4 Container (frontend)]] | Gợi ý container + 6 key considerations |
| 4 | [[#4. Nhiệm vụ C4 Component]] | 5 key considerations |
| 5 | [[#5. Checklist dùng chung cho mọi bài frontend C4]] | Cheat sheet tự kiểm |

---

## 1. Đề bài VietRice tóm tắt

VietRice cung cấp gạo và sản phẩm từ gạo ở **Việt Nam, Philippines, Ghana, Đức** (hiện diện vật lý mạnh ở 3 nước đầu). Muốn mở **nền tảng e-commerce** cho **nông dân, nhà bán lẻ, người tiêu dùng**, nhắm thị trường EU.

**Lưu lượng đơn/ngày:**

| Country | Average daily traffic | Average daily peak time traffic |
|---|---|---|
| Vietnam | 3,000,000 | 4,720,000 |
| Philippines | 2,350,000 | 3,500,000 |
| Ghana | 1,200,000 | 1,500,000 |
| Germany | 386,000 | 420,000 |

```chart
type: bar
labels: [Vietnam, Philippines, Ghana, Germany]
series:
  - title: Average daily (orders)
    data: [3000000, 2350000, 1200000, 386000]
  - title: Peak time (orders)
    data: [4720000, 3500000, 1500000, 420000]
width: 75%
beginAtZero: true
```

| Nhóm | Nội dung đề |
|---|---|
| **Challenges** | **Scalability** (tăng đơn mùa cao điểm, mở rộng quốc tế) · **Integration** (hệ thống inventory sẵn có; đăng ký bằng email, Facebook, Google) · **Customer Experience** (search, cart, checkout tiền mặt / thẻ, giao tận nhà, theo dõi đơn) · **Discount Management** (nhiều discount trên **một** sản phẩm) · **Delivery Services** |
| **Key requirements** | **Product Catalog**: gạo trắng; gạo nguyên cám (đỏ, nâu); gạo nếp; cám; mì; cháo · **Search & Filtering** theo keyword, category, price · **Facebook/Google Login** · **Shopping Cart** (add, remove, view) · **Checkout** an toàn: cash + credit card · **Order Tracking** realtime · **Discount Management** · **Delivery**: VN **J&T Express**, PH **LBC**, Ghana **Ghana Post**, Đức **DHL** · **Synchronization** với inventory, tránh stockout |
| **Design considerations** | Scalability (không gián đoạn giờ thường và cao điểm từng vùng) · Performance (nhanh, nhất là giờ cao điểm) · Security (bảo vệ dữ liệu, chống gian lận, **mã hóa thông tin thẻ** để lưu cho lần sau) · User Experience · Integration (inventory, order processing, delivery) · Flexibility (thêm sản phẩm/tính năng sau này) |

---

## 2. Users và External systems

| # | User | Làm gì |
|---|---|---|
| 1 | **Buyers** | Cá nhân hoặc công ty mua gạo |
| 2 | **Customer Support Staff** | Nhận và xử lý khiếu nại, feedback, thắc mắc của Buyer |
| 3 | **Shopkeepers / Purchase Order Officer** | Chuẩn bị đơn cho Buyer |
| 4 | **Delivery Service Provider** | Vận chuyển đơn từ cửa hàng/kho tới khách |
| 5 | **Managers** | Theo dõi tồn kho, yêu cầu nhập từ kho chính khi hết, phân tích kinh doanh, quyết định (VD discount) |
| 6 | **Admin** | Hỗ trợ kỹ thuật, quản lý tài khoản, xử lý yêu cầu khẩn |

| # | External system | Dùng cho |
|---|---|---|
| 1 | **NAPAS, VNPAY** | Thanh toán nội địa Việt Nam |
| 2 | **Klarna** | Thanh toán nội địa Đức |
| 3 | **Stripe** | Thẻ quốc tế VISA/MasterCard |
| 4 | **Facebook** | Login |
| 5 | **Google** | Login |
| 6 | Dịch vụ cloud bên ngoài (nếu dùng) | Liệt kê tên dịch vụ |
| 7 | DB cloud bên thứ 3 (MongoDB Atlas, Firebase…) | Phải vẽ trên diagram |
| 8 | **Delivery Partner Systems** | J&T Express, LBC, Ghana Post, DHL |

---

## 3. Nhiệm vụ C4 Container (frontend)

**Câu hỏi đề:** *Frontend cần những container nào — những nhóm component nào cho hoạt động frontend?* Đề gợi ý với React cần nghĩ tới:

| Gợi ý trong đề | Container tương ứng |
|---|---|
| **Router** để liên kết và **authorize** truy cập trang | Browser Router / Route config |
| **Util class** gửi HttpRequest | HttpUtil |
| **Security component** giải mã, kiểm tra **JWT** | Security |
| **UI, Event Handlers, Services** cho từng phần tử UI | Component (layer-based) hoặc các module tính năng |
| **State Management** cho biến dùng chung giữa component | Redux / Context |

Rồi **xác định trade-off** của Layer-based / Componentized UI / Headless UI và **chọn** kiến trúc phù hợp cho hiện tại và tương lai.

**Key considerations — Container diagram:**

| # | Consideration | Cụ thể |
|---|---|---|
| 1 | **Identify Containers** | *Logical grouping*: gom component có tính năng tương tự. *UI architecture*: các nhóm UI (Login, Registration, ProductTable, Cart…). Nếu dùng **Headless**, nghĩ tới **Template class** và các **UI class áp dụng template** để render dữ liệu. |
| 2 | **Define Relationships** | *Dependencies*: mũi tên container nào gọi/dùng container nào. *Interactions*: synchronous call, asynchronous messaging, hay data sharing. |
| 3 | **Technology Stack** | Ghi công nghệ: Node.js, shadcn, Bootstrap, Redux… |
| 4 | **Resilience** | Xác định điểm hỏng, cơ chế **exception handling**. |
| 5 | **Security** | Đánh giá rủi ro dữ liệu nhạy cảm; pattern authentication, authorization, encryption. |
| 6 | **Maintainability** | Thiết kế modular, dễ hiểu; đặt tên rõ, có tài liệu. |

Lớp sẽ phân tích các sơ đồ nhóm nộp lên **Padlet** để rút ra điểm mạnh và điểm cần cải thiện.

---

## 4. Nhiệm vụ C4 Component

Phóng to container để thấy module/package. Đề khuyên **vẽ sub-module để lộ rõ quyết định kiến trúc** — VD nếu dùng **Componentized UI**, **Cart** phải có tối thiểu **UI, Event Handler/Hook, Services** để: render sản phẩm trong cart; **add, subtract, remove** item; **gửi order request** lên server.

> ⚠️ PDF ghi *"zoom into backend containers"* ở phần Component — trong ngữ cảnh tuần này hiểu là **container frontend**.

| # | Consideration | Cụ thể |
|---|---|---|
| 1 | **Identify Components** | *Functional decomposition* thành component nhỏ, cohesive. *Domain-Driven Design*: component khớp domain nghiệp vụ. |
| 2 | **Define Relationships** | Dependencies + bản chất tương tác (sync, async, data sharing). |
| 3 | **Technology Stack** | JavaScript, TypeScript, React Router, Redux… |
| 4 | **Data Flow** | Dữ liệu chảy giữa component thế nào → tìm bottleneck, chỗ tối ưu. |
| 5 | **Maintainability** | Như trên. |

---

## 5. Checklist dùng chung cho mọi bài frontend C4

| ✅ | Kiểm tra | Vì sao |
|---|---|---|
| ☐ | Có Person + boundary **Frontend**, Backend nằm ngoài boundary | Đúng phạm vi |
| ☐ | Đủ container chuẩn: Main, Router, Security (JWT), Layout, State Management, Page, Reusable, URL Config, HttpUtil | Đề nhắc rõ Router, Util, Security, State |
| ☐ | Phần component vẽ **đúng kiến trúc đã chọn** và **ghi tên kiến trúc** | Diagram phải lộ quyết định |
| ☐ | Mỗi module tính năng có **UI → Hook → Service** | Đề yêu cầu cho Cart |
| ☐ | Nếu Headless: có **template** trong Reusable + mũi tên "truyền hook/service" và "truyền UI/template" | Slide 16–18 |
| ☐ | Headless **không** có mũi tên tới service/URL config | Quy tắc phụ thuộc |
| ☐ | Mọi mũi tên có **nhãn + kiểu giao tiếp** (props, function call, HTTPS/JSON REST, redirect, WebSocket) | Key consideration 2 |
| ☐ | Ghi **technology** cho từng container | Key consideration 3 |
| ☐ | Có chỗ xử lý lỗi (error boundary, interceptor retry, fallback UI) | Resilience |
| ☐ | Không lưu dữ liệu thẻ ở frontend; dùng hosted fields của PSP; token trong cookie HttpOnly hoặc store an toàn | Security |
| ☐ | Có viết **trade-off** của kiến trúc đã chọn | "No master solution" |

---

## 🔗 Liên kết kiến thức
- Lời giải mẫu → [[w3/08-vietrice-frontend-worked-example|VietRice frontend — worked example]]
- 3 kiến trúc và pros/cons → [[w3/04-frontend-architecture-styles|Frontend Architecture Styles]]
- Thiết kế backend VietRice → [[tutorials/vietrice-design-notes|VietRice design notes]]
- C4 → [[w1/03-c4-model/c4-04-L2-container|L2 Container]] · [[w1/03-c4-model/c4-05-L3-component|L3 Component]] · [[w1/03-c4-model/c4-08-line-types|Line types]]
